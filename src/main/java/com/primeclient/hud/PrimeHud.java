package com.primeclient.hud;

import com.primeclient.PrimeClient;
import com.primeclient.gui.Theme;
import com.primeclient.module.Module;
import com.primeclient.module.ModuleManager;
import com.primeclient.module.modules.BaseFinderModule;
import com.primeclient.module.modules.KillAuraModule;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class PrimeHud implements HudElement {
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null || client.level == null) {
			return;
		}

		Font font = client.font;
		int x = 6;
		int y = 6;

		if (ModuleManager.WATERMARK.isEnabled()) {
			String name = PrimeClient.NAME;
			int width = font.width(name) + 22;
			Theme.glow(graphics, x, y, width, 20, 6, Theme.ACCENT, 2);
			Theme.roundedGradient(graphics, x, y, width, 20, 6, 0xE61B2C4A, 0xE60C1626);
			Theme.roundedRect(graphics, x + 6, y + 5, 3, 10, 1, Theme.ACCENT);
			Theme.gradientText(graphics, font, name, x + 13, y + 6, Theme.ACCENT_LIGHT, Theme.ACCENT);
			y += 25;
		}

		if (ModuleManager.FPS.isEnabled()) {
			y = drawInfo(graphics, font, x, y, "FPS", String.valueOf(client.getFps()));
		}

		if (ModuleManager.COORDINATES.isEnabled()) {
			String position = String.format("%d %d %d",
				(int) Math.floor(client.player.getX()),
				(int) Math.floor(client.player.getY()),
				(int) Math.floor(client.player.getZ()));
			y = drawInfo(graphics, font, x, y, "XYZ", position);
		}

		if (ModuleManager.PING.isEnabled()) {
			y = drawInfo(graphics, font, x, y, "PING", this.latency(client) + "ms");
		}

		if (ModuleManager.CLOCK.isEnabled()) {
			y = drawInfo(graphics, font, x, y, "TIME", LocalTime.now().format(CLOCK));
		}

		if (ModuleManager.KILL_AURA.isEnabled()) {
			drawInfo(graphics, font, x, y, "AURA", ModuleManager.KILL_AURA.hasTarget() ? "locked" : "idle");
		}

		int arrayBottom = 6;

		if (ModuleManager.ARRAY_LIST.isEnabled()) {
			arrayBottom = this.drawArray(graphics, font, client);
		}

		if (ModuleManager.BASE_FINDER.isEnabled()) {
			this.drawLoot(graphics, font, client, arrayBottom);
		}
	}

	private int drawInfo(GuiGraphicsExtractor graphics, Font font, int x, int y, String label, String value) {
		int width = font.width(label) + font.width(value) + 20;
		Theme.roundedRect(graphics, x, y, width, 16, 5, 0xB80C1626);
		Theme.roundedRect(graphics, x, y, 2, 16, 1, Theme.ACCENT);
		Theme.text(graphics, font, label, x + 8, y + 4, Theme.ACCENT_LIGHT);
		Theme.text(graphics, font, value, x + 12 + font.width(label), y + 4, Theme.TEXT);
		return y + 20;
	}

	private int drawArray(GuiGraphicsExtractor graphics, Font font, Minecraft client) {
		List<Module> enabled = new ArrayList<>();

		for (Module module : ModuleManager.all()) {
			if (module.isEnabled() && module != ModuleManager.ARRAY_LIST) {
				enabled.add(module);
			}
		}

		enabled.sort((first, second) -> font.width(second.name()) - font.width(first.name()));

		int y = 6;

		for (Module module : enabled) {
			int width = font.width(module.name()) + 16;
			int x = client.getWindow().getGuiScaledWidth() - width - 6;

			Theme.roundedRect(graphics, x, y, width, 15, 4, 0xA60C1626);
			Theme.roundedRect(graphics, x + width - 2, y, 2, 15, 1, Theme.ACCENT);
			Theme.text(graphics, font, module.name(), x + 8, y + 3, Theme.TEXT);
			y += 17;
		}

		return y;
	}

	private void drawLoot(GuiGraphicsExtractor graphics, Font font, Minecraft client, int top) {
		List<Map.Entry<String, BlockPos>> entries = new ArrayList<>(BaseFinderModule.found());

		if (entries.isEmpty() || client.player == null) {
			return;
		}

		BlockPos origin = client.player.blockPosition();
		entries.sort(Comparator.comparingDouble(entry -> origin.distSqr(entry.getValue())));

		int rows = Math.min(6, entries.size());
		int width = 168;
		int x = client.getWindow().getGuiScaledWidth() - width - 6;
		int y = Math.max(6, top) + 2;

		Theme.roundedRect(graphics, x, y, width, 16 + rows * 12, 6, 0xCC0C1626);
		Theme.roundedRect(graphics, x, y, 2, 16 + rows * 12, 1, Theme.ACCENT);
		Theme.text(graphics, font, "BaseFinder", x + 8, y + 4, Theme.ACCENT_LIGHT);
		String count = entries.size() + " found";
		Theme.text(graphics, font, count, x + width - 8 - font.width(count), y + 4, Theme.TEXT_DIM);

		int rowY = y + 16;

		for (int index = 0; index < rows; index++) {
			Map.Entry<String, BlockPos> entry = entries.get(index);
			BlockPos pos = entry.getValue();
			double dx = origin.getX() - pos.getX();
			double dy = origin.getY() - pos.getY();
			double dz = origin.getZ() - pos.getZ();
			int distance = (int) Math.sqrt(dx * dx + dy * dy + dz * dz);
			String name = entry.getKey().split("@")[0];
			Theme.text(graphics, font, name, x + 8, rowY, Theme.TEXT);
			String coords = pos.getX() + " " + pos.getY() + " " + pos.getZ() + "  " + distance + "m";
			Theme.text(graphics, font, coords, x + width - 8 - font.width(coords), rowY, Theme.TEXT_DIM);
			rowY += 12;
		}
	}

	private int latency(Minecraft client) {
		if (client.getConnection() == null) {
			return 0;
		}

		PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
		return info == null ? 0 : info.getLatency();
	}
}
