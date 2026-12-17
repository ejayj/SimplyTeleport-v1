package greatthej.simplyteleport;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import java.util.concurrent.CompletableFuture;


public class WarpListSuggestionProvider implements SuggestionProvider<CommandSourceStack> {
	@Override
	public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context,
			SuggestionsBuilder builder) throws CommandSyntaxException {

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