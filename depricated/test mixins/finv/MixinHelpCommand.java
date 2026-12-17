package greatthej.spawncmd.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.HelpCommand;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

@Mixin(HelpCommand.class)
public class MixinHelpCommand {

    @Inject(at = @At("HEAD"), method = "execute", cancellable = true)
	private void init(CallbackInfo info) {
		// This code is injected into the start of MinecraftServer.loadLevel()V
	}
    
    private static int onExecuteHelp(CommandContext<CommandSourceStack> context, CallbackInfoReturnable<Integer> cir) {
        
        CommandSourceStack source = context.getSource();

        // 1. Build your custom help message
        var HelpCustom =  Component.literal("=== CUSTOM SERVER HELP ===\n").withStyle(ChatFormatting.GREEN)
            .append(Component.literal("• Use /spawn to return to safety.\n").withStyle(ChatFormatting.GREEN))
            .append(Component.literal("• Use /msg <player> to whisper.\n").withStyle(ChatFormatting.GREEN))
            .append(Component.literal("Visit our website at: ").withStyle(ChatFormatting.GREEN))
            .append(Component.literal("example.com").withStyle(ChatFormatting.GREEN));
        

        String customHelp = "=== CUSTOM SERVER HELP ===\n"+ //how to color this though?
                "• Use /spawn to return to safety.\n"+
                "• Use /msg <player> to whisper.\n"+
                "Visit our website at: "+
                "example.com";

        // Custom Message
        String CustomHelp = "hello";
        
        // 2. Send the message to the player who ran the command
        //context.getSource().sendSuccess(() -> Component.literal(CustomHelp), false);
        context.getSource().sendSuccess(() -> HelpCustom, false);

        // 3. Cancel the original vanilla code execution
        // Returning 1 signifies a successful command execution in Brigadier
        cir.setReturnValue(1);

        return 1; 
    }

    
}


