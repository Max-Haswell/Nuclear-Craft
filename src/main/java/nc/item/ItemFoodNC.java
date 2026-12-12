package nc.item;

import java.util.List;

import nc.NuclearCraft;
import nc.util.InfoNC;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemFoodNC extends ItemFood {
	
	String[] info;
	String name;
	private final PotionEffect[] effects;
	
	public ItemFoodNC(int food, float saturation, boolean wolfFood, String nam, String... lines) {
		this(food, saturation, wolfFood, null, nam, lines);
	}

	public ItemFoodNC(int food, float saturation, boolean wolfFood, PotionEffect[] potionEffects,
			String nam, String... lines) {
		super(food, saturation, wolfFood);
		String[] strings = new String[lines.length];
		for (int i = 0; i < lines.length; i++) {
			strings[i] = lines[i];
		}
		info = strings;
		name = nam;
		if (potionEffects == null) {
			effects = new PotionEffect[0];
		} else {
			effects = new PotionEffect[potionEffects.length];
			for (int i = 0; i < potionEffects.length; i++) {
				effects[i] = potionEffects[i] == null ? null : new PotionEffect(potionEffects[i]);
			}
		}
		setUnlocalizedName(nam);
	}
	
	@Override
	protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
		super.onFoodEaten(stack, world, player);
		if (world.isRemote) return;
		for (int i = 0; i < effects.length; i++) {
			if (effects[i] != null) player.addPotionEffect(new PotionEffect(effects[i]));
		}
	}

	public String getUnlocalizedName() {
		return "item." + name;
	}
	
	@SideOnly(Side.CLIENT)
	public CreativeTabs getCreativeTab() {
		return NuclearCraft.tabNC;
	}
	
	@SideOnly(Side.CLIENT)
	@Override
	public void registerIcons(IIconRegister iconRegister) {
		itemIcon = iconRegister.registerIcon("nc:food/" + name);
	}
	
	@SuppressWarnings({ "rawtypes" })
	public void addInformation(ItemStack itemStack, EntityPlayer player, List list, boolean whatIsThis) {
        super.addInformation(itemStack, player, list, whatIsThis);
        InfoNC.infoFull(list, info);
    }
}
