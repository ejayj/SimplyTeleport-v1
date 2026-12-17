package greatthej.spawncmd;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;

import org.slf4j.Logger;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import com.jcraft.jogg.Page;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;


//TODO:
//We need to get Warp Suggestions Working for /warp <warpName>

//make warp help command
//how to make descrptors for each wapr command
//make sure there are warp errors

//maybe make every command of type /warp? 
//for example, /warp list, /warp set, /warp delete [name], /warp home, /warp [name]; and later, maybe /warp [name] info
//this will require //  fix warp spawn suggestions


public class SpawnCommand implements ModInitializer {

    // required abstract methods
    public static final String MOD_ID = "spawncmd";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    //Initialize Warp Command Mod
    Support instance = new Support();

    @Override
    public void onInitialize() {
        LOGGER.info("Hello Fabric world! Spawn Command Running from SpawnCommand.java");

    
        //String mypath = myfile.toString();
        System.out.println("Initializing mod");
        Support.initialize();
        

        // register commmnd here
        //notes: be sure to run server, not client.

        //****************** */
        //Base Commands
        //****************** */

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //teleport to spawn
            dispatcher.register(Commands.literal("spawn")
                    .executes(SpawnCommand::spawn));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // teleport to bed; Check if there's a bed?
            dispatcher.register(Commands.literal("home")
                    .executes(SpawnCommand::home));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //make op - for debug
            dispatcher.register(Commands.literal("makeop")
                    .executes(SpawnCommand::makeop));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //go to warp[]
            dispatcher.register(Commands.literal("warp")
                .then(Commands.argument("WarpName", StringArgumentType.string()) 
                    .suggests(new WarpListSuggestionProvider())
                    .executes(SpawnCommand::warp)));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //SetWarp basic
            dispatcher.register(Commands.literal("setWarp") 
                .then(Commands.argument("WarpName", StringArgumentType.string())
                    .executes(SpawnCommand::setWarp)));
                        
        });

        //****************** */
        //WARP COMMANDS
        //****************** */

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //setWarp type 2
            dispatcher.register(Commands.literal("warp")
                .then(Commands.argument("set", StringArgumentType.string()) 
                .then(Commands.argument("WarpName", StringArgumentType.string())
                    .executes(SpawnCommand::setWarp))));

        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //deleteWarp
            dispatcher.register(Commands.literal("warp")
                .then(Commands.argument("remove", StringArgumentType.string()) 
                .then(Commands.argument("WarpName", StringArgumentType.string())
                    .suggests(new WarpListSuggestionProvider())
                    .executes(SpawnCommand::DeleteWarp))));

        });

        //Warp List commands

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //list all
            dispatcher.register(Commands.literal("warp")
                .then(Commands.argument("list", StringArgumentType.string()))
                    .executes(SpawnCommand::listWarps_page1)
                .then(Commands.argument("all", StringArgumentType.string())
                        .executes(SpawnCommand::listWarps_all)));
        }); 

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { //list page
            dispatcher.register(Commands.literal("warp")
                .then(Commands.argument("list", IntegerArgumentType.integer())
                    .executes(SpawnCommand::listWarps_page1)
                .then(Commands.argument("page", IntegerArgumentType.integer())
                        .executes(SpawnCommand::listWarps_pageX))));
        });  
    }

    // actual command code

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
                BlockPos respawn = respawnPos.respawnData().pos(); //respawnPos.pos();
                System.out.println("Found player spawn at: " + respawnPos);
                String commandToRun = "tp @p " + respawn.getX() + " " + respawn.getY() + " " + respawn.getZ();
                dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
                context.getSource().sendSuccess(() -> Component.literal("successfuly set home"), false);
                return 1;
            } else {
                //System.out.println("Player has no custom bed/anchor spawn set.");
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
        }
        catch (Exception e) {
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
            String[] cords = {String.valueOf(currentPos.x),String.valueOf(currentPos.y),String.valueOf(currentPos.z)};

            String WarpName = StringArgumentType.getString(context, "WarpName");

            var result=Support.setWarp(WarpName, cords);
            
            //player.getServer().getPlayerManager().sendCommandTree(context.getSource().getPlayer());
            
            //error saing warp (warp was not found after saving it)
            if(result==null || result=="false") {
                System.err.println("Error saving warp occured");
                context.getSource().sendFailure(Component.literal("Error saving warp."));
                return 0;
            } else if (result!="true") {
                String ResponseLocation = "@" + currentPos.x + " " + currentPos.y + " " + currentPos.z;
                context.getSource().sendFailure(Component.literal("Warp Already Exists!"));
                context.getSource().sendSuccess(() -> Component.literal("Saving Warp As:").withStyle(ChatFormatting.AQUA), false);
                //context.getSource().sendSuccess(() -> Component.literal("Saving Warp As: "+result+" @"+ResponseLocation), false); //.withStyle(ChatFormatting.Azul)
                context.getSource().sendSuccess(() -> Component.literal(result), false);
            return 1;
            }

            String ResponseLocation = "@" + currentPos.x + " " + currentPos.y + " " + currentPos.z;
            context.getSource().sendSuccess(() -> Component.literal("Saved warp %s".formatted(WarpName)+" "+ResponseLocation), false);
            return 1;
        }
        // save to json
        // requires name of position - "setwarp"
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
        String all = StringArgumentType.getString(context, "all");
        if(!all.equals("all")) {
            System.err.println("Error Listing WarpsAll, incorrect string");
            context.getSource().sendFailure(Component.literal("must type /WarpList 'all' or a [Page Number]! ")); //.withStyle(ChatFormatting.RED)
            return 0;
        }
        
        //get warp list
        String WarpList =  Support.ListWarps();

        //check if no warps are found
        if(WarpList==null) {
            String result2="No Warps Found!";
            System.err.println("Error Listing Warps...No Warps Found!");
            context.getSource().sendFailure(Component.literal(result2)); //.withStyle(ChatFormatting.RED)
            return 0;
        }

        

        context.getSource().sendSuccess(() -> Component.literal("======Warp List========").withStyle(ChatFormatting.GOLD), false); // ======Warp List (Page 1/3)========
        context.getSource().sendSuccess(() -> Component.literal(WarpList).withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int listWarps_page1(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var result=Support.ListWarps();
        //int Page_Requested = IntegerArgumentType.getInteger(context, "Page");

        //check if no warps are found
        if(result==null) {
            String result2="No Warps Found!";
            System.err.println("Error Listing Warps...No Warps Found!");
            context.getSource().sendFailure(Component.literal(result2)); //.withStyle(ChatFormatting.RED)
            return 0;
        }

        //get total pages
        int WarpPages = Support.get_WarpPages();

        //get warp list
        String WarpList =  Support.List_Single_Warp_Page(1);

        context.getSource().sendSuccess(() -> Component.literal("======Warp List (Page 1/"+WarpPages+")========").withStyle(ChatFormatting.GOLD), false); // ======Warp List (Page 1/3)========
        context.getSource().sendSuccess(() -> Component.literal(WarpList).withStyle(ChatFormatting.GREEN), false);
        context.getSource().sendSuccess(() -> Component.literal(" ====(Type /WarpList [Page#] To See The Next Page!)======").withStyle(ChatFormatting.GOLD), false);        
        return 1;
    }

    private static int listWarps_pageX(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var result=Support.ListWarps();
        int Page_Requested = IntegerArgumentType.getInteger(context, "page");

        //check if no warps are found
        if(result==null) {
            String result2="No Warps Found!";
            System.err.println("Error Listing Warps...No Warps Found!");
            context.getSource().sendFailure(Component.literal(result2)); //.withStyle(ChatFormatting.RED)
            return 0;
        }

        //get total pages
        int WarpPages = Support.get_WarpPages();

        //check if requested page makes sense
        if(Page_Requested>WarpPages){
            System.err.println("Error Listing Warps...Page out of range!");
            context.getSource().sendFailure(Component.literal("Error Listing Warp Page...Page "+Page_Requested+" out of range! Max Page: "+WarpPages)); //.withStyle(ChatFormatting.RED)
            return 0;
        }

        //get warp list
        String WarpList =  Support.List_Single_Warp_Page(Page_Requested);

        context.getSource().sendSuccess(() -> Component.literal("======Warp List (Page "+Page_Requested+"/"+WarpPages+")========").withStyle(ChatFormatting.GOLD), false); // ======Warp List (Page 1/3)========
        context.getSource().sendSuccess(() -> Component.literal(WarpList).withStyle(ChatFormatting.GREEN), false);
        context.getSource().sendSuccess(() -> Component.literal(" ====(Type /WarpList [Page#] To See The Next Page!)======").withStyle(ChatFormatting.GOLD), false);        
        return 1;
    }

    private static int makeop(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
         MinecraftServer server = context.getSource().getServer();
        var dispatcher = server.getCommands().getDispatcher();
        dispatcher.execute("op _ejay_" , context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
        context.getSource().sendSuccess(() -> Component.literal("made op"), false);
        // tp player to list pos, find warp in file first- if not there, say "not"
        return 1;
    }

    private static int warp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String WarpName = StringArgumentType.getString(context, "WarpName");
        
        //  get server and dispatcher from context 
        MinecraftServer server = context.getSource().getServer();// context.getSource().getServer();
        var dispatcher = server.getCommands().getDispatcher();

        // 2. Get the Cords
        Double[] cords=Support.FindWarpCords(WarpName);

        //if no cords, warp not found erorr
        if(cords==null){
            context.getSource().sendFailure(Component.literal("Unable to warp! Warp not found.")); //.withStyle(ChatFormatting.RED)
        return 0;
        }

        String cordsString= cords[0] + " " + cords[1] + " " + cords[2];
        String commandToRun = "tp @p " + cords[0] + " " + cords[1] + " " + cords[2];

        //String Response= "Del/Sav/Warpped to %s".formatted(WarpName)+" @ "+cordsString;
        

        // Execute command 
        try {
        dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
        context.getSource().sendSuccess(() -> Component.literal("Teleporting to Warp: %s".formatted(WarpName)).withStyle(ChatFormatting.GOLD), false); //+" @"+cordsString
        return 1;
        } catch (Exception e) {
            System.out.println(e);
            context.getSource().sendFailure(Component.literal("Unable to warp!")); //.withStyle(ChatFormatting.RED)
            return 0;
        }
        
        
        

        
    }

}
