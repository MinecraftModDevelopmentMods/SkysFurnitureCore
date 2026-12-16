package zone.moddev.mc.skysfurniturecore.api.seating;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.util.math.AxisAlignedBB;

/** Seat-panel selection with independently supported arms and back, for multipart upholstered chairs. */
public final class UpholsteredSeatDefinition {

	private final Map<String, AxisAlignedBB> parts;
	private final double sittingHeight;

	private UpholsteredSeatDefinition(Builder builder) {
		double depth = Double.isNaN(builder.depth) ? builder.width : builder.depth;
		double thickness = Double.isNaN(builder.thickness) ? builder.armWidth : builder.thickness;
		double backThickness = Double.isNaN(builder.backThickness) ? builder.armWidth : builder.backThickness;
		if (builder.top <= thickness || builder.width <= builder.armWidth || depth <= backThickness
				|| builder.riderInset > builder.top) {
			throw new IllegalArgumentException("The seat, arms and back must leave room for the rider");
		}

		double left = 8 - builder.width / 2;
		double right = 8 + builder.width / 2;
		double rear = builder.centreZ - depth / 2;
		double front = builder.centreZ + depth / 2;
		double overhang = builder.armWidth / 2;
		Map<String, AxisAlignedBB> pieces = new LinkedHashMap<>();
		pieces.put("seat", pixels(left, builder.top - thickness, rear, right, builder.top, front));
		pieces.put("left_arm", pixels(left - overhang, 0, rear, left + overhang, builder.top + builder.armHeight, front));
		pieces.put("right_arm", pixels(right - overhang, 0, rear, right + overhang, builder.top + builder.armHeight, front));
		pieces.put("back", pixels(left + overhang, 0, front - backThickness / 2,
			right - overhang, builder.top + builder.backHeight, front + backThickness / 2));
		this.parts = Collections.unmodifiableMap(pieces);
		this.sittingHeight = (builder.top - builder.riderInset) / 16;
	}

	/**
	 * Starts a fourteen-pixel-wide seat at height eight, with two-pixel arms and a three-pixel rider inset.
	 * @return a builder whose seat depth, seat thickness and back thickness have inferred defaults
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * @return the seat-panel selection box in block units; arms/back remain separate physical supports
	 */
	public AxisAlignedBB getOutline() {
		return this.parts.get("seat");
	}

	/**
	 * @return a new array of seat, arm and back collision boxes in block units
	 */
	public AxisAlignedBB[] getCollisionBoxes() {
		return this.parts.values().toArray(new AxisAlignedBB[0]);
	}

	/**
	 * @return rider mount height above the block bottom in block units
	 */
	public double getSittingHeight() {
		return this.sittingHeight;
	}

	/**
	 * @return unmodifiable named seat, arm and back construction pieces in block units
	 */
	public Map<String, AxisAlignedBB> getModelParts() {
		return this.parts;
	}

	private static AxisAlignedBB pixels(double left, double bottom, double rear, double right, double top, double front) {
		return new AxisAlignedBB(left / 16, bottom / 16, rear / 16, right / 16, top / 16, front / 16);
	}

	/**
	 * Defines the lower seat cell of an upholstered multipart chair; a separate backrest definition can describe its upper cell.
	 */
	public static final class Builder {
		private double width = 14;
		private double depth = Double.NaN;
		private double top = 8;
		private double thickness = Double.NaN;
		private double centreZ = 8;
		private double armWidth = 2;
		private double armHeight = 4;
		private double backHeight = 8;
		private double backThickness = Double.NaN;
		private double riderInset = 3;

		private Builder() { }

		/**
		 * Sets bare seat width; defaults to fourteen pixels.
		 * @param value positive finite width in pixels
		 * @return this builder
		 */
		public Builder seatWidthPixels(double value) {
			this.width = positive(value);
			return this;
		}

		/**
		 * Overrides seat depth; otherwise it equals the seat width.
		 * @param value positive finite depth in pixels
		 * @return this builder
		 */
		public Builder seatDepthPixels(double value) {
			this.depth = positive(value);
			return this;
		}

		/**
		 * Sets seat-top height above the cell bottom; defaults to eight pixels.
		 * @param value positive finite height in pixels
		 * @return this builder
		 */
		public Builder seatTopHeightPixels(double value) {
			this.top = positive(value);
			return this;
		}

		/**
		 * Overrides seat-panel thickness; otherwise it follows arm width.
		 * @param value positive finite thickness below the seat-top height
		 * @return this builder
		 */
		public Builder seatThicknessPixels(double value) {
			this.thickness = positive(value);
			return this;
		}

		/**
		 * Moves the seat's front-to-back centre; defaults to eight pixels.
		 * @param value finite local Z coordinate in pixels
		 * @return this builder
		 */
		public Builder centreZPixels(double value) {
			this.centreZ = finite(value);
			return this;
		}

		/**
		 * Sets arm width and default seat/back thickness; defaults to two pixels.
		 * @param value positive finite width leaving usable sitting space
		 * @return this builder
		 */
		public Builder armWidthPixels(double value) {
			this.armWidth = positive(value);
			return this;
		}

		/**
		 * Sets arm height above the seat top; defaults to four pixels.
		 * @param value positive finite height in pixels
		 * @return this builder
		 */
		public Builder armHeightAboveSeatPixels(double value) {
			this.armHeight = positive(value);
			return this;
		}

		/**
		 * Sets the lower-cell back height above the seat; defaults to eight pixels.
		 * @param value positive finite height in pixels
		 * @return this builder
		 */
		public Builder backHeightAboveSeatPixels(double value) {
			this.backHeight = positive(value);
			return this;
		}

		/**
		 * Overrides back-panel thickness; otherwise it follows arm width.
		 * @param value positive finite thickness smaller than seat depth
		 * @return this builder
		 */
		public Builder backThicknessPixels(double value) {
			this.backThickness = positive(value);
			return this;
		}

		/**
		 * Lowers the riding entity below the seat top; defaults to three pixels.
		 * @param value finite non-negative inset no greater than seat-top height
		 * @return this builder
		 */
		public Builder riderInsetPixels(double value) {
			this.riderInset = nonNegative(value);
			return this;
		}

		/**
		 * Creates the seat panel and independent arm/back supports after validating rider space.
		 * @return the upholstered-seat definition
		 * @throws IllegalArgumentException if its panels or rider inset do not fit
		 */
		public UpholsteredSeatDefinition build() {
			return new UpholsteredSeatDefinition(this);
		}

	}

	private static double finite(double value) {
		if (!Double.isFinite(value)) {
			throw new IllegalArgumentException("Seat dimensions must be finite");
		}
		return value;
	}

	private static double nonNegative(double value) {
		if (finite(value) < 0) {
			throw new IllegalArgumentException("Seat dimensions must be non-negative");
		}
		return value;
	}

	private static double positive(double value) {
		if (nonNegative(value) == 0) {
			throw new IllegalArgumentException("Seat dimensions must be positive");
		}
		return value;
	}
}
