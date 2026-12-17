package greatthej.spawncmd;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.slf4j.LoggerFactory;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
//import net.minecraft.server.command.ServerCommandSource;

public class SpawnCommand implements ModInitializer {

    // required abstract methods
    public static final String MOD_ID = "spawncmd";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Hello Fabric world! Spawn Command Running from SpawnCommand.java");

        // register commmnd here

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // command is in a diff area
            dispatcher.register(Commands.literal("spawn3"));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // command is in a// diff area
            //  ServerPlayer player = context.getSource().getPlayerOrException();
            //  String playerOwner = player.getName().getString();
             
            //  dispatcher.register(Commands.literal("branchcommand_test")
            //         .executes(context - >));

            //  dispatcher.register(Commands.literal("branchcommand_test")
            //         .executes(SpawnCommand::branch_command));

            // dispatcher.register(Commands.literal("test_command").executes(context -> {
            //     context.getSource().getPlayerOrException().getName().getString();
            //     return 1;
            //     //SpawnCommand::executeDedicatedCommand
            // }));

            dispatcher.register(Commands.literal("branchcommand_test")
                        .executes(SpawnCommand::branch_command));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { 
            dispatcher.register(Commands.literal("spawn")
                    .executes(SpawnCommand::spawn));
        });

        // TEST COMMANDS REGISTRATION

        // this command has the command code already in it, and both registers and
        // executes the command. probably faster
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("test_command").executes(context -> {
                context.getSource().sendSuccess(() -> Component.literal("Called /test_command."), false);
                return 1;
            }));
        });

        // this command didn't show
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // command is in a
                                                                                                  // different area w if
            if (environment.includeDedicated) {
                dispatcher.register(Commands.literal("dedicated_command")
                        .executes(SpawnCommand::executeDedicatedCommand));
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // command is in a
                                                                                                  // diff area
            dispatcher.register(Commands.literal("testspawn")
                    .executes(SpawnCommand::testspawn));
        });
    }

    // actual command code

    private static int executeDedicatedCommand(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Called /dedicated_command."), false);
        return 1;
    }

    private static int testspawn(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Called /spawn command test"), false);
        return 1;
    }

    private static int spawn1(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        context.getSource().sendSuccess(() -> Component.literal("You have been teleported to spawn, dingus!"), false);
        return 1;
    }

    private static int branch_command(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        context.getSource().sendSuccess(() -> Component.literal("Branch command test initiated"), false);
        var player = context.getSource().getPlayerOrException().getName().getString();
        MinecraftServer server = context.getSource().getServer();

        // 2. Get the Command Dispatcher
        var dispatcher = server.getCommands().getDispatcher();

        // 3. Define your command string (do NOT include the leading "/")
        String commandToRun = "gamemode creative " + player;

        // 4. Execute the command using the current command source context
        dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));

        return 1;
    }

    private static int spawn(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        context.getSource().sendSuccess(() -> Component.literal("spawn test initiated"), false);
        // var player = context.getSource().getPlayerOrException().getName().getString();
        MinecraftServer server = context.getSource().getServer();

        // // 2. Get the Command Dispatcher
        var dispatcher = server.getCommands().getDispatcher();

        // // 3. Define your command string (do NOT include the leading "/")
        // String commandToRun = "gamemode creative " + player;

        // 4. Execute the command using the current command source context
        //CommandSourceStack elevatedSource = context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS);
        // ServerLevel serverWorld = context.getSource().getLevel();
        // BlockPos world.getSpawnPos();
        dispatcher.execute("tp @p 0 100 0", context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS)); //elevatedSource); //context.getSource().withPermission(4)); //withPermission(4) is elevated source
        //dispatcher.execute("say hello", context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));//elevatedSource); //context.getSource().withPermission(4)); //withPermission(4) is elevated source

        return 1;
    }

}