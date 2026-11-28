package com.primeclient.module;

/**
 * A simple numeric module setting. The click GUI draws it as a bar you click to change.
 */
public class Setting {
	private final String name;
	private final double min;
	private final double max;
	private final double step;
	private double value;

	public Setting(String name, double value, double min, double max, double step) {
		this.name = name;
		this.min = min;
		this.max = max;
		this.step = step <= 0.0D ? 0.01D : step;
		this.value = clamp(value);
	}

	public String name() {
		return this.name;
	}

	public double value() {
		return this.value;
	}

	public float valuef() {
		return (float) this.value;
	}

	public int valuei() {
		return (int) Math.round(this.value);
	}

	public void set(double next) {
		this.value = clamp(next);
	}

	public void setFromFraction(float fraction) {
		float clamped = Math.max(0.0F, Math.min(1.0F, fraction));
		double raw = this.min + (this.max - this.min) * clamped;
		this.value = clamp(Math.round(raw / this.step) * this.step);
	}

	public float fraction() {
		if (this.max - this.min <= 0.0D) {
			return 0.0F;
		}

		return (float) ((this.value - this.min) / (this.max - this.min));
	}

	public String display() {
		if (this.step >= 1.0D) {
			return String.valueOf(this.valuei());
		}

		return String.format("%.1f", this.value);
	}

	private double clamp(double candidate) {
		return Math.max(this.min, Math.min(this.max, candidate));
	}
}
