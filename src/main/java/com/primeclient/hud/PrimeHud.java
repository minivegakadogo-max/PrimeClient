package com.primeclient.hud;

import com.primeclient.PrimeClient;
import com.primeclient.gui.Theme;
import com.primeclient.module.Module;
import com.primeclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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
			drawInfo(graphics, font, x, y, "TIME", LocalTime.now().format(CLOCK));
		}

		if (ModuleManager.ARRAY_LIST.isEnabled()) {
			this.drawArray(graphics, font, client);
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

	private void drawArray(GuiGraphicsExtractor graphics, Font font, Minecraft client) {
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
	}

	private int latency(Minecraft client) {
		if (client.getConnection() == null) {
			return 0;
		}

		PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
		return info == null ? 0 : info.getLatency();
	}
}
