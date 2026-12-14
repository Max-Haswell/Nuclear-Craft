package nc.crafting.nei;

import static nc.util.InfoNC.params;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.item.ItemFuel;
import nc.item.NCItems;
import nc.util.InfoNC;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public class InfoRecipes {
	
	private static final InfoRecipes infoBase = new InfoRecipes();
	@SuppressWarnings("rawtypes")
	private Map info = new HashMap();
	@SuppressWarnings("rawtypes")
	private Map infoTypes = new HashMap();

	public static InfoRecipes info() {
		return infoBase;
	}
	
	private static String text(String s) {
		return InfoNC.text(s);
	}
	
	private InfoRecipes() {
		
		fissionFuelInfo(11, NuclearCraft.baseRFLEU, NuclearCraft.baseFuelLEU, NuclearCraft.baseHeatLEU);
		fissionFuelInfo(17, NuclearCraft.baseRFLEU, NuclearCraft.baseFuelLEU, NuclearCraft.baseHeatLEU);
		fissionFuelInfo(12, NuclearCraft.baseRFHEU, NuclearCraft.baseFuelHEU, NuclearCraft.baseHeatHEU);
		fissionFuelInfo(18, NuclearCraft.baseRFHEU, NuclearCraft.baseFuelHEU, NuclearCraft.baseHeatHEU);
		fissionFuelInfo(13, NuclearCraft.baseRFLEP, NuclearCraft.baseFuelLEP, NuclearCraft.baseHeatLEP);
		fissionFuelInfo(19, NuclearCraft.baseRFLEP, NuclearCraft.baseFuelLEP, NuclearCraft.baseHeatLEP);
		fissionFuelInfo(14, NuclearCraft.baseRFHEP, NuclearCraft.baseFuelHEP, NuclearCraft.baseHeatHEP);
		fissionFuelInfo(20, NuclearCraft.baseRFHEP, NuclearCraft.baseFuelHEP, NuclearCraft.baseHeatHEP);
		fissionFuelInfo(15, NuclearCraft.baseRFMOX, NuclearCraft.baseFuelMOX, NuclearCraft.baseHeatMOX);
		fissionFuelInfo(21, NuclearCraft.baseRFMOX, NuclearCraft.baseFuelMOX, NuclearCraft.baseHeatMOX);
		fissionFuelInfo(16, NuclearCraft.baseRFTBU, NuclearCraft.baseFuelTBU, NuclearCraft.baseHeatTBU);
		
		fissionFuelInfo(59, NuclearCraft.baseRFLEUOx, NuclearCraft.baseFuelLEUOx, NuclearCraft.baseHeatLEUOx);
		fissionFuelInfo(63, NuclearCraft.baseRFLEUOx, NuclearCraft.baseFuelLEUOx, NuclearCraft.baseHeatLEUOx);
		fissionFuelInfo(60, NuclearCraft.baseRFHEUOx, NuclearCraft.baseFuelHEUOx, NuclearCraft.baseHeatHEUOx);
		fissionFuelInfo(64, NuclearCraft.baseRFHEUOx, NuclearCraft.baseFuelHEUOx, NuclearCraft.baseHeatHEUOx);
		fissionFuelInfo(61, NuclearCraft.baseRFLEPOx, NuclearCraft.baseFuelLEPOx, NuclearCraft.baseHeatLEPOx);
		fissionFuelInfo(65, NuclearCraft.baseRFLEPOx, NuclearCraft.baseFuelLEPOx, NuclearCraft.baseHeatLEPOx);
		fissionFuelInfo(62, NuclearCraft.baseRFHEPOx, NuclearCraft.baseFuelHEPOx, NuclearCraft.baseHeatHEPOx);
		fissionFuelInfo(66, NuclearCraft.baseRFHEPOx, NuclearCraft.baseFuelHEPOx, NuclearCraft.baseHeatHEPOx);

		// Bk/Cf solid-fission fuels expose their ported burn parameters for the
		// raw, loaded-cell and depleted item forms in NEI as well as tooltips.
		for (int meta = 159; meta <= 224; meta++) {
			String[] fuelInfo = ((ItemFuel) NCItems.fuel).info(meta);
			if (fuelInfo != InfoNC.nul) {
				addRecipe(new ItemStack(NCItems.fuel, 1, meta), InfoNC.join(fuelInfo));
			}
		}
		
		addRecipe(new ItemStack(NCBlocks.graphiteBlock), text("nc.tooltip.generates_additional_power") + "\n" + text("nc.tooltip.and_heat_in_fission_reactors"));
		
		addRecipe(new ItemStack(NCBlocks.speedBlock), text("nc.tooltip.causes_nuclear_fuels_to") + "\n" + text("nc.tooltip.deplete_faster_in_fission") + "\n" + text("nc.tooltip.reactors"));
		
		coolerInfo(NCBlocks.coolerBlock, NuclearCraft.standardCool, "doubly_effective_when_adjacent_to_another_standard_reactor_cooler");
		coolerInfo(NCBlocks.waterCoolerBlock, NuclearCraft.waterCool, "doubly_effective_when_adjacent_to_reactor_casing");
		coolerInfo(NCBlocks.cryotheumCoolerBlock, NuclearCraft.cryotheumCool, "doubly_effective_when_not_adjacent_to_any_other_cryotheum_reactor_coolers");
		coolerInfo(NCBlocks.redstoneCoolerBlock, NuclearCraft.redstoneCool, "doubly_effective_when_adjacent_to_a_fuel_cell_compartment");
		coolerInfo(NCBlocks.enderiumCoolerBlock, NuclearCraft.enderiumCool, "doubly_effective_when_adjacent_to_graphite");
		coolerInfo(NCBlocks.glowstoneCoolerBlock, NuclearCraft.glowstoneCool, "quadrupally_effective_when_adjacent_to_graphite_on_all_six_sides");
		coolerInfo(NCBlocks.heliumCoolerBlock, NuclearCraft.heliumCool, "not_affected_by_its_position_in_the_structure");
		coolerInfo(NCBlocks.coolantCoolerBlock, NuclearCraft.coolantCool, "doubly_effective_when_adjacent_to_a_water_reactor_cooler");
		addRecipe(new ItemStack(NCItems.fuel, 1, 35), text("nc.tooltip.used_to_oxidise_and") + "\n" + text("nc.tooltip.improve_fission_fuels"));
		addRecipe(new ItemStack(NCItems.fuel, 1, 36), text("nc.tooltip.fusion_fuel") + "\n" + text("nc.tooltip.best_combined_with_boron11") + "\n" + text("nc.tooltip.or_lithium7"));
		addRecipe(new ItemStack(NCItems.fuel, 1, 37), text("nc.tooltip.fusion_fuel") + "\n" + text("nc.tooltip.best_combined_with_deuterium") + "\n" + text("nc.tooltip.tritium_helium3_or_lithium6"));
		addRecipe(new ItemStack(NCItems.fuel, 1, 38), text("nc.tooltip.fusion_fuel") + "\n" + text("nc.tooltip.best_combined_with_deuterium") + "\n" + text("nc.tooltip.or_tritium"));
		addRecipe(new ItemStack(NCItems.fuel, 1, 39), text("nc.tooltip.fusion_fuel") + "\n" + text("nc.tooltip.best_combined_with_helium3") + "\n" + text("nc.tooltip.or_lithium6"));
		addRecipe(new ItemStack(NCItems.fuel, 1, 41), text("nc.tooltip.fusion_fuel") + "\n" + text("nc.tooltip.best_combined_with_deuterium") + "\n" + text("nc.tooltip.or_helium3"));
		addRecipe(new ItemStack(NCItems.fuel, 1, 42), text("nc.tooltip.fusion_fuel") + "\n" + text("nc.tooltip.best_combined_with_hydrogen"));
		addRecipe(new ItemStack(NCItems.fuel, 1, 44), text("nc.tooltip.fusion_fuel") + "\n" + text("nc.tooltip.best_combined_with_hydrogen"));
	}

	public void fissionFuelInfo(int meta, int power, int time, int heat) {
		addRecipe(new ItemStack(NCItems.fuel, 1, meta), params("nc.tooltip.params.base_power__s_rft", power*NuclearCraft.fissionRF/100) + "\n" + params("nc.tooltip.params.base_lifetime__s_s", (10000000/(time*20))*NuclearCraft.fissionEfficiency) + "\n" + params("nc.tooltip.params.base_heat__s_ht", heat) + "\n" + text("nc.tooltip.for_a_nmk_reactor_with") + "\n" + text("nc.tooltip.c_cells_and_efficiency_e") + "\n" + text("nc.tooltip.multiply_base_power_by") + "\n" + text("nc.tooltip.ce100") + "\n" + text("nc.tooltip.multiply_base_lifetime_by") + "\n" + text("nc.tooltip.1c") + "\n" + text("nc.tooltip.heat_produced_is_determined") + "\n" + text("nc.tooltip.by_the_positions_of_cells"));
	}
	
	public void coolerInfo(Block cooler, int heat, String extra) {
		addRecipe(new ItemStack(cooler), text("nc.tooltip.removes_heat_from") + "\n" + text("nc.tooltip.fission_reactors") + "\n" + params("nc.tooltip.params.each_block_removes_s_ht", heat) + "\n" + text("nc.tooltip." + extra));
	}
		
	@SuppressWarnings("unchecked")
	public void addRecipe(ItemStack input, String info) {
		this.info.put(input, info);
	}

	@SuppressWarnings("unchecked")
	public void addRecipe(String type, ItemStack input, String info) {
		this.info.put(input, info);
		this.infoTypes.put(input, type);
	}

	@SuppressWarnings("rawtypes")
	public String getInfo(ItemStack stack) {
		Iterator iterator = this.info.entrySet().iterator();
		Map.Entry entry;
		do {
			if (!iterator.hasNext()) {
				return null;
			}
			entry = (Map.Entry)iterator.next();
		}
		while (!func_151397_a(stack, (ItemStack)entry.getKey()));
		return (String)entry.getValue();
	}

	private boolean func_151397_a(ItemStack p_151397_1_, ItemStack p_151397_2_) {
		return (p_151397_2_.getItem() == p_151397_1_.getItem()) && ((p_151397_2_.getItemDamage() == 32767) || (p_151397_2_.getItemDamage() == p_151397_1_.getItemDamage()));
	}
	
	@SuppressWarnings("rawtypes")
	public Map getInfoList() {
		return this.info;
	}

	@SuppressWarnings("rawtypes")
	public Map getInfoType() {
		return this.infoTypes;
	}
}