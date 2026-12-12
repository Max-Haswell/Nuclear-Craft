package nc.core;

import java.util.Locale;

import net.minecraft.launchwrapper.IClassTransformer;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * FML 1.7.10 hard-codes the version and author headings in GuiModList. Replace
 * those format strings with language keys so the version column can show only
 * the installed version and the author heading can be grammatically neutral.
 */
public final class ModListMetadataTransformer implements IClassTransformer {

	private static final String GUI_MOD_LIST = "cpw.mods.fml.client.GuiModList";
	private static final String METADATA_TRANSLATOR = "nc/core/ModListMetadataTransformer";

	@Override
	public byte[] transform(String name, String transformedName, byte[] basicClass) {
		if (basicClass == null || !(GUI_MOD_LIST.equals(name) || GUI_MOD_LIST.equals(transformedName))) {
			return basicClass;
		}

		ClassNode classNode = new ClassNode();
		new ClassReader(basicClass).accept(classNode, 0);
		boolean changed = false;

		for (MethodNode method : classNode.methods) {
			InsnList instructions = method.instructions;
			for (AbstractInsnNode instruction = instructions.getFirst(); instruction != null; ) {
				AbstractInsnNode next = instruction.getNext();
				if (instruction instanceof LdcInsnNode) {
					LdcInsnNode constant = (LdcInsnNode) instruction;
					if (constant.cst instanceof String) {
						String key = translationKey((String) constant.cst);
						if (key != null) {
							constant.cst = key;
							instructions.insert(constant, new MethodInsnNode(Opcodes.INVOKESTATIC,
								METADATA_TRANSLATOR, "translate", "(Ljava/lang/String;)Ljava/lang/String;"));
							changed = true;
						}
					}
				}
				instruction = next;
			}
		}

		if (!changed) return basicClass;
		ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
		classNode.accept(writer);
		return writer.toByteArray();
	}

	/**
	 * Called by the transformed FML GUI. Keeping the Minecraft reference in
	 * compiled mod bytecode lets ForgeGradle reobfuscate it for production.
	 */
	public static String translate(String key) {
		return net.minecraft.util.StatCollector.translateToLocal(key);
	}

	private static String translationKey(String value) {
		String lower = value.toLowerCase(Locale.ROOT);
		if ((lower.contains("version") || lower.contains("версия"))
			&& value.contains("%s") && (value.contains("(%s)") || value.contains("(%2$s)"))) {
			return "nc.gui.modlist.version";
		}
		if ((lower.contains("authors") || lower.contains("author(s)")
				|| lower.contains("авторы") || lower.contains("автор(ы)"))
			&& value.contains("%s")) {
			return "nc.gui.modlist.authors";
		}
		return null;
	}
}
