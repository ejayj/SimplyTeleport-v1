package greatthej.simplyteleport;

import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;

import org.slf4j.Logger;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.phys.Vec3;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

//TODO:
//1. make warp help command
//2. make config file (json?)
//3. test 
//4. clean code
//5. publish github and modrinth; rename/remarket

//NOTES:
//It works!!! I can see the warp list.txt file
//this means the user can edit the config file as needed!A Json helper would be helpful here.
//make config file for custom help message, join message, repeating message, tick interval, and to turn each of these items on or off

//Publication TODO:

//how to make comments for config file
//ideas
//how to make descrptors for each wapr command so when other mods calls /help my command, they can see it.
//make sure there are warp errors
//try to overide help command

// let them know, reloadhelpw will only change what the help message is if you update it. It will not affect "helpMessagePages" active or helpmessage=active

//have a way for them to inject their own custom banner for the help messag, and custom modifiers like: "§MaxPage§ or "§CurrentPage§"
//this.helpMessage = this.helpMessage.replace("§PlayerName§", name); 

public class simplyteleport implements ModInitializer {

    // required abstract methods
    public static final String MOD_ID = "simplyteleport";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // auto message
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
        // Support instance = new Support();
        Config config = new Config();

        // String mypath = myfile.toString();
        System.out.println("Initializing mod");
        Support.initialize();
        try {
            config.loadConfig();
            TICKS_INTERVAL = 60*3*20;//config.getAnnouncement_repeatTime() * 20;
            announcement = config.getAnnouncement();
            helpMessage = config.gethelpMessage();
            helpMessagePage=config.gethelpMessagePageArrayList();
            //ArrayList<String> copy = new ArrayList<String>(config.gethelpMessagePageArrayList());
            helpMessageActive = config.gethelpMessage_active();
            helpMessagePages_Active = config.gethelpMessagePages_active();
            announcementMessageActive = config.getannouncement_active();
            joinMessageActive = config.getjoinMessage_active();
            
        } catch (IOException e) {
            // TODO Auto-generated catch block
            System.err.println("ERROR initializing Mod: - Config File LOAD ERROR");
            e.printStackTrace();
        }

        // register commmnd here
        // notes: be sure to run server, not client.

        // ****************** */
        // Base Commands
        // ****************** */

