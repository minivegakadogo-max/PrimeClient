package com.primeclient.module;

/**
 * A single toggleable feature. HUD elements are modules too, so every element can be switched
 * on and off from the click GUI and listed in the array list.
 */
public class Module {
	private final String name;
	private final String description;
	private final Category category;
	private boolean enabled;

	public Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	public String name() {
		return this.name;
	}

	public String description() {
		return this.description;
	}

	public Category category() {
		return this.category;
	}

	public boolean isEnabled() {
		return this.enabled;
	}

	public void toggle() {
		this.setEnabled(!this.enabled);
	}

	public void setEnabled(boolean enabled) {
		if (this.enabled == enabled) {
			return;
		}

		this.enabled = enabled;

		if (enabled) {
			this.onEnable();
		} else {
			this.onDisable();
		}
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	public void onTick() {
	}
}
