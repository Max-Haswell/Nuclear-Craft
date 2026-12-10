package nc.command;

import nc.radiation.RadiationPlayerData;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumChatFormatting;

/**
 * {@code /ncplayerrad <игрок> <мкрад>} — задать накопленную дозу.
 *
 * Перенос {@code CommandSetPlayerRadiation} из 2.19d. Значение — именно
 * накопленная доза, а не скорость: ею лечат (ноль) и ею же проверяют
 * пороги эффектов.
 */
public class CommandSetPlayerRadiation extends NCCommand {

	@Override
	public String getCommandName() {
		return "ncplayerrad";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/ncplayerrad <игрок> <мкрад> — накопленная доза игрока";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		if (args.length != 2) throw new net.minecraft.command.WrongUsageException(getCommandUsage(sender));
		EntityPlayerMP player = getPlayer(sender, args[0]);
		double value = parseDouble(sender, args[1], "мкрад");
		if (value < 0D) throw new net.minecraft.command.WrongUsageException("Доза не может быть отрицательной");
		RadiationPlayerData data = RadiationPlayerData.get(player);
		if (data == null) {
			RadiationPlayerData.attach(player);
			data = RadiationPlayerData.get(player);
		}
		if (data == null) throw new net.minecraft.command.CommandException("Не удалось создать данные радиации игрока");
		data.dose = value;
		ok(sender, "Доза игрока " + player.getCommandSenderName() + " = " + value + " мкрад");
	}
}
