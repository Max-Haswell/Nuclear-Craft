package nc.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

/**
 * Сообщения в чат, переведённые на язык клиента.
 *
 * Раньше текст сообщений был зашит прямо в код:
 * {@code IChatComponent.Serializer.func_150699_a("[{text:\"Use NuclearCraft's
 * NEI info system...\"...}]")}. Такой текст не проходит через файлы
 * локализации, поэтому у клиента с русским языком всё равно появлялся
 * английский. Здесь текст берётся из {@code .lang} по ключу, а оформление
 * (цвет, курсив, ссылка) собирается в коде — переводу подлежит только
 * сам текст, как и принято в Minecraft.
 */
public final class NCChat {
	
	private NCChat() {}
	
	/** Переведённый текст по ключу — без оформления. */
	public static String text(String key, Object... args) {
		return args.length == 0
			? StatCollector.translateToLocal(key)
			: StatCollector.translateToLocalFormatted(key, args);
	}
	
	/** Сообщение с переведённым текстом и стандартным оформлением мода. */
	public static IChatComponent message(String key, Object... args) {
		return new ChatComponentText(text(key, args))
			.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.WHITE).setItalic(false));
	}
	
	/** Сообщение с кликабельной ссылкой на страницу мода. */
	public static IChatComponent link(String key, String url, Object... args) {
		ChatStyle style = new ChatStyle()
			.setColor(EnumChatFormatting.WHITE)
			.setItalic(false)
			.setChatClickEvent(new net.minecraft.event.ClickEvent(net.minecraft.event.ClickEvent.Action.OPEN_URL, url));
		return new ChatComponentText(text(key, args)).setChatStyle(style);
	}
	
	/** Отправить сообщение игроку (или любому отправителю команд). */
	public static void send(net.minecraft.command.ICommandSender target, IChatComponent component) {
		if (target != null && component != null) target.addChatMessage(component);
	}
	
	/** Отправить сообщение только на клиенте — так делали старые вызовы. */
	public static void sendClient(Entity entity, IChatComponent component) {
		if (entity != null && entity.worldObj != null && entity.worldObj.isRemote) {
			if (entity instanceof net.minecraft.command.ICommandSender) {
				((net.minecraft.command.ICommandSender) entity).addChatMessage(component);
			}
		}
	}
	
	/** Удобная перегрузка для игрока. */
	public static void sendClient(EntityPlayer player, IChatComponent component) {
		if (player != null && player.worldObj != null && player.worldObj.isRemote) {
			player.addChatMessage(component);
		}
	}
}
