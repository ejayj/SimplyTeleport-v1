package greatthej.spawncmd;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import org.slf4j.LoggerFactory;

import com.mojang.brigadier.*;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import org.slf4j.Logger;
//import net.minecraft.text.Text;
//import net.minecraft.network.chat.Component;
//import net.minecraft.server.command.CommandManager.*;

// import net.minecraft.server.command.CommandManager;
// import net.minecraft.server.command.ServerCommandSource;
// import net.minecraft.text.Text;
// import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

// import com.minecraft.server.command.CommandManager;
// import com.minecraft.server.command.ServerCommandSource;
// import com.minecraft.text.LiteralText;
//import com.mojang.brigadier.CommandDispatcher;

public class SpawnCommand implements ModInitializer {

    // required abstract methods
    public static final String MOD_ID = "spawncmd";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Hello Fabric world! Spawn Command Running from SpawnCommand.java");

        // register commmnd here 

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //command is in a diff area
                dispatcher.register(Commands.literal("spawn")
                        .executes(SpawnCommand::spawn));
        });


        //TEST COMMANDS REGISTRATION

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("test_command").executes(context -> {
                context.getSource().sendSuccess(() -> Component.literal("Called /test_command."), false);
                return 1;
            }));
        });

        //this command didn't show
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //command is in a different area w if
            if (environment.includeDedicated) {
                dispatcher.register(Commands.literal("dedicated_command")
                        .executes(SpawnCommand::executeDedicatedCommand));
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //command is in a diff area
                dispatcher.register(Commands.literal("testspawn")
                        .executes(SpawnCommand::testspawn));
        });

        // register(dispatcher.register(Commands.literal("spawn")), true);
    }

    // or register the command here
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, boolean dedicated) {

        dispatcher.register(Commands.literal("spawn").executes(SpawnCommand::spawn));
        // dispatcher.register(Commands.literal("spawn").executes(context -> {return
        // SpawnCommand::run;}));
        // dispatcher.register(Commands.literal("spawn")
        // .then(CommandManager.literal("return").executes(SpawnCommand::run)));
        // //.then(Commands.literal("spawn").executes(SpawnCommand::run)));

        // CommandRegistrationCallback.EVENT
        // .register((dispatcher, registryAccess, environment) ->
        // dispatcher.register(literal("foo")
        // .executes(context -> {
        // // For versions below 1.19, replace "Text.literal" with "new LiteralText".
        // // For versions below 1.20, remode "() ->" directly.
        // context.getSource().sendFeedback(() -> Text.literal("Called /foo with no
        // arguments"),
        // false);

        // return 1;
        // })));

        // The below is the same thing, just all in one single call.

        // dispatcher.register(Commands.literal("spawn")
        // .executes(context -> {
        // CommandSourceStack source = context.getSource();
        // source.sendSuccess(() -> Component.literal("You have been teleported to
        // spawn!"), false);
        // // Teleport the player to spawn here
        // return 1;
        // }));
    }

    private static int executeDedicatedCommand(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Called /dedicated_command."), false);
        return 1;
    }

    private static int testspawn(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Called /spawn command test"), false);
        return 1;
    }

    // run the actual command here
    private static int spawn(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {

        // put what the code does here
        // context.getSource().sendFeedback(Text.literal("Called Spawn Command"), true);
        // Text.literal("Called Spawn Command");
        Component.literal("You have been teleported to spawn!");
        // context.getSource().sendFeedback(() -> Text.literal("Called /spawn"), false);

        return 1;
    }
}