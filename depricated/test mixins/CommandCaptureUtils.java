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

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
//import net.minecraft.server.command.ServerCommandSource; // Yarn mapping names
//import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

public class CommandCaptureUtils {

    // public static List<String> captureHelpOutput(CommandContext<CommandSourceStack> context, CallbackInfoReturnable<Integer> cir, MinecraftServer server) {
    //     List<String> outputLines = new ArrayList<>();

    //     // 1. Create a specialized command source builder from the server base
    //     context.getSource().sendSuccess(() -> Component.literal("abc"), false);

    //     CommandSourceStack capturedSource = server.createCommandSourceStack()
    //         .withCallback((text) -> {
    //             // Intercepts the feedback and converts the Component to a String
    //             outputLines.add(text.getString());
    //         })
    //         .withSuppressedOutput() // Prevents logging to system/console out
    //         .withPermission(4);     // Grants full operator level permissions
    //         // Optional flags depending on how clean you need the run to be:
    //         // .withSilent() // Prevents broadcasting to other ops/logs
    //         // .withLevel(4); // Ensures the dummy source has permission to execute the command
            

    //     // 2. Dispatch the command through the vanilla command manager
    //     // Do not include the forward slash '/' for internal dispatching
    //     server.getCommands().performPrefixedCommand(capturedSource, "help");

    //     return outputLines;
    // }
}