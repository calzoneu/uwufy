package dev.calzoneu.uwufier.config;

public final class UwufierConfig {
	private static final boolean DEFAULT_ENABLED = true;

	private static volatile boolean enabled = DEFAULT_ENABLED;

	private UwufierConfig() {
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static void setEnabled(boolean value) {
		enabled = value;
	}
}
