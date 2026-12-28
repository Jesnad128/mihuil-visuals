package mihuil.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

/** Линии и фигуры в мире. Всё рисуется с проверкой глубины: сквозь стены ничего не видно. */
final class WorldDraw {
    static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || ctx.consumers() == null || ctx.matrixStack() == null) return;
        MatrixStack matrices = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(false);
        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        MatrixStack.Entry e = matrices.peek();
        VertexConsumer lines = ctx.consumers().getBuffer(RenderLayer.getLines());

        boolean third = !mc.options.getPerspective().isFirstPerson();
        Vec3d me = mc.player.getLerpedPos(delta);
        double head = me.y + mc.player.getHeight();
        if (Modules.NIMB.on && third) {
            circle(e, lines, new Vec3d(me.x, head + Modules.NIMB.num("Высота"), me.z), Modules.NIMB.num("Размер"), Modules.NIMB.color());
        }
        if (Modules.CHINA_HAT.on && third) {
            double r = Modules.CHINA_HAT.num("Размер");
            Vec3d base = new Vec3d(me.x, head - 0.05, me.z), top = base.add(0, Modules.CHINA_HAT.num("Высота"), 0);
            int color = Modules.CHINA_HAT.color();
            circle(e, lines, base, r, color);
            for (int i = 0; i < 48; i++) line(e, lines, top, ring(base, r, i, 48), color);
        }
        if (Modules.HITBOX.on) {
            boolean all = Modules.HITBOX.get("Кого").index() == 1;
            for (Entity x : mc.world.getEntities()) {
                if (x == mc.player || x.isInvisible() || !(x instanceof LivingEntity) || !all && !(x instanceof PlayerEntity)) continue;
                Vec3d p = x.getLerpedPos(delta);
                box(e, lines, x.getBoundingBox().offset(p.subtract(x.getPos())), Friends.is(x) ? Modules.FRIENDS.color() : Modules.HITBOX.color());
            }
        }
        for (Effects.Bubble b : Effects.BUBBLES) {
            double progress = (Effects.ticks - b.born() + delta) / Modules.HIT_BUBBLES.num("Время");
            circle(e, lines, b.pos(), Modules.HIT_BUBBLES.num("Размер") * Math.min(progress, 1), Modules.HIT_BUBBLES.color());
        }
        for (Effects.Bubble w : Effects.WAVES) {
            double progress = Math.min(1, (Effects.ticks - w.born() + delta) / 30);
            for (int i = 0; i < 3; i++) {
                double p = progress - i * 0.08;
                if (p <= 0) continue;
                int c = Palette.argb(Modules.WAVE.get("Цвет").index(), (int) (255 * (1 - progress) * (1 - i * 0.3)));
                circle(e, lines, w.pos().add(0, 0.05, 0), Modules.WAVE.num("Радиус") * p, c);
            }
        }
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p != mc.player && !p.isInvisible() && Friends.is(p)) circle(e, lines, p.getLerpedPos(delta).add(0, 0.05, 0), 0.6, Modules.FRIENDS.color());
        }
        for (Effects.Bubble j : Effects.JUMPS) {
            double progress = Math.min(1, (Effects.ticks - j.born() + delta) / Modules.JUMP_CIRCLE.num("Время"));
            int c = Palette.argb(Modules.JUMP_CIRCLE.get("Цвет").index(), (int) (255 * (1 - progress)));
            double r = Modules.JUMP_CIRCLE.num("Размер") * Math.sqrt(progress);
            circle(e, lines, j.pos().add(0, 0.05, 0), r, c);
            circle(e, lines, j.pos().add(0, 0.05, 0), r * 0.85, c);
        }
        for (Effects.Bubble drop : Effects.RIPPLES) {
            double progress = Math.min(1, (Effects.ticks - drop.born() + delta) / 12);
            circle(e, lines, drop.pos(), 0.05 + progress * 0.35,
                    Palette.argb(Modules.WET_FLOOR.get("Цвет").index(), (int) (170 * (1 - progress))));
        }
        for (Waypoints.Point p : Waypoints.here()) {
            Vec3d base = new Vec3d(p.x() + 0.5, p.y(), p.z() + 0.5);
            line(e, lines, base, base.add(0, 40, 0), 0xFF000000 | Palette.rgb(0));
        }
        if (Modules.CAPE.on && third) cape(ctx, e, delta, me);
        if (Modules.SKY_SHADER.on) aurora(ctx, e, cam, delta);
        matrices.pop();

        for (Waypoints.Point p : Waypoints.here()) {
            Vec3d to = new Vec3d(p.x() + 0.5, p.y() + 1.6, p.z() + 0.5).subtract(cam);
            double distance = to.length();
            if (distance < 4) continue; // вплотную подпись закрыла бы экран
            Vec3d at = distance > 12 ? to.multiply(12 / distance) : to; // дальние подписи держим рядом, чтобы читались
            String label = p.name() + "  " + (int) distance + " м";
            matrices.push();
            matrices.translate(at.x, at.y, at.z);
            matrices.multiply(ctx.camera().getRotation());
            matrices.scale(0.025f, -0.025f, 0.025f);
            mc.textRenderer.draw(label, -mc.textRenderer.getWidth(label) / 2f, 0, 0xFFFFFFFF, true,
                    matrices.peek().getPositionMatrix(), ctx.consumers(), TextRenderer.TextLayerType.SEE_THROUGH, 0x60000000, 0xF000F0);
            matrices.pop();
        }
        for (Effects.Floating n : Effects.NUMBERS) {
            double up = (Effects.ticks - n.born() + delta) * 0.02;
            matrices.push();
            matrices.translate(n.pos().x - cam.x, n.pos().y + up - cam.y, n.pos().z - cam.z);
            matrices.multiply(ctx.camera().getRotation());
            matrices.scale(0.025f, -0.025f, 0.025f);
            mc.textRenderer.draw(n.text(), -mc.textRenderer.getWidth(n.text()) / 2f, 0, Modules.DAMAGE.color(), true,
                    matrices.peek().getPositionMatrix(), ctx.consumers(), TextRenderer.TextLayerType.NORMAL, 0, 0xF000F0);
            matrices.pop();
        }
    }

    /** Ленты сияния высоко над камерой. */
    private static void aurora(WorldRenderContext ctx, MatrixStack.Entry e, Vec3d cam, float delta) {
        var world = MinecraftClient.getInstance().world;
        long day = world.getTimeOfDay() % 24000;
        if (Modules.SKY_SHADER.get("Когда").index() == 0 && (day < 13000 || day > 23000)) return;
        VertexConsumer q = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        double time = (world.getTime() + delta) * 0.012, strength = Modules.SKY_SHADER.num("Яркость");
        int base = Palette.rgb(Modules.SKY_SHADER.get("Цвет").index());
        for (int band = 0; band < 3; band++) {
            int color = band == 1 ? 0x8B3DFF : base;
            for (int i = -20; i < 20; i++) {
                double x1 = i * 5, x2 = x1 + 5;
                double z1 = -60 + band * 28 + Math.sin(time + i * 0.35 + band * 2) * 9;
                double z2 = -60 + band * 28 + Math.sin(time + (i + 1) * 0.35 + band * 2) * 9;
                double y = cam.y + 48 + band * 4;
                int bottom = Ui.alpha(color, strength * (0.6 + 0.4 * Math.sin(time * 2 + i * 0.7)) * (1 - Math.abs(i) / 22.0));
                int top = color & 0xFFFFFF;
                q.vertex(e, (float) (cam.x + x1), (float) y, (float) (cam.z + z1)).color(bottom);
                q.vertex(e, (float) (cam.x + x2), (float) y, (float) (cam.z + z2)).color(bottom);
                q.vertex(e, (float) (cam.x + x2), (float) y + 16, (float) (cam.z + z2 - 4)).color(top);
                q.vertex(e, (float) (cam.x + x1), (float) y + 16, (float) (cam.z + z1 - 4)).color(top);
            }
        }
    }

    private static void cape(WorldRenderContext ctx, MatrixStack.Entry e, float delta, Vec3d me) {
        var player = MinecraftClient.getInstance().player;
        double yaw = Math.toRadians(player.getBodyYaw());
        Vec3d back = new Vec3d(Math.sin(yaw), 0, -Math.cos(yaw)), side = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw)).multiply(0.3);
        double height = player.getHeight() * 0.8, length = Modules.CAPE.num("Длина");
        double swing = 0.18 + Math.min(player.getVelocity().horizontalLength() * 2, 0.6);
        Vec3d top = me.add(back.multiply(0.16)).add(0, height, 0);
        Vec3d bottom = me.add(back.multiply(0.16 + swing)).add(0, height - length, 0);
        Media.Picture picture = Media.picture(Modules.CAPE.get("Картинка"));
        if (picture != null) {
            textured(ctx, e, picture, new Vec3d[]{top.subtract(side), top.add(side), bottom.add(side), bottom.subtract(side)}, back);
            return;
        }
        int color = Palette.argb(Modules.CAPE.get("Цвет").index(), 210);
        VertexConsumer quads = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        for (Vec3d v : new Vec3d[]{top.subtract(side), top.add(side), bottom.add(side), bottom.subtract(side)}) {
            quads.vertex(e, (float) v.x, (float) v.y, (float) v.z).color(color);
        }
    }

    /** Плащ с картинкой игрока. Развёртку 64x32 (как у обычных плащей) распознаём по пропорции 2:1. */
    private static void textured(WorldRenderContext ctx, MatrixStack.Entry e, Media.Picture picture, Vec3d[] corners, Vec3d back) {
        boolean sheet = picture.width() == picture.height() * 2 && picture.width() % 64 == 0;
        float u0 = sheet ? 1 / 64f : 0, u1 = sheet ? 11 / 64f : 1, v0 = sheet ? 1 / 32f : 0, v1 = sheet ? 17 / 32f : 1;
        // порядок углов: сверху слева и справа, снизу справа и слева (если смотреть на спину)
        float[][] uv = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
        var mc = MinecraftClient.getInstance();
        int light = mc.getEntityRenderDispatcher().getLight(mc.player, 1f);
        VertexConsumer quads = ctx.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(picture.id()));
        for (int i = 0; i < 4; i++) {
            Vec3d v = corners[i];
            quads.vertex(e, (float) v.x, (float) v.y, (float) v.z).color(0xFFFFFFFF).texture(uv[i][0], uv[i][1])
                    .overlay(net.minecraft.client.render.OverlayTexture.DEFAULT_UV).light(light)
                    .normal(e, (float) back.x, 0, (float) back.z);
        }
    }

    /** Подсветка блока под прицелом вместо стандартной рамки. */
    static void block(WorldRenderContext ctx, BlockPos pos, VoxelShape shape) {
        if (ctx.consumers() == null || ctx.matrixStack() == null) return;
        MatrixStack matrices = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        matrices.push();
        matrices.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
        MatrixStack.Entry e = matrices.peek();
        int color = Modules.BLOCK.color();
        VertexConsumer lines = ctx.consumers().getBuffer(RenderLayer.getLines());
        shape.forEachEdge((x1, y1, z1, x2, y2, z2) -> line(e, lines, new Vec3d(x1, y1, z1), new Vec3d(x2, y2, z2), color));
        double fill = Modules.BLOCK.num("Заливка");
        if (fill > 0) {
            VertexConsumer quads = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
            int c = Palette.argb(Modules.BLOCK.get("Цвет").index(), (int) (fill * 255));
            for (Box box : shape.getBoundingBoxes()) faces(e, quads, box.expand(0.002), c);
        }
        matrices.pop();
    }

    private static void faces(MatrixStack.Entry e, VertexConsumer q, Box b, int c) {
        double[][] v = {{b.minX, b.minY, b.minZ}, {b.maxX, b.minY, b.minZ}, {b.maxX, b.maxY, b.minZ}, {b.minX, b.maxY, b.minZ},
                {b.minX, b.minY, b.maxZ}, {b.maxX, b.minY, b.maxZ}, {b.maxX, b.maxY, b.maxZ}, {b.minX, b.maxY, b.maxZ}};
        int[][] f = {{0, 1, 2, 3}, {4, 5, 6, 7}, {0, 4, 7, 3}, {1, 5, 6, 2}, {3, 2, 6, 7}, {0, 1, 5, 4}};
        for (int[] face : f) for (int i : face) q.vertex(e, (float) v[i][0], (float) v[i][1], (float) v[i][2]).color(c);
    }

    private static void box(MatrixStack.Entry e, VertexConsumer v, Box b, int c) {
        double[] x = {b.minX, b.maxX}, y = {b.minY, b.maxY}, z = {b.minZ, b.maxZ};
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) {
            line(e, v, new Vec3d(x[0], y[i], z[j]), new Vec3d(x[1], y[i], z[j]), c);
            line(e, v, new Vec3d(x[i], y[0], z[j]), new Vec3d(x[i], y[1], z[j]), c);
            line(e, v, new Vec3d(x[i], y[j], z[0]), new Vec3d(x[i], y[j], z[1]), c);
        }
    }

    private static Vec3d ring(Vec3d c, double r, int i, int n) {
        double a = Math.PI * 2 * i / n;
        return c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
    }

    private static void circle(MatrixStack.Entry e, VertexConsumer v, Vec3d c, double r, int color) {
        for (int i = 0; i < 48; i++) line(e, v, ring(c, r, i, 48), ring(c, r, i + 1, 48), color);
    }

    private static void line(MatrixStack.Entry e, VertexConsumer v, Vec3d a, Vec3d b, int color) {
        Vec3d n = b.subtract(a).normalize();
        v.vertex(e, (float) a.x, (float) a.y, (float) a.z).color(color).normal(e, (float) n.x, (float) n.y, (float) n.z);
        v.vertex(e, (float) b.x, (float) b.y, (float) b.z).color(color).normal(e, (float) n.x, (float) n.y, (float) n.z);
    }
}
