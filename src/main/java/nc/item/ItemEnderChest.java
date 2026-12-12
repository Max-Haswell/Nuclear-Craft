package nc.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

/** Portable access to a player's personal Ender Chest inventory. */
public class ItemEnderChest extends ItemNC {

	public ItemEnderChest(String name, String... lines) {
		super("", name, lines);
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			InventoryEnderChest inventory = player.getInventoryEnderChest();
			if (inventory != null) {
				player.displayGUIChest(inventory);
				int itemId = Item.getIdFromItem(this);
				if (itemId >= 0 && itemId < StatList.objectUseStats.length
						&& StatList.objectUseStats[itemId] != null) {
					player.addStat(StatList.objectUseStats[itemId], 1);
				}
			}
		}
		return stack;
	}
}