        // automessages
        if (announcementMessageActive) { // this may not work; but if announcement is not active it will skip
                                         // registering this.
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

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // teleport to spawn
            dispatcher.register(Commands.literal("spawn")
                    .executes(simplyteleport::spawn));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // teleport to bed;
                                                                                                  // Check if there's a
                                                                                                  // bed?
            dispatcher.register(Commands.literal("home")
                    .executes(simplyteleport::home));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // make op - for debug
            dispatcher.register(Commands.literal("makeop")
                    .executes(simplyteleport::makeop));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // go to warp[]
            dispatcher.register(Commands.literal("warp")
                    .then(Commands.argument("WarpName", StringArgumentType.string())
                            .suggests(new WarpListSuggestionProvider())
                            .executes(simplyteleport::warp)));
        });

        // ****************** */
        // WARP COMMANDS
        // ****************** */


        //todo: reload config mod option 

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // SetWarp
            dispatcher.register(Commands.literal("setwarp")
                    .then(Commands.argument("WarpName", StringArgumentType.string())
                            .executes(simplyteleport::setWarp)));

        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // deleteWarp
            dispatcher.register(Commands.literal("delwarp")
                    .then(Commands.argument("WarpName", StringArgumentType.string())
                            .suggests(new WarpListSuggestionProvider())
                            .executes(simplyteleport::DeleteWarp)));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // list warp
            dispatcher.register(Commands.literal("warplist") // list warp page 1
                    .executes(simplyteleport::listWarps_page1)
                    .then(Commands.argument("page", IntegerArgumentType.integer()) // list warp page
                            .executes(simplyteleport::listWarps_pageX))
                    .then(Commands.argument("all", StringArgumentType.string()) // list all warps
                            .executes(simplyteleport::listWarps_all)));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // deleteWarp
            dispatcher.register(Commands.literal("reloadHelpwConfig")//.executes(context -> {context.getSource().sendSuccess(() -> Component.literal(helpMessage), false); return 1;}) //if(helhelpMessagePages_Active){ // list warp page
                    //.executes(simplyteleport::listWarps_pageX));
                    //.requires(source -> source.hasPermissionLevel(2))
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                    .executes(context -> {
                        System.out.println("we reach here 0"); 
                        try {
                            config.loadConfig();
                            TICKS_INTERVAL = 60*3*20;//config.getAnnouncement_repeatTime() * 20;
                            announcement = config.getAnnouncement();
                            helpMessage = config.gethelpMessage();
                            helpMessagePage=config.gethelpMessagePageArrayList();
                            //ArrayList<String> copy = new ArrayList<String>(config.gethelpMessagePageArrayList());
                            helpMessageActive = config.gethelpMessage_active();
                            helpMessagePages_Active = config.gethelpMessagePages_active();
                            announcementMessageActive = config.getannouncement_active();
                            joinMessageActive = config.getjoinMessage_active();
                            context.getSource().sendSuccess(() -> Component.literal("Successfully reloaded config file!"), false);
                            return 1;
                        } catch (IOException e) {
                            // TODO Auto-generated catch block
                            System.err.println("ERROR initializing Mod: - Config File LOAD ERROR");
                            e.printStackTrace();
                            context.getSource().sendFailure(Component.literal("ERROR initializing Mod: - Config File LOAD ERROR"));
                            context.getSource().sendFailure(Component.literal("Unable to reload config file!"));
                            return 0;
                        }
                        
                    }));
                });
                        // context -> {System.out.println("we reach here 0"); return 1;

                        //     }); 
                        // });

        if (helpMessageActive) { // if the custom help command is active, create your own custom help
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // deleteWarp
                dispatcher.register(Commands.literal("helpw")//.executes(context -> {context.getSource().sendSuccess(() -> Component.literal(helpMessage), false); return 1;}) //if(helhelpMessagePages_Active){
                        .executes(context -> {
                        System.out.println("we reach here 0");
                        context.getSource().sendSuccess(() -> Component.literal(helpMessage), false);
                        return 1;
                    })
                    .then(Commands.argument("page", IntegerArgumentType.integer()) // list warp page
                            .executes(context -> {
                                // int page1 = IntegerArgumentType.getInteger(context, "page");
                                // context.getSource().sendSuccess(() -> Component.literal("Page: "+page1), false);
                                int page = IntegerArgumentType.getInteger(context, "page");
                                
                                if(helpMessagePages_Active==true && helpMessagePage!=null){
                                    //int page = IntegerArgumentType.getInteger(context, "page")-1;

                                     //check if valid page number 
                                    if(page>helpMessagePage.size()|| page<=0) {
                                        context.getSource().sendFailure(Component.literal("Invalid Help Page Option! There are only "+helpMessagePage.size()+" pages!"));
                                        return 0;
                                    }

                                    //context.getSource().sendSuccess(() -> Component.literal("§6================= Help Menu ============"), false);
                                    context.getSource().sendSuccess(() -> Component.literal(helpMessagePage.get(page-1)), false); //helpMessagePage[1]
                                    context.getSource().sendSuccess(() -> Component.literal("§6================= Help Page "+page+" / "+helpMessagePage.size()+" ================="), false);
                                    return 1;
                                } else {
                                    
                                    //context.getSource().sendSuccess(() -> Component.literal("Help Pages are inactive. Just type /helpw! Status:" + helpMessagePages_Active), false);
                                    context.getSource().sendFailure(Component.literal("Help Pages are inactive. Just type /helpw! Status:" + helpMessagePages_Active));
                                    return 0;
                                }
                                })));
                           // .executes(context -> {context.getSource().sendSuccess(() -> Component.literal(helpMessagePage[get.Page?]), false); return 1;})
                        //.then(Commands.argument("all", StringArgumentType.string()) // list all warps
                            //.executes(var dispatcher = server.getCommands().getDispatcher();dispatcher.execute("help", context.getSource());)));
                        
            });
        }

        if (helpMessagePages_Active) { // if the custom help command is active, create your own custom help
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // deleteWarp
                dispatcher.register(Commands.literal("helpw")//.executes(context -> {context.getSource().sendSuccess(() -> Component.literal(helpMessage), false); return 1;}) //if(helhelpMessagePages_Active){
                    .then(Commands.argument("page", IntegerArgumentType.integer()) // list warp page
                            .executes(context -> {
                                // int page1 = IntegerArgumentType.getInteger(context, "page");
                                // context.getSource().sendSuccess(() -> Component.literal("Page: "+page1), false);
                                int page = IntegerArgumentType.getInteger(context, "page");
                                
                                if(helpMessagePage!=null){
                                    //int page = IntegerArgumentType.getInteger(context, "page")-1;

                                     //check if valid page number 
                                    if(page<0 || page>helpMessagePage.size()){
                                        context.getSource().sendFailure(Component.literal("Invalid Help Page Option! There are only "+helpMessagePage.size()+" pages!"));
                                        return 0;
                                    }

                                    //context.getSource().sendSuccess(() -> Component.literal("§6=========== SERVER HELP p." + page + " ============"), false);
                                    context.getSource().sendSuccess(() -> Component.literal(helpMessagePage.get(page-1)), false); //helpMessagePage[1]
                                    context.getSource().sendSuccess(() -> Component.literal("§6=========== Help Page "+page+" / "+helpMessagePage.size()+" ============="), false);
                                    return 1;
                                } else {
                                    
                                    //context.getSource().sendSuccess(() -> Component.literal("Help Pages are inactive. Just type /helpw! Status:" + helpMessagePages_Active), false);
                                    context.getSource().sendFailure(Component.literal("Help Pages are null. Just type /helpw! Status:" + helpMessagePages_Active));
                                    return 0;
                                }
                                })));
                           // .executes(context -> {context.getSource().sendSuccess(() -> Component.literal(helpMessagePage[get.Page?]), false); return 1;})
                        //.then(Commands.argument("all", StringArgumentType.string()) // list all warps
                            //.executes(var dispatcher = server.getCommands().getDispatcher();dispatcher.execute("help", context.getSource());)));
                        
            });
        }

        // requires OP
        // CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess,
        // environment) -> { //deleteWarp
        // dispatcher.register(Commands.literal("reloadWarpConfig").executes();
        // });

    }

    // ****************** */
    // actual command code
    // ****************** */

    private static int home(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var player = context.getSource().getPlayer();

        // 1. get server from context
        MinecraftServer server = context.getSource().getServer();

        // 2. Get the Command Dispatcher
        var dispatcher = server.getCommands().getDispatcher();

        // 3. Execute command to current context
        if (player instanceof ServerPlayer serverPlayer) {
            var respawnPos = serverPlayer.getRespawnConfig();

            if (respawnPos != null) {
                // Extract the BlockPos from the configuration object
                BlockPos respawn = respawnPos.respawnData().pos();
                System.out.println("Found player spawn at: " + respawnPos);
                String commandToRun = "tp @p " + respawn.getX() + " " + respawn.getY() + " " + respawn.getZ();
                dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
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
        // 1. get server from context
        MinecraftServer server = context.getSource().getServer();

        // 2. Get the Command Dispatcher
        var dispatcher = server.getCommands().getDispatcher();

        // 2.b Get world Spawn Location
        BlockPos spawnPos = context.getSource().getLevel().getRespawnData().pos();
        String commandToRun = "tp @p " + spawnPos.getX() + " " + spawnPos.getY() + " " + spawnPos.getZ();

        // 3. Execute command to current context
        try {
            dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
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

            String WarpName = StringArgumentType.getString(context, "WarpName");

            var result = Support.setWarp(WarpName, cords);

            // error saing warp (warp was not found after saving it)
            if (result == null || result == "false") {
                System.err.println("Error saving warp occured");
                context.getSource().sendFailure(Component.literal("Error saving warp."));
                return 0;
            } else if (result != "true") {
                String ResponseLocation = "@" + currentPos.x + " " + currentPos.y + " " + currentPos.z;
                context.getSource().sendFailure(Component.literal("Warp Already Exists!"));
                context.getSource().sendSuccess(() -> Component.literal("Saving Warp As:").withStyle(ChatFormatting.AQUA), false);
                // context.getSource().sendSuccess(() -> Component.literal("Saving Warp As:
                // "+result+" @"+ResponseLocation), false); //.withStyle(ChatFormatting.Azul)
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
        String WarpName = StringArgumentType.getString(context, "WarpName");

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
        String all = StringArgumentType.getString(context, "all"); // get string input labeled "all"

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

        context.getSource().sendSuccess(() -> Component.literal("======Warp List (Page 1/" + WarpPages + ")========")
                .withStyle(ChatFormatting.GOLD), false); // ======Warp List (Page 1/3)========
        context.getSource().sendSuccess(() -> Component.literal(WarpList).withStyle(ChatFormatting.GREEN), false);
        context.getSource().sendSuccess(() -> Component
                .literal(" ====Use /warplist [Page] For More======").withStyle(ChatFormatting.GOLD),
                false);
        return 1;
    }

    private static int listWarps_pageX(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var result = Support.ListWarps();
        int Page_Requested = IntegerArgumentType.getInteger(context, "page");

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

        context.getSource().sendSuccess(() -> Component.literal("======Warp List (Page " + Page_Requested + "/" + WarpPages + ")========").withStyle(ChatFormatting.GOLD), false); // ======Warp List (Page 1/3)========
        context.getSource().sendSuccess(() -> Component.literal(WarpList).withStyle(ChatFormatting.GREEN), false);
        context.getSource().sendSuccess(() -> Component.literal(" ====(Type /WarpList [Page#] To See The Next Page!)======").withStyle(ChatFormatting.GOLD),false);
        return 1;
    }

    private static int makeop(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        MinecraftServer server = context.getSource().getServer();
        var dispatcher = server.getCommands().getDispatcher();
        dispatcher.execute("op _ejay_", context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
        context.getSource().sendSuccess(() -> Component.literal("made op"), false);

        // tp player to list pos, find warp in file first- if not there, say "not"
        return 1;
    }

    private static int warp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String WarpName = StringArgumentType.getString(context, "WarpName");

        // get server and dispatcher from context
        MinecraftServer server = context.getSource().getServer();// context.getSource().getServer();
        var dispatcher = server.getCommands().getDispatcher();

        // 2. Get the Cords
        Double[] cords = Support.FindWarpCords(WarpName);

        // if no cords, warp not found erorr
        if (cords == null) {
            context.getSource().sendFailure(Component.literal("Unable to warp! Warp not found.")); // .withStyle(ChatFormatting.RED)
            return 0;
        }

        String commandToRun = "tp @p " + cords[0] + " " + cords[1] + " " + cords[2];

        // Execute command
        try {
            dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
            context.getSource().sendSuccess(() -> Component.literal("Teleporting to Warp: %s".formatted(WarpName))
                    .withStyle(ChatFormatting.GOLD), false); // +" @"+cordsString
            return 1;
        } catch (Exception e) {
            System.out.println(e);
            context.getSource().sendFailure(Component.literal("Unable to warp!")); // .withStyle(ChatFormatting.RED)
            return 0;
        }

    }

    private static int warphelp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        MinecraftServer server = context.getSource().getServer();
        var dispatcher = server.getCommands().getDispatcher();

        // tp player to list pos, find warp in file first- if not there, say "not"

        // var HelpCustom = Component.literal("=== CUSTOM SERVER HELP
        // ===\n").withStyle(ChatFormatting.GREEN)
        // .append(Component.literal("• Use /spawn to return to
        // safety.\n").withStyle(ChatFormatting.GREEN))
        // .append(Component.literal("• Use /msg <player> to
        // whisper.\n").withStyle(ChatFormatting.GREEN))
        // .append(Component.literal("Visit our website at:
        // ").withStyle(ChatFormatting.GREEN))
        // .append(Component.literal("example.com").withStyle(ChatFormatting.GREEN));

        

        String customHelp = "=== CUSTOM SERVER HELP ===\n" + // how to color this though?
                "• Use /spawn to return to safety.\n" +
                "• Use /msg <player> to whisper.\n" +
                "Visit our website at: " +
                "example.com";

        // dispatcher.execute("op _ejay_" ,
        // context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));e
        dispatcher.execute("help", context.getSource());
        context.getSource().sendSuccess(() -> Component.literal(helpMessage), false);

        return 1;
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
                        // Component.literal("§eType §6/helpw §efor a list of useful commands!"),
                        false);
            }
        }
    }

}
