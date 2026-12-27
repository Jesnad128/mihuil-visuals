package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientPlayNetworkHandler.class)
public class NetworkMixin {
    @ModifyVariable(method = "sendChatCommand", at = @At("HEAD"), argsOnly = true)
    private String mihuil$layout(String command) {
        return Hooks.fixCommand(command);
    }
}
