package nc.item;

import java.util.List;
import java.util.Set;

import com.google.common.collect.Sets;

import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.NuclearCraft;
import nc.util.InfoNC;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.UseHoeEvent;

/**
 * Мультиинструмент (Multitool) из 2.19d — перенос {@code nc.item.ItemMultitool}.
 *
 * В апстриме это отдельный предмет с переключением режимов: кирка, топор,
 * лопата, мотыга и меч в одном. В 1.7.10 интерфейса переключения нет, а
 * тащить сюда свой NBT-режим с отдельным GUI — много кода ради мелочи.
 * Поэтому взят «паксель»-подход: инструмент рубит дерево, копает землю и
 * камень, работает как мотыга и наносит урон меча. Это то же самое, что
 * даёт мультиинструмент в апстриме, только без переключения.
 *
 * Урон и прочность задаёт материал; ремонт — обычный, в наковальне.
 */
public class ItemMultitool extends ItemTool {

	/** Что копается быстро: камень, дерево, земля, песок, стекло и т.п. */
	@SuppressWarnings("rawtypes")
	private static final Set HARVESTABLE = Sets.newHashSet(new Block[] {
		Blocks.obsidian, Blocks.cobblestone, Blocks.double_stone_slab, Blocks.stone_slab, Blocks.stone,
		Blocks.sandstone, Blocks.mossy_cobblestone, Blocks.iron_ore, Blocks.iron_block, Blocks.coal_ore,
		Blocks.gold_block, Blocks.gold_ore, Blocks.diamond_ore, Blocks.diamond_block, Blocks.ice,
		Blocks.netherrack, Blocks.lapis_ore, Blocks.lapis_block, Blocks.redstone_ore, Blocks.lit_redstone_ore,
		Blocks.rail, Blocks.detector_rail, Blocks.golden_rail, Blocks.activator_rail, Blocks.grass, Blocks.dirt,
		Blocks.sand, Blocks.gravel, Blocks.snow_layer, Blocks.snow, Blocks.clay, Blocks.farmland,
		Blocks.soul_sand, Blocks.mycelium, Blocks.planks, Blocks.bookshelf, Blocks.log, Blocks.log2,
		Blocks.chest, Blocks.pumpkin, Blocks.lit_pumpkin, Blocks.crafting_table, Blocks.fence,
		Blocks.fence_gate, Blocks.ladder, Blocks.lever, Blocks.torch
	});

	/**
	 * Скорость выше обычного пазеля: мультиинструмент из апстрима не просто
	 * универсален, но и быстрее специализированных инструментов того же
	 * материала — иначе им никто не пользовался бы.
	 */
	private static final float SPEED = 12.0F;

	private final String name;
	private final String[] info;

	public ItemMultitool(ToolMaterial material, String nam, String... lines) {
		super(SPEED, material, HARVESTABLE);
		this.name = nam;
		this.info = lines == null ? new String[0] : lines;
		setUnlocalizedName(nam);
		setMaxStackSize(1);
	}

	@Override
	public String getUnlocalizedName() {
		return "item." + name;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public CreativeTabs getCreativeTab() {
		return NuclearCraft.tabNC;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerIcons(IIconRegister iconRegister) {
		itemIcon = iconRegister.registerIcon("nc:tools/" + name);
	}

	/** Кирка по камню: уровни добычи как у ванильной кирки. */
	@Override
	public boolean func_150897_b(Block block) {
		if (block == Blocks.obsidian) return toolMaterial.getHarvestLevel() >= 3;
		if (block == Blocks.diamond_block || block == Blocks.diamond_ore
			|| block == Blocks.emerald_ore || block == Blocks.emerald_block
			|| block == Blocks.gold_block || block == Blocks.gold_ore) {
			return toolMaterial.getHarvestLevel() >= 2;
		}
		if (block == Blocks.iron_block || block == Blocks.iron_ore
			|| block == Blocks.lapis_block || block == Blocks.lapis_ore) {
			return toolMaterial.getHarvestLevel() >= 1;
		}
		if (block == Blocks.redstone_ore || block == Blocks.lit_redstone_ore) {
			return toolMaterial.getHarvestLevel() >= 2;
		}
		Material material = block.getMaterial();
		return material == Material.rock || material == Material.iron || material == Material.anvil
			|| material == Material.wood || material == Material.plants || material == Material.ground;
	}

	/** Топор и лопата: по дереву и земле скорость максимальная. */
	@Override
	public float func_150893_a(ItemStack stack, Block block) {
		Material material = block.getMaterial();
		if (material == Material.wood || material == Material.plants || material == Material.ground
			|| material == Material.sand || material == Material.clay || material == Material.glass) {
			return efficiencyOnProperMaterial;
		}
		return super.func_150893_a(stack, block);
	}

	/** Мотыга: вспахивает землю, как ванильная. */
	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
		int side, float hitX, float hitY, float hitZ) {
		if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
		UseHoeEvent event = new UseHoeEvent(player, stack, world, x, y, z);
		if (MinecraftForge.EVENT_BUS.post(event)) return false;
		if (event.getResult() == Result.ALLOW) {
			stack.damageItem(1, player);
			return true;
		}
		Block block = world.getBlock(x, y, z);
		if (side != 0 && world.getBlock(x, y + 1, z).isAir(world, x, y + 1, z)
			&& (block == Blocks.grass || block == Blocks.dirt)) {
			Block farmland = Blocks.farmland;
			world.playSoundEffect(x + 0.5F, y + 0.5F, z + 0.5F, farmland.stepSound.getStepResourcePath(),
				(farmland.stepSound.getVolume() + 1.0F) / 2.0F, farmland.stepSound.getPitch() * 0.8F);
			if (world.isRemote) return true;
			world.setBlock(x, y, z, farmland);
			stack.damageItem(1, player);
			return true;
		}
		return false;
	}

	/** Урон меча: как у меча из того же материала, но без множителя. */
	@Override
	public boolean hitEntity(ItemStack stack, EntityLivingBase target,
		EntityLivingBase attacker) {
		stack.damageItem(1, attacker);
		return true;
	}

	@SuppressWarnings({ "rawtypes" })
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		super.addInformation(stack, player, list, advanced);
		InfoNC.infoFull(list, info);
	}
}
