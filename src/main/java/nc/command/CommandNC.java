package nc.command;

import java.util.Arrays;

import cpw.mods.fml.common.event.FMLServerStartingEvent;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.CommandHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumChatFormatting;

/**
 * {@code /nc} — краткая справка и точка входа в команды мода.
 *
 * В апстриме это {@code CommandHandler} с подкомандами; в 1.7.10 нет
 * подкомандного API, поэтому {@code /nc} просто перечисляет, что есть, и
 * подсказывает точные имена. Регистрация — {@link #register(FMLServerStartingEvent)}.
 */
public class CommandNC extends NCCommand {

	@Override
	public String getCommandName() {
		return "nc";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/nc — список команд NuclearCraft";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 0;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		sender.addChatMessage(new net.minecraft.util.ChatComponentText(
			EnumChatFormatting.GOLD + "NuclearCraft: команды радиации"));
		String[] lines = {
			"/ncchunkrad <мкрад> [x z] — фон чанка",
			"/ncchunkradradius <мкрад> <радиус> — залить фоном круг чанков",
			"/ncplayerrad <игрок> <мкрад> — накопленная доза игрока",
			"/ncworldrad [измерение] [мкрад] — фон измерения (до перезапуска)",
			"/ncwasteland [игрок] — переход в ядерную пустошь и обратно",
			"/ncvault [x y z] — поставить заброшенное хранилище"
		};
		for (int i = 0; i < lines.length; i++) {
			sender.addChatMessage(new net.minecraft.util.ChatComponentText(EnumChatFormatting.GRAY + lines[i]));
		}
	}

	/** Регистрирует все команды мода на сервере. */
	@SuppressWarnings("unchecked")
	public static void register(FMLServerStartingEvent event) {
		MinecraftServer server = event.getServer();
		CommandHandler handler = (CommandHandler) server.getCommandManager();
		ICommand[] commands = {
			new CommandNC(),
			new CommandSetChunkRadiation(),
			new CommandSetChunkRadiusRadiation(),
			new CommandSetPlayerRadiation(),
			new CommandSetWorldRadiation(),
			new CommandWasteland(),
			new CommandGenerateVault()
		};
		for (int i = 0; i < commands.length; i++) handler.registerCommand(commands[i]);
	}
}
