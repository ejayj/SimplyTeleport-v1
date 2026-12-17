package greatthej.simplyteleport.mixin;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.brigadier.context.CommandContext;

import greatthej.simplyteleport.simplyteleport;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {

    @Inject(method = "loadLevel", at = @At("HEAD"))
    private void onSpawnAction(CallbackInfo ci) {
        simplyteleport.LOGGER.info("Welcome to the server!");
    }
}