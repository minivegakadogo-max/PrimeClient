package com.primeclient.module.modules;

import com.primeclient.PrimeClient;
import com.primeclient.module.Category;
import com.primeclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Hides every block that is not in the whitelist, which the render mixin applies to the block state.
 */
public class XRayModule extends Module {
	private static final List<String> WHITELIST = List.of(
		"_ore", "ancient_debris", "chest", "barrel", "shulker_box", "spawner", "hopper",
		"furnace", "crafting_table", "enchanting_table", "amethyst_cluster", "budding_amethyst",
		"trial_spawner", "vault", "end_portal_frame", "nether_portal", "obsidian", "water", "lava"
	);

	private static XRayModule instance;

	public XRayModule() {
		super("XRay", "Only renders ores, chests and spawners", Category.VISUAL);
		instance = this;
	}

	public static boolean shouldHide(Block block) {
		if (instance == null || !instance.isEnabled()) {
			return false;
		}

		Identifier id = BuiltInRegistries.BLOCK.getKey(block);

		if (id == null) {
			return true;
		}

		String path = id.getPath();

		for (String allowed : WHITELIST) {
			if (path.contains(allowed)) {
				return false;
			}
		}

		return true;
	}

	@Override
	protected void onEnable() {
		this.refresh();
	}

	@Override
	protected void onDisable() {
		this.refresh();
	}

	private void refresh() {
		Minecraft client = Minecraft.getInstance();

		if (client.level == null || client.levelRenderer == null || client.gameRenderer == null) {
			return;
		}

		try {
			client.levelRenderer.invalidateCompiledGeometry(client.level, client.options,
				client.gameRenderer.mainCamera(), client.getBlockColors());
		} catch (RuntimeException exception) {
			PrimeClient.LOGGER.warn("Could not refresh chunk geometry after the XRay toggle", exception);
		}
	}
}
