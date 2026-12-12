package nc.command;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

/**
 * Общая основа команд радиации — перенос {@code nc.command} из 2.19d.
 *
 * Отличие от апстрима только в способе разбора: там команды собраны вокруг
 * {@code CommandHandler} с подкомандами, здесь — линейные команды с явной
 * проверкой прав. Смысл сообщений тот же.
 */
public abstract class NCCommand extends CommandBase {

	/** Сообщение игроку или консоли с цветом по важности. */
	protected static void reply(ICommandSender sender, String message, EnumChatFormatting color) {
		sender.addChatMessage(new ChatComponentText(color + message));
	}

	protected static void ok(ICommandSender sender, String message) {
		reply(sender, message, EnumChatFormatting.GREEN);
	}

	protected static void warn(ICommandSender sender, String message) {
		reply(sender, message, EnumChatFormatting.RED);
	}

	/** Аргумент-число с проверкой: кривое значение — это ошибка, не ноль. */
	protected static double parseDouble(ICommandSender sender, String text, String what) {
		double value;
		try {
			value = Double.parseDouble(text);
		} catch (NumberFormatException e) {
			throw new net.minecraft.command.WrongUsageException(
				"Нужно число для «" + what + "», а не «" + text + "»");
		}
		if (Double.isNaN(value) || Double.isInfinite(value)) {
			throw new net.minecraft.command.WrongUsageException(
				"Значение для «" + what + "» должно быть конечным числом");
		}
		return value;
	}

	protected static int parseInt(ICommandSender sender, String text, String what) {
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			throw new net.minecraft.command.WrongUsageException(
				"Нужно целое число для «" + what + "», а не «" + text + "»");
		}
	}

	/** Тире в подсказке по аргументам: {x, y, z} -> «x y z». */
	protected static String usage(String[] args) {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < args.length; i++) {
			if (i > 0) builder.append(' ');
			builder.append('<').append(args[i]).append('>');
		}
		return builder.toString();
	}

	@SuppressWarnings("rawtypes")
	@Override
	public List addTabCompletionOptions(ICommandSender sender, String[] args) {
		return null;
	}
}
