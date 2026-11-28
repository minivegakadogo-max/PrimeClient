package com.primeclient.gui;

import com.primeclient.PrimeClient;
import com.primeclient.module.Category;
import com.primeclient.module.Module;
import com.primeclient.module.ModuleManager;
import com.primeclient.module.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ClickGuiScreen extends Screen {
	private static final int PANEL_WIDTH = 470;
	private static final int PANEL_HEIGHT = 318;
	private static final int SIDEBAR_WIDTH = 108;
	private static final int ROW_HEIGHT = 34;
	private static final int ROW_GAP = 6;
	private static final int SETTING_HEIGHT = 24;

	private final Map<Module, Float> hover = new HashMap<>();
	private final Set<Module> expanded = new HashSet<>();
	private final List<Module> visibleModules = new ArrayList<>();
	private final List<Row> layoutRows = new ArrayList<>();
	private Category category = Category.COMBAT;
	private long openedAt;
	private long lastFrame;
	private int panelX;
	private int panelY;

	public ClickGuiScreen() {
		super(Component.literal(PrimeClient.NAME));
	}

	@Override
	protected void init() {
		this.openedAt = System.currentTimeMillis();
		this.lastFrame = this.openedAt;
		this.panelX = (this.width - PANEL_WIDTH) / 2;
		this.panelY = (this.height - PANEL_HEIGHT) / 2;
		this.visibleModules.clear();
		this.visibleModules.addAll(ModuleManager.byCategory(this.category));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		long now = System.currentTimeMillis();
		float delta = Math.min(0.1F, (now - this.lastFrame) / 1000.0F);
		this.lastFrame = now;

		float fade = Math.min(1.0F, (now - this.openedAt) / 160.0F);

		// Dim veil over the world.
		graphics.fill(0, 0, this.width, this.height, Theme.withAlpha(0xFF05090F, 0.72F * fade));

		int x = this.panelX;
		int y = this.panelY;

		Theme.glow(graphics, x, y, PANEL_WIDTH, PANEL_HEIGHT, 12, Theme.ACCENT, 5);
		Theme.roundedGradient(graphics, x, y, PANEL_WIDTH, PANEL_HEIGHT, 12,
			Theme.withAlpha(Theme.PANEL_TOP, fade), Theme.withAlpha(Theme.PANEL_BOTTOM, fade));
		Theme.border(graphics, x, y, PANEL_WIDTH, PANEL_HEIGHT, Theme.withAlpha(Theme.ACCENT, 0.45F * fade));

		// Header
		Theme.roundedGradient(graphics, x + 1, y + 1, PANEL_WIDTH - 2, 40, 11,
			Theme.withAlpha(Theme.ACCENT_DEEP, 0.40F * fade), Theme.withAlpha(0xFF0B1526, fade));
		Theme.gradientText(graphics, this.font, PrimeClient.NAME, x + 18, y + 13, Theme.withAlpha(Theme.ACCENT_LIGHT, fade), Theme.withAlpha(Theme.ACCENT, fade));
		int nameWidth = this.font.width(PrimeClient.NAME);
		Theme.text(graphics, this.font, "v" + PrimeClient.VERSION, x + 24 + nameWidth, y + 15, Theme.withAlpha(Theme.TEXT_DIM, fade));
		Theme.text(graphics, this.font, "RightShift", x + PANEL_WIDTH - 18 - this.font.width("RightShift"), y + 15, Theme.withAlpha(Theme.TEXT_DIM, fade));

		Theme.rect(graphics, x + 12, y + 42, PANEL_WIDTH - 24, 1, Theme.withAlpha(Theme.ACCENT, 0.28F * fade));

		this.renderSidebar(graphics, mouseX, mouseY, fade);
		this.renderModules(graphics, mouseX, mouseY, delta, fade);

		Theme.text(graphics, this.font, this.category.label() + " features", x + SIDEBAR_WIDTH + 30, y + PANEL_HEIGHT - 18, Theme.withAlpha(Theme.TEXT_DIM, fade));
		String footer = this.visibleModules.size() + " available";
		Theme.text(graphics, this.font, footer, x + PANEL_WIDTH - 16 - this.font.width(footer), y + PANEL_HEIGHT - 18, Theme.withAlpha(Theme.ACCENT, fade));
	}

	private void renderSidebar(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float fade) {
		int x = this.panelX + 14;
		int y = this.panelY + 54;

		int index = 0;

		for (Category value : Category.values()) {
			int itemY = y + index * 30;
			boolean selected = value == this.category;
			boolean hovered = isInside(mouseX, mouseY, x, itemY, SIDEBAR_WIDTH, 24);

			if (selected) {
				Theme.roundedGradient(graphics, x, itemY, SIDEBAR_WIDTH, 24, 7,
					Theme.withAlpha(Theme.ACCENT, 0.92F * fade), Theme.withAlpha(Theme.ACCENT_DEEP, 0.92F * fade));
				Theme.roundedRect(graphics, x - 6, itemY + 7, 2, 10, 1, Theme.withAlpha(Theme.ACCENT_LIGHT, fade));
			} else if (hovered) {
				Theme.roundedRect(graphics, x, itemY, SIDEBAR_WIDTH, 24, 7, Theme.withAlpha(Theme.CARD_HOVER, fade));
			}

			int color = selected ? Theme.withAlpha(0xFFFFFFFF, fade) : Theme.withAlpha(hovered ? Theme.TEXT : Theme.TEXT_DIM, fade);
			Theme.text(graphics, this.font, value.label(), x + 12, itemY + 8, color);
			index++;
		}
	}

	private void renderModules(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, float fade) {
		int x = this.panelX + SIDEBAR_WIDTH + 30;
		int startY = this.panelY + 54;
		int width = PANEL_WIDTH - SIDEBAR_WIDTH - 44;

		this.layoutRows(startY);

		for (Row row : this.layoutRows) {
			Module module = row.module;
			boolean hovered = isInside(mouseX, mouseY, x, row.y, width, ROW_HEIGHT);
			float target = hovered ? 1.0F : 0.0F;
			float current = this.hover.getOrDefault(module, 0.0F);
			current += (target - current) * Math.min(1.0F, delta * 14.0F);
			this.hover.put(module, current);

			int background = Theme.lerp(Theme.withAlpha(Theme.CARD, fade), Theme.withAlpha(Theme.CARD_HOVER, fade), current);
			Theme.roundedRect(graphics, x, row.y, width, row.height, 8, background);

			if (module.isEnabled()) {
				Theme.roundedRect(graphics, x, row.y + 7, 3, ROW_HEIGHT - 14, 1, Theme.withAlpha(Theme.ACCENT, fade));
			}

			Theme.text(graphics, this.font, module.name(), x + 14, row.y + 7,
				Theme.withAlpha(module.isEnabled() ? Theme.TEXT : 0xFFC6D4E8, fade));
			Theme.text(graphics, this.font, module.description(), x + 14, row.y + 19,
				Theme.withAlpha(Theme.lerp(Theme.TEXT_DIM, Theme.ACCENT_LIGHT, current), fade));

			if (module.hasSettings()) {
				String hint = this.expanded.contains(module) ? "−" : "+";
				Theme.text(graphics, this.font, hint, x + width - 54, row.y + 13, Theme.withAlpha(Theme.ACCENT_LIGHT, fade));
			}

			this.renderSwitch(graphics, x + width - 38, row.y + (ROW_HEIGHT - 14) / 2, module.isEnabled(), fade);

			if (this.expanded.contains(module)) {
				int settingY = row.y + ROW_HEIGHT + 2;

				for (Setting setting : module.settings()) {
					this.renderSetting(graphics, x, settingY, width, setting, fade);
					settingY += SETTING_HEIGHT;
				}
			}
		}
	}

	private void renderSetting(GuiGraphicsExtractor graphics, int x, int y, int width, Setting setting, float fade) {
		int barX = x + 14;
		int barY = y + 13;
		int barWidth = width - 96;

		Theme.text(graphics, this.font, setting.name(), barX, y + 2, Theme.withAlpha(Theme.TEXT_DIM, fade));
		Theme.roundedRect(graphics, barX, barY, barWidth, 4, 2, Theme.withAlpha(0xFF243B5E, fade));
		Theme.roundedRect(graphics, barX, barY, Math.max(2, (int) (barWidth * setting.fraction())), 4, 2, Theme.withAlpha(Theme.ACCENT, fade));
		Theme.roundedRect(graphics, barX + (int) (barWidth * setting.fraction()) - 2, barY - 3, 4, 10, 2, Theme.withAlpha(0xFFFFFFFF, fade));

		String value = setting.display();
		Theme.text(graphics, this.font, value, x + width - 14 - this.font.width(value), y + 6, Theme.withAlpha(Theme.ACCENT_LIGHT, fade));
	}

	private void layoutRows(int startY) {
		this.layoutRows.clear();
		int y = startY;

		for (Module module : this.visibleModules) {
			int height = ROW_HEIGHT;

			if (this.expanded.contains(module)) {
				height += module.settings().size() * SETTING_HEIGHT + 2;
			}

			Row row = new Row(module, y, height);
			this.layoutRows.add(row);
			y += height + ROW_GAP;
		}
	}

	private void renderSwitch(GuiGraphicsExtractor graphics, int x, int y, boolean on, float fade) {
		int track = on ? Theme.withAlpha(Theme.ACCENT, fade) : Theme.withAlpha(Theme.BAR_OFF, fade);
		Theme.roundedRect(graphics, x, y, 28, 14, 7, track);

		if (on) {
			Theme.roundedGradient(graphics, x, y, 28, 14, 7,
				Theme.withAlpha(Theme.ACCENT_LIGHT, 0.85F * fade), Theme.withAlpha(Theme.ACCENT, fade));
		}

		int knobX = on ? x + 16 : x + 3;
		Theme.roundedRect(graphics, knobX, y + 3, 8, 8, 4, Theme.withAlpha(0xFFFFFFFF, 0.95F * fade));
	}

	private boolean isInside(int mouseX, int mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int button = event.button();

		if (button != 0 && button != 1) {
			return super.mouseClicked(event, doubleClick);
		}

		int mouseX = (int) event.x();
		int mouseY = (int) event.y();

		int sideX = this.panelX + 14;
		int sideY = this.panelY + 54;
		int index = 0;

		for (Category value : Category.values()) {
			int itemY = sideY + index * 30;

			if (isInside(mouseX, mouseY, sideX, itemY, SIDEBAR_WIDTH, 24)) {
				if (this.category != value) {
					this.category = value;
					this.visibleModules.clear();
					this.visibleModules.addAll(ModuleManager.byCategory(value));
					this.hover.clear();
					this.layoutRows(this.panelY + 54);
				}

				return true;
			}

			index++;
		}

		int x = this.panelX + SIDEBAR_WIDTH + 30;
		int width = PANEL_WIDTH - SIDEBAR_WIDTH - 44;

		this.layoutRows(this.panelY + 54);

		for (Row row : this.layoutRows) {
			if (mouseY >= row.y + ROW_HEIGHT && this.expanded.contains(row.module)) {
				int settingY = row.y + ROW_HEIGHT + 2;

				for (Setting setting : row.module.settings()) {
					if (isInside(mouseX, mouseY, x + 14, settingY, width - 96, SETTING_HEIGHT)) {
						if (button == 0) {
							setting.setFromFraction((mouseX - (x + 14)) / (float) (width - 96));
						}

						return true;
					}

					settingY += SETTING_HEIGHT;
				}
			}

			if (!isInside(mouseX, mouseY, x, row.y, width, ROW_HEIGHT)) {
				continue;
			}

			if (button == 1) {
				if (row.module.hasSettings()) {
					if (!this.expanded.remove(row.module)) {
						this.expanded.add(row.module);
					}

					this.layoutRows(this.panelY + 54);
				}

				return true;
			}

			row.module.toggle();
			return true;
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_ESCAPE || event.key() == 344) {
			this.onClose();
			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			this.minecraft.setScreenAndShow(null);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private record Row(Module module, int y, int height) {
	}
}
