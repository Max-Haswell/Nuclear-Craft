package nc.command;

import nc.radiation.RadiationWorldData;
import nc.radiation.RadiationWorldDataHolder;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

/**
 * {@code /ncchunkradradius <мкрад> <радиус>} — залить фоном круг чанков.
 *
 * Перенос {@code CommandSetChunkRadiusRadiation} из 2.19d. Радиус задаётся
 * в чанках: после аварии пятно удобнее ставить кругом, чем по чанку.
 */
public class CommandSetChunkRadiusRadiation extends NCCommand {

	@Override
	public String getCommandName() {
		return "ncchunkradradius";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/ncchunkradradius <мкрад> <радиус_чанков> — залить фоном круг чанков вокруг игрока";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		if (args.length != 2) throw new net.minecraft.command.WrongUsageException(getCommandUsage(sender));
		double value = parseDouble(sender, args[0], "мкрад");
		int radius = parseInt(sender, args[1], "радиус");
		if (value < 0D || radius < 0) throw new net.minecraft.command.WrongUsageException(
			"Фон не может быть отрицательным, радиус — тоже");
		if (radius > 64) throw new net.minecraft.command.WrongUsageException(
			"Радиус больше 64 чанков не поддерживается: это уже полтора километра");

		if (!(sender instanceof net.minecraft.entity.player.EntityPlayer)) throw new net.minecraft.command.WrongUsageException(
			"Из консоли команда не работает: нужна точка отсчёта — игрок");
		World world = sender.getEntityWorld();
		net.minecraft.util.ChunkCoordinates pos = sender.getPlayerCoordinates();
		int chunkX = pos.posX >> 4;
		int chunkZ = pos.posZ >> 4;
		RadiationWorldData data = RadiationWorldDataHolder.get(world);
		int changed = 0;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				// Круг, а не квадрат: пятно заражения не должно иметь углов.
				if (dx * dx + dz * dz > radius * radius) continue;
				data.set(chunkX + dx, chunkZ + dz, value);
				changed++;
			}
		}
		ok(sender, "Фон " + value + " мкрад/тик выставлен в " + changed + " чанках вокруг ["
			+ chunkX + ", " + chunkZ + "]");
	}
}
