package nc.multiblock.large;

import nc.block.NCBlocks;

/**
 * Регистрация описаний больших машин порта.
 *
 * Числа взяты из самих тайлов, чтобы описание и поведение не разъезжались:
 * дистиллер — 80 RF/т и 200 тиков, электролизёр — 120 RF/т и 160 тиков,
 * сборщик — 100 RF/т и 120 тиков. Жидкости есть только у дистиллера
 * (1 вход, 1 выход).
 */
public final class LargeMachineInit {

	private LargeMachineInit() {}

	public static void init() {
		LargeMachineRegistry.register(LargeMachine.builder("distiller")
			.casing(NCBlocks.distillerFrame, NCBlocks.distillerWall, NCBlocks.distillerGlass)
			.interiorPart(NCBlocks.distillerTray)
			.items(1, 2)
			.fluids(1, 1)
			.power(80, 200)
			.maxLength(16)
			.build());

		LargeMachineRegistry.register(LargeMachine.builder("electrolyser")
			.casing(NCBlocks.electrolyserFrame, NCBlocks.electrolyserWall, NCBlocks.electrolyserGlass)
			.interiorPart(NCBlocks.electrolyserElectrode)
			.items(1, 4)
			.fluids(0, 0)
			.power(120, 160)
			.maxLength(16)
			.build());

		LargeMachineRegistry.register(LargeMachine.builder("assembler")
			.casing(NCBlocks.assemblerMultiblockFrame, NCBlocks.assemblerMultiblockWall, NCBlocks.assemblerMultiblockGlass)
			.interiorPart(NCBlocks.assemblerMultiblockCore)
			.items(1, 2)
			.fluids(0, 0)
			.power(100, 120)
			.maxLength(16)
			.build());

		LargeMachineRegistry.register(LargeMachine.builder("infiltrator")
			.casing(NCBlocks.infiltratorFrame, NCBlocks.infiltratorWall, NCBlocks.infiltratorGlass)
			.interiorPart(NCBlocks.infiltratorPressureChamber)
			.items(2, 2)
			.fluids(1, 0)
			.power(320, 1600)
			.maxLength(16)
			.build());

		LargeMachineRegistry.register(LargeMachine.builder("decay_pool")
			.casing(NCBlocks.decayPoolMultiblockFrame, NCBlocks.decayPoolMultiblockWall, NCBlocks.decayPoolMultiblockGlass)
			.interiorPart(NCBlocks.decayPoolMultiblockCell)
			.items(1, 1)
			.fluids(0, 0)
			.power(0, 100)
			.maxLength(16)
			.build());
	}
}
