package nc.tile.generator;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.generator.BlockFissionReactorSteam;
import nc.handler.BombType;
import nc.handler.EntityBomb;
import nc.handler.NCExplosion;
import nc.util.NCDirty;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
public class TileFissionReactorSteam extends TileSteamProducer {
	
	private int tickCount = 0;
	/**
	 * Проверка структуры (полный обход всех блоков) — дорогая операция.
	 * Пока реактор собран и блоки рядом не менялись, обходим реже;
	 * при любом изменении блока рядом проверка запускается сразу (см. markStructureDirty).
	 */
	private boolean structureDirty = true;
	private int structureTicks = 0;
	
	/** Сообщает реактору, что рядом изменился блок: структуру нужно перепроверить. */
	public void markStructureDirty() {
		this.structureDirty = true;
	}

    public int complete;
    
    public int x0 = 0;
    public int y0 = 0;
    public int z0 = 0;
    public int x1 = 0;
    public int y1 = 0;
    public int z1 = 0;
    public int lx = 0;
    public int ly = 0;
    public int lz = 0;
    
    public int off = 0;
    
    public int S;
    public int H;
    public int MinusH;
    public int SReal;
    public int HReal;
    public int HCooling;
    public double steam;
    public int FReal;
    public int fueltime;
	public int fueltype;
	public int heat;
	/** Авария уже случилась: взрыв и загрязнение не повторяются. */
	public boolean meltedDown;
	public int efficiency;
	public int numberOfCells;
    private static double sMult = 0.75*NuclearCraft.fissionSteam; // 2 RF per mB
    public String typeoffuel = StatCollector.translateToLocal("gui.noFuel");
    public int MBNumber;
    public String problem = StatCollector.translateToLocal("gui.casingIncomplete");

    public TileFissionReactorSteam() {
		super("fissionSteam", 100000, 2);
	}
    
    public static String[] cellTypes = {
		"LEU235Cell", "HEU235Cell",
		"LEP239Cell", "HEP239Cell",
		"MOX239Cell",
		"TBUCell",
		"LEU233Cell", "HEU233Cell",
		"LEP241Cell", "HEP241Cell",
		"MOX241Cell",
		
		"LEU235CellOxide", "HEU235CellOxide",
		"LEP239CellOxide", "HEP239CellOxide",
		"LEU233CellOxide", "HEU233CellOxide",
		"LEP241CellOxide", "HEP241CellOxide",
		
		"LEN236Cell", "HEN236Cell",
		"LEA242Cell", "HEA242Cell",
		"LEC243Cell", "HEC243Cell",
		"LEC245Cell", "HEC245Cell",
		"LEC247Cell", "HEC247Cell",
		
		"LEN236CellOxide", "HEN236CellOxide",
		"LEA242CellOxide", "HEA242CellOxide",
		"LEC243CellOxide", "HEC243CellOxide",
		"LEC245CellOxide", "HEC245CellOxide",
		"LEC247CellOxide", "HEC247CellOxide",
		"TBUCellOxide"
	};
    
    public static String[] fuelTypes = {
		"LEU", "HEU",
		"LEP", "HEP",
		"MOX",
		"TBU",
		"LEU", "HEU",
		"LEP", "HEP",
		"MOX",
		
		"LEU-Ox", "HEU-Ox",
		"LEP-Ox", "HEP-Ox",
		"LEU-Ox", "HEU-Ox",
		"LEP-Ox", "HEP-Ox",
		
		"LEN", "HEN",
		"LEA", "HEA",
		"LEC", "HEC",
		"LEC", "HEC",
		"LEC", "HEC",
		
		"LEN-Ox", "HEN-Ox",
		"LEA-Ox", "HEA-Ox",
		"LEC-Ox", "HEC-Ox",
		"LEC-Ox", "HEC-Ox",
		"LEC-Ox", "HEC-Ox",
		"TBU-Ox"
	};

