package nc.tile.generator;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import nc.NuclearCraft;

/**
 * Общая проверка структуры мультиблока реактора.
 *
 * Обычный и паровой реакторы отличались только тем, что производили, а обход
 * куба, проверка оболочки, контроллеров и внутренностей у них были
 * продублированы построчно. Здесь это один код, а различия реактор передаёт
 * через {@link Host}.
 */
public final class ReactorStructure {
	
	private ReactorStructure() {}
	
	/** Реактор, чью структуру проверяют. */
	public interface Host {
		World world();
		
		/** Метаданные блока-контроллера (задают ориентацию мультиблока). */
		int meta();
		
		int xCoord();
		
		int yCoord();
		
		int zCoord();
		
		/** Блок оболочки — корпус реактора. */
		Block casing();
		
		/** Простой и паровой реакторы, выключенный и включённый. */
		Block[] controllerBlocks();
		
		/** Запомнить найденные границы мультиблока. */
		void setBounds(int x0, int y0, int z0, int x1, int y1, int z1);
		
		/** Сообщить об ошибке сборки (ключ локализации). */
		void setProblem(String problemKey);
		
		/** Поставить признак «структура собрана». */
		void setComplete(int complete);
		
		/** Текущий признак сборки. */
		int complete();
	}
	
	/** Блок в координатах мультиблока (с учётом ориентации контроллера). */
	private static boolean find(Host host, Block block, int x, int y, int z) {
		World world = host.world();
		int xc = host.xCoord();
		int yc = host.yCoord() + y;
		int zc = host.zCoord();
		int meta = host.meta();
		
		if (meta == 4) return (world.getBlock(xc+x, yc, zc+z) == block);
		else if (meta == 2) return (world.getBlock(xc-z, yc, zc+x) == block);
		else if (meta == 5) return (world.getBlock(xc-x, yc, zc-z) == block);
		else if (meta == 3) return (world.getBlock(xc+z, yc, zc-x) == block);
		else return false;
	}
	
	/** В координатах стоит любой из блоков контроллера. */
	private static boolean find4(Host host, Block[] blocks, int x, int y, int z) {
		for (int i = 0; i < blocks.length; i++) if (find(host, blocks[i], x, y, z)) return true;
		return false;
	}
	
	private static boolean find5(Host host, Block[] blocks, int x, int y, int z) {
		return find4(host, blocks, x, y, z);
	}
	
