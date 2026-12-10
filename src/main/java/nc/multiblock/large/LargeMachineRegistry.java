package nc.multiblock.large;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Реестр описаний больших машин.
 *
 * Держит все {@link LargeMachine} по идентификатору — так их видно в одном
 * месте, и отчёт при запуске может показать, что именно зарегистрировано.
 * Апстрим хранит такие описания в {@code MachineLogic} каждого мультиблока;
 * здесь общий реестр, потому что порт не тащит систему логик.
 */
public final class LargeMachineRegistry {

	private static final Map<String, LargeMachine> MACHINES = new LinkedHashMap<String, LargeMachine>();

	private LargeMachineRegistry() {}

	public static void register(LargeMachine machine) {
		if (machine == null || machine.id == null) return;
		MACHINES.put(machine.id, machine);
	}

	public static LargeMachine get(String id) {
		return MACHINES.get(id);
	}

	public static Map<String, LargeMachine> all() {
		return MACHINES;
	}

	/** Строка отчёта: сколько машин и как они называются. */
	public static String summary() {
		StringBuilder builder = new StringBuilder();
		for (LargeMachine machine : MACHINES.values()) {
			if (builder.length() > 0) builder.append("; ");
			builder.append(machine.describe());
		}
		return builder.length() == 0 ? "нет" : builder.toString();
	}
}