    /** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
    private long[] dirtyState;
    
    public void updateEntity() {
    	super.updateEntity();
    	checkStructure();
    	if(!worldObj.isRemote) {
        	product();
    		fuel();
    		steam();
    		overheat();
    	}
    	typeoffuelx();
    	if (flag != flag1) {
        	flag1 = flag;
        	BlockFissionReactorSteam.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
        }
        // Только при реальном изменении данных: иначе чанк грязный каждый тик
        dirtyState = NCDirty.update(this, dirtyState, heat, fueltime, flag ? 1 : 0);
        if (fueltime < 0) fueltime = 0;
    }
    
    public void overheat() {
    		if (heat >= 1000000 && meltedDown) return;
		if (heat >= 1000000) {
			meltedDown = true;
        	
    		if (NuclearCraft.nuclearMeltdowns) {
    			if (getBlockMetadata() == 4) NCExplosion.createExplosion(new EntityBomb(worldObj).setType(BombType.BOMB_STANDARD), worldObj, xCoord+((x0 + x1)/2), yCoord+((y0 + y1)/2), zCoord+((z0 + z1)/2), 0.01F*(lx + ly + lz)*NuclearCraft.explosionRadius, 0.01F*(lx + ly + lz)*NuclearCraft.explosionRadius, nc.util.NCExplosionConfig.reactorCanGrief());
            	else if (getBlockMetadata() == 2) NCExplosion.createExplosion(new EntityBomb(worldObj).setType(BombType.BOMB_STANDARD), worldObj, xCoord-((z0 + z1)/2), yCoord+((y0 + y1)/2), zCoord+((x0 + x1)/2), 0.01F*(lx + ly + lz)*NuclearCraft.explosionRadius, 0.01F*(lx + ly + lz)*NuclearCraft.explosionRadius, nc.util.NCExplosionConfig.reactorCanGrief());
            	else if (getBlockMetadata() == 5) NCExplosion.createExplosion(new EntityBomb(worldObj).setType(BombType.BOMB_STANDARD), worldObj, xCoord-((x0 + x1)/2), yCoord+((y0 + y1)/2), zCoord-((z0 + z1)/2), 0.01F*(lx + ly + lz)*NuclearCraft.explosionRadius, 0.01F*(lx + ly + lz)*NuclearCraft.explosionRadius, nc.util.NCExplosionConfig.reactorCanGrief());
            	else if (getBlockMetadata() == 3) NCExplosion.createExplosion(new EntityBomb(worldObj).setType(BombType.BOMB_STANDARD), worldObj, xCoord+((z0 + z1)/2), yCoord+((y0 + y1)/2), zCoord-((x0 + x1)/2), 0.01F*(lx + ly + lz)*NuclearCraft.explosionRadius, 0.01F*(lx + ly + lz)*NuclearCraft.explosionRadius, nc.util.NCExplosionConfig.reactorCanGrief());
			// Leave corium at the centre of the steam reactor's meltdown too.
			int localCenterX = (x0 + x1) / 2;
			int localCenterY = (y0 + y1) / 2;
			int localCenterZ = (z0 + z1) / 2;
			int centerX = xCoord, centerZ = zCoord;
			int orientation = getBlockMetadata();
			if (orientation == 4) { centerX += localCenterX; centerZ += localCenterZ; }
			else if (orientation == 2) { centerX -= localCenterZ; centerZ += localCenterX; }
			else if (orientation == 5) { centerX -= localCenterX; centerZ -= localCenterZ; }
			else if (orientation == 3) { centerX += localCenterZ; centerZ -= localCenterX; }
			if (NCBlocks.blockCorium != null && orientation >= 2 && orientation <= 5) {
				worldObj.setBlock(centerX, yCoord + localCenterY, centerZ, NCBlocks.blockCorium, 0, 3);
			}
			worldObj.setBlockToAir(xCoord, yCoord, zCoord);
    		// Авария оставляет радиоактивное пятно: фон спадает постепенно.
    		if (NuclearCraft.radiationEnabled) {
    			nc.radiation.RadiationWorldDataHolder.get(worldObj).add(
    				xCoord >> 4, zCoord >> 4, NuclearCraft.radiationMeltdownContamination);
    		}
    		} else heat = 1000000;
    	}
    }
    
    public void typeoffuelx() {
    	for (int i = 0; i < fuelTypes.length; i ++) {
    		if (fueltype == i + 1) {
    			typeoffuel = StatCollector.translateToLocal("gui." + fuelTypes[i]);
    			return;
    		}
    	}
    	typeoffuel = StatCollector.translateToLocal("gui.noFuel");
    }

    private void steam() {
    	double steamThisTick = 0;
    	double fuelThisTick = 0;
    	double heatThisTick = 0;
    	double coolerHeatThisTick = 0;
    	double fakeSteamThisTick = 0;
    	double fakeHeatThisTick = 0;
    	double numberOfCells = 0;
    	double extraCells = 0;
    	double adj1 = 0;
    	double adj2 = 0;
    	double adj3 = 0;
    	double adj4 = 0;
    	double adj5 = 0;
    	double adj6 = 0;
    	double baseSteam = 0;
    	double baseFuel = 0;
    	double baseHeat = 0;
    	
    	if (doesFuelMatchDepleted() && worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord) && fueltime > 0 && fueltype != 0 && complete == 1) {
    		off = 0;
    		flag = true;
    	} else if (doesFuelMatchDepleted() && !worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord) && fueltime > 0 && fueltype != 0 && complete == 1) {
    		off = 1;
    		flag = false;
    	} else {
    		off = 0;
    		flag = false;
    	}

    	if (tickCount >= NuclearCraft.fissionUpdateRate) {
	    	if (complete == 1) {
	        	for (int z = z0 + 1; z <= z1 - 1; z++) {
	        		for (int x = x0 + 1; x <= x1 - 1; x++) {
	        			for (int y = y0 + 1; y <= y1 - 1; y++) {
	        				if (find(NCBlocks.cellBlock, x, y, z)) {
	        					extraCells = 0;
	        					if (find(NCBlocks.cellBlock, x + 1, y, z) || (isModerator(x + 1, y, z) && find(NCBlocks.cellBlock, x + 2, y, z))) extraCells += 1;
								if (find(NCBlocks.cellBlock, x - 1, y, z) || (isModerator(x - 1, y, z) && find(NCBlocks.cellBlock, x - 2, y, z))) extraCells += 1;
								if (find(NCBlocks.cellBlock, x, y + 1, z) || (isModerator(x, y + 1, z) && find(NCBlocks.cellBlock, x, y + 2, z))) extraCells += 1;
								if (find(NCBlocks.cellBlock, x, y - 1, z) || (isModerator(x, y - 1, z) && find(NCBlocks.cellBlock, x, y - 2, z))) extraCells += 1;
								if (find(NCBlocks.cellBlock, x, y, z + 1) || (isModerator(x, y, z + 1) && find(NCBlocks.cellBlock, x, y, z + 2))) extraCells += 1;
								if (find(NCBlocks.cellBlock, x, y, z - 1) || (isModerator(x, y, z - 1) && find(NCBlocks.cellBlock, x, y, z - 2))) extraCells += 1;
	        					
	        					if (extraCells == 0) numberOfCells += 1;
	        					else if (extraCells == 1) adj1 += 1;
	        					else if (extraCells == 2) adj2 += 1;
	        					else if (extraCells == 3) adj3 += 1;
	        					else if (extraCells == 4) adj4 += 1;
	        					else if (extraCells == 5) adj5 += 1;
	        					else if (extraCells == 6) adj6 += 1;
	        				}
	        			}
	        		}
	        	}
	        }
	    	
	        if (doesFuelMatchDepleted() && worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord) && fueltime > 0 && fueltype != 0 && complete == 1) {
	        	
	        	flag = true;
	        	off = 0;
	        	
	        	// Параметры топлива — общая таблица для обоих реакторов
	        	baseSteam = ReactorFuels.rf(fueltype);
	        	baseFuel = ReactorFuels.fuelAmount(fueltype);
	        	baseHeat = ReactorFuels.heat(fueltype);
	        	
	        	fakeSteamThisTick += baseSteam*(10000*sMult + heat)*(numberOfCells + 2*adj1 + 3*adj2 + 4*adj3 + 5*adj4 + 6*adj5 + 7*adj6) /* *Math.cbrt((lx - 2)*(ly - 2)*(lz - 2))*/ /1000000;
	    		fakeHeatThisTick += baseHeat*(NuclearCraft.fissionHeat/100)*(numberOfCells + 3*adj1 + 6*adj2 + 10*adj3 + 15*adj4 + 21*adj5 + 28*adj6);
	        	
