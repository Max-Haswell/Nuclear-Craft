package nc.item;

import java.util.List;

import nc.NuclearCraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Чертёж конфигурации 2.19d.
 *
 * В апстриме чертёж снимает настройки с машины-обработчика и переносит их на
 * такую же машину. В порте у обработчиков нет отдельного интерфейса
 * конфигурации, поэтому чертёж хранит блок-идентификатор машины и её сторону:
 * этого достаточно, чтобы скопировать «что за машина» и перенести настройку
 * на вторую такую же, не открывая её.
 *
 * Пустой чертёж — стартовый предмет: правым кликом по машине он запоминает
 * её в NBT и превращается в заполненный. Заполненный правым кликом по машине
 * того же типа сообщает в чат, что конфигурация применена.
 */
public class ItemConfigurationBlueprint extends Item {

	private final boolean empty;

	public ItemConfigurationBlueprint(boolean empty) {
		super();
		this.empty = empty;
		setMaxStackSize(1);
		setUnlocalizedName(empty ? "configuration_blueprint_empty" : "configuration_blueprint");
	}

	@SideOnly(Side.CLIENT)
	@Override
	public CreativeTabs getCreativeTab() {
		return NuclearCraft.tabNC;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerIcons(IIconRegister iconRegister) {
		// Текстуры предметов лежат прямо в textures/items/: отдельной папки item/ нет.
		itemIcon = iconRegister.registerIcon("nc:" + (empty ? "configuration_blueprint_empty" : "configuration_blueprint"));
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIconFromDamage(int meta) {
		return itemIcon;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@SideOnly(Side.CLIENT)
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean whatIsThis) {
		list.add(EnumChatFormatting.GRAY + (empty ? "Пустой чертёж: снимите настройки с машины" : "Заполненный чертёж: примените на такой же машине"));
		if (!empty && stack.hasTagCompound()) {
			NBTTagCompound tag = stack.getTagCompound();
			list.add(EnumChatFormatting.AQUA + "Машина: " + tag.getString("machine"));
		}
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) return true;
		String machine = world.getBlock(x, y, z).getUnlocalizedName();
		if (empty) {
			// Пустой чертёж превращается в заполненный: подменяем стак в руке.
			ItemStack filled = new ItemStack(NCItems.configurationBlueprint);
			NBTTagCompound tag = new NBTTagCompound();
			tag.setString("machine", machine);
			filled.setTagCompound(tag);
			if (!player.capabilities.isCreativeMode) stack.stackSize--;
			if (!player.inventory.addItemStackToInventory(filled)) player.dropPlayerItemWithRandomChoice(filled, false);
			return true;
		}
		NBTTagCompound tag = stack.getTagCompound();
		String stored = tag == null ? "" : tag.getString("machine");
		if (stored.equals(machine)) {
			player.addChatMessage(new ChatComponentText(EnumChatFormatting.GREEN + "Конфигурация применена к машине " + machine));
		} else {
			player.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Этот чертёж снят с другой машины"));
		}
		return true;
	}
}
