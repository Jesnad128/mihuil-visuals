package mihuil.visuals;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.lwjgl.openal.AL10;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Свои файлы игрока из config/mihuilvisuals: плащи, фоны и звуки. */
final class Media {
    record Picture(Identifier id, int width, int height) {}

    private static final long MAX_BYTES = 15 * 1024 * 1024;
    private static final Map<String, Picture> PICTURES = new HashMap<>();
    private static final Map<String, Integer> BUFFERS = new HashMap<>();
    private static final int[] SOURCES = new int[6];
    private static int nextSource, pictureNumber;

    static Path folder(String name) {
        return FabricLoader.getInstance().getConfigDir().resolve("mihuilvisuals").resolve(name);
    }

    static void init() {
        for (String name : new String[]{"capes", "backgrounds", "sounds/hit", "sounds/kill"}) {
            try {
                Files.createDirectories(folder(name));
            } catch (IOException e) {
                MihuilVisuals.LOG.warn("Не удалось создать папку {}", name, e);
            }
        }
    }

    /** Только имя файла: пути из чужих настроек не принимаются. */
    static String safeName(String name) {
        return name.length() > 100 || name.contains("/") || name.contains("\\") || name.contains("..") || name.contains(":") ? "" : name;
    }

    static List<String> files(Setting s) {
        List<String> out = new ArrayList<>();
        try (var stream = Files.list(folder(s.folder))) {
            stream.filter(Files::isRegularFile).map(p -> p.getFileName().toString()).filter(n -> {
                String lower = n.toLowerCase(Locale.ROOT);
                for (String ext : s.extensions) if (lower.endsWith(ext)) return true;
                return false;
            }).sorted().forEach(out::add);
        } catch (IOException ignored) {
            // папки нет: список пуст
        }
        return out;
    }

    /** Переключает на следующий файл; "" — стандартный вариант. */
    static void next(Setting s, int step) {
        forget(s);
        List<String> all = files(s);
        all.add(0, "");
        int i = Math.max(0, all.indexOf(s.file));
        s.file = all.get(Math.floorMod(i + step, all.size()));
        forget(s);
        if (all.size() == 1) Notify.show("Папка пуста. Нажмите «папка» и положите туда файл");
    }

    static void open(Setting s) {
        init();
        Util.getOperatingSystem().open(folder(s.folder).toFile());
    }

    /** Чтобы заменённый под тем же именем файл перечитался. */
    private static void forget(Setting s) {
        String key = folder(s.folder).resolve(s.file.isEmpty() ? "-" : s.file).toString();
        PICTURES.remove(key);
        Integer buffer = BUFFERS.remove(key);
        if (buffer != null && AL10.alIsBuffer(buffer)) {
            for (int source : SOURCES) {
                if (source != 0 && AL10.alIsSource(source)) {
                    AL10.alSourceStop(source);
                    AL10.alSourcei(source, AL10.AL_BUFFER, 0);
                }
            }
            AL10.alDeleteBuffers(buffer);
        }
    }

    private static boolean readable(Path path) throws IOException {
        return Files.isRegularFile(path) && Files.size(path) <= MAX_BYTES;
    }

