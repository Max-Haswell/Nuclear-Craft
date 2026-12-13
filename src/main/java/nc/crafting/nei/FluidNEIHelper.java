package nc.crafting.nei;

import codechicken.nei.PositionedStack;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Displays fluid recipes in NEI using the registered fluid-block icon and mB count. */
public final class FluidNEIHelper {
	private FluidNEIHelper() {}

	public static ItemStack displayStack(FluidStack fluid) {
		if (fluid == null || fluid.getFluid() == null) return null;
		Block block = fluid.getFluid().getBlock();
		Item item = block == null ? null : Item.getItemFromBlock(block);
		if (item != null) return new ItemStack(item, Math.max(1, fluid.amount), 0);
		ItemStack bucket = FluidContainerRegistry.fillFluidContainer(
			new FluidStack(fluid.getFluid(), FluidContainerRegistry.BUCKET_VOLUME), new ItemStack(Items.bucket));
		if (bucket == null || bucket.getItem() == Items.bucket) return null;
		bucket.stackSize = Math.max(1, fluid.amount);
		return bucket;
	}

	public static PositionedStack positionedStack(FluidStack fluid, int x, int y) {
		ItemStack stack = displayStack(fluid);
		return stack == null ? null : new PositionedStack(stack, x, y);
	}

	/** Recognizes both a fluid-block icon and its registered filled bucket. */
	public static boolean matches(ItemStack item, FluidStack fluid) {
		if (item == null || fluid == null || fluid.getFluid() == null) return false;
		Block block = fluid.getFluid().getBlock();
		if (block != null && item.getItem() == Item.getItemFromBlock(block)) return true;
		FluidStack contained = FluidContainerRegistry.getFluidForFilledItem(item);
		return contained != null && fluid.isFluidEqual(contained);
	}
}
