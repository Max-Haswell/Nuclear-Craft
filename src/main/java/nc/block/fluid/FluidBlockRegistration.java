package nc.block.fluid;

import cpw.mods.fml.common.registry.GameRegistry;
import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;

/** Registers a fluid block, optionally omitting its inventory ItemBlock. */
public final class FluidBlockRegistration {

	private FluidBlockRegistration() {}

	/**
	 * Fluid blocks remain registered in the world either way; the config only
	 * controls their ItemBlock. A separate fluid bucket remains available.
	 */
	public static Block register(Block block, String name) {
		return GameRegistry.registerBlock(block,
			NuclearCraft.registerFluidItemBlocks ? ItemBlock.class : null, name);
	}
}
