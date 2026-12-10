package nc.command;

import nc.radiation.RadWorlds;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

/**
 * {@code /ncworldrad [id_измерения] [мкрад]} — показать или задать фон измерения.
 *
 * В апстриме это {@code CommandSetWorldRadiation}: правка таблицы
 * {@code RadWorlds} на лету. Здесь меняется та же таблица, но не конфиг:
 * значение живёт до перезапуска, а чтобы оно сохранилось, его нужно вписать
 * в {@code Radiation Dimensions} конфига.
 */
public class CommandSetWorldRadiation extends NCCommand {

	@Override
	public String getCommandName() {
		return "ncworldrad";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/ncworldrad [id_измерения] [мкрад] — без аргументов показать текущий фон, с аргументами задать";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		World world = sender.getEntityWorld();
		if (args.length == 0) {
			int dimension = world == null ? 0 : world.provider.dimensionId;
			ok(sender, "Фон измерения " + dimension + " = " + RadWorlds.radiation(dimension) + " мкрад/тик");
			return;
		}
		if (args.length != 2) throw new net.minecraft.command.WrongUsageException(getCommandUsage(sender));
		int dimension = parseInt(sender, args[0], "id измерения");
		double value = parseDouble(sender, args[1], "мкрад");
		if (value < 0D) throw new net.minecraft.command.WrongUsageException("Фон не может быть отрицательным");
		RadWorlds.RAD_MAP.put(Integer.valueOf(dimension), Double.valueOf(value));
		ok(sender, "Фон измерения " + dimension + " = " + value + " мкрад/тик (до перезапуска; "
			+ "для сохранения впишите в Radiation Dimensions)");
	}
}
