package nc.tile.turbine;

import cofh.api.energy.EnergyStorage;
import nc.block.NCBlocks;
import nc.block.turbine.BlockTurbine;
import nc.tile.generator.TileContinuousBase;
import nc.turbine.TurbineShaft;

/**
 * Контроллер турбины.
 *
 * В 2.19d турбина — мультиблок, который крутится от пара и выдаёт RF. У нас
 * пар есть только как RF парового реактора, поэтому турбина работает на
 * нагреве: контроллер считает вал лопаток над собой, и чем длиннее вал,
 * тем больше энергии он отдаёт в сеть.
 *
 * Это тот же компромисс, что и с генератором распада: форму мультиблока
 * заменить нельзя, а смысл — «поставь конструкцию, получай энергию» —
 * сохраняется один в один.
 */
public class TileTurbine extends TileContinuousBase {
	
	/** Сколько RF/т турбина выдаёт сейчас. */
	public int generation;
	/** Обороты в минуту — для интерфейса. */
	public int rpm;
	/** Сколько блоков лопаток в валу сейчас. */
	public int blades;
	/** Тик последнего пересчёта вала. */
	private int lastScan;
	/** Работала ли турбина в прошлом тике — чтобы не трогать блок зря. */
	private boolean active;
	
	public static final int CAPACITY = 1000000;
	
	public TileTurbine() {
		super("turbine", 0);
		// Свой буфер: мощность зависит от вала, поэтому её нельзя задать в super.
		storage = new EnergyStorage(CAPACITY, 20000);
	}
	
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && (++lastScan % 20 == 0 || blades <= 0)) {
			scanShaft();
		}
		super.updateEntity();
		if (!worldObj.isRemote && active != (blades > 0)) {
			active = blades > 0;
			BlockTurbine.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}
	
	/** Пересчёт вала: длина колонны лопаток, обороты и мощность. */
	private void scanShaft() {
		blades = TurbineShaft.bladeCount(worldObj, xCoord, yCoord, zCoord, NCBlocks.turbineBlade);
		rpm = TurbineShaft.rpm(blades);
		generation = TurbineShaft.power(blades);
	}
	
	/** Энергия начисляется только при собранном вале. */
	public void energy() {
		if (blades <= 0) return;
		storage.receiveEnergy(generation, false);
	}
	
	public int maxGeneration() {
		return TurbineShaft.power(TurbineShaft.MAX_LENGTH);
	}
}
