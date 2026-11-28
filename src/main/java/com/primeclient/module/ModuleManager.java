package com.primeclient.module;

import com.primeclient.module.modules.AutoSprintModule;
import com.primeclient.module.modules.BaseFinderModule;
import com.primeclient.module.modules.FlyModule;
import com.primeclient.module.modules.FullbrightModule;
import com.primeclient.module.modules.KillAuraModule;
import com.primeclient.module.modules.NoFallModule;
import com.primeclient.module.modules.ScaffoldModule;
import com.primeclient.module.modules.SpeedModule;
import com.primeclient.module.modules.VelocityModule;
import com.primeclient.module.modules.XRayModule;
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

	// Combat
	public static final KillAuraModule KILL_AURA = new KillAuraModule();
	public static final VelocityModule VELOCITY = new VelocityModule();

	// Movement
	public static final FlyModule FLY = new FlyModule();
	public static final SpeedModule SPEED = new SpeedModule();
	public static final NoFallModule NO_FALL = new NoFallModule();

	// Player
	public static final AutoSprintModule AUTO_SPRINT = new AutoSprintModule();
	public static final ScaffoldModule SCAFFOLD = new ScaffoldModule();

	// Visual
	public static final XRayModule XRAY = new XRayModule();
	public static final FullbrightModule FULLBRIGHT = new FullbrightModule();
	public static final ZoomModule ZOOM = new ZoomModule();

	// Misc
	public static final BaseFinderModule BASE_FINDER = new BaseFinderModule();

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
		MODULES.add(KILL_AURA);
		MODULES.add(VELOCITY);
		MODULES.add(FLY);
		MODULES.add(SPEED);
		MODULES.add(NO_FALL);
		MODULES.add(AUTO_SPRINT);
		MODULES.add(SCAFFOLD);
		MODULES.add(XRAY);
		MODULES.add(FULLBRIGHT);
		MODULES.add(ZOOM);
		MODULES.add(BASE_FINDER);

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
