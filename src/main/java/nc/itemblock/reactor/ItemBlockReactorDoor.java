package nc.itemblock.reactor;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Предмет двери реактора.
 *
 * В 1.7.10 у блоков-дверей нет собственных предметов: ванильные двери ставятся
 * отдельным предметом, который знает только про деревянную и железную дверь.
 * Поэтому установка обеих половин двери описана здесь вручную — так же, как
 * это делает ванильный {@code ItemDoor}, но с нашим блоком.
 */
public class ItemBlockReactorDoor extends Item {

	/** Ссылка на сам предмет — нужна блоку, чтобы выпадать при разрушении. */
	public static Item instance;

	public ItemBlockReactorDoor(Block doorBlock) {
		super();
		instance = this;
		setUnlocalizedName("reactorDoor");
		setTextureName("nc:reactor/reactorDoorLower");
		setMaxStackSize(1);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (side != 1) return false;
		y++;
		Block block = NCBlocks.reactorDoor;
		if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
		if (y >= 255) return false;
		if (!world.isAirBlock(x, y, z) || !world.isAirBlock(x, y + 1, z)) return false;

		int facing = MathHelper.floor_double((player.rotationYaw + 180.0F) * 4.0F / 360.0F - 0.5D) & 3;
		world.setBlock(x, y, z, block, facing, 2);
		world.setBlock(x, y + 1, z, block, facing | 8, 2);
		stack.stackSize--;
		return true;
	}
}
