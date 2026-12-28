package mihuil.visuals;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Всё, что происходит по тикам и событиям: частицы, звуки, погода, питомец. */
public final class Effects {
    record Floating(Vec3d pos, String text, long born) {}
    record Bubble(Vec3d pos, long born) {}

    static final List<Floating> NUMBERS = new ArrayList<>();
    static final List<Bubble> BUBBLES = new ArrayList<>();
    static final List<Bubble> WAVES = new ArrayList<>();
    static final List<Bubble> JUMPS = new ArrayList<>();
    static final List<Bubble> RIPPLES = new ArrayList<>();
    static long ticks;

    private static final Random RND = new Random();
    private static ClientWorld world;
    static LivingEntity target;
    private static float targetHealth;
    private static long hitAt;
    private static boolean wasOnGround = true, gaveVision;
    private static WolfEntity dog;
    private static OtherClientPlayerEntity fake;

    static boolean isFake(Entity e) {
        return e != null && (e == dog || e == fake);
    }

    static void attack(Entity entity) {
        if (!(entity instanceof LivingEntity living) || isFake(entity)) return;
        target = living;
        targetHealth = living.getHealth();
        hitAt = ticks;
        Features.combat();
        Vec3d pos = living.getPos().add(0, living.getHeight() * 0.6, 0);
        if (Modules.HIT_P.on) burst(Modules.HIT_P, pos, 0.3);
        if (Modules.HIT_BUBBLES.on) BUBBLES.add(new Bubble(pos, ticks));
        if (Modules.HIT_SOUND.on) sound(Modules.HIT_SOUND);
    }