	public static boolean checkStructure(Host host) {
			int l = NuclearCraft.fissionMaxLength + 2;
			boolean f = false;
			int rz = 0;
			int z0 = 0;
			int x0 = 0;
			int y0 = 0;
			int z1 = 0;
			int x1 = 0;
			int y1 = 0;
			for (int z = 0; z <= l; z++) {
				if ((find(host, host.casing(), 0, 1, 0) || find(host, host.casing(), 0, -1, 0)) || ((find(host, host.casing(), 1, 1, 0) || find(host, host.casing(), 1, -1, 0)) && find(host, host.casing(), 1, 0, 0)) || ((find(host, host.casing(), 1, 1, 0) && !find(host, host.casing(), 1, -1, 0)) && !find(host, host.casing(), 1, 0, 0)) || ((!find(host, host.casing(), 1, 1, 0) && find(host, host.casing(), 1, -1, 0)) && !find(host, host.casing(), 1, 0, 0))) {
					if (/*!find(host, host.casing(), 0, 0, -z) &&*/ !find(host, host.casing(), 0, 1, -z) && !find(host, host.casing(), 0, -1, -z) && (find5(host, host.controllerBlocks(), 0, 0, -z + 1) || find5(host, host.controllerBlocks(), 0, 1, -z + 1) || find5(host, host.controllerBlocks(), 0, -1, -z + 1))) {
						rz = l - z;
						z0 = -z;
						f = true;
						break;
					}
				} else if (!find(host, host.casing(), 0, 0, -z) && !find(host, host.casing(), 1, 1, -z) && !find(host, host.casing(), 1, -1, -z) && find5(host, host.controllerBlocks(), 0, 0, -z + 1) && find(host, host.casing(), 1, 0, -z) && find(host, host.casing(), 1, 1, -z + 1) && find(host, host.casing(), 1, -1, -z + 1)) {
					rz = l - z;
					z0 = -z;
					f = true;
					break;
				}
			}
			if (!f) {
				host.setProblem("gui.casingIncomplete"); host.setComplete(0); return false;
			}
			f = false;
			for (int y = 0; y <= l; y++) {
				if (/*!find(host, host.casing(), x0, -y, z0) && */!find(host, host.casing(), x0, -y + 1, z0) && !find(host, host.casing(), x0 + 1, -y, z0) && !find(host, host.casing(), x0, -y, z0 + 1) && find5(host, host.controllerBlocks(), x0 + 1, -y, z0 + 1) && find5(host, host.controllerBlocks(), x0, -y + 1, z0 + 1) && find5(host, host.controllerBlocks(), x0 + 1, -y + 1, z0)) {
					y0 = -y;
					f = true;
					break;
				}
			}
			if (!f) {
				host.setProblem("gui.casingIncomplete"); host.setComplete(0); return false;
			}
			f = false;
			for (int z = 0; z <= rz; z++) {
				if (/*!find(host, host.casing(), x0, y0, z) &&*/ !find(host, host.casing(), x0, y0 + 1, z) && !find(host, host.casing(), x0 + 1, y0, z) && !find(host, host.casing(), x0, y0, z - 1) && find5(host, host.controllerBlocks(), x0 + 1, y0, z - 1) && find5(host, host.controllerBlocks(), x0, y0 + 1, z - 1) && find5(host, host.controllerBlocks(), x0 + 1, y0 + 1, z)) {
					z1 = z;
					f = true;
					break;
				}
			}
			if (!f) {
				host.setProblem("gui.casingIncomplete"); host.setComplete(0); return false;
			}
			f = false;
			for (int x = 0; x <= l; x++) {
				if (/*!find(host, host.casing(), x0 + x, y0, z0) &&*/ !find(host, host.casing(), x0 + x, y0 + 1, z0) && !find(host, host.casing(), x0 + x - 1, y0, z0) && !find(host, host.casing(), x0 + x, y0, z0 + 1) && find5(host, host.controllerBlocks(), x0 + x - 1, y0, z0 + 1) && find5(host, host.controllerBlocks(), x0 + x, y0 + 1, z0 + 1) && find5(host, host.controllerBlocks(), x0 + x - 1, y0 + 1, z0)) {
					x1 = x0 + x;
					f = true;
					break;
				}
			}
			if (!f) {
				host.setProblem("gui.casingIncomplete"); host.setComplete(0); return false;
			}
			f = false;
			for (int y = 0; y <= l; y++) {
				if (/*!find(host, host.casing(), x0, y0 + y, z0) &&*/ !find(host, host.casing(), x0, y0 + y - 1, z0) && !find(host, host.casing(), x0 + 1, y0 + y, z0) && !find(host, host.casing(), x0, y0 + y, z0 + 1) && find5(host, host.controllerBlocks(), x0 + 1, y0 + y, z0 + 1) && find5(host, host.controllerBlocks(), x0, y0 + y - 1, z0 + 1) && find5(host, host.controllerBlocks(), x0 + 1, y0 + y - 1, z0)) {
					y1 = y0 + y;
					f = true;
					break;
				}
			}
			if (!f) {
				host.setProblem("gui.casingIncomplete"); host.setComplete(0); return false;
			}
			f = false;
			if ((x0 > 0 || x1 < 0) || (y0 > 0 || y1 < 0) || (z0 > 0 || z1 < 0) || x1 - x0 < 1 || y1 - y0 < 1 || z1 - z0 < 1) {
				host.setProblem("gui.invalidStructure");
				host.setComplete(0);
				return false;
			}
			for (int z = z0; z <= z1; z++) {
				for (int x = x0; x <= x1; x++) {
					for (int y = y0; y <= y1; y++) {
						if(find4(host, host.controllerBlocks(), x, y, z)) {
							if (x == 0 && y == 0 && z == 0) {} else {
								host.setProblem("gui.multipleControllers");
								host.setComplete(0);
								return false;
							}
						}
					}
				}
			}
			for (int z = z0 + 1; z <= z1 - 1; z++) {
				for (int x = x0 + 1; x <= x1 - 1; x++) {
					if(!find(host, host.casing(), x, y0, z) && !(x == 0 && y0 == 0 && z == 0)) {
						host.setProblem("gui.casingIncomplete");
						host.setComplete(0);
						return false;
					}
					if(!find(host, host.casing(), x, y1, z) && !(x == 0 && y1 == 0 && z == 0)) {
						host.setProblem("gui.casingIncomplete");
						host.setComplete(0);
						return false;
					}
				}
			}
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int x = x0 + 1; x <= x1 - 1; x++) {
					if(!find(host, host.casing(), x, y, z0) && !(x == 0 && y == 0 && z0 == 0)) {
						host.setProblem("gui.casingIncomplete");
						host.setComplete(0);
						return false;
					}
					if(!find(host, host.casing(), x, y, z1) && !(x == 0 && y == 0 && z1 == 0)) {
						host.setProblem("gui.casingIncomplete");
						host.setComplete(0);
						return false;
					}
				}
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					if(!find(host, host.casing(), x0, y, z) && !(x0 == 0 && y == 0 && z == 0)) {
						host.setProblem("gui.casingIncomplete");
						host.setComplete(0);
						return false;
					}
					if(!find(host, host.casing(), x1, y, z) && !(x1 == 0 && y == 0 && z == 0)) {
						host.setProblem("gui.casingIncomplete");
						host.setComplete(0);
						return false;
					}
				}
			}
			for (int z = z0 + 1; z <= z1 - 1; z++) {
				for (int x = x0 + 1; x <= x1 - 1; x++) {
					for (int y = y0 + 1; y <= y1 - 1; y++) {
						if(find5(host, host.controllerBlocks(), x, y, z)) {
							host.setProblem("gui.casingInInterior");
							host.setComplete(0);
							return false;
						}
					}
				}
			}
			host.setComplete(1);
			host.setBounds(x0, y0, z0, x1, y1, z1);
			return true;
	}
}
