package nc.multiblock.large;

import net.minecraft.block.Block;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Описание большой машины (Large Machine) из 2.19d.
 *
 * В апстриме «большая машина» — это не отдельный тайл, а общий набор правил:
 * набор блоков корпуса, порты и логика обработки. Шасси {@code Machine}
 * собирает корпус, а {@code MachineLogic} отвечает за рецепты.
 *
 * В порте нет системы портов и сетевых пакетов мультиблоков, поэтому здесь
 * взята только декларативная часть: какие блоки годятся в корпус, какой
 * предметный и жидкостный размер у машины, сколько энергии она тратит на
 * тик. Всё остальное (проверка формы, тайл, рецепты) уже есть в порте и
 * переиспользуется.
 *
 * Такой класс удобен тем, что новую большую машину можно описать одной
 * константой, а не копировать тайл: дистиллер, электролизёр и сборщик
 * отличаются только этими числами и набором блоков.
 */
public final class LargeMachine {

	/** Идентификатор машины: совпадает с именем рецептов в апстриме. */
	public final String id;
	/** Блоки оболочки: рама, стена, стекло. */
	public final Block[] casing;
	/** Специальный блок внутри полости (тарелки, электроды, ядра) или null. */
	public final Block interiorPart;
	/** Сколько предметов на входе и выходе. */
	public final int itemInputSize;
	public final int itemOutputSize;
	/** Сколько жидкостей на входе и выходе (0 — жидкостей нет). */
	public final int fluidInputSize;
	public final int fluidOutputSize;
	/** Рабочая мощность: энергия за тик и базовое время операции. */
	public final int powerPerTick;
	public final int baseProcessTime;
	/** Максимальное ребро корпуса. */
	public final int maxLength;

	private LargeMachine(Builder builder) {
		this.id = builder.id;
		this.casing = builder.casing;
		this.interiorPart = builder.interiorPart;
		this.itemInputSize = builder.itemInputSize;
		this.itemOutputSize = builder.itemOutputSize;
		this.fluidInputSize = builder.fluidInputSize;
		this.fluidOutputSize = builder.fluidOutputSize;
		this.powerPerTick = builder.powerPerTick;
		this.baseProcessTime = builder.baseProcessTime;
		this.maxLength = builder.maxLength;
	}

	public static Builder builder(String id) {
		return new Builder(id);
	}

	/** Есть ли у машины жидкости. */
	public boolean hasFluids() {
		return fluidInputSize > 0 || fluidOutputSize > 0;
	}

	/** Строка для лога и подсказок: «id: размеры, мощность». */
	public String describe() {
		return id + ": " + itemInputSize + "->" + itemOutputSize + ", "
			+ fluidInputSize + "->" + fluidOutputSize + " fluids, " + powerPerTick + " RF/t";
	}

	/** Собиратель описания: значения по умолчанию разумны без настройки. */
	public static final class Builder {
		private final String id;
		private Block[] casing = new Block[0];
		private Block interiorPart;
		private int itemInputSize = 1;
		private int itemOutputSize = 1;
		private int fluidInputSize;
		private int fluidOutputSize;
		private int powerPerTick = 100;
		private int baseProcessTime = 200;
		private int maxLength = 16;

		private Builder(String id) {
			this.id = id;
		}

		public Builder casing(Block... blocks) {
			List<Block> list = new ArrayList<Block>();
			for (int i = 0; i < blocks.length; i++) if (blocks[i] != null) list.add(blocks[i]);
			this.casing = list.toArray(new Block[list.size()]);
			return this;
		}

		public Builder interiorPart(Block block) {
			this.interiorPart = block;
			return this;
		}

		public Builder items(int input, int output) {
			this.itemInputSize = input;
			this.itemOutputSize = output;
			return this;
		}

		public Builder fluids(int input, int output) {
			this.fluidInputSize = input;
			this.fluidOutputSize = output;
			return this;
		}

		public Builder power(int powerPerTick, int baseProcessTime) {
			this.powerPerTick = powerPerTick;
			this.baseProcessTime = baseProcessTime;
			return this;
		}

		public Builder maxLength(int maxLength) {
			this.maxLength = maxLength;
			return this;
		}

		public LargeMachine build() {
			return new LargeMachine(this);
		}
	}

	/** Заготовка рецепта большой машины: вход, выход, время. */
	public static final class Recipe {
		public final Object input;
		public final Object output;
		public final FluidStack fluidInput;
		public final FluidStack fluidOutput;
		public final int ticks;

		public Recipe(Object input, Object output, FluidStack fluidInput, FluidStack fluidOutput, int ticks) {
			this.input = input;
			this.output = output;
			this.fluidInput = fluidInput;
			this.fluidOutput = fluidOutput;
			this.ticks = ticks;
		}
	}
}
