package greatthej.spawncmd.mixin;

import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import java.util.ArrayList;
import java.util.List;

public class CommandCaptureUtils2 {

    public static List<String> captureHelpOutput(MinecraftServer server) {
        List<String> outputLines = new ArrayList<>();

        // 1. Create a custom underlying CommandSource to receive the string messages
        CommandSource customReceiver = new CommandSource() {
            @Override
            public void sendSystemMessage(Component message) {
                // This is where text output (like help lines) gets sent!
                outputLines.add(message.getString());
            }

            @Override
            public boolean acceptsSuccess() { return true; }

            @Override
            public boolean acceptsFailure() { return true; }

            @Override
            public boolean shouldInformAdmins() { return false; }
        };

        // 2. Wrap your custom receiver inside a new CommandSourceStack
        CommandSourceStack baseStack = server.createCommandSourceStack();
        // CommandSourceStack capturedSource = new CommandSourceStack(        ).withSuppressedOutput();         // Prevents extra logs from polluting system out

        // 3. Dispatch the command via Mojmap commands manager
        server.getCommands().performPrefixedCommand(baseStack, "help");

        System.out.println(outputLines);
        return outputLines;
    }
}
