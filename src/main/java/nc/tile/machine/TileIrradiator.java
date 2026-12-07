package nc.tile.machine;
 
import nc.util.NCDirty;
import nc.NuclearCraft;
import nc.block.machine.BlockIrradiator;
import nc.crafting.machine.IrradiatorRecipes;
import nc.item.NCItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class TileIrradiator extends TileMachineBase {
	
	public TileIrradiator() {
		super("irradiator", 250000, 2, 3, true, true, 2000, 200000, NuclearCraft.irradiatorSpeed, NuclearCraft.irradiatorEfficiency, IrradiatorRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockIrradiator.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored());
	}
	
	public boolean isNeutronCapsule(ItemStack stack) {
		if (stack == null) return false; else {
			Item i = stack.getItem();
			if(i == new ItemStack (NCItems.fuel, 1, 47).getItem() && i.getDamage(stack) == 47) return true;
		}
		return false;
	}
	
	public boolean isIrradiator() {
		return true;
	}
}