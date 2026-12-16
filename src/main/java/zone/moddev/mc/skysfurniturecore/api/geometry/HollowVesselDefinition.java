package zone.moddev.mc.skysfurniturecore.api.geometry;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.util.math.AxisAlignedBB;

/** A rectangular hollow body, with named dimensions shared by its model panels and bounds. */
public final class HollowVesselDefinition {

	private final AxisAlignedBB bounds;
	private final Map<String, AxisAlignedBB> parts;

	private HollowVesselDefinition(Builder builder) {
		double depth = Double.isNaN(builder.depth) ? builder.width : builder.depth;
		double base = Double.isNaN(builder.base) ? builder.wall : builder.base;
		if (builder.width <= 2 * builder.wall || depth <= 2 * builder.wall || builder.height <= base
				|| builder.overlap > builder.wall / 2) {
			throw new IllegalArgumentException("Vessel walls and base must leave a usable interior");
		}

		double left = 8 - builder.width / 2;
		double right = 8 + builder.width / 2;
		double rear = 8 - depth / 2;
		double front = 8 + depth / 2;
		double innerLeft = left + builder.wall - builder.overlap;
		double innerRight = right - builder.wall + builder.overlap;
		Map<String, AxisAlignedBB> panels = new LinkedHashMap<>();
		panels.put("front", pixels(innerLeft, 0, rear, innerRight, builder.height, rear + builder.wall));
		panels.put("back", pixels(innerLeft, 0, front - builder.wall, innerRight, builder.height, front));
		panels.put("base", pixels(innerLeft, 0, rear + builder.wall, innerRight, base, front - builder.wall));
		panels.put("right", pixels(right - builder.wall, 0, rear, right, builder.height, front));
		panels.put("left", pixels(left, 0, rear, left + builder.wall, builder.height, front));
		this.parts = Collections.unmodifiableMap(panels);
		this.bounds = pixels(left, 0, rear, right, builder.height, front);
	}

	/**
	 * Starts an eight-pixel-wide, eight-pixel-high hollow body with one-pixel walls.
	 * @return a builder whose unspecified depth follows width and whose base follows wall thickness
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * @return outer body bounds in local block units
	 */
	public AxisAlignedBB getBounds() {
		return this.bounds;
	}

	/**
	 * @return an unmodifiable map of front, back, base, right and left panel boxes in block units
	 */
	public Map<String, AxisAlignedBB> getModelParts() {
		return this.parts;
	}

	private static AxisAlignedBB pixels(double left, double bottom, double rear, double right, double top, double front) {
		return new AxisAlignedBB(left / 16, bottom / 16, rear / 16, right / 16, top / 16, front / 16);
	}

	/**
	 * Sets shared hollow-body dimensions used by selection bounds and generated glass panels.
	 */
	public static final class Builder {
		private double width = 8;
		private double depth = Double.NaN;
		private double height = 8;
		private double wall = 1;
		private double base = Double.NaN;
		private double overlap;

		private Builder() { }

		/**
		 * Sets outer X width; defaults to 8 pixels.
		 * @param value positive finite width in pixels
		 * @return this builder
		 */
		public Builder widthPixels(double value) {
			this.width = positive(value);
			return this;
		}

		/**
		 * Overrides outer Z depth; otherwise it equals width.
		 * @param value positive finite depth in pixels
		 * @return this builder
		 */
		public Builder depthPixels(double value) {
			this.depth = positive(value);
			return this;
		}

		/**
		 * Sets total height; defaults to 8 pixels.
		 * @param value positive finite height in pixels
		 * @return this builder
		 */
		public Builder heightPixels(double value) {
			this.height = positive(value);
			return this;
		}

		/**
		 * Sets side-wall thickness; defaults to one pixel.
		 * @param value positive finite thickness leaving a usable interior
		 * @return this builder
		 */
		public Builder wallThicknessPixels(double value) {
			this.wall = positive(value);
			return this;
		}

		/**
		 * Overrides base thickness; otherwise it follows wall thickness.
		 * @param value positive finite base thickness less than total height
		 * @return this builder
		 */
		public Builder baseThicknessPixels(double value) {
			this.base = positive(value);
			return this;
		}

		/**
		 * Overlaps meeting panels to hide seams; defaults to zero.
		 * @param value finite non-negative overlap, no greater than half the wall thickness
		 * @return this builder
		 */
		public Builder panelOverlapPixels(double value) {
			if (!Double.isFinite(value) || value < 0) {
				throw new IllegalArgumentException("Panel overlap must be finite and non-negative");
			}
			this.overlap = value;
			return this;
		}

		/**
		 * Validates a usable interior and creates the five panel boxes.
		 * @return the hollow-body definition
		 * @throws IllegalArgumentException if walls, base or overlap eliminate the usable interior
		 */
		public HollowVesselDefinition build() {
			return new HollowVesselDefinition(this);
		}

		private static double positive(double value) {
			if (!Double.isFinite(value) || value <= 0) {
				throw new IllegalArgumentException("Vessel dimensions must be finite and positive");
			}
			return value;
		}
	}
}
