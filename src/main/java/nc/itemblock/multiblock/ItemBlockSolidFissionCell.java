package nc.itemblock.multiblock;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.block.multiblock.BlockSolidFissionCell;
import nc.crafting.multiblock.SolidFissionRecipes;
import nc.item.NCItems;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/** Item block with the fuel parameters shown in its tooltip. */
public class ItemBlockSolidFissionCell extends ItemBlockMultiblockPart {

	public ItemBlockSolidFissionCell(Block block) {
		super(block, "nc.tooltip.solid_fission_cell");
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return "tile.solidFissionCell";
	}

	@SuppressWarnings("rawtypes")
	@SideOnly(Side.CLIENT)
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
		super.addInformation(stack, player, tooltip, advanced);
		if (!(field_150939_a instanceof BlockSolidFissionCell)) return;
		BlockSolidFissionCell block = (BlockSolidFissionCell) field_150939_a;
		SolidFissionRecipes.FuelInfo fuel = SolidFissionRecipes.fuelInfo(block.fuelCode(stack.getItemDamage()));
		if (fuel == null) return;
		tooltip.add(StatCollector.translateToLocal("nc.tooltip.solid_fission.fuel") + ": "
				+ new ItemStack(NCItems.fuel, 1, fuel.cellMeta).getDisplayName());
		tooltip.add(StatCollector.translateToLocal("nc.tooltip.solid_fission.burn_time") + ": " + fuel.scaledBurnTime() + " t");
		tooltip.add(StatCollector.translateToLocal("nc.tooltip.solid_fission.heat") + ": " + fuel.scaledHeat() + " H/t");
		tooltip.add(StatCollector.translateToLocal("nc.tooltip.solid_fission.efficiency") + ": "
				+ Math.round(fuel.scaledEfficiency() * 100D) + "%");
		tooltip.add(StatCollector.translateToLocal("nc.tooltip.solid_fission.criticality") + ": " + fuel.criticality);
		tooltip.add(StatCollector.translateToLocal("nc.tooltip.solid_fission.intrinsic_flux") + ": " + fuel.intrinsicFlux);
		tooltip.add(StatCollector.translateToLocal("nc.tooltip.solid_fission.decay_factor") + ": "
				+ (Math.round(fuel.decayFactor * 1000D) / 10D) + "%");
		tooltip.add(StatCollector.translateToLocal("nc.tooltip.solid_fission.self_priming") + ": "
				+ StatCollector.translateToLocal(fuel.selfPriming
						? "nc.tooltip.solid_fission.yes" : "nc.tooltip.solid_fission.no"));
	}
}
