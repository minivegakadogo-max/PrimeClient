package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Walks the loaded chunks around you, remembers every container and spawner it finds, and prints
 * the coordinates in chat the first time each one is seen.
 */
public class BaseFinderModule extends Module {
	private static final int CHUNK_RADIUS = 4;
	private static final long SCAN_INTERVAL_MS = 1500L;

	private static final Map<String, BlockPos> FOUND = new LinkedHashMap<>();

	private long nextScan;

	public BaseFinderModule() {
		super("BaseFinder", "Reports coordinates of chests, barrels and spawners", Category.MISC);
	}

	public static List<Map.Entry<String, BlockPos>> found() {
		return new ArrayList<>(FOUND.entrySet());
	}

	public static void clear() {
		FOUND.clear();
	}

	@Override
	protected void onDisable() {
		clear();
	}

	@Override
	public void onTick() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		ClientLevel level = client.level;

		if (player == null || level == null) {
			return;
		}

		long now = System.currentTimeMillis();

		if (now < this.nextScan) {
			return;
		}

		this.nextScan = now + SCAN_INTERVAL_MS;

		int centerX = player.blockPosition().getX() >> 4;
		int centerZ = player.blockPosition().getZ() >> 4;

		for (int chunkX = centerX - CHUNK_RADIUS; chunkX <= centerX + CHUNK_RADIUS; chunkX++) {
			for (int chunkZ = centerZ - CHUNK_RADIUS; chunkZ <= centerZ + CHUNK_RADIUS; chunkZ++) {
				ChunkAccess chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);

				if (!(chunk instanceof net.minecraft.world.level.chunk.LevelChunk levelChunk)) {
					continue;
				}

				for (Map.Entry<BlockPos, BlockEntity> entry : levelChunk.getBlockEntities().entrySet()) {
					this.record(player, entry.getKey(), entry.getValue());
				}
			}
		}
	}

	private void record(LocalPlayer player, BlockPos pos, BlockEntity blockEntity) {
		String label = label(blockEntity);

		if (label == null) {
			return;
		}

		String key = label + "@" + pos.toShortString();

		if (FOUND.containsKey(key)) {
			return;
		}

		FOUND.put(key, pos.immutable());

		BlockPos origin = player.blockPosition();
		double dx = origin.getX() - pos.getX();
		double dy = origin.getY() - pos.getY();
		double dz = origin.getZ() - pos.getZ();
		int distance = (int) Math.sqrt(dx * dx + dy * dy + dz * dz);

		String message = String.format("%s %s  X:%d Y:%d Z:%d  (%d blocks away)", label,
			(pos.getY() < 0 ? "deep" : "surface"), pos.getX(), pos.getY(), pos.getZ(), distance);

		player.sendSystemMessage(Component.literal(message));
	}

	private static String label(BlockEntity blockEntity) {
		if (blockEntity == null) {
			return null;
		}

		String name = blockEntity.getClass().getSimpleName();

		if (name.contains("Spawner")) {
			return "Spawner";
		}

		if (name.contains("ShulkerBox")) {
			return "Shulker";
		}

		if (name.contains("Barrel")) {
			return "Barrel";
		}

		if (name.contains("Chest")) {
			return "Chest";
		}

		if (name.contains("Hopper")) {
			return "Hopper";
		}

		if (name.contains("Furnace")) {
			return "Furnace";
		}

		if (name.contains("Dispenser")) {
			return "Dispenser";
		}

		return null;
	}
}
