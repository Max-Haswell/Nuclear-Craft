package nc.command;

import java.util.List;

import nc.world.NCWorlds;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.WorldServer;

/**
 * {@code /ncwasteland} — перенос игрока в измерение «ядерная пустошь»
 * (или обратно, если он уже там).
 *
 * Отдельная команда вместо портала: измерение задумано как «экспедиция»,
 * и попадать туда удобнее осознанно, а не случайно провалившись.
 */
public class CommandWasteland extends NCCommand {

	@Override
	public String getCommandName() {
		return "ncwasteland";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/ncwasteland [игрок] — перенести в ядерную пустошь или обратно";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		EntityPlayerMP player;
		if (args.length > 0) {
			player = MinecraftServer.getServer().getConfigurationManager().func_152612_a(args[0]);
			if (player == null) {
				sender.addChatMessage(new net.minecraft.util.ChatComponentText(
					EnumChatFormatting.RED + "Игрок не найден: " + args[0]));
				return;
			}
		} else if (sender instanceof EntityPlayerMP) {
			player = (EntityPlayerMP) sender;
		} else {
			sender.addChatMessage(new net.minecraft.util.ChatComponentText(
				EnumChatFormatting.RED + "Из консоли укажите игрока."));
			return;
		}

		int target = player.dimension == NCWorlds.WASTELAND_ID ? 0 : NCWorlds.WASTELAND_ID;
		WorldServer world = MinecraftServer.getServer().worldServerForDimension(target);
		if (world == null) {
			sender.addChatMessage(new net.minecraft.util.ChatComponentText(
				EnumChatFormatting.RED + "Измерение недоступно — проверьте лог на ошибку регистрации."));
			return;
		}
		MinecraftServer.getServer().getConfigurationManager().transferPlayerToDimension(player, target);
		player.addChatMessage(new net.minecraft.util.ChatComponentText(EnumChatFormatting.GOLD
			+ (target == NCWorlds.WASTELAND_ID ? "Добро пожаловать в ядерную пустошь." : "Возвращение в обычный мир.")));
	}

	@SuppressWarnings("rawtypes")
	public List addTabCompletionOptions(ICommandSender sender, String[] args) {
		return args.length == 1 ? getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames()) : null;
	}
}
