package greatthej.spawncmd;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.resources.Identifier;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.tools.obfuscation.interfaces.IMessagerEx.MessageType;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.*;
//import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
//import net.minecraft.server.command.CommandManager.*;
//import com.mojang.brigadier.arguments.IntegerArgumentType.integer;
//import net.minecraft.server.command.CommandManager.*;



public class spawncmd implements ModInitializer {
	public static final String MOD_ID = "spawncmd";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Hello Fabric world! Spawn Command Running AB");

		CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();

        // dispatcher.register(
        //         Commands.literal("foo") //Commands.literal, not just literal
        //                 .then(
        //                         argument("bar", integer())
        //                                 .executes(c -> {
        //                                     System.out.println("Bar is " + getInteger(c, "bar"));
        //                                     return 1;
        //                                 }))
        //                 .executes(c -> {
        //                     System.out.println("Called foo with no arguments");
        //                     return 1;
        //                 }));
						
		// CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
		
		// //XXXX//CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
		
		dispatcher.register(Commands.literal("spawn")
		.executes(context -> {
			CommandSourceStack source = context.getSource();
			source.sendSuccess(() -> Component.literal("You have been teleported to spawn!"), false);
			// Teleport the player to spawn here
			return 1;
			})
		);

		
	}

	@SuppressWarnings("null")
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	
	
	
}


