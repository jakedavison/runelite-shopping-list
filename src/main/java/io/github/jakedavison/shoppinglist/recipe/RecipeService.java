package io.github.jakedavison.shoppinglist.recipe;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.jakedavison.shoppinglist.ShoppingListConfig;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class RecipeService {
	private static final String USER_AGENT = "runelite-shopping-list (contact: github.com/jakedavison)";
	private static final String WIKI_API_BASE = "https://oldschool.runescape.wiki/api.php";

	private final OkHttpClient http;
	private final Gson gson;
	private final ConcurrentMap<Integer, Optional<Recipe>> cache = new ConcurrentHashMap<>();

	@Inject
	public RecipeService() {
		this.http = new OkHttpClient.Builder()
			.connectTimeout(5, TimeUnit.SECONDS)
			.readTimeout(10, TimeUnit.SECONDS)
			.build();
		this.gson = new Gson();
	}

	public Optional<Recipe> getRecipe(int outputItemId, String outputName) {
		return cache.computeIfAbsent(outputItemId, id -> fetchRecipe(id, outputName));
	}

	private Optional<Recipe> fetchRecipe(int itemId, String itemName) {
		if (itemName == null || itemName.isEmpty()) {
			return Optional.empty();
		}
		try {
			String pageJson = fetchWikiPage(itemName);
			if (pageJson == null) {
				return Optional.empty();
			}
			return parseRecipeFromWikitext(itemId, itemName, pageJson);
		} catch (Exception e) {
			log.debug("Recipe fetch failed for {} ({}): {}", itemName, itemId, e.getMessage());
			return Optional.empty();
		}
	}

	private String fetchWikiPage(String itemName) throws IOException {
		String url = WIKI_API_BASE
			+ "?action=parse"
			+ "&page=" + java.net.URLEncoder.encode(itemName.replace(' ', '_'), "UTF-8")
			+ "&prop=wikitext"
			+ "&format=json";
		Request req = new Request.Builder()
			.url(url)
			.header("User-Agent", USER_AGENT)
			.get()
			.build();
		try (Response res = http.newCall(req).execute()) {
			if (!res.isSuccessful() || res.body() == null) {
				return null;
			}
			return res.body().string();
		}
	}

	private Optional<Recipe> parseRecipeFromWikitext(int outputItemId, String outputName, String json) {
		try {
			JsonObject root = new JsonParser().parse(json).getAsJsonObject();
			JsonObject parse = root.getAsJsonObject("parse");
			if (parse == null) {
				return Optional.empty();
			}
			JsonObject wikitext = parse.getAsJsonObject("wikitext");
			if (wikitext == null) {
				return Optional.empty();
			}
			String content = wikitext.get("*").getAsString();

			Recipe recipe = new Recipe();
			recipe.setOutputItemId(outputItemId);
			recipe.setOutputName(outputName);

			java.util.regex.Matcher m = java.util.regex.Pattern.compile(
				"\\{\\{\\s*RecipeItem\\s*[\\s\\S]*?\\}\\}"
			).matcher(content);

			java.util.regex.Pattern ingredientPattern = java.util.regex.Pattern.compile(
				"\\|\\s*([a-zA-Z0-9 _-]+?)\\s*=\\s*([^|\\n\\}]+)"
			);
			java.util.regex.Pattern quantityPattern = java.util.regex.Pattern.compile(
				"([0-9,]+)\\s*x?\\s*([^|\\n\\}]+)"
			);

			boolean foundAny = false;
			while (m.find()) {
				String block = m.group();
				java.util.regex.Matcher im = ingredientPattern.matcher(block);
				while (im.find()) {
					String key = im.group(1).trim().toLowerCase();
					String value = im.group(2).trim();
					if (key.startsWith("item") || key.startsWith("ingredient") || key.startsWith("mat")) {
						java.util.regex.Matcher qm = quantityPattern.matcher(value);
						if (qm.find()) {
							int qty = parseQty(qm.group(1));
							String ingName = qm.group(2).trim();
							if (!ingName.isEmpty() && qty > 0) {
								recipe.getIngredients().add(new Ingredient(0, ingName, qty));
								foundAny = true;
							}
						}
					}
				}
			}
			if (!foundAny) {
				return Optional.empty();
			}
			return Optional.of(recipe);
		} catch (Exception e) {
			log.debug("Recipe parse failed for {}: {}", outputName, e.getMessage());
			return Optional.empty();
		}
	}

	private int parseQty(String s) {
		try {
			return Integer.parseInt(s.replace(",", "").trim());
		} catch (NumberFormatException e) {
			return 1;
		}
	}
}
