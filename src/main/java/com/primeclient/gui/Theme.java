package com.primeclient.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * PrimeClient's blue palette plus the small drawing helpers the HUD and click GUI share.
 */
public final class Theme {
	public static final int ACCENT = 0xFF3B82F6;
	public static final int ACCENT_LIGHT = 0xFF93C5FD;
	public static final int ACCENT_DEEP = 0xFF1D4ED8;
	public static final int TEXT = 0xFFEAF2FF;
	public static final int TEXT_DIM = 0xFF8496B4;
	public static final int PANEL_TOP = 0xF5101A2E;
	public static final int PANEL_BOTTOM = 0xF5080E1A;
	public static final int CARD = 0x66162540;
	public static final int CARD_HOVER = 0x991C3054;
	public static final int BAR_OFF = 0x44FFFFFF;

	private Theme() {
	}

	public static int withAlpha(int color, float factor) {
		int alpha = (int) (((color >>> 24) & 0xFF) * Math.max(0.0F, Math.min(1.0F, factor)));
		return (alpha << 24) | (color & 0x00FFFFFF);
	}

	public static int lerp(int from, int to, float t) {
		t = Math.max(0.0F, Math.min(1.0F, t));
		int a = (int) (((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * t);
		int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
		int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
		int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	public static void rect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
		graphics.fill(x, y, x + width, y + height, color);
	}

	public static void roundedRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int radius, int color) {
		int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));

		if (r == 0) {
			rect(graphics, x, y, width, height, color);
			return;
		}

		for (int row = 0; row < height; row++) {
			int inset = 0;

			if (row < r) {
				double dy = r - row - 0.5D;
				inset = (int) Math.round(r - Math.sqrt(Math.max(0.0D, (double) r * r - dy * dy)));
			} else if (row >= height - r) {
				double dy = row - (height - r) + 0.5D;
				inset = (int) Math.round(r - Math.sqrt(Math.max(0.0D, (double) r * r - dy * dy)));
			}

			graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
		}
	}

	public static void roundedGradient(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int radius, int top, int bottom) {
		int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));

		for (int row = 0; row < height; row++) {
			int inset = 0;

			if (row < r) {
				double dy = r - row - 0.5D;
				inset = (int) Math.round(r - Math.sqrt(Math.max(0.0D, (double) r * r - dy * dy)));
			} else if (row >= height - r) {
				double dy = row - (height - r) + 0.5D;
				inset = (int) Math.round(r - Math.sqrt(Math.max(0.0D, (double) r * r - dy * dy)));
			}

			float t = height <= 1 ? 0.0F : (float) row / (height - 1);
			graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, lerp(top, bottom, t));
		}
	}

	public static void border(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
		graphics.fill(x, y, x + width, y + 1, color);
		graphics.fill(x, y + height - 1, x + width, y + height, color);
		graphics.fill(x, y, x + 1, y + height, color);
		graphics.fill(x + width - 1, y, x + width, y + height, color);
	}

	public static void glow(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int radius, int color, int layers) {
		for (int i = layers; i > 0; i--) {
			float alpha = 0.10F / i;
			roundedRect(graphics, x - i, y - i, width + i * 2, height + i * 2, radius + i, withAlpha(color, alpha));
		}
	}

	public static void text(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color) {
		graphics.text(font, text, x, y, color);
	}

	public static void gradientText(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int from, int to) {
		int cursor = x;
		int length = Math.max(1, text.length());

		for (int i = 0; i < text.length(); i++) {
			String character = String.valueOf(text.charAt(i));
			float t = (float) i / length;
			graphics.text(font, character, cursor, y, lerp(from, to, t));
			cursor += font.width(character);
		}
	}

	public static void gradientTextCentered(GuiGraphicsExtractor graphics, Font font, String text, int centerX, int y, int from, int to) {
		gradientText(graphics, font, text, centerX - font.width(text) / 2, y, from, to);
	}
}
