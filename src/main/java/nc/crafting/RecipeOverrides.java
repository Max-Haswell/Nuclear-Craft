package nc.crafting;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/**
 * Правка рецептов из файла — упрощённая замена CraftTweaker.
 *
 * CraftTweaker для 1.7.10 — отдельный мод, и тянуть его в сборку ради
 * «уберите рецепт» перебор. Здесь вместо скриптового языка простой JSON:
 * {@code config/NuclearCraft/recipe_overrides.json}. Формат:
 *
 * <pre>
 * {
 *   "remove": ["nc:distillerTray", "nc:electrolyserElectrode"],
 *   "add": [
 *     {"output": "nc:distillerTray", "count": 4,
 *      "shape": ["AA", "BB"],
 *      "key": {"A": "plateBoron", "B": "plateLead"}}
 *   ]
 * }
 * </pre>
 *
 * Строки — имена предметов вида {@code modid:name} или запись Ore Dictionary.
 * Рецепты добавляются в postInit, когда Ore Dictionary уже заполнен.
 */
public class RecipeOverrides {

	private static boolean applied;

	/** Читает файл, если он есть, и применяет правки. Вызывается из postInit. */
	public static void apply(File file) {
		if (applied) return;
		applied = true;
		if (file == null || !file.isFile()) return;
		Reader reader = null;
		try {
			reader = new FileReader(file);
			JsonElement root = new JsonParser().parse(reader);
			if (root == null || !root.isJsonObject()) return;
			JsonObject json = root.getAsJsonObject();
			if (json.has("remove")) removeAll(json.getAsJsonArray("remove"));
			if (json.has("add")) addAll(json.getAsJsonArray("add"));
		} catch (Exception e) {
			// Битый файл не должен ронять игру: пишем в лог и живём дальше
			// с обычными рецептами.
			System.err.println("[NuclearCraft] Не удалось прочитать recipe_overrides.json: " + e.getMessage());
		} finally {
			if (reader != null) {
				try { reader.close(); } catch (IOException ignored) {}
			}
		}
	}

	private static void removeAll(JsonArray array) {
		if (array == null) return;
		for (int i = 0; i < array.size(); i++) {
			String name = array.get(i).getAsString();
			ItemStack stack = parseStack(name, 1);
			if (stack != null) RecipeRemover.remove(stack);
		}
	}

	private static void addAll(JsonArray array) {
		if (array == null) return;
		for (int i = 0; i < array.size(); i++) {
			JsonElement element = array.get(i);
			if (!element.isJsonObject()) continue;
			JsonObject recipe = element.getAsJsonObject();
			ItemStack output = parseStack(recipe.has("output") ? recipe.get("output").getAsString() : null,
				recipe.has("count") ? recipe.get("count").getAsInt() : 1);
			if (output == null) continue;

			if (recipe.has("shape") && recipe.has("key")) {
				addShaped(output, recipe.getAsJsonArray("shape"), recipe.getAsJsonObject("key"));
			} else if (recipe.has("ingredients")) {
				addShapeless(output, recipe.getAsJsonArray("ingredients"));
			}
		}
	}

	private static void addShaped(ItemStack output, JsonArray shape, JsonObject key) {
		List<Object> args = new ArrayList<Object>();
		StringBuilder rows = new StringBuilder();
		for (int i = 0; i < shape.size(); i++) {
			rows.append(shape.get(i).getAsString());
			if (i < shape.size() - 1) rows.append("|");
		}
		String[] lines = rows.toString().split("\\|");
		for (int i = 0; i < lines.length; i++) args.add(lines[i]);
		// entrySet вместо keySet: в Gson 1.7.10 нет метода keySet().
		for (java.util.Map.Entry<String, JsonElement> entry : key.entrySet()) {
			Object ingredient = parseIngredient(entry.getValue().getAsString());
			if (ingredient == null) return;
			args.add(entry.getKey().charAt(0));
			args.add(ingredient);
		}
		GameRegistry.addRecipe(new ShapedOreRecipe(output, args.toArray()));
	}

	private static void addShapeless(ItemStack output, JsonArray ingredients) {
		List<Object> args = new ArrayList<Object>();
		for (int i = 0; i < ingredients.size(); i++) {
			Object ingredient = parseIngredient(ingredients.get(i).getAsString());
			if (ingredient == null) return;
			args.add(ingredient);
		}
		GameRegistry.addRecipe(new ShapelessOreRecipe(output, args.toArray()));
	}

	/** «modid:name», «modid:name:meta» или имя записи Ore Dictionary. */
	private static ItemStack parseStack(String name, int count) {
		if (name == null || name.isEmpty()) return null;
		String[] parts = name.split(":");
		if (parts.length >= 2) {
			Item item = (Item) Item.itemRegistry.getObject(parts[0] + ":" + parts[1]);
			if (item != null) {
				int meta = parts.length > 2 ? parseInt(parts[2], 0) : 0;
				return new ItemStack(item, Math.max(1, count), meta);
			}
		}
		if (!OreDictionary.getOres(name).isEmpty()) {
			ItemStack first = OreDictionary.getOres(name).get(0).copy();
			first.stackSize = Math.max(1, count);
			return first;
		}
		System.err.println("[NuclearCraft] Неизвестный предмет в recipe_overrides.json: " + name);
		return null;
	}

	private static Object parseIngredient(String name) {
		if (name == null || name.isEmpty()) return null;
		String[] parts = name.split(":");
		if (parts.length >= 2 && Item.itemRegistry.getObject(parts[0] + ":" + parts[1]) != null) {
			return parseStack(name, 1);
		}
		if (!OreDictionary.getOres(name).isEmpty()) return name;
		System.err.println("[NuclearCraft] Неизвестный ингредиент в recipe_overrides.json: " + name);
		return null;
	}

	private static int parseInt(String value, int fallback) {
		try { return Integer.parseInt(value); } catch (NumberFormatException e) { return fallback; }
	}
}
