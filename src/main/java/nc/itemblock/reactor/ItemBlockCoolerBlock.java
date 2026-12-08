package nc.itemblock.reactor;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockCoolerBlock extends ItemBlockNC {
	
	Block block;

	public ItemBlockCoolerBlock(Block b) {
		super(b, coolerInfo(b));
		block = b;
	}
	
	public static String[] coolerInfo(Block block) {
		String[] inf = {
			"Removes heat from Fission Reactors.",
			"Each block removes " + coolerHeat(block) + " H/t",
			"",
			extraInfo(block)[0],
			extraInfo(block)[1]
		};
		return inf;
	}
	
	public static int coolerHeat(Block block) {
		if (block == NCBlocks.coolerBlock) return NuclearCraft.standardCool;
		else if (block == NCBlocks.waterCoolerBlock) return NuclearCraft.waterCool;
		else if (block == NCBlocks.cryotheumCoolerBlock) return NuclearCraft.cryotheumCool;
		else if (block == NCBlocks.redstoneCoolerBlock) return NuclearCraft.redstoneCool;
		else if (block == NCBlocks.enderiumCoolerBlock) return NuclearCraft.enderiumCool;
		else if (block == NCBlocks.glowstoneCoolerBlock) return NuclearCraft.glowstoneCool;
		else if (block == NCBlocks.heliumCoolerBlock) return NuclearCraft.heliumCool;
		else if (block == NCBlocks.coolantCoolerBlock) return NuclearCraft.coolantCool;
		else if (block == NCBlocks.quartzCoolerBlock) return NuclearCraft.quartzCool;
		else if (block == NCBlocks.goldCoolerBlock) return NuclearCraft.goldCool;
		else if (block == NCBlocks.lapisCoolerBlock) return NuclearCraft.lapisCool;
		else if (block == NCBlocks.diamondCoolerBlock) return NuclearCraft.diamondCool;
		else if (block == NCBlocks.ironCoolerBlock) return NuclearCraft.ironCool;
		else if (block == NCBlocks.emeraldCoolerBlock) return NuclearCraft.emeraldCool;
		else if (block == NCBlocks.copperCoolerBlock) return NuclearCraft.copperCool;
		else if (block == NCBlocks.tinCoolerBlock) return NuclearCraft.tinCool;
		else if (block == NCBlocks.magnesiumCoolerBlock) return NuclearCraft.magnesiumCool;
		else return 0;
	}
	
	public static String[] extraInfo(Block block) {
		if (block == NCBlocks.coolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"another Standard Reactor Cooler."
		};
		else if (block == NCBlocks.waterCoolerBlock) return new String[] {
			"Doubly effective when adjacent to at",
			"least one Reactor Casing."
		};
		else if (block == NCBlocks.cryotheumCoolerBlock) return new String[] {
			"Doubly effective when not adjacent to",
			"any other Cryotheum Reactor Coolers."
		};
		else if (block == NCBlocks.redstoneCoolerBlock) return new String[] {
			"Doubly effective when adjacent to at",
			"least one Fuel Cell Compartment."
		};
		else if (block == NCBlocks.enderiumCoolerBlock) return new String[] {
			"Doubly effective when adjacent to at",
			"least one Graphite block."
		};
		else if (block == NCBlocks.glowstoneCoolerBlock) return new String[] {
			"Quadrupally effective when adjacent",
			"to Graphite blocks on all six sides."
		};
		else if (block == NCBlocks.heliumCoolerBlock) return new String[] {
			"Not affected by its position in the",
			"Fission Reactor's structure."
		};
		else if (block == NCBlocks.coolantCoolerBlock) return new String[] {
			"Doubly effective when adjacent to at",
			"least one Water Reactor Cooler."
		};
		else if (block == NCBlocks.quartzCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"at least one Quartz destination block."
		};
		else if (block == NCBlocks.goldCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"one Water and one Redstone Cooler."
		};
		else if (block == NCBlocks.lapisCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"a Reactor Cell and Reactor Casing."
		};
		else if (block == NCBlocks.diamondCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"one Water and one Quartz Cooler."
		};
		else if (block == NCBlocks.ironCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"at least one Gold Cooler."
		};
		else if (block == NCBlocks.emeraldCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"a Graphite Block and a Reactor Cell."
		};
		else if (block == NCBlocks.copperCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"at least one Glowstone Cooler."
		};
		else if (block == NCBlocks.tinCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"two Lapis Coolers along one axis."
		};
		else if (block == NCBlocks.magnesiumCoolerBlock) return new String[] {
			"Doubly effective when adjacent to",
			"a Casing and a Graphite Block."
		};
		else return new String[] {
				"",
				""
			};
	}
}
