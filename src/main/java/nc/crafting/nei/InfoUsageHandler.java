package nc.crafting.nei;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Map.Entry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

public class InfoUsageHandler extends TemplateRecipeHandler {
	public static FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
	public static ArrayList<InfoPair> ainfo;
	public InfoUsageHandler() {}
  
	public class InfoPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		public String info;
    
		public InfoPair(ItemStack input, String info) {
			super();
			this.info = info;
			input.stackSize = 1;
			this.input = new PositionedStack(input, 147, 5);
		}
    
		public PositionedStack getResult() {
			return this.input;
		}
	}

	public String getRecipeName() {
		return nc.util.NCChat.text("nc.nei.info");
	}
	
	public void loadCraftingRecipes(ItemStack result) {
        @SuppressWarnings("unchecked")
        Map<ItemStack, String> recipes = InfoRecipes.info().getInfoList();
        for (Entry<ItemStack, String> recipe : recipes.entrySet())
            if (NEIServerUtils.areStacksSameType((ItemStack)recipe.getKey(), result)) {
            	InfoPair arecipe = new InfoPair(recipe.getKey(), (String)recipe.getValue());
                this.arecipes.add(arecipe);
			}
    }
  
	public void loadUsageRecipes(ItemStack ingredient) {
		@SuppressWarnings("unchecked")
		Map<ItemStack, String> recipes = InfoRecipes.info().getInfoList();
		for (Map.Entry<ItemStack, String> recipe : recipes.entrySet())
			if (NEIServerUtils.areStacksSameTypeCrafting((ItemStack)recipe.getKey(), ingredient)) {
				InfoPair arecipe = new InfoPair(ingredient, (String)recipe.getValue());
				arecipe.setIngredientPermutation(Arrays.asList(new PositionedStack[] { arecipe.input }), ingredient);
				this.arecipes.add(arecipe);
		}
	}
  
	public String getGuiTexture() {
		return "nc:textures/gui/itemInfoNEI.png";
	}
  
	public void drawExtras(int recipe) {
		ItemStack stack = ((TemplateRecipeHandler.CachedRecipe)this.arecipes.get(recipe)).getResult().item;
		String info = InfoRecipes.info().getInfo(stack);
		// Описания вынесены в локализацию и разделяются переносом строки;
		// старый английский вариант разделял строки дефисом — поддерживаем оба.
		String[] parts = info.split(info.contains("\n") ? "\n" : "-");
		fontRenderer.drawString(stack.getDisplayName(), 5, 4, 4210752);
		// Строки, которые не влезают по ширине, переносим сами — иначе они
		// обрезаются краем окна и абзац выглядит одной длинной строкой.
		int y = 4;
		for (int i = 0; i < parts.length; i++) {
			y += 10;
			for (String line : wrap(parts[i])) {
				fontRenderer.drawString(line, 5, y, 4210752);
				y += 10;
			}
		}
	}

	public int recipiesPerPage() {
		return 1;
	}
	
	/** Делит строку на части, которые влезают по ширине (не более ~155 пикселей). */
	private static String[] wrap(String text) {
		if (text == null) return new String[] { "" };
		if (fontRenderer.getStringWidth(text) <= 155) return new String[] { text };
		java.util.List<String> out = new java.util.ArrayList<String>();
		String line = "";
		for (String word : text.split(" ")) {
			String next = line.isEmpty() ? word : line + " " + word;
			if (fontRenderer.getStringWidth(next) > 155 && !line.isEmpty()) {
				out.add(line);
				line = word;
			} else {
				line = next;
			}
		}
		if (!line.isEmpty()) out.add(line);
		return out.toArray(new String[out.size()]);
	}
}
