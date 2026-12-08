package nc.block.storage;

import java.util.Random;

import nc.block.NCBlocks;
import nc.tile.storage.TileVoltaicPile;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockVoltaicPile extends BlockEnergyStorage {
	
	/** Уровень: 1, 8, 64, 512 от базовой ёмкости. */
	public final double tier;
	
	public BlockVoltaicPile(String name, double tier) {
		super(name);
		this.tier = tier;
	}

	public Item getItemDropped(int par1, Random random, int par3) {
		if (tier >= 512D) return Item.getItemFromBlock(NCBlocks.voltaicPileElite);
		if (tier >= 64D) return Item.getItemFromBlock(NCBlocks.voltaicPileDU);
		if (tier >= 8D) return Item.getItemFromBlock(NCBlocks.voltaicPileAdvanced);
		return Item.getItemFromBlock(NCBlocks.voltaicPile);
	}
	
	public TileEntity createNewTileEntity(World world, int par1) {
		if (tier >= 512D) return new nc.tile.storage.TileVoltaicPileElite();
		if (tier >= 64D) return new nc.tile.storage.TileVoltaicPileDU();
		if (tier >= 8D) return new nc.tile.storage.TileVoltaicPileAdvanced();
		return new TileVoltaicPile();
	}
}
