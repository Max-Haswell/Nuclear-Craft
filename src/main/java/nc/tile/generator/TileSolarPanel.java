package nc.tile.generator;

import nc.NuclearCraft;

public class TileSolarPanel extends TileContinuousBase {
	
	/**
	 * Множитель уровня панели. В 2.19d четыре панели (basic/advanced/du/elite)
	 * отличаются только выходом; в 1.7.10 это один класс тайла и четыре
	 * блока, поэтому уровень задаётся здесь.
	 */
	public final double tier;
	
	public TileSolarPanel() {
		this(1D);
	}
	
	public TileSolarPanel(double tier) {
		super("RTG", NuclearCraft.solarRF);
		this.tier = tier;
	}
	
	public void energy() {
		if (storage.getEnergyStored() == 0 && worldObj.canBlockSeeTheSky(xCoord, yCoord + 1, zCoord) && worldObj.getBlockLightValue(xCoord, yCoord + 1, zCoord) > 0) {
			storage.receiveEnergy((int) Math.ceil(tier*power*worldObj.getBlockLightValue(xCoord, yCoord + 1, zCoord)*worldObj.getBlockLightValue(xCoord, yCoord + 1, zCoord)/225), false);
		}
	}
}