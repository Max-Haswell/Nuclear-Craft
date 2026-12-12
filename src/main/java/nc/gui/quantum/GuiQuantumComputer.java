package nc.gui.quantum;

import java.util.Locale;

import nc.container.quantum.ContainerQuantumComputer;
import nc.packet.PacketHandler;
import nc.packet.PacketQuantumComputer;
import nc.tile.quantum.TileQuantumComputer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;

/** Circuit editor for single-qubit, controlled, rotation and measurement gates. */
public class GuiQuantumComputer extends GuiContainer {

	private final TileQuantumComputer tile;
	private int selectedQubit;
	private int angleDegrees = 45;

	public GuiQuantumComputer(TileQuantumComputer tile) {
		super(new ContainerQuantumComputer(tile));
		this.tile = tile;
		xSize = 320;
		ySize = 320;
	}

	@Override
	public void initGui() {
		super.initGui();
		buttonList.clear();
		int[] rows = {96, 120, 144, 168};
		String[][] labels = {
			{"X", "Y", "Z", "H"},
			{"S", "Sdg", "T", "Tdg"},
			{"CNOT", "CY", "CZ", "CH"},
			{"CS", "CSdg", "CT", "CTdg"}
		};
		int id = 0;
		for (int row = 0; row < rows.length; row++) {
			for (int column = 0; column < labels[row].length; column++) {
				buttonList.add(new GuiButton(id++, guiLeft + 8 + column * 76, guiTop + rows[row], 73, 20, labels[row][column]));
			}
		}

		String[] twoQubitLabels = {"SWAP", "C-SWAP", "PHASE", "RX", "RY", "RZ"};
		for (int column = 0; column < twoQubitLabels.length; column++) {
			buttonList.add(new GuiButton(16 + column, guiLeft + 8 + column * 50, guiTop + 192, 48, 20, twoQubitLabels[column]));
		}

		String[] actionLabels = {StatCollector.translateToLocal("gui.quantum.angle_down"),
			StatCollector.translateToLocal("gui.quantum.angle_up"), StatCollector.translateToLocal("gui.quantum.measure"),
			StatCollector.translateToLocal("gui.quantum.reset"), "Q-", "Q+"};
		for (int column = 0; column < actionLabels.length; column++) {
			buttonList.add(new GuiButton(22 + column, guiLeft + 5 + column * 52, guiTop + 220, 50, 20, actionLabels[column]));
		}
		buttonList.add(new GuiButton(28, guiLeft + 8, guiTop + 246, 56, 20, "<"));
		buttonList.add(new GuiButton(29, guiLeft + 256, guiTop + 246, 56, 20, ">"));
		buttonList.add(new GuiButton(30, guiLeft + 100, guiTop + 246, 56, 20, "QASM"));
		buttonList.add(new GuiButton(31, guiLeft + 164, guiTop + 246, 56, 20, "Qiskit"));
		updateButtonState();
	}

