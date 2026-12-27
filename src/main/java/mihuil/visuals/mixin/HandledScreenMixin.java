package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Shadow protected Slot focusedSlot;

    @Shadow protected abstract void onMouseClick(Slot slot, int slotId, int button, SlotActionType type);

    @Unique private long mihuil$opened;
    @Unique private Slot mihuil$last;

    @Inject(method = "init", at = @At("TAIL"))
    private void mihuil$open(CallbackInfo ci) {
        if (mihuil$opened == 0) mihuil$opened = System.currentTimeMillis();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void mihuil$before(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, Hooks.slide(mihuil$opened), 0);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mihuil$after(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ctx.getMatrices().pop();
    }

    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void mihuil$highlight(DrawContext ctx, Slot slot, CallbackInfo ci) {
        Hooks.slot(ctx, slot);
    }

    /** Shift + протяжка левой кнопкой перекладывает всё, по чему провели. */
    @Inject(method = "mouseDragged", at = @At("HEAD"))
    private void mihuil$scroll(double x, double y, int button, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if (!Hooks.scroller() || button != Hooks.scrollButton() || !Screen.hasShiftDown()) return;
        Slot slot = focusedSlot;
        if (slot == null || slot == mihuil$last || !slot.hasStack()) return;
        mihuil$last = slot;
        onMouseClick(slot, slot.id, 0, SlotActionType.QUICK_MOVE);
    }
}