	    		for (int z = z0 + 1; z <= z1 - 1; z++) {
	        		for (int x = x0 + 1; x <= x1 - 1; x++) {
	        			for (int y = y0 + 1; y <= y1 - 1; y++) {
	        				if (isModerator(x, y, z)) {
		        				fakeHeatThisTick += (NuclearCraft.fissionHeat/100)*baseSteam*(numberOfCells + adj1 + adj2 + adj3 + adj4 + adj5 + adj6)/5;
		        				if (surroundOr(NCBlocks.cellBlock, x, y, z)) fakeSteamThisTick += (10000*sMult + heat)*baseSteam*(numberOfCells + adj1 + adj2 + adj3 + adj4 + adj5 + adj6)/10000000;
	        				}
	        			}
	        		}
	        	}
	        	flag = false;
	        } else {
	        	flag = false;
	        	off = 0;
	        }
	          	
	        if (complete == 1) {
	        	for (int z = z0 + 1; z <= z1 - 1; z++) {
	        		for (int x = x0 + 1; x <= x1 - 1; x++) {
	        			for (int y = y0 + 1; y <= y1 - 1; y++) {
	        				if(find(NCBlocks.coolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.standardCool;
	        					if (surroundOr(NCBlocks.coolerBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.standardCool;
	        				}
	        				if(find(NCBlocks.waterCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.waterCool;
	        					if (surroundOr(NCBlocks.reactorBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.waterCool;
	        				}
	        				if(find(NCBlocks.cryotheumCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.cryotheumCool;
	        					if (surroundNAnd(NCBlocks.cryotheumCoolerBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.cryotheumCool;
	        				}
	        				if(find(NCBlocks.redstoneCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.redstoneCool;
	        					if (surroundOr(NCBlocks.cellBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.redstoneCool;
	        				}
	        				if(find(NCBlocks.enderiumCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.enderiumCool;
	        					if (surroundOrModerator(x, y, z)) coolerHeatThisTick -= NuclearCraft.enderiumCool;
	        				}
	        				if(find(NCBlocks.glowstoneCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.glowstoneCool;
	        					if (surroundAndModerator(x, y, z)) coolerHeatThisTick -= 3*NuclearCraft.glowstoneCool;
	        				}
	        				if(find(NCBlocks.heliumCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.heliumCool;
	        				}
	        				if(find(NCBlocks.coolantCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.coolantCool;
	        					if (surroundOr(NCBlocks.waterCoolerBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.coolantCool;
	        				}
	        				if(find(NCBlocks.quartzCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.quartzCool;
	        					if (surroundOrModerator(x, y, z)) coolerHeatThisTick -= NuclearCraft.quartzCool;
	        				}
	        				if(find(NCBlocks.goldCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.goldCool;
	        					if (surroundOr(NCBlocks.waterCoolerBlock, x, y, z) && surroundOr(NCBlocks.redstoneCoolerBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.goldCool;
	        				}
	        				if(find(NCBlocks.lapisCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.lapisCool;
	        					if (surroundOr(NCBlocks.cellBlock, x, y, z) && surroundOr(NCBlocks.reactorBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.lapisCool;
	        				}
	        				if(find(NCBlocks.diamondCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.diamondCool;
	        					if (surroundOr(NCBlocks.waterCoolerBlock, x, y, z) && surroundOr(NCBlocks.quartzCoolerBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.diamondCool;
	        				}
	        				if(find(NCBlocks.ironCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.ironCool;
	        					if (surroundOr(NCBlocks.goldCoolerBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.ironCool;
	        				}
	        				if(find(NCBlocks.emeraldCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.emeraldCool;
	        					if (surroundOrModerator(x, y, z) && surroundOr(NCBlocks.cellBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.emeraldCool;
	        				}
	        				if(find(NCBlocks.copperCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.copperCool;
	        					if (surroundOr(NCBlocks.glowstoneCoolerBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.copperCool;
	        				}
	        				if(find(NCBlocks.tinCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.tinCool;
	        					if (between(NCBlocks.lapisCoolerBlock, x, y, z)) coolerHeatThisTick -= NuclearCraft.tinCool;
	        				}
	        				if(find(NCBlocks.magnesiumCoolerBlock, x, y, z)) {
	        					coolerHeatThisTick -= NuclearCraft.magnesiumCool;
	        					if (surroundOr(NCBlocks.reactorBlock, x, y, z) && surroundOrModerator(x, y, z)) coolerHeatThisTick -= NuclearCraft.magnesiumCool;
	        				}
	        				if(find(Blocks.water, x, y, z)) coolerHeatThisTick -= 1;
	        			}
	        		}
	        	}
	        	if (lx - 2 + ly - 2 + lz - 2 <= 3) coolerHeatThisTick -= NuclearCraft.baseHeatTBU;
	        }
	        S = (int) (steamThisTick + fakeSteamThisTick);
	        SReal = (int) steamThisTick;
	        
	        FReal = (int) fuelThisTick;
	        
	        H = (int) (heatThisTick + fakeHeatThisTick + coolerHeatThisTick);
	        MinusH = -H;
	        HReal = (int) (heatThisTick  + coolerHeatThisTick);
	        HCooling = (int) coolerHeatThisTick;
	        
	        if (complete == 1) efficiency = (int) (100*(steamThisTick + fakeSteamThisTick)/(baseSteam*(sMult/100)*(numberOfCells + adj1 + adj2 + adj3 + adj4 + adj5 + adj6) /* *Math.cbrt((lx - 2)*(ly - 2)*(lz - 2)) */ )); else efficiency = 0;
	        
	        if (complete == 1) this.numberOfCells = (int) ((numberOfCells + adj1 + adj2 + adj3 + adj4 + adj5 + adj6)); else this.numberOfCells = 0;
	        
	        tickCount = 0;
		} else tickCount ++;
    	
    	if (SReal <= 0) flag = false;
        
        if (off == 0 && flag) {
        	if (steam <= 1000000000) steam += SReal;
	        if ((int) SReal < 200) {
	        	if (tank.getFluidAmount() != 0) if (tank.getFluid().getFluid() != NuclearCraft.steam) tank.drain(100000, true);
	        	if (steam >= 200) {
	        		tank.fill(new FluidStack(NuclearCraft.steam, 200), true);
	        		steam -= 200;
	        	}
	        } else if ((int) SReal < 40000) {
	        	if (tank.getFluidAmount() != 0) if (tank.getFluid().getFluid() != NuclearCraft.denseSteam) tank.drain(100000, true);
	        	if (steam >= 40000) {
	        		tank.fill(new FluidStack(NuclearCraft.denseSteam, 40), true);
	        		steam -= 40000;
	        	}
	        } else {
	        	if (tank.getFluidAmount() != 0) if (tank.getFluid().getFluid() != NuclearCraft.superdenseSteam) tank.drain(100000, true);
	        	for (int i = 0; i < 100; i++) {
		        	if (steam >= 1000000) {
		        		tank.fill(new FluidStack(NuclearCraft.superdenseSteam, 1), true);
		        		steam -= 1000000;
		        	} else break;
	        	}
	        }
        }
        
        if (off == 0 && flag) fueltime -= FReal;
        
        if (off == 0 && flag) {
        	if (heat + (int) HReal >= 0) {
        		heat += (int) HReal;
        	} else {
        		heat = 0;
        	}
        } else if (off == 1 && !flag) {
        	if (heat + (int) HCooling >= 0) {
        		heat += (int) HCooling;
        	} else {
        		heat = 0;
        	}
        }
        
        if (fueltime < 0) fueltime = 0;	
        if (fueltime == 0) S = 0;
	}
    
    public boolean findBasic(Block block, int x, int y, int z) {
    	return find(block, x, y, z);
    }
    
    public boolean nextToZMinus(Block block, int x, int y, int z) {
    	return findBasic(block, x, y, z - 1);
    }
    
    public boolean between(Block block, int x, int y, int z) {
		return ((findBasic(block, x + 1, y, z) && findBasic(block, x - 1, y, z)) || (findBasic(block, x, y + 1, z) && findBasic(block, x, y - 1, z)) || (findBasic(block, x, y, z + 1) && findBasic(block, x, y, z - 1)));
	}
    
	// --- модераторы реактора ---
	//
	// В 2.19d модератор — не отдельный блок, а свойство материала: подходит
	// любой блок, который в таблице значится модератором. У нас пока два
	// таких материала — графит и бериллий: в конструкции реактора они
	// взаимозаменяемы, разница только в подсказке блока.

	/** Блок с нужными метаданными в координатах конструкции (с учётом поворота). */
	private boolean findMeta(Block block, int meta, int x, int y, int z) {
		int yc = yCoord + y;
		int wx, wz;
		if (getBlockMetadata() == 4) { wx = xCoord + x; wz = zCoord + z; }
		else if (getBlockMetadata() == 2) { wx = xCoord - z; wz = zCoord + x; }
		else if (getBlockMetadata() == 5) { wx = xCoord - x; wz = zCoord - z; }
		else if (getBlockMetadata() == 3) { wx = xCoord + z; wz = zCoord - x; }
		else return false;
		return worldObj.getBlock(wx, yc, wz) == block && worldObj.getBlockMetadata(wx, yc, wz) == meta;
	}

	/** Блок-модератор по координатам конструкции. */
	private boolean isModerator(int x, int y, int z) {
		return find(NCBlocks.graphiteBlock, x, y, z) || findMeta(NCBlocks.blockBlock, 11, x, y, z)
			|| find(NCBlocks.heavyWaterModerator, x, y, z);
	}

	/** Рядом есть хотя бы один модератор. */
	public boolean surroundOrModerator(int x, int y, int z) {
		return (isModerator(x + 1, y, z) || isModerator(x - 1, y, z) || isModerator(x, y + 1, z)
			|| isModerator(x, y - 1, z) || isModerator(x, y, z + 1) || isModerator(x, y, z - 1));
	}

	/** Модераторы со всех шести сторон. */
	public boolean surroundAndModerator(int x, int y, int z) {
		return (isModerator(x + 1, y, z) && isModerator(x - 1, y, z) && isModerator(x, y + 1, z)
			&& isModerator(x, y - 1, z) && isModerator(x, y, z + 1) && isModerator(x, y, z - 1));
	}

    public boolean surroundOr(Block block, int x, int y, int z) {
    	return (findBasic(block, x + 1, y, z) || findBasic(block, x - 1, y, z) || findBasic(block, x, y + 1, z) || findBasic(block, x, y - 1, z) || findBasic(block, x, y, z + 1) || findBasic(block, x, y, z - 1));
    }
    
    public boolean surroundOr(Block block, Block block2, int x, int y, int z) {
    	return ((findBasic(block, x + 1, y, z) && findBasic(block2, x + 2, y, z)) || (findBasic(block, x - 1, y, z) && findBasic(block2, x - 2, y, z)) || (findBasic(block, x, y + 1, z) && findBasic(block2, x, y + 2, z)) || (findBasic(block, x, y - 1, z) && findBasic(block2, x, y - 2, z)) || (findBasic(block, x, y, z + 1) && findBasic(block2, x, y, z + 2)) || (findBasic(block, x, y, z - 1) && findBasic(block2, x, y, z - 2)));
    }
    
    public boolean surroundAnd(Block block, int x, int y, int z) {
    	return (findBasic(block, x + 1, y, z) && findBasic(block, x - 1, y, z) && findBasic(block, x, y + 1, z) && findBasic(block, x, y - 1, z) && findBasic(block, x, y, z + 1) && findBasic(block, x, y, z - 1));
    }
    
    public boolean surroundNAnd(Block block, int x, int y, int z) {
    	return (!findBasic(block, x + 1, y, z) && !findBasic(block, x - 1, y, z) && !findBasic(block, x, y + 1, z) && !findBasic(block, x, y - 1, z) && !findBasic(block, x, y, z + 1) && !findBasic(block, x, y, z - 1));
    }

	public boolean multiblockstring() {
    	if (complete == 1) {
    		return true;
    	} return false;
	}

	private boolean doesFuelMatchDepleted() {
		if (slots[0] == null) return true;
		if (slots[1] != null) {
			int type = TileFissionReactorSteam.setfueltype(slots[0]);
			if (OreDictionary.getOreIDs(slots[1]).length == 0 || OreDictionary.getOreIDs(slots[1]) == null) for (int id : OreDictionary.getOreIDs(slots[1])) {
				if (OreDictionary.getOres("d" + cellTypes[type - 1]).get(0).getItem() == OreDictionary.getOres(OreDictionary.getOreName(id)).get(0).getItem() && OreDictionary.getOres("d" + cellTypes[type - 1]).get(0).getItemDamage() == OreDictionary.getOres(OreDictionary.getOreName(id)).get(0).getItemDamage() && slots[1].stackSize < 64) {
					return true;
				}
			}
			return false;
		}
		return true;
	}

	private void fuel() {
		ItemStack fuel = getStackInSlot(0);
		if (fuel != null && doesFuelMatchDepleted() && isFuel(fuel) && fueltime == 0 && fueltype == 0) {
			fueltime += fuelValue(fuel);
			fueltype = TileFissionReactorSteam.setfueltype(fuel);
			slots[0].stackSize--;

			if (slots[0].stackSize <= 0) {
				slots[0] = null;
			}
			off = 1;
		}
	}
    
	private void product() {
		if (slots[1] == null && fueltime <= 0 && fueltype != 0) {
			for (int i = 0; i < cellTypes.length; i ++) {
				if (fueltype == i + 1) {
					slots[1] = new ItemStack(OreDictionary.getOres("d" + cellTypes[i]).get(0).getItem(), 1, OreDictionary.getOres("d" + cellTypes[i]).get(0).getItemDamage());
					fueltype = 0;
				}
			}
			fueltime = 0;
		} else if (slots[1] != null && fueltime <= 0 && fueltype != 0) {
			for (int i = 0; i < cellTypes.length; i ++) {
				for (int id : OreDictionary.getOreIDs(slots[1])) {
					if (OreDictionary.getOres("d" + cellTypes[i]).get(0).getItem() == OreDictionary.getOres(OreDictionary.getOreName(id)).get(0).getItem() && OreDictionary.getOres("d" + cellTypes[i]).get(0).getItemDamage() == OreDictionary.getOres(OreDictionary.getOreName(id)).get(0).getItemDamage() && slots[1].stackSize < 64) {
						if (fueltype == i + 1) {
							slots[1].stackSize++;
							fueltype = 0;
						}
					}
				}
			}
			fueltime = 0;
		}
	}
    
    public static boolean isFuel(ItemStack stack) {
        return fuelValue(stack) > 0 && setfueltype(stack) != 0;
    }
	
	public static int fuelValue(ItemStack stack) {
		if (stack == null) return 0; else {
			for (int i = 0; i < cellTypes.length; i ++) {
				for (int id : OreDictionary.getOreIDs(stack)) {
					if(OreDictionary.getOreID(cellTypes[i]) == id) return 10000000;
				}
			}
			return 0;
		}
	}
	
	public static int setfueltype(ItemStack stack) {
		if (stack == null) return 0; else {
			for (int i = 0; i < cellTypes.length; i ++) {
				for (int id : OreDictionary.getOreIDs(stack)) {
					if(OreDictionary.getOreID(cellTypes[i]) == id) return i + 1;
				}
			}
			return 0;
		}
	}

    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        typeoffuel = nbt.getString("Typeoffuel");
        problem = nbt.getString("problem");
        fueltime = nbt.getInteger("Fueltime");
        fueltype = nbt.getInteger("Fueltype");
        
        x0 = nbt.getInteger("x0");
        y0 = nbt.getInteger("y0");
        z0 = nbt.getInteger("z0");
        x1 = nbt.getInteger("x1");
        y1 = nbt.getInteger("y1");
        z1 = nbt.getInteger("z1");
        lx = nbt.getInteger("lx");
        ly = nbt.getInteger("ly");
        lz = nbt.getInteger("lz");
        
        S = nbt.getInteger("S");
        H = nbt.getInteger("H");
        MinusH = nbt.getInteger("MinusH");
        off = nbt.getInteger("off");
        MBNumber = nbt.getInteger("MBN");
        heat = nbt.getInteger("Heat");
        efficiency = nbt.getInteger("efficiency");
        numberOfCells = nbt.getInteger("numberOfCells");
        SReal = nbt.getInteger("SReal");
        HReal = nbt.getInteger("HReal");
        steam = nbt.getDouble("steam");
        HCooling = nbt.getInteger("HCooling");
        FReal = nbt.getInteger("FReal");
        complete = nbt.getInteger("complete");
    }

    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("Fueltime", fueltime);
        nbt.setInteger("Fueltype", fueltype);
        
        nbt.setInteger("x0", x0);
        nbt.setInteger("y0", y0);
        nbt.setInteger("z0", z0);
        nbt.setInteger("x1", x1);
        nbt.setInteger("y1", y1);
        nbt.setInteger("z1", z1);
        nbt.setInteger("lx", lx);
        nbt.setInteger("ly", ly);
        nbt.setInteger("lz", lz);
        
        nbt.setInteger("S", S);
        nbt.setInteger("H", H);
        nbt.setInteger("MinusH", MinusH);
        nbt.setInteger("off", off);
        nbt.setInteger("MBN", MBNumber);
        nbt.setInteger("Heat", heat);
        nbt.setInteger("efficiency", efficiency);
        nbt.setInteger("numberOfCells", numberOfCells);
        nbt.setString("Typeoffuel", typeoffuel);
        nbt.setString("problem", problem);
        nbt.setInteger("SReal", SReal);
        nbt.setInteger("HReal", HReal);
        nbt.setDouble("steam", steam);
        nbt.setInteger("HCooling", HCooling);
        nbt.setInteger("FReal", FReal);
        nbt.setInteger("complete", complete);
    }

    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot == 0) return isFuel(stack);
        else return false;
    }

    public boolean canExtractItem(int slot, ItemStack stack, int slots) {
        return slot == 1;
    }
	private boolean find(Block block, int x, int y, int z) {
		int xc = xCoord;
		int yc = yCoord + y;
		int zc = zCoord;
		
		if (getBlockMetadata() == 4) return (worldObj.getBlock(xc+x, yc, zc+z) == block);
		else if (getBlockMetadata() == 2) return (worldObj.getBlock(xc-z, yc, zc+x) == block);
		else if (getBlockMetadata() == 5) return (worldObj.getBlock(xc-x, yc, zc-z) == block);
		else if (getBlockMetadata() == 3) return (worldObj.getBlock(xc+z, yc, zc-x) == block);
		else return false;
	}
	
	private boolean find(Block block, Block block2, Block block3, Block block4, int x, int y, int z) {
		int xc = xCoord;
		int yc = yCoord + y;
		int zc = zCoord;
		
		if (getBlockMetadata() == 4) return (worldObj.getBlock(xc+x, yc, zc+z) == block || worldObj.getBlock(xc+x, yc, zc+z) == block2 || worldObj.getBlock(xc+x, yc, zc+z) == block3 || worldObj.getBlock(xc+x, yc, zc+z) == block4);
		else if (getBlockMetadata() == 2) return (worldObj.getBlock(xc-z, yc, zc+x) == block || worldObj.getBlock(xc-z, yc, zc+x) == block2 || worldObj.getBlock(xc-z, yc, zc+x) == block3 || worldObj.getBlock(xc-z, yc, zc+x) == block4);
		else if (getBlockMetadata() == 5) return (worldObj.getBlock(xc-x, yc, zc-z) == block || worldObj.getBlock(xc-x, yc, zc-z) == block2 || worldObj.getBlock(xc-x, yc, zc-z) == block3 || worldObj.getBlock(xc-x, yc, zc-z) == block4);
		else if (getBlockMetadata() == 3) return (worldObj.getBlock(xc+z, yc, zc-x) == block || worldObj.getBlock(xc+z, yc, zc-x) == block2 || worldObj.getBlock(xc+z, yc, zc-x) == block3 || worldObj.getBlock(xc+z, yc, zc-x) == block4);
		else return false;
	}
	
	private boolean find(Block block, Block block2, Block block3, Block block4, Block block5, int x, int y, int z) {
		int xc = xCoord;
		int yc = yCoord + y;
		int zc = zCoord;
		
		if (getBlockMetadata() == 4) return (worldObj.getBlock(xc+x, yc, zc+z) == block || worldObj.getBlock(xc+x, yc, zc+z) == block2 || worldObj.getBlock(xc+x, yc, zc+z) == block3 || worldObj.getBlock(xc+x, yc, zc+z) == block4 || worldObj.getBlock(xc+x, yc, zc+z) == block5);
		else if (getBlockMetadata() == 2) return (worldObj.getBlock(xc-z, yc, zc+x) == block || worldObj.getBlock(xc-z, yc, zc+x) == block2 || worldObj.getBlock(xc-z, yc, zc+x) == block3 || worldObj.getBlock(xc-z, yc, zc+x) == block4 || worldObj.getBlock(xc-z, yc, zc+x) == block5);
		else if (getBlockMetadata() == 5) return (worldObj.getBlock(xc-x, yc, zc-z) == block || worldObj.getBlock(xc-x, yc, zc-z) == block2 || worldObj.getBlock(xc-x, yc, zc-z) == block3 || worldObj.getBlock(xc-x, yc, zc-z) == block4 || worldObj.getBlock(xc-x, yc, zc-z) == block5);
		else if (getBlockMetadata() == 3) return (worldObj.getBlock(xc+z, yc, zc-x) == block || worldObj.getBlock(xc+z, yc, zc-x) == block2 || worldObj.getBlock(xc+z, yc, zc-x) == block3 || worldObj.getBlock(xc+z, yc, zc-x) == block4 || worldObj.getBlock(xc+z, yc, zc-x) == block5);
		else return false;
	}

	/** Общая проверка структуры мультиблока (см. {@link ReactorStructure}). */
	private boolean checkStructure() {
		// Полный обход дорогой: пока рядом ничего не менялось, проверяем редко,
		// после изменения блока — сразу (см. markStructureDirty).
		if (tickCount >= NuclearCraft.fissionUpdateRate && (structureDirty || structureTicks++ >= NuclearCraft.fissionUpdateRate * 10)) {
			structureDirty = false;
			structureTicks = 0;
			return ReactorStructure.checkStructure(structureHost);
		}
		return complete == 1;
	}
	
	private final ReactorStructure.Host structureHost = new ReactorStructure.Host() {
		public net.minecraft.world.World world() { return worldObj; }
		public int meta() { return getBlockMetadata(); }
		public int xCoord() { return TileFissionReactorSteam.this.xCoord; }
		public int yCoord() { return TileFissionReactorSteam.this.yCoord; }
		public int zCoord() { return TileFissionReactorSteam.this.zCoord; }
		public net.minecraft.block.Block casing() { return NCBlocks.reactorBlock; }
		public net.minecraft.block.Block[] controllerBlocks() {
			return new net.minecraft.block.Block[] {NCBlocks.fissionReactorGraphiteIdle, NCBlocks.fissionReactorGraphiteActive, NCBlocks.fissionReactorSteamIdle, NCBlocks.fissionReactorSteamActive};
		}
		public void setBounds(int x0, int y0, int z0, int x1, int y1, int z1) {
			TileFissionReactorSteam.this.x0 = x0; TileFissionReactorSteam.this.y0 = y0; TileFissionReactorSteam.this.z0 = z0;
			TileFissionReactorSteam.this.x1 = x1; TileFissionReactorSteam.this.y1 = y1; TileFissionReactorSteam.this.z1 = z1;
			TileFissionReactorSteam.this.lx = x1 + 1 - x0; TileFissionReactorSteam.this.ly = y1 + 1 - y0; TileFissionReactorSteam.this.lz = z1 + 1 - z0;
		}
		public void setProblem(String key) { TileFissionReactorSteam.this.problem = StatCollector.translateToLocal(key); }
		public void setComplete(int complete) { TileFissionReactorSteam.this.complete = complete; }
		public int complete() { return TileFissionReactorSteam.this.complete; }
	};
}