    public static void totem(Entity entity) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Modules.TOTEM.on && (entity == mc.player || entity == target)) burst(Modules.TOTEM, entity.getPos().add(0, 1, 0), 0.6);
    }

    static void tick(MinecraftClient mc) {
        if (mc.world != world) { // сменили мир: старые объекты недействительны
            world = mc.world;
            target = null;
            dog = null;
            fake = null;
            gaveVision = false;
            NUMBERS.clear();
            BUBBLES.clear();
            WAVES.clear();
            JUMPS.clear();
            RIPPLES.clear();
        }
        if (mc.world == null || mc.player == null || mc.isPaused()) return;
        ticks++;
        var player = mc.player;

        if (target != null) {
            float health = target.getHealth();
            boolean recent = ticks - hitAt < 100;
            if (recent && health < targetHealth && Modules.DAMAGE.on) {
                NUMBERS.add(new Floating(target.getPos().add(RND.nextDouble() - 0.5, target.getHeight(), RND.nextDouble() - 0.5),
                        String.format("-%.1f", targetHealth - health), ticks));
            }
            targetHealth = health;
            if (recent && (target.isDead() || health <= 0)) {
                if (Modules.KILL.on) burst(Modules.KILL, target.getPos().add(0, 1, 0), 0.8);
                if (Modules.KILL_SOUND.on) sound(Modules.KILL_SOUND);
                Extras.kills++;
                target = null;
            } else if (!recent || target.isRemoved()) {
                target = null;
            }
        }
        NUMBERS.removeIf(n -> ticks - n.born() > Modules.DAMAGE.num("Время"));
        BUBBLES.removeIf(b -> ticks - b.born() > Modules.HIT_BUBBLES.num("Время"));

        if (Modules.WAVE.on && ticks % (long) (Modules.WAVE.num("Пауза, сек") * 20) == 0) WAVES.add(new Bubble(player.getPos(), ticks));
        WAVES.removeIf(x -> ticks - x.born() > 30);

        if (Modules.AMBIENT.on) burst(Modules.AMBIENT, player.getPos().add(0, 1.5, 0), 6);
        if (Modules.TRAIL.on && player.getVelocity().horizontalLengthSquared() > 0.002) burst(Modules.TRAIL, player.getPos().add(0, 0.2, 0), 0.2);
        if (Modules.JUMP.on && wasOnGround && !player.isOnGround() && player.getVelocity().y > 0.2) burst(Modules.JUMP, player.getPos(), 0.5);
        if (Modules.JUMP_CIRCLE.on && wasOnGround && !player.isOnGround() && player.getVelocity().y > 0.2) JUMPS.add(new Bubble(player.getPos(), ticks));
        JUMPS.removeIf(x -> ticks - x.born() > Modules.JUMP_CIRCLE.num("Время"));
        wasOnGround = player.isOnGround();
        weather(mc);

        HitResult aim = mc.crosshairTarget;
        if (Modules.CURSOR.on && aim != null && aim.getType() != HitResult.Type.MISS && ticks % 3 == 0) burst(Modules.CURSOR, aim.getPos(), 0.1);
        if (Modules.BLOCK_P.on && mc.options.attackKey.isPressed() && aim instanceof BlockHitResult && aim.getType() == HitResult.Type.BLOCK && ticks % 3 == 0) {
            burst(Modules.BLOCK_P, aim.getPos(), 0.3);
        }
        if (Modules.TRACK.on) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof ProjectileEntity && e.getVelocity().lengthSquared() > 0.05) burst(Modules.TRACK, e.getPos(), 0.05);
            }
        }

        // Яркость: эффект ночного зрения только на клиенте, настоящий эффект не трогаем
        boolean bright = Modules.BRIGHT.on && (Modules.BRIGHT.get("Только в темноте").index() == 1
                || mc.world.getLightLevel(player.getBlockPos()) < 8 || mc.world.isNight());
        if (bright && (gaveVision || !player.hasStatusEffect(StatusEffects.NIGHT_VISION))) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveVision = true;
        } else if (!bright && gaveVision) {
            player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }

        if (Modules.TIME.on) mc.world.getLevelProperties().setTimeOfDay((long) Modules.TIME.num("Время"));
        if (Modules.WEATHER.on) {
            int w = Modules.WEATHER.get("Погода").index();
            mc.world.setRainGradient(w >= 1 ? 1 : 0);
            mc.world.setThunderGradient(w == 2 ? 1 : 0);
        }
        pets(mc);
    }

    /** Атмосфера (снег, пепел, светлячки) и брызги на земле. */
    private static void weather(MinecraftClient mc) {
        Vec3d at = mc.player.getPos();
        if (Modules.ATMOSPHERE.on) {
            int type = Modules.ATMOSPHERE.get("Вид").index();
            ParticleEffect effect = type == 0 ? ParticleTypes.SNOWFLAKE : type == 1 ? ParticleTypes.WHITE_ASH : ParticleTypes.END_ROD;
            int count = (int) Modules.ATMOSPHERE.num("Плотность");
            if (type == 2) count = ticks % 4 == 0 ? 1 + count / 8 : 0;
            for (int i = 0; i < count; i++) {
                mc.particleManager.addParticle(effect, at.x + (RND.nextDouble() - 0.5) * 24,
                        at.y + (type == 2 ? RND.nextDouble() * 4 : 3 + RND.nextDouble() * 6), at.z + (RND.nextDouble() - 0.5) * 24,
                        (RND.nextDouble() - 0.5) * 0.02, type == 2 ? 0 : -0.05, (RND.nextDouble() - 0.5) * 0.02);
            }
        }
        RIPPLES.removeIf(x -> ticks - x.born() > 12);
        if (Modules.WET_FLOOR.on) {
            for (int i = 0; i < Modules.WET_FLOOR.num("Капли") / 2; i++) {
                double x = at.x + (RND.nextDouble() - 0.5) * 16, z = at.z + (RND.nextDouble() - 0.5) * 16;
                int y = mc.world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
                if (Math.abs(y - at.y) > 4) continue;
                RIPPLES.add(new Bubble(new Vec3d(x, y + 0.02, z), ticks));
                mc.particleManager.addParticle(ParticleTypes.SPLASH, x, y + 0.05, z, 0, 0, 0);
            }
        }
    }

    private static void pets(MinecraftClient mc) {
        var player = mc.player;
        if (Modules.DOG.on) {
            if (dog == null) {
                dog = new WolfEntity(EntityType.WOLF, mc.world);
                dog.setId(-91001);
                dog.setPosition(player.getPos());
                mc.world.addEntity(dog);
            }
            Vec3d goal = player.getPos().add(Vec3d.fromPolar(0, player.getYaw() + 135).multiply(Modules.DOG.num("Дистанция")));
            Vec3d next = dog.getPos().lerp(goal, dog.getPos().distanceTo(goal) > 16 ? 1 : 0.2);
            dog.setPosition(next);
            dog.setYaw(player.getYaw());
            dog.setBodyYaw(player.getYaw());
            dog.setHeadYaw(player.getYaw());
        } else if (dog != null) {
            mc.world.removeEntity(dog.getId(), Entity.RemovalReason.DISCARDED);
            dog = null;
        }
        if (Modules.FAKE.on && fake == null) {
            fake = new OtherClientPlayerEntity(mc.world, new GameProfile(UUID.randomUUID(), "MihuilBot"));
            fake.setId(-91002);
            Vec3d ahead = player.getPos().add(Vec3d.fromPolar(0, player.getYaw()).multiply(Modules.FAKE.num("Расстояние")));
            fake.refreshPositionAndAngles(ahead.x, ahead.y, ahead.z, player.getYaw() + 180, 0);
            fake.setHeadYaw(player.getYaw() + 180);
            fake.setBodyYaw(player.getYaw() + 180);
            mc.world.addEntity(fake);
        } else if (!Modules.FAKE.on && fake != null) {
            mc.world.removeEntity(fake.getId(), Entity.RemovalReason.DISCARDED);
            fake = null;
        }
    }

    private static void burst(Module m, Vec3d at, double spread) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ParticleEffect effect = switch (m.get("Вид").index()) {
            case 0 -> ParticleTypes.END_ROD;
            case 1 -> ParticleTypes.FLAME;
            case 2 -> ParticleTypes.HEART;
            case 3 -> ParticleTypes.NOTE;
            case 4 -> ParticleTypes.CRIT;
            case 5 -> ParticleTypes.ENCHANTED_HIT;
            case 6 -> ParticleTypes.ELECTRIC_SPARK;
            case 7 -> ParticleTypes.CHERRY_LEAVES;
            default -> new DustParticleEffect(Palette.rgb(m.get("Цвет").index()), 1.2f);
        };
        double speed = m.num("Скорость");
        for (int i = 0; i < m.num("Количество") * Modules.GLOBALS.num("Частицы x"); i++) {
            mc.particleManager.addParticle(effect,
                    at.x + (RND.nextDouble() - 0.5) * spread * 2, at.y + (RND.nextDouble() - 0.5) * spread * 2, at.z + (RND.nextDouble() - 0.5) * spread * 2,
                    (RND.nextDouble() - 0.5) * speed, (RND.nextDouble() - 0.5) * speed, (RND.nextDouble() - 0.5) * speed);
        }
    }

    private static void sound(Module m) {
        String own = m.get("Свой файл").file;
        if (!own.isEmpty() && Media.play(m.get("Свой файл"), (float) m.num("Тон"), (float) m.num("Громкость"))) return;
        SoundEvent s = switch (m.get("Звук").index()) {
            case 0 -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            case 1 -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
            case 2 -> SoundEvents.UI_BUTTON_CLICK.value();
            default -> SoundEvents.BLOCK_ANVIL_LAND;
        };
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(s, (float) m.num("Тон"), (float) m.num("Громкость")));
    }
}
