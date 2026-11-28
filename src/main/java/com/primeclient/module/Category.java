package com.primeclient.module;

/**
 * The click GUI tabs.
 */
public enum Category {
	HUD("HUD"),
	VISUAL("Visual"),
	PLAYER("Player"),
	MISC("Misc");

	private final String label;

	Category(String label) {
		this.label = label;
	}

	public String label() {
		return this.label;
	}
}
