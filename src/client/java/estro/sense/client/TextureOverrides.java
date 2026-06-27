package estro.sense.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class TextureOverrides {

	public static final class Rule {
		public String nameContains = "";
		public String replaceWith = "";

		public Rule() {}

		public Rule(String nameContains, String replaceWith) {
			this.nameContains = nameContains;
			this.replaceWith = replaceWith;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hypixel-no-resources.json");
	private static final List<Rule> RULES = new ArrayList<>();

	private TextureOverrides() {}

	public static List<Rule> rules() {
		return RULES;
	}

	public static void addRule(String nameContains, Identifier replaceWith) {
		RULES.add(new Rule(nameContains.toLowerCase(Locale.ROOT).trim(), replaceWith.toString()));
		save();
	}

	public static void removeRule(int i) {
		if (i >= 0 && i < RULES.size()) {
			RULES.remove(i);
			save();
		}
	}

	public static Identifier modelFor(ItemStack stack) {
		if (RULES.isEmpty()) return null;

		String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
		for (Rule r : RULES) {
			if (r.nameContains == null || r.nameContains.isEmpty()) continue;
			if (!name.contains(r.nameContains)) continue;

			Item replacement = BuiltInRegistries.ITEM.getValue(Identifier.parse(r.replaceWith));
			Identifier model = replacement.components().get(DataComponents.ITEM_MODEL);
			if (model != null) return model;
		}
		return null;
	}

	public static void load() {
		RULES.clear();
		if (!Files.exists(FILE)) return;
		try (Reader r = Files.newBufferedReader(FILE)) {
			List<Rule> loaded = GSON.fromJson(r, new TypeToken<List<Rule>>() {}.getType());
			if (loaded != null) RULES.addAll(loaded);
		} catch (IOException | RuntimeException e) {
			HypixelNoResourcesClient.LOG.warn("couldnt read overrides - ignoring", e);
		}
	}

	public static void save() {
		try (Writer w = Files.newBufferedWriter(FILE)) {
			GSON.toJson(RULES, w);
		} catch (IOException e) {
			HypixelNoResourcesClient.LOG.warn("couldnt save overrides", e);
		}
	}
}
