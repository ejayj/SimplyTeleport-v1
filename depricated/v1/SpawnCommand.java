package greatthej.spawncmd;

import org.slf4j.LoggerFactory;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
//import net.minecraft.server.command.*
//import net.minecraft.text.Text
import net.minecraft.server.level.ServerPlayer;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import net.fabricmc.loader.api.FabricLoader;
import java.io.FileInputStream;


public class SpawnCommand implements ModInitializer {

    // required abstract methods
    public static final String MOD_ID = "spawncmd";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    //Initialize Warp Command Mod
    Support instance = new Support();

    @Override
    public void onInitialize() {
        LOGGER.info("Hello Fabric world! Spawn Command Running from SpawnCommand.java");

        //Initialize Warp Command Mod
        Support instance = new Support();
        //String filename="warplist.txt";
        //System.out.println("trying to ");
        //Path configPath = FabricLoader.getInstance().getConfigDir();
        //Path myFile = Paths.resolve("warplist.txt");
        //Path myfile = Paths.get("\"warplist.txt");

        //Set Path File For Config in .minecraft config file
        //Path myfile=FabricLoader.getInstance().getConfigDir().resolve("warplist.txt");

       

        //trying to read it
        //String filePathString = "C:/Users/YourName/Documents/sample.txt"; 
        //Path path = Paths.get(myfile.toUri());

        //String mypath = myfile.toString();
        System.out.println("trying to ");
        instance.initialize();
        // Open the file and read it line by line
        // try (BufferedReader br = Files.newBufferedReader(path)) {
        //     String line;
        //     while ((line = br.readLine()) != null) {
        //         System.out.println(line);
        //     }
        // } catch (IOException e) {
        //     e.printStackTrace();
        // }


        // try {
        // String read = Files.readAllLines(myfile).get(0);
        // System.out.println(read);
        //  } catch (IOException e) {
        //     e.printStackTrace();
        // }
        // InputStream stream = SpawnCommand.class.getClassLoader().getResourceAsStream("assets/mymod/my_file.json");
        // if (stream != null) {
        //     // Read your stream here
        // }

        
        //instance.initialize(filename); //start warp mod

        //Support.test_static(); //this works
        //Support.test_NoStatic(); //cant refer non static variables
        
        //notes: be sure to run server, not client.

        // register commmnd here

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("spawn")
                    .executes(SpawnCommand::spawn));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // if - bed?
            dispatcher.register(Commands.literal("home")
                    .executes(SpawnCommand::home));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("savepos")
                    .executes(SpawnCommand::savepos));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("listpos")
                    .executes(SpawnCommand::listpos));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { // if - bed?
            dispatcher.register(Commands.literal("warp")
                    .executes(SpawnCommand::warp));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> { 
            dispatcher.register(Commands.literal("makeop")
                    .executes(SpawnCommand::makeop));
        });

        
        

    }

    // actual command code

    private static int home(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        context.getSource().sendSuccess(() -> Component.literal("spawn test initiated"), false);

        var player = context.getSource().getPlayer();
        // BlockPos bedPos = player.getSpawnPoint();

        // if (bedPos != null) {
        // int x = bedPos.getX();
        // int y = bedPos.getY();
        // int z = bedPos.getZ();

        

        // Optional: get the dimension the bed is in
        // var dimensionKey = player.getSpawnPointDimension();

        // 1. get server from context
        MinecraftServer server = context.getSource().getServer();

        // 2. Get the Command Dispatcher
        var dispatcher = server.getCommands().getDispatcher();

        // 2.b Get world Spawn Location

        // 3. Execute command to current context
        if (player instanceof ServerPlayer serverPlayer) {
            var respawnPos = serverPlayer.getRespawnConfig(); //findRespawnPositionAndUseSpawnBlock 
            //var a = serverPlayer.copyRespawnPosition();
            if (respawnPos != null) {
                // Extract the BlockPos from the configuration object
                BlockPos respawn = respawnPos.respawnData().pos(); //respawnPos.pos();
                System.out.println("Found player spawn at: " + respawnPos);
                String commandToRun = "tp @p " + respawn.getX() + " " + respawn.getY() + " " + respawn.getZ();
                dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
                context.getSource().sendSuccess(() -> Component.literal("successfuly set home"), false);
            } else {
                System.out.println("Player has no custom bed/anchor spawn set.");
                context.getSource().sendSuccess(() -> Component.literal("not successfull, no bed?"), false);
            }
        }

        // String commandToRun = "tp @p " + respawn.getX() + " " + respawn.getY() + " " + respawn.getZ();
        // dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
        

        return 1;
    }

    private static int spawn(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        context.getSource().sendSuccess(() -> Component.literal("spawn test initiated"), false);
        // 1. get server from context
        // var player = context.getSource().getPlayer();
        // var serverWorld = context.getSource().getLevel();
        // BlockPos world.getSpawnPos();
        // BlockPos spawnPos =
        // context.getSource().getLevel().getSharedSpawnPos();//getSharedSpawnPos();
        // BlockPos spawnPosition =
        // context.getSource().getLevel().getLevelData().getSpawnPos();
        // BlockPos spawnPos = world.getSpawnPos();
        // BlockPos spawnPos = ServerWorld.getSpawnPos();
        // BlockPos spawnPos2 = ServerLevel.getSource().getLevel().getSharedSpawnPos();
        // player.getWorld();
        // var world = player.getServer();
        // BlockPos spawnPos = context.getSource().getLevel().getRespawnData().pos();
        MinecraftServer server = context.getSource().getServer();// context.getSource().getServer();
        // context.getSource().getServer().getOverworld().getSharedSpawnPos();
        // getSpawnPointPosition()

        // 2. Get the Command Dispatcher
        var dispatcher = server.getCommands().getDispatcher();

        // 2.b Get world Spawn Location
        BlockPos spawnPos = context.getSource().getLevel().getRespawnData().pos();
        String commandToRun = "tp @p " + spawnPos.getX() + " " + spawnPos.getY() + " " + spawnPos.getZ();
        // String commandToRun = "tp @p " + spawnPos;

        // 3. Execute command to current context
        dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));

        return 1;
    }

    private static int savepos(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var player = context.getSource().getPlayer();

        if (player instanceof ServerPlayer serverPlayer) {
            Vec3 currentPos = serverPlayer.getPosition(0);
            //dispatcher.execute(commandToRun, context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
            String response = "saved location" + currentPos.x + " " + currentPos.y + " " + currentPos.z;
            //String response = "saved location" + currentPos;
            context.getSource().sendSuccess(() -> Component.literal(response), false);


            // Save to JSON
        }
        // save to json
        // requires name of position - "setwarp"
        return 1;
    }

    private static int listpos(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        // list warp
        // reads file of warp names w pos (aray: ["name", "x", "y", "z"])

        MinecraftServer server = context.getSource().getServer();// context.getSource().getServer();
        // context.getSource().getServer().getOverworld().getSharedSpawnPos();
        // getSpawnPointPosition()

        
        // 2. Get the Command Dispatcher
        //var dispatcher = server.getCommands().getDispatcher();
        Support instance = new Support();
        String result=instance.PrintArrayList();

        if(result==null) {
            String result2="No Warps";
            context.getSource().sendSuccess(() -> Component.literal(result2), false);
        }
        //dispatcher.execute("op _ejay_", context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
        context.getSource().sendSuccess(() -> Component.literal(result), false);

        return 1;
    }

    private static int makeop(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        // list warp
        // reads file of warp names w pos (aray: ["name", "x", "y", "z"])

        MinecraftServer server = context.getSource().getServer();// context.getSource().getServer();
        // context.getSource().getServer().getOverworld().getSharedSpawnPos();
        // getSpawnPointPosition()

        // 2. Get the Command Dispatcher
        var dispatcher = server.getCommands().getDispatcher();

        dispatcher.execute("op _ejay_", context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
        context.getSource().sendSuccess(() -> Component.literal("made op"), false);

        return 1;
    }

    private static int warp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        MinecraftServer server = context.getSource().getServer();
        var dispatcher = server.getCommands().getDispatcher();
        dispatcher.execute("op _ejay_" , context.getSource().withPermission(PermissionSet.ALL_PERMISSIONS));
        context.getSource().sendSuccess(() -> Component.literal("made op"), false);
        // tp player to list pos, find warp in file first- if not there, say "not"
        return 1;
    }

}