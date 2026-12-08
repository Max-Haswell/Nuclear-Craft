package nc.block.storage;

import java.util.Random;

import nc.block.NCBlocks;
import nc.tile.storage.TileLithiumIonBattery;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockLithiumIonBattery extends BlockEnergyStorage {
	
	/** Уровень: 1, 8, 64, 512 от базовой ёмкости. */
	public final double tier;
	
	public BlockLithiumIonBattery(String name, double tier) {
		super(name);
		this.tier = tier;
	}

	public Item getItemDropped(int par1, Random random, int par3) {
		if (tier >= 512D) return Item.getItemFromBlock(NCBlocks.lithiumIonBatteryBlockElite);
		if (tier >= 64D) return Item.getItemFromBlock(NCBlocks.lithiumIonBatteryBlockDU);
		if (tier >= 8D) return Item.getItemFromBlock(NCBlocks.lithiumIonBatteryBlockAdvanced);
		return Item.getItemFromBlock(NCBlocks.lithiumIonBatteryBlock);
	}
	
	public TileEntity createNewTileEntity(World world, int par1) {
		if (tier >= 512D) return new nc.tile.storage.TileLithiumIonBatteryElite();
		if (tier >= 64D) return new nc.tile.storage.TileLithiumIonBatteryDU();
		if (tier >= 8D) return new nc.tile.storage.TileLithiumIonBatteryAdvanced();
		return new TileLithiumIonBattery();
	}
}