	private void updateButtonState() {
		int qubits = tile.getQubitCount();
		if (selectedQubit >= qubits) selectedQubit = qubits - 1;
		if (selectedQubit < 0) selectedQubit = 0;
		for (Object object : buttonList) {
			GuiButton button = (GuiButton) object;
			if ((button.id >= 8 && button.id <= 15) || button.id == 16) button.enabled = qubits > 1;
			if (button.id == 17) button.enabled = qubits > 2;
			if (button.id == 22) button.enabled = angleDegrees > -360;
			if (button.id == 23) button.enabled = angleDegrees < 360;
			if (button.id == 26) button.enabled = tile.canRemoveQubit();
			if (button.id == 27) button.enabled = qubits < TileQuantumComputer.MAX_QUBITS;
			if (button.id == 30 || button.id == 31) button.enabled = tile.canExportCircuit();
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		updateButtonState();
		if (!button.enabled) return;
		int qubits = tile.getQubitCount();
		if (button.id == 30 || button.id == 31) {
			copyCircuitCode(button.id == 30);
			return;
		}
		if (button.id == 28) {
			selectedQubit = (selectedQubit + qubits - 1) % qubits;
			return;
		}
		if (button.id == 29) {
			selectedQubit = (selectedQubit + 1) % qubits;
			return;
		}
		if (button.id == 22) {
			angleDegrees = Math.max(-360, angleDegrees - 15);
			updateButtonState();
			return;
		}
		if (button.id == 23) {
			angleDegrees = Math.min(360, angleDegrees + 15);
			updateButtonState();
			return;
		}

		int operation;
		switch (button.id) {
			case 0: operation = TileQuantumComputer.OP_X; break;
			case 1: operation = TileQuantumComputer.OP_Y; break;
			case 2: operation = TileQuantumComputer.OP_Z; break;
			case 3: operation = TileQuantumComputer.OP_H; break;
			case 4: operation = TileQuantumComputer.OP_S; break;
			case 5: operation = TileQuantumComputer.OP_SDG; break;
			case 6: operation = TileQuantumComputer.OP_T; break;
			case 7: operation = TileQuantumComputer.OP_TDG; break;
			case 8: operation = TileQuantumComputer.OP_CNOT; break;
			case 9: operation = TileQuantumComputer.OP_CY; break;
			case 10: operation = TileQuantumComputer.OP_CZ; break;
			case 11: operation = TileQuantumComputer.OP_CH; break;
			case 12: operation = TileQuantumComputer.OP_CS; break;
			case 13: operation = TileQuantumComputer.OP_CSDG; break;
			case 14: operation = TileQuantumComputer.OP_CT; break;
			case 15: operation = TileQuantumComputer.OP_CTDG; break;
			case 16: operation = TileQuantumComputer.OP_SWAP; break;
			case 17: operation = TileQuantumComputer.OP_CSWAP; break;
			case 18: operation = TileQuantumComputer.OP_PHASE; break;
			case 19: operation = TileQuantumComputer.OP_RX; break;
			case 20: operation = TileQuantumComputer.OP_RY; break;
			case 21: operation = TileQuantumComputer.OP_RZ; break;
			case 24: operation = TileQuantumComputer.OP_MEASURE; break;
			case 25: operation = TileQuantumComputer.OP_RESET; break;
			case 26: operation = TileQuantumComputer.OP_REMOVE_QUBIT; break;
			case 27: operation = TileQuantumComputer.OP_ADD_QUBIT; break;
			default: return;
		}
		int parameter = isRotation(operation) ? angleDegrees : (qubits > 1 ? (selectedQubit + 1) % qubits : -1);
		PacketHandler.INSTANCE.sendToServer(new PacketQuantumComputer(tile.xCoord, tile.yCoord, tile.zCoord,
			operation, selectedQubit, parameter));
	}

	private void copyCircuitCode(boolean qasm) {
		if (mc == null || mc.thePlayer == null) return;
		if (!tile.canExportCircuit()) {
			mc.thePlayer.addChatMessage(new ChatComponentTranslation("gui.quantum.export_incomplete"));
			return;
		}
		String code = qasm ? tile.getQasmCode() : tile.getQiskitCode();
		if (code == null) return;
		GuiScreen.setClipboardString(code);
		mc.thePlayer.addChatMessage(new ChatComponentTranslation(qasm
				? "gui.quantum.export_qasm_copied" : "gui.quantum.export_qiskit_copied"));
	}

	private boolean isRotation(int operation) {
		return operation == TileQuantumComputer.OP_PHASE || operation == TileQuantumComputer.OP_RX
				|| operation == TileQuantumComputer.OP_RY || operation == TileQuantumComputer.OP_RZ;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		drawDefaultBackground();
		drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xE8101822);
		drawRect(guiLeft + 1, guiTop + 1, guiLeft + xSize - 1, guiTop + ySize - 1, 0xE8203040);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		updateButtonState();
		int color = 0xFFFFFF;
		fontRendererObj.drawString(StatCollector.translateToLocal("tile.quantumComputer.name"), 8, 8, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.quantum.qubits") + ": " + tile.getQubitCount()
				+ "    " + StatCollector.translateToLocal("gui.quantum.selected") + ": " + selectedQubit, 8, 25, color);
		double p0 = tile.probability(new int[] {selectedQubit}, 0);
		double p1 = tile.probability(new int[] {selectedQubit}, 1);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.quantum.probability") + " |0>: " + format(p0)
				+ "  |1>: " + format(p1), 8, 39, color);

		int measuredQubit = tile.getLastMeasuredQubit();
		int measuredValue = tile.getLastMeasurement();
		String measurement = measuredQubit < 0 ? StatCollector.translateToLocal("gui.quantum.not_measured")
				: StatCollector.translateToLocal("gui.quantum.last_measurement") + ": q" + measuredQubit + " = " + measuredValue;
		fontRendererObj.drawString(measurement, 8, 53, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.quantum.control_hint"), 8, 62, 0xBBD6E8);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.quantum.remove_hint"), 8, 72, 0xBBD6E8);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.quantum.angle") + ": " + angleDegrees + "\u00b0", 8, 82, color);

		double[] probabilities = tile.getProbabilities();
		int rows = Math.min(4, probabilities.length);
		for (int i = 0; i < rows; i++) {
			fontRendererObj.drawString("|" + bitString(i, tile.getQubitCount()) + ">  " + format(probabilities[i]), 8, 276 + i * 9, 0xBBD6E8);
		}
	}

	private String bitString(int value, int qubits) {
		StringBuilder result = new StringBuilder(qubits);
		for (int bit = qubits - 1; bit >= 0; bit--) result.append(((value >>> bit) & 1) == 0 ? '0' : '1');
		return result.toString();
	}

	private String format(double value) {
		return String.format(Locale.US, "%.4f", value);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}
}
