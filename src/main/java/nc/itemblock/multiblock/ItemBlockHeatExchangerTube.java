package nc.itemblock.multiblock;

import java.util.List;

import nc.block.multiblock.BlockHeatExchangerTube;
import nc.itemblock.ItemBlockNC;
import nc.util.InfoNC;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Предмет-блок трубы теплообменника.
 *
 * У трёх материалов разная проводимость, поэтому подсказка собирается по
 * метаданным стопки: название материала плюс множитель теплоотдачи.
 * Конденсаторная труба — отдельный подкласс, у неё другая папка текстур.
 */
public class ItemBlockHeatExchangerTube extends ItemBlockNC {

	private final boolean condenser;

	protected ItemBlockHeatExchangerTube(Block block, boolean condenser) {
		super(block, "nc.tooltip.heat_exchanger_tube");
		this.condenser = condenser;
	}

	public ItemBlockHeatExchangerTube(Block block) {
		this(block, false);
	}

	/** Иконка в инвентаре своя у каждого материала трубы. */
	@SideOnly(Side.CLIENT)
	@Override
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return net.minecraft.block.Block.getBlockFromItem(this).getIcon(0, meta);
	}

	/** Все три материала видны в творческой вкладке и в NEI. */
	@SuppressWarnings({"rawtypes", "unchecked"})
	@SideOnly(Side.CLIENT)
	@Override
	public void getSubItems(net.minecraft.item.Item item, net.minecraft.creativetab.CreativeTabs tab, List list) {
		for (int i = 0; i < 3; i++) list.add(new ItemStack(item, 1, i));
	}

	/**
	 * Имя с учётом материала: в инвентаре и NEI три трубы должны отличаться,
	 * а не называться одинаково.
	 */
	@Override
	public String getUnlocalizedName(ItemStack stack) {
		int meta = stack.getItemDamage();
		// Конденсаторная труба — отдельный блок, поэтому и ключ имени свой.
		String base = condenser ? "tile.heatExchangerCondenserTube." : "tile.heatExchangerTube.";
		return base + (meta < 0 || meta > 2 ? 0 : meta);
	}

	@SuppressWarnings({"rawtypes"})
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		super.addInformation(stack, player, list, advanced);
		int meta = stack.getItemDamage();
		String material = StatCollector.translateToLocal("nc.tooltip.heat_exchanger_material." + meta);
		InfoNC.info(list, InfoNC.params(
			condenser ? "nc.tooltip.params.condenser_tube_conductivity" : "nc.tooltip.params.tube_conductivity",
			material, BlockHeatExchangerTube.conductivity(meta)));
	}
}
