package nc.command;

import nc.radiation.RadiationWorldData;
import nc.radiation.RadiationWorldDataHolder;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

/**
 * {@code /ncchunkrad <мкрад> [x z]} — задать фон чанка.
 *
 * В апстриме команда называется {@code CommandSetChunkRadiation} и работает
 * по позиции игрока. Здесь так же, а координаты можно указать явно, чтобы
 * чистить чанки, куда игрок не пойдёт (например, после аварии на реакторе).
 */
public class CommandSetChunkRadiation extends NCCommand {

	@Override
	public String getCommandName() {
		return "ncchunkrad";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/ncchunkrad " + usage(new String[] { "мкрад", "[x]", "[z]" })
			+ " — фон текущего чанка (или указанного) в мкрад/тик";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		if (args.length != 1 && args.length != 3) throw new net.minecraft.command.WrongUsageException(getCommandUsage(sender));
		double value = parseDouble(sender, args[0], "мкрад");
		if (value < 0D) throw new net.minecraft.command.WrongUsageException("Фон не может быть отрицательным");

		World world = sender.getEntityWorld();
		int blockX;
		int blockZ;
		if (args.length == 3) {
			blockX = parseInt(sender, args[1], "x");
			blockZ = parseInt(sender, args[2], "z");
		} else {
			Entity entity = sender.getEntity();
			if (entity == null) throw new net.minecraft.command.WrongUsageException(
				"Из консоли нужны координаты: /ncchunkrad <мкрад> <x> <z>");
			blockX = MathHelper.floor_double(entity.posX);
			blockZ = MathHelper.floor_double(entity.posZ);
		}
		RadiationWorldData data = RadiationWorldDataHolder.get(world);
		data.set(blockX >> 4, blockZ >> 4, value);
		ok(sender, "Фон чанка [" + (blockX >> 4) + ", " + (blockZ >> 4) + "] = " + value + " мкрад/тик");
	}
}
