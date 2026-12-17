package zone.moddev.mc.ironagefurniture.api;

import java.util.ArrayList;
import java.util.List;

/**
 * Registers legacy fluids during IAF pre-init so Forge records IAF as their owner in saves.
 * Addons queue these callbacks during construction, before pre-init begins.
 * Keeping the callback here avoids loading addon classes when they are absent.
 */
public final class LegacyFluidRegistration {

	private static final List<Runnable> callbacks = new ArrayList<>();
	private static boolean executed;

	private LegacyFluidRegistration() { }

	public static synchronized void register(Runnable callback) {
		if (callback == null || executed) throw new IllegalStateException("Fluid registration window closed");
		callbacks.add(callback);
	}

	public static synchronized void runPending() {
		if (executed) return;
		executed = true;
		for (Runnable callback : callbacks) callback.run();
		callbacks.clear();
	}
}