    /** null — картинка не выбрана или не читается. */
    static Picture picture(Setting s) {
        if (s.file.isEmpty()) return null;
        Path path = folder(s.folder).resolve(s.file);
        String key = path.toString();
        if (PICTURES.containsKey(key)) return PICTURES.get(key);
        Picture picture = null;
        try {
            if (readable(path)) {
                NativeImage image = read(path);
                Identifier id = Identifier.of("mihuilvisuals", "own/" + pictureNumber++);
                picture = new Picture(id, image.getWidth(), image.getHeight());
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(image));
            }
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось открыть картинку {}", path, e);
            Notify.show("Не получилось открыть картинку " + s.file);
        }
        PICTURES.put(key, picture);
        return picture;
    }

    private static NativeImage read(Path path) throws IOException {
        if (path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")) {
            try (InputStream in = Files.newInputStream(path)) {
                return NativeImage.read(in);
            }
        }
        BufferedImage source = ImageIO.read(path.toFile());
        if (source == null) throw new IOException("не картинка");
        NativeImage image = new NativeImage(source.getWidth(), source.getHeight(), false);
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) image.setColorArgb(x, y, source.getRGB(x, y));
        }
        return image;
    }

    /** Проигрывает свой звук через тот же OpenAL, что и игра. false — не вышло. */
    static boolean play(Setting s, float pitch, float volume) {
        Path path = folder(s.folder).resolve(s.file);
        String key = path.toString();
        try {
            Integer buffer = BUFFERS.get(key);
            // после смены звукового устройства старые буферы пропадают
            if (buffer == null || buffer != 0 && !AL10.alIsBuffer(buffer)) {
                buffer = 0;
                if (readable(path)) buffer = load(path);
                BUFFERS.put(key, buffer);
            }
            if (buffer == 0) return false;
            int source = SOURCES[nextSource];
            if (source == 0 || !AL10.alIsSource(source)) source = SOURCES[nextSource] = AL10.alGenSources();
            nextSource = (nextSource + 1) % SOURCES.length;
            AL10.alSourceStop(source);
            AL10.alSourcei(source, AL10.AL_BUFFER, buffer);
            AL10.alSourcei(source, AL10.AL_SOURCE_RELATIVE, AL10.AL_TRUE);
            AL10.alSource3f(source, AL10.AL_POSITION, 0, 0, 0);
            AL10.alSourcef(source, AL10.AL_ROLLOFF_FACTOR, 0);
            AL10.alSourcef(source, AL10.AL_PITCH, pitch);
            AL10.alSourcef(source, AL10.AL_GAIN, volume);
            AL10.alSourcePlay(source);
            return true;
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось проиграть {}", path, e);
            BUFFERS.put(key, 0);
            Notify.show("Не получилось открыть звук " + s.file);
            return false;
        }
    }

    private static int load(Path path) throws Exception {
        if (path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".ogg")) return ogg(path);
        try (AudioInputStream in = AudioSystem.getAudioInputStream(path.toFile())) {
            AudioFormat from = in.getFormat();
            int channels = from.getChannels() == 1 ? 1 : 2;
            AudioFormat to = new AudioFormat(from.getSampleRate(), 16, channels, true, false);
            try (AudioInputStream pcm = AudioSystem.getAudioInputStream(to, in)) {
                byte[] bytes = pcm.readAllBytes();
                ByteBuffer data = MemoryUtil.memAlloc(bytes.length);
                try {
                    data.order(ByteOrder.nativeOrder());
                    data.put(bytes).flip();
                    int buffer = AL10.alGenBuffers();
                    AL10.alBufferData(buffer, channels == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16, data,
                            (int) from.getSampleRate());
                    return buffer;
                } finally {
                    MemoryUtil.memFree(data);
                }
            }
        }
    }

    private static int ogg(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        ByteBuffer file = MemoryUtil.memAlloc(bytes.length);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            file.put(bytes).flip();
            IntBuffer channels = stack.mallocInt(1), rate = stack.mallocInt(1);
            ShortBuffer pcm = STBVorbis.stb_vorbis_decode_memory(file, channels, rate);
            if (pcm == null) throw new IOException("это не OGG Vorbis");
            try {
                if (channels.get(0) > 2) throw new IOException("нужен моно или стерео звук");
                int buffer = AL10.alGenBuffers();
                AL10.alBufferData(buffer, channels.get(0) == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16, pcm, rate.get(0));
                return buffer;
            } finally {
                org.lwjgl.system.libc.LibCStdlib.free(pcm);
            }
        } finally {
            MemoryUtil.memFree(file);
        }
    }
}
