package nc.world;

import java.util.Random;

import nc.block.NCBlocks;
import nc.item.NCItems;
import nc.tile.storage.TileLithiumIonBattery;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * Заброшенное хранилище в ядерной пустоши.
 *
 * В апстриме в пустоши стоят руины бункеров с лутом и энергохранилищами.
 * Здесь это небольшая комната под слоем гравия: бетонная коробка, два
 * сундука с «аварийным» набором и батарея, которая всё ещё держит заряд.
 *
 * Генератор вызывается из {@link nc.worldgen.OreGen}, только для измерения
 * пустоши и с редким шансом.
 */
public class WorldGenWastelandVault extends WorldGenerator {

	/** Детали и ресурсы хранилища, плюс редкая добыча из vault-таблицы 2.19d. */
	private static final WeightedRandomChestContent[] LOOT = new WeightedRandomChestContent[] {
		new WeightedRandomChestContent(new ItemStack(NCItems.material, 4, 0), 2, 8, 20),
		new WeightedRandomChestContent(new ItemStack(NCItems.material, 2, 1), 1, 4, 14),
		new WeightedRandomChestContent(new ItemStack(NCItems.parts, 1, 3), 1, 3, 12),
		new WeightedRandomChestContent(new ItemStack(NCItems.fuel, 1, 33), 1, 2, 6),
		new WeightedRandomChestContent(new ItemStack(Items.iron_ingot, 2), 1, 4, 16),
		new WeightedRandomChestContent(new ItemStack(Items.gold_ingot, 1), 1, 2, 8),
		// Средства защиты от радиации встречаются чаще редких изотопов и еды.
		new WeightedRandomChestContent(new ItemStack(NCItems.radaway, 1), 2, 4, 2),
		new WeightedRandomChestContent(new ItemStack(NCItems.radawaySlow, 1), 2, 4, 2),
		new WeightedRandomChestContent(new ItemStack(NCItems.radX, 1), 2, 4, 2),
		new WeightedRandomChestContent(new ItemStack(NCItems.radShielding, 1, 2), 1, 2, 2),
		// Редкие и эпические предметы из таблицы лута NuclearCraft 2.19d.
		new WeightedRandomChestContent(new ItemStack(Items.golden_apple, 1, 1), 1, 1, 1),
		new WeightedRandomChestContent(new ItemStack(NCItems.material, 1, 30), 2, 4, 1), // Pu-238
		new WeightedRandomChestContent(new ItemStack(NCItems.material, 1, 151), 2, 4, 1), // Cf-252
		new WeightedRandomChestContent(new ItemStack(NCItems.pikelet, 1), 2, 4, 1),
		new WeightedRandomChestContent(new ItemStack(NCItems.congressTart, 1), 2, 4, 1),
		new WeightedRandomChestContent(new ItemStack(NCItems.ricecake, 1), 4, 8, 1)
	};

	public boolean generate(World world, Random random, int x, int y, int z) {
		// Место под землёй: если на глубине нет камня, бункер строить негде.
		int floor = y;
		if (floor < 12 || floor > 60) return false;
		Block below = world.getBlock(x, floor - 1, z);
		if (below != Blocks.stone && below != Blocks.gravel) return false;

		// Коробка 7x5x7: стены из рамы дистиллера (бетон пустоши), внутри воздух.
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = 0; dy <= 4; dy++) {
					boolean shell = Math.abs(dx) == 3 || Math.abs(dz) == 3 || dy == 0 || dy == 4;
					if (shell) {
						world.setBlock(x + dx, floor + dy, z + dz, NCBlocks.distillerWall, 0, 2);
					} else {
						world.setBlock(x + dx, floor + dy, z + dz, Blocks.air, 0, 2);
					}
				}
			}
		}
		// Вход: пролом в стене, чтобы игрок мог найти хранилище раскопками.
		world.setBlock(x, floor + 1, z + 3, Blocks.air, 0, 2);
		world.setBlock(x, floor + 2, z + 3, Blocks.air, 0, 2);

		// Сундуки с лутом.
		placeChest(world, random, x - 2, floor + 1, z - 2);
		placeChest(world, random, x + 2, floor + 1, z - 2);

		// Одна батарея: «хранилище» в названии оправдано.
		world.setBlock(x, floor + 1, z - 2, NCBlocks.lithiumIonBatteryBlock, 0, 2);
		world.setTileEntity(x, floor + 1, z - 2, new TileLithiumIonBattery());
		if (world.getTileEntity(x, floor + 1, z - 2) instanceof TileLithiumIonBattery) {
			TileLithiumIonBattery battery = (TileLithiumIonBattery) world.getTileEntity(x, floor + 1, z - 2);
			battery.storage.setEnergyStored(battery.storage.getMaxEnergyStored() / 2);
		}
		return true;
	}

	private void placeChest(World world, Random random, int x, int y, int z) {
		world.setBlock(x, y, z, Blocks.chest, 0, 2);
		TileEntityChest chest = (TileEntityChest) world.getTileEntity(x, y, z);
		if (chest != null) {
			WeightedRandomChestContent.generateChestContents(random, LOOT, chest, 4 + random.nextInt(4));
		}
	}
}
