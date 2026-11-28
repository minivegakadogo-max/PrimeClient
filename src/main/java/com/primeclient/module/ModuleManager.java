package com.primeclient.module;

import com.primeclient.module.modules.AutoSprintModule;
import com.primeclient.module.modules.FullbrightModule;
import com.primeclient.module.modules.ZoomModule;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
	private static final List<Module> MODULES = new ArrayList<>();

	// HUD elements
	public static final Module WATERMARK = new Module("Watermark", "PrimeClient badge in the top left corner", Category.HUD);
	public static final Module FPS = new Module("FPS", "Frames per second counter", Category.HUD);
	public static final Module COORDINATES = new Module("Coordinates", "Your current position", Category.HUD);
	public static final Module PING = new Module("Ping", "Latency to the current server", Category.HUD);
	public static final Module CLOCK = new Module("Clock", "Local time of day", Category.HUD);
	public static final Module ARRAY_LIST = new Module("ArrayList", "List of enabled features", Category.HUD);

	// Visual
	public static final Module FULLBRIGHT = new FullbrightModule();
	public static final Module ZOOM = new ZoomModule();

	// Player
	public static final Module AUTO_SPRINT = new AutoSprintModule();

	private ModuleManager() {
	}

	public static void init() {
		MODULES.clear();
		MODULES.add(WATERMARK);
		MODULES.add(FPS);
		MODULES.add(COORDINATES);
		MODULES.add(PING);
		MODULES.add(CLOCK);
		MODULES.add(ARRAY_LIST);
		MODULES.add(FULLBRIGHT);
		MODULES.add(ZOOM);
		MODULES.add(AUTO_SPRINT);

		WATERMARK.setEnabled(true);
		FPS.setEnabled(true);
		COORDINATES.setEnabled(true);
		PING.setEnabled(true);
		CLOCK.setEnabled(true);
		ARRAY_LIST.setEnabled(true);
	}

	public static List<Module> all() {
		return MODULES;
	}

	public static List<Module> byCategory(Category category) {
		List<Module> result = new ArrayList<>();

		for (Module module : MODULES) {
			if (module.category() == category) {
				result.add(module);
			}
		}

		return result;
	}

	public static void tickAll() {
		for (Module module : MODULES) {
			if (module.isEnabled()) {
				module.onTick();
			}
		}
	}
}
