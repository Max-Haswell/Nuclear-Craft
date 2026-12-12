package nc.command;

import java.util.Random;

import nc.world.WorldGenWastelandVault;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

/**
 * {@code /ncvault} — поставить заброшенное хранилище рядом с игроком.
 *
 * В апстриме есть команда генерации структуры для отладки и для картоделов:
 * поставить хранилище вручную, не выискивая его раскопками. Здесь она делает
 * то же самое — один вызов генератора чуть в стороне от игрока, чтобы
 * постройка не заперла его в стене.
 */
public class CommandGenerateVault extends NCCommand {

	@Override
	public String getCommandName() {
		return "ncvault";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/ncvault [x y z] — поставить заброшенное хранилище";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		World world;
		int x, y, z;
		if (sender instanceof EntityPlayerMP) {
			EntityPlayerMP player = (EntityPlayerMP) sender;
			world = player.worldObj;
			x = (int) player.posX;
			y = (int) player.posY;
			z = (int) player.posZ;
		} else if (args.length >= 3) {
			world = sender.getEntityWorld();
			x = coord(sender, args[0]);
			y = coord(sender, args[1]);
			z = coord(sender, args[2]);
		} else {
			sender.addChatMessage(new net.minecraft.util.ChatComponentText(
				EnumChatFormatting.RED + "Из консоли нужны координаты: /ncvault x y z"));
			return;
		}
		// Смещение, чтобы хранилище не накрыло игрока: комната 7×7.
		int offsetX = 6;
		int offsetZ = 6;
		boolean placed = new WorldGenWastelandVault().generate(world, new Random(),
			x + offsetX, Math.max(12, Math.min(60, y)), z + offsetZ);
		sender.addChatMessage(new net.minecraft.util.ChatComponentText(placed
			? EnumChatFormatting.GREEN + "Хранилище поставлено: " + (x + offsetX) + " " + y + " " + (z + offsetZ)
			: EnumChatFormatting.RED + "Здесь нельзя строить: нужен камень или гравий на глубине 12–60."));
	}

	/** Своё имя метода: parseInt в CommandBase уже есть и другой сигнатуры. */
	private static int coord(ICommandSender sender, String value) {
		double coordinate = parseDouble(sender, value, "координата");
		double floored = Math.floor(coordinate);
		if (floored < Integer.MIN_VALUE || floored > Integer.MAX_VALUE) {
			throw new net.minecraft.command.NumberInvalidException();
		}
		return (int) floored;
	}
}
