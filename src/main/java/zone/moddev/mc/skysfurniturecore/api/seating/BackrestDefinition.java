package zone.moddev.mc.skysfurniturecore.api.seating;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.util.math.AxisAlignedBB;

/** A per-cell backrest with optional wings and crown; content chooses dimensions and part placement. */
public final class BackrestDefinition {

	private final AxisAlignedBB outline;
	private final Map<String, AxisAlignedBB> parts;

	private BackrestDefinition(Builder builder) {
		double wingHeight = Double.isNaN(builder.wingHeight) ? builder.height : builder.wingHeight;
		double wingDepth = Double.isNaN(builder.wingDepth) ? builder.depth : builder.wingDepth;
		double inset = Double.isNaN(builder.selectionInset) ? builder.wingWidth / 2 : builder.selectionInset;
		if (builder.width <= 2 * builder.wingWidth || 2 * inset >= builder.width || wingHeight > builder.height
				|| builder.crownHeight > builder.height || builder.backThickness > wingDepth) {
			throw new IllegalArgumentException("Backrest panels and wings must fit the declared section");
		}

		double left = 8 - builder.width / 2;
		double right = 8 + builder.width / 2;
		double front = 16;
		Map<String, AxisAlignedBB> pieces = new LinkedHashMap<>();
		pieces.put("left_wing", pixels(left, 0, front - wingDepth, left + builder.wingWidth, wingHeight, front));
		pieces.put("right_wing", pixels(right - builder.wingWidth, 0, front - wingDepth, right, wingHeight, front));
		pieces.put("back", pixels(left + builder.wingWidth, 0, front - builder.backThickness,
			right - builder.wingWidth, wingHeight, front));
		if (builder.crownHeight > 0) {
			double depth = Double.isNaN(builder.crownDepth) ? builder.depth : builder.crownDepth;
			pieces.put("crown", pixels(left + builder.wingWidth, builder.height - builder.crownHeight,
				front - depth - builder.backThickness / 2, right - builder.wingWidth,
				builder.height, front - builder.backThickness / 2));
		}
		this.outline = pixels(left + inset, 0, front - builder.depth, right - inset, builder.height, front);
		this.parts = Collections.unmodifiableMap(pieces);
	}

	/**
	 * Starts a sixteen-pixel-wide/high backrest with an eight-pixel envelope, two-pixel wings and no crown.
	 * @return a builder using model-pixel dimensions
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * @return the authored backrest selection envelope in block units, including the configured side inset
	 */
	public AxisAlignedBB getOutline() {
		return this.outline;
	}

	/**
	 * @return a new array of solid back, wing and optional crown boxes in block units
	 */
	public AxisAlignedBB[] getCollisionBoxes() {
		return this.parts.values().toArray(new AxisAlignedBB[0]);
	}

	/**
	 * @return unmodifiable named construction pieces in block units
	 */
	public Map<String, AxisAlignedBB> getModelParts() {
		return this.parts;
	}

	private static AxisAlignedBB pixels(double left, double bottom, double rear, double right, double top, double front) {
		return new AxisAlignedBB(left / 16, bottom / 16, rear / 16, right / 16, top / 16, front / 16);
	}

	/**
	 * Defines one backrest cell; omitted wing height/depth follow the overall section dimensions.
	 */
	public static final class Builder {
		private double width = 16;
		private double height = 16;
		private double depth = 8;
		private double wingWidth = 2;
		private double wingHeight = Double.NaN;
		private double wingDepth = Double.NaN;
		private double backThickness = 2;
		private double selectionInset = Double.NaN;
		private double crownHeight;
		private double crownDepth = Double.NaN;

		private Builder() { }

		/**
		 * Sets total backrest width; defaults to sixteen pixels.
		 * @param value positive finite width in pixels
		 * @return this builder
		 */
		public Builder widthPixels(double value) {
			this.width = positive(value);
			return this;
		}

		/**
		 * Sets total section height; defaults to sixteen pixels.
		 * @param value positive finite height in pixels
		 * @return this builder
		 */
		public Builder heightPixels(double value) {
			this.height = positive(value);
			return this;
		}

		/**
		 * Sets selection-envelope depth and default wing/crown depth; defaults to eight pixels.
		 * @param value positive finite depth in pixels
		 * @return this builder
		 */
		public Builder depthPixels(double value) {
			this.depth = positive(value);
			return this;
		}

		/**
		 * Sets each side wing's width; defaults to two pixels.
		 * @param value positive finite width leaving space for the back panel
		 * @return this builder
		 */
		public Builder wingWidthPixels(double value) {
			this.wingWidth = positive(value);
			return this;
		}

		/**
		 * Overrides wing height; otherwise it follows section height.
		 * @param value positive finite height no greater than section height, in pixels
		 * @return this builder
		 */
		public Builder wingHeightPixels(double value) {
			this.wingHeight = positive(value);
			return this;
		}

		/**
		 * Overrides wing depth; otherwise it follows the selection-envelope depth.
		 * @param value positive finite depth in pixels
		 * @return this builder
		 */
		public Builder wingDepthPixels(double value) {
			this.wingDepth = positive(value);
			return this;
		}

		/**
		 * Sets the central back panel's thickness; defaults to two pixels.
		 * @param value positive finite thickness no greater than wing depth
		 * @return this builder
		 */
		public Builder backThicknessPixels(double value) {
			this.backThickness = positive(value);
			return this;
		}

		/**
		 * Insets the selection box from each outer side; otherwise it uses half the wing width.
		 * @param value finite non-negative inset in pixels
		 * @return this builder
		 */
		public Builder selectionSideInsetPixels(double value) {
			this.selectionInset = nonNegative(value);
			return this;
		}

		/**
		 * Adds a crown panel at the section top; defaults to zero, meaning no crown.
		 * @param value finite non-negative crown height no greater than section height
		 * @return this builder
		 */
		public Builder crownHeightPixels(double value) {
			this.crownHeight = nonNegative(value);
			return this;
		}

		/**
		 * Overrides crown depth; otherwise it follows the section's depth.
		 * @param value positive finite depth in pixels
		 * @return this builder
		 */
		public Builder crownDepthPixels(double value) {
			this.crownDepth = positive(value);
			return this;
		}

		/**
		 * Validates the back, wings, crown and selection envelope before creating their boxes.
		 * @return the backrest definition
		 * @throws IllegalArgumentException if the pieces cannot fit the section
		 */
		public BackrestDefinition build() {
			return new BackrestDefinition(this);
		}

	}

	private static double nonNegative(double value) {
		if (!Double.isFinite(value) || value < 0) {
			throw new IllegalArgumentException("Backrest dimensions must be finite and non-negative");
		}
		return value;
	}

	private static double positive(double value) {
		if (nonNegative(value) == 0) {
			throw new IllegalArgumentException("Backrest dimensions must be positive");
		}
		return value;
	}
}
