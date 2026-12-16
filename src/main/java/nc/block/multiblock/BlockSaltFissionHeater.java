package nc.block.multiblock;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

/**
 * Metadata coolant heaters for the legacy 1.7.10 Salt Fission multiblock.
 * The older variant order is preserved for world compatibility: redstone is
 * metadata 2 and glowstone is metadata 5 (upstream's 1.12 order used 6).
 */
public class BlockSaltFissionHeater extends BlockMultiblockPart {

	private final boolean secondarySet;

	public BlockSaltFissionHeater(boolean secondarySet, String... names) {
		super("salt_fission", false, names);
		this.secondarySet = secondarySet;
		setStepSound(Block.soundTypeStone);
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		if (secondarySet) return 0;

		switch (world.getBlockMetadata(x, y, z)) {
			case 2: return 7;	// redstone heater
			case 5: return 15;	// glowstone heater; retain legacy metadata
			default: return 0;
		}
	}
}
