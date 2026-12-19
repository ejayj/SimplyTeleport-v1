package greatthej.simplyteleport;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;
import java.util.concurrent.CompletableFuture;


public class WarpListSuggestionProvider implements ServerOnlyCustomSuggestion {
	@Override
	public CompletableFuture<Suggestions> generate(MinecraftServer server,
			CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException
	{
		String[] Warps = Support.ListWarps2().toArray(new String[0]);

		String input = builder.getRemaining().toLowerCase();
		for (String Warp : Warps) {
			if (Warp.toLowerCase().startsWith(input)) {
				builder.suggest(Warp);
			}
		}

		// Lock the suggestions after we've modified them.
		return builder.buildFuture();

	}
}