package greatthej.simplyteleport;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
// import net.minecraft.command.CommandSource;
// import net.minecraft.server.command.ServerCommandSource;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.CommandSource;
import com.mojang.brigadier.suggestion.Suggestions;

public class WarpListSuggestionProvider implements SuggestionProvider<CommandSourceStack> {
	@Override
	public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context,
			SuggestionsBuilder builder) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();

		// Thankfully, the ServerCommandSource has a method to get a list of player
		// names.
		// Collection<String> playerNames = source.getOnlinePlayerNames();
		// Collection<String> Warps = Support.ListWarps();
		String[] Warps = Support.ListWarps2().toArray(new String[0]);

		// this shows all the suggestions possible
		// Add all player names to the builder.
		// for (String Warp : Warps) {
		// builder.suggest(Warp);
		// }

		//

		// this changes the suggestions as the player types
		String input = builder.getRemaining().toLowerCase();
		for (String Warp : Warps) {
			if (Warp.toLowerCase().startsWith(input)) {
				builder.suggest(Warp);
			}
		}

		// Lock the suggestions after we've modified them.
		return builder.buildFuture(); // may need to make this dynamic. if someone adds a warp, it should show up here
										// in real time
		// return SharedSuggestionProvider.suggestMatching(Warps, builder);
		// //CommandSource
		// return CommandSource.suggestMatching(List.of(Warps), builder).buildFuture();
		// return com.mojang.brigadier.Command.CommandSource.suggestMatching(Warps,
		// builder);
		// return SharedSuggestionProvider.suggest(Warps, builder);
	}
}