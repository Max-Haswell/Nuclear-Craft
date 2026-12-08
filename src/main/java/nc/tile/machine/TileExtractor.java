package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockExtractor;
import nc.crafting.machine.ExtractorRecipes;
import nc.util.NCDirty;

/**
 * Экстрактор из NuclearCraft 2.19d.
 *
 * Машина «первого уровня»: разбирает предметы на компоненты и, как в апстриме,
 * не требует энергии на входе. В 1.7.10 для неё всё равно оставлен общий
 * {@link TileMachineBase} — так машина получает слоты, апгрейды и рецепты без
 * отдельного кода.
 */
public class TileExtractor extends TileMachineBase {

	public TileExtractor() {
		super("extractor", 100000, 1, 1, true, false, 200, 0,
			NuclearCraft.extractorSpeed, NuclearCraft.extractorEfficiency, ExtractorRecipes.instance());
	}

	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockExtractor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, cookTime);
	}
}
