package com.primeclient.module;

/**
 * The click GUI tabs.
 */
public enum Category {
	COMBAT("Combat"),
	MOVEMENT("Movement"),
	PLAYER("Player"),
	VISUAL("Visual"),
	MISC("Misc"),
	HUD("HUD");

	private final String label;

	Category(String label) {
		this.label = label;
	}

	public String label() {
		return this.label;
	}
}
