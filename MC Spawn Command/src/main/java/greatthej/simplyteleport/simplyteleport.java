package greatthej.simplyteleport;

import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;

import org.slf4j.Logger;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.phys.Vec3;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionProviders;

import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;


public class simplyteleport implements ModInitializer {

    // required abstract methods
    public static final String MOD_ID = "simplyteleport";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // auto message var
    private static int TICKS_INTERVAL;
    private static String announcement;
    private static String helpMessage;
    private static ArrayList<String> helpMessagePage;
    private static boolean helpMessageActive;
    private static boolean helpMessagePages_Active;
    private static boolean announcementMessageActive;
    private static boolean joinMessageActive;
    private int tickCounter = 0;

    
    

    @Override
    public void onInitialize() {
        // Initialize Warp Command Mod
        LOGGER.info("Hello Fabric world! simplyteleport Running from simplyteleport.java");
        Config config = new Config();
        //System.out.println("Initializing mod");
        LOGGER.info("Initializing mod");
        Support.initialize();

        try {
            config.loadConfig();
            TICKS_INTERVAL = 60*3*20;//config.getAnnouncement_repeatTime() * 20;
            announcement = config.getAnnouncement();
            helpMessage = config.gethelpMessage();
            helpMessagePage=config.gethelpMessagePageArrayList();
            helpMessageActive = config.gethelpMessage_active();
            helpMessagePages_Active = config.gethelpMessagePages_active();
            announcementMessageActive = config.getannouncement_active();
            joinMessageActive = config.getjoinMessage_active();
            
        } catch (IOException e) {
            // TODO Auto-generated catch block
            System.err.println("ERROR initializing Mod: - Config File LOAD ERROR");
            e.printStackTrace();
        }

        // automessages
        if (announcementMessageActive) { // this may not work; but if announcement is not active it will skip registering this.
            ServerTickEvents.END_SERVER_TICK.register(this::onServerTick); // auto message
        }

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            // Get the player instance safely
            var player = handler.getPlayer();
            String playerName = player.getGameProfile().name();

            // Send a private welcome message directly to that specific player
            if (joinMessageActive) { // if joinMessage is turned on, send one tot he player.
                player.sendSystemMessage(Component.literal(config.getjoinMessage(playerName))); // if config file
                                                                                                // contains §PlayerName§
            }
        });


        //In 26.4 we have to register command argument type
        //
        // import net.fabricmc.api.ModInitializer;
        // import net.minecraft.core.Registry;
        // import net.minecraft.core.registries.BuiltInRegistries;
        // import net.minecraft.resources.Identifier;
        //
        // Registry.register(
        //     BuiltInRegistries.COMMAND_ARGUMENT_TYPE,
        //     Identifier.fromNamespaceAndPath(MOD_ID, "example_mode"),
        //     StringArgument.TYPE
        // );
    


        // ****************** */
        // Base Commands
        // ****************** */
       
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // teleport to spawn
            dispatcher.register(Commands.literal("spawn").executes(simplyteleport::spawn));//.executes(context -> {
                // BlockPos spawnPos = context.getSource().getLevel().getRespawnData().pos();
                // String commandToRun = "tp @p " + spawnPos.getX() + " " + spawnPos.getY() + " " + spawnPos.getZ();
                // dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
                // context.getSource().sendSuccess(() -> Component.literal("Teleported to spawn"), false);
                // return 1;
            
                    //.executes(simplyteleport::spawn));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // teleport to bed; Check if there's a bed?
            dispatcher.register(Commands.literal("home")
                    .executes(simplyteleport::home));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // go to warp[]
            dispatcher.register(Commands.literal("warp")
                    .then(Commands.argument("WarpName", StringArgument.string())
                            .suggests(SuggestionProviders.serverOnly(new WarpListSuggestionProvider()))
                            .executes(simplyteleport::warp)));
        });

        // ****************** */
        // WARP COMMANDS
        // ****************** */

        // SetWarp
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { 
            dispatcher.register(Commands.literal("setwarp")
                    .then(Commands.argument("WarpName", StringArgument.string())
                            .executes(simplyteleport::setWarp)));

        });

        // deleteWarp
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { 
            dispatcher.register(Commands.literal("delwarp")
                    .then(Commands.argument("WarpName", StringArgument.string())
                            .suggests(SuggestionProviders.serverOnly(new WarpListSuggestionProvider()))
                            .executes(simplyteleport::DeleteWarp)));
        });

        //WarpList command
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { 
            dispatcher.register(Commands.literal("warplist") 
                    .executes(simplyteleport::listWarps_page1) // list warp page 1
                    .then(Commands.argument("page", IntegerArgument.integer()) // list warp page
                            .executes(simplyteleport::listWarps_pageX))
                    .then(Commands.argument("all", StringArgument.string()) // list all warps
                            .executes(simplyteleport::listWarps_all)));
        });

        //reloadHelpConfig (Requires Op) - for changing help 
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { 
            dispatcher.register(Commands.literal("reloadHelpwConfig")
                    .requires(new PermissionProviderCheck<>(
                            new PermissionCheck.Require(Permissions.COMMANDS_MODERATOR)))
                    .executes(context -> {
                        //System.out.println("we reach here 0"); 
                        try {
                            config.loadConfig();
                            TICKS_INTERVAL = 60*3*20;//config.getAnnouncement_repeatTime() * 20;
                            announcement = config.getAnnouncement();
                            helpMessage = config.gethelpMessage();
                            helpMessagePage=config.gethelpMessagePageArrayList();
                            helpMessageActive = config.gethelpMessage_active();
                            helpMessagePages_Active = config.gethelpMessagePages_active();
                            announcementMessageActive = config.getannouncement_active();
                            joinMessageActive = config.getjoinMessage_active();
                            context.getSource().sendSuccess(() -> Component.literal("Successfully reloaded config file!"), false);
                            return 1;
                        } catch (IOException e) {
                            System.err.println("ERROR initializing Mod: - Config File LOAD ERROR");
                            e.printStackTrace();
                            context.getSource().sendFailure(Component.literal("ERROR initializing Mod: - Config File LOAD ERROR"));
                            context.getSource().sendFailure(Component.literal("Unable to reload config file!"));
                            return 0;
                        }
                        
                    }));
                });


        //default HelpW
        if (helpMessageActive) { // if the custom help command is active, create your own custom help
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { 
                dispatcher.register(Commands.literal("helpw")
                        .executes(context -> {
                        //System.out.println("we reach here 0");
                        context.getSource().sendSuccess(() -> Component.literal(helpMessage), false);
                        return 1;
                    })
                    .then(Commands.argument("page", IntegerArgument.integer()) // list warp page
                            .executes(context -> {
                                int page = IntegerArgument.getInteger(context, "page");
                                
                                if(helpMessagePages_Active==true && helpMessagePage!=null){
                                     //check if valid page number 
                                    if(page>helpMessagePage.size()|| page<=0) {
                                        context.getSource().sendFailure(Component.literal("Invalid Help Page Option! There are only "+helpMessagePage.size()+" pages!"));
                                        return 0;
                                    }
                                    context.getSource().sendSuccess(() -> Component.literal(helpMessagePage.get(page-1)), false); //helpMessagePage[1]
                                    context.getSource().sendSuccess(() -> Component.literal("§6================= Help Page "+page+" / "+helpMessagePage.size()+" ================="), false);
                                    return 1;
                                } else {
                                    context.getSource().sendFailure(Component.literal("Help Pages are inactive. Just type /helpw! Status:" + helpMessagePages_Active));
                                    return 0;
                                }
                                })));
            });
        }

        //HelpW with pages
        if (helpMessagePages_Active) { // if the custom help command is active, create your own custom help
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { 
                dispatcher.register(Commands.literal("helpw")
                    .then(Commands.argument("page", IntegerArgument.integer()) // list warp page
                            .executes(context -> {
                                int page = IntegerArgument.getInteger(context, "page");
                                
                                if(helpMessagePage!=null){
                                     //check if valid page number 
                                    if(page<0 || page>helpMessagePage.size()){
                                        context.getSource().sendFailure(Component.literal("Invalid Help Page Option! There are only "+helpMessagePage.size()+" pages!"));
                                        return 0;
                                    }
                                    context.getSource().sendSuccess(() -> Component.literal(helpMessagePage.get(page-1)), false); //helpMessagePage[1]
                                    context.getSource().sendSuccess(() -> Component.literal("§6=========== Help Page "+page+" / "+helpMessagePage.size()+" ============="), false);
                                    return 1;
                                } else 
                                    {
                                    context.getSource().sendFailure(Component.literal("Help Pages are null. Just type /helpw! Status:" + helpMessagePages_Active));
                                    return 0;
                                }
                                })));
            });
        }

    }

    // ****************** */
    // actual command code
    // ****************** */

    private static int home(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();

        var player = context.getSource().getPlayer();

        // 1. get server from context
        MinecraftServer server = context.getSource().getServer();
        CommandSourceStack source = server.createCommandSourceStack();

        // 2. Get the Command Dispatcher
        // var dispatcherA = server.getCommands().getDispatcher(); //depricated
        //var dispatcher = server.getCommands().getDispatcher(); //depricated
        
        //context.getSource().getServer().getCommands().getDispatcher(); does not work
        

        // 3. Execute command to current context
        if (player instanceof ServerPlayer serverPlayer) {
            var respawnPos = serverPlayer.getRespawnConfig();

            if (respawnPos != null) {
                // Extract the BlockPos from the configuration object
                BlockPos respawn = respawnPos.respawnData().pos();
                System.out.println("Found player spawn at: " + respawnPos);
                String commandToRun = "tp @p " + respawn.getX() + " " + respawn.getY() + " " + respawn.getZ();
                //dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
                    server.getCommands().performPrefixedCommand(source, commandToRun);

                context.getSource().sendSuccess(() -> Component.literal("successfuly set home"), false);
                return 1;
            } else {
                context.getSource().sendFailure(Component.literal("not successfull, no bed?"));
                return 0;
            }
        }
        System.out.println("Home command initiated, We should not reach here. Failue command bypassed");
        return 0;

    }

    private static int spawn(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        // 1. get server from context
        MinecraftServer server = context.getSource().getServer();
        CommandSourceStack source = server.createCommandSourceStack();
        // 2. Get the Command Dispatcher
        //var dispatcher = server.getCommands().getDispatcher();

        //context.getSource().getServer().getCommands().getDispatcher();


        // 2.b Get world Spawn Location
        BlockPos spawnPos = context.getSource().getLevel().getRespawnData().pos();
        String commandToRun = "tp @p " + spawnPos.getX() + " " + spawnPos.getY() + " " + spawnPos.getZ();

        
        // 3. Execute command to current context
        try {
            dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
            server.getCommands().performPrefixedCommand(source, commandToRun);

            context.getSource().sendSuccess(() -> Component.literal("Teleported to spawn"), false);
            return 1;
        } catch (Exception e) {
            System.out.println("Spawn command was used, error was bypassed. We should not have reached.");
            System.err.println(e.getMessage());
            context.getSource().sendFailure(Component.literal("Unknown error has occured. Uable to teleport to spawn."));
            return 0;
        }
    }

    @SuppressWarnings("null")
    private static int setWarp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var player = context.getSource().getPlayer();

        if (player instanceof ServerPlayer serverPlayer) {
            Vec3 currentPos = serverPlayer.getPosition(0);
            String[] cords = { String.valueOf(currentPos.x), String.valueOf(currentPos.y),
                    String.valueOf(currentPos.z) };

            String WarpName = StringArgument.getString(context, "WarpName");

            var result = Support.setWarp(WarpName, cords);

            if (result == null || result == "false") {
                System.err.println("Error saving warp occured");
                context.getSource().sendFailure(Component.literal("Error saving warp."));
                return 0;
            } else if (result != "true") {
                //String ResponseLocation = "@" + currentPos.x + " " + currentPos.y + " " + currentPos.z;
                context.getSource().sendFailure(Component.literal("Warp Already Exists!"));
                context.getSource().sendSuccess(() -> Component.literal("Saving Warp As:").withStyle(ChatFormatting.AQUA), false);

                context.getSource().sendSuccess(() -> Component.literal(result), false);
                return 1;
            }

            String ResponseLocation = "@" + currentPos.x + " " + currentPos.y + " " + currentPos.z;
            context.getSource().sendSuccess(
                    () -> Component.literal("Saved warp %s".formatted(WarpName) + " " + ResponseLocation), false);
            return 1;
        }

        context.getSource().sendFailure(Component.literal("Error saving warp; no warp name"));
        return 0;
    }

    private static int DeleteWarp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String WarpName = StringArgument.getString(context, "WarpName");

        if (Support.DeleteWarp(WarpName)) {
            context.getSource().sendSuccess(() -> Component.literal("deleted %s".formatted(WarpName)), false);
            return 1;
        } else {
            System.err.println("Error deleting warp occured");
            context.getSource().sendFailure(Component.literal("Error deleting warp;"));
            return 0;
        }
    }

    private static int listWarps_all(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String all = StringArgument.getString(context, "all"); // get string input labeled "all"

        if (!all.equals("all")) { // make sure input says "all"; this is all it should be. /listwarps all or /listwarps page (then a different method is called)
            System.err.println("Error Listing WarpsAll, incorrect string");
            context.getSource().sendFailure(Component.literal("must type /listwarp 'all' or a [Page Number]! ")); // .withStyle(ChatFormatting.RED)
            return 0;
        }

        // get warp list
        String WarpList = Support.ListWarps();

        // check if no warps are found
        if (WarpList == null) {
            String result2 = "No Warps Found!";
            System.err.println("Error Listing Warps...No Warps Found!");
            context.getSource().sendFailure(Component.literal(result2)); // .withStyle(ChatFormatting.RED)
            return 0;
        }

        context.getSource()
                .sendSuccess(() -> Component.literal("======Warp List========").withStyle(ChatFormatting.GOLD), false); // ======Warp List (Page 1/3)========
        context.getSource().sendSuccess(() -> Component.literal(WarpList).withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int listWarps_page1(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var result = Support.ListWarps();

        // check if no warps are found
        if (result == null) {
            String result2 = "No Warps Found!";
            System.err.println("Error Listing Warps...No Warps Found!");
            context.getSource().sendFailure(Component.literal(result2)); // .withStyle(ChatFormatting.RED)
            return 0;
        }

        // get total pages
        int WarpPages = Support.get_WarpPages();

        // get warp list
        String WarpList = Support.List_Single_Warp_Page(1);

        try {
        context.getSource().sendSuccess(() -> Component.literal("======Warp List (Page 1/" + WarpPages + ")========")
                .withStyle(ChatFormatting.GOLD), false); // ======Warp List (Page 1/3)========
        context.getSource().sendSuccess(() -> Component.literal(WarpList).withStyle(ChatFormatting.GREEN), false);
        context.getSource().sendSuccess(() -> Component
                .literal(" ====Use /warplist [Page] For More======").withStyle(ChatFormatting.GOLD),
                false);
        return 1;
        } catch (Exception e) {
            System.err.println("Error Listing Warps...No Warps Found!");
            context.getSource().sendFailure(Component.literal("Error Listing Warps...No Warps Found!")); // .withStyle(ChatFormatting.RED)
            return 0;
        }
    }

    private static int listWarps_pageX(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var result = Support.ListWarps();
        int Page_Requested = IntegerArgument.getInteger(context, "page");

        // check if no warps are found
        if (result == null) {
            String result2 = "No Warps Found!";
            System.err.println("Error Listing Warps...No Warps Found!");
            context.getSource().sendFailure(Component.literal(result2)); // .withStyle(ChatFormatting.RED)
            return 0;
        }

        // get total pages
        int WarpPages = Support.get_WarpPages();

        // check if requested page makes sense
        if (Page_Requested > WarpPages) {
            System.err.println("Error Listing Warps...Page out of range!");
            context.getSource().sendFailure(Component.literal(
                    "Error Listing Warp Page...Page " + Page_Requested + " out of range! Max Page: " + WarpPages)); // .withStyle(ChatFormatting.RED)
            return 0;
        }

        // get warp list
        String WarpList = Support.List_Single_Warp_Page(Page_Requested);

        try {
            context.getSource().sendSuccess(() -> Component.literal("======Warp List (Page " + Page_Requested + "/" + WarpPages + ")========").withStyle(ChatFormatting.GOLD), false); // ======Warp List (Page 1/3)========
            context.getSource().sendSuccess(() -> Component.literal(WarpList).withStyle(ChatFormatting.GREEN), false);
            context.getSource().sendSuccess(() -> Component.literal(" ====(Type /WarpList [Page#] To See The Next Page!)======").withStyle(ChatFormatting.GOLD),false);
        return 1;
        } catch (Exception e) {
            System.err.println("Error Listing Warps...No Warps Found!");
            context.getSource().sendFailure(Component.literal("Error Listing Warps...No Warps Found!")); // .withStyle(ChatFormatting.RED)
            return 0;
        }
    }

    private static int warp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        String WarpName = StringArgument.getString(context, "WarpName");

        // get server and dispatcher from context
        MinecraftServer server = context.getSource().getServer();// context.getSource().getServer();
        CommandSourceStack source = server.createCommandSourceStack();

        //var dispatcher = server.getCommands().getDispatcher();
            
        // Get the Cords
        Double[] cords = Support.FindWarpCords(WarpName);

        // if no cords, warp not found erorr
        if (cords == null) {
            context.getSource().sendFailure(Component.literal("Unable to warp! Warp not found.")); // .withStyle(ChatFormatting.RED)
            return 0;
        }

        String commandToRun = "tp @p " + cords[0] + " " + cords[1] + " " + cords[2];

        // Execute command
        try {
            //dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
            server.getCommands().performPrefixedCommand(source, commandToRun);

            context.getSource().sendSuccess(() -> Component.literal("Teleporting to Warp: %s".formatted(WarpName))
                    .withStyle(ChatFormatting.GOLD), false); // +" @"+cordsString
            return 1;
        } catch (Exception e) {
            System.out.println(e);
            context.getSource().sendFailure(Component.literal("Unable to warp!")); // .withStyle(ChatFormatting.RED)
            return 0;
        }

    }

    private void onServerTick(MinecraftServer server) {
        if (announcementMessageActive) {
            tickCounter++;

            // Check if the required number of ticks has passed
            if (tickCounter >= TICKS_INTERVAL) {
                tickCounter = 0; // Reset the counter

                // Broadcast a message to every player currently online
                server.getPlayerList().broadcastSystemMessage(
                        Component.literal(announcement),
                        false);
            }
        }
    }

}
