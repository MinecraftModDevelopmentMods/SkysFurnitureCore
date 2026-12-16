package zone.moddev.mc.skysfurniturecore.api.surface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.math.AxisAlignedBB;

/** A centred stem and optional side leaves, expressed in model pixels instead of cuboid coordinates. */
public final class PlantStemDefinition {

	/**
	 * Horizontal side of the authored stem on which a leaf is attached.
	 */
	public enum Side {
		/**
		 * Leaf extends towards negative X from the stem centre.
		 */
		LEFT,

		/**
		 * Leaf extends towards positive X from the stem centre.
		 */
		RIGHT
	}

	private final List<AxisAlignedBB> pieces;

	private PlantStemDefinition(Builder builder) {
		if (builder.top <= builder.bottom) {
			throw new IllegalArgumentException("The stem top must be above its bottom");
		}
		double halfWidth = builder.width / 2;
		List<AxisAlignedBB> parts = new ArrayList<>();
		parts.add(pixels(-halfWidth, builder.bottom, -halfWidth, halfWidth, builder.top, halfWidth));
		for (Leaf leaf : builder.leaves) {
			double thickness = Double.isNaN(leaf.thickness) ? builder.width * 2 / 3 : leaf.thickness;
			if (leaf.top <= leaf.bottom || leaf.bottom < builder.bottom || leaf.top > builder.top || leaf.reach <= halfWidth) {
				throw new IllegalArgumentException("Leaves must meet the stem and fit between its ends");
			}
			double left = leaf.side == Side.LEFT ? -leaf.reach : halfWidth;
			double right = leaf.side == Side.LEFT ? -halfWidth : leaf.reach;
			parts.add(pixels(left, leaf.bottom, -thickness / 2, right, leaf.top, thickness / 2));
		}
		this.pieces = Collections.unmodifiableList(parts);
	}

	/**
	 * Starts a centred half-pixel-wide stem rising from zero to eight pixels, with no leaves.
	 * @return a builder using model-pixel dimensions
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * @return unmodifiable stem and leaf cuboids, relative to the stem centre, in block units
	 */
	public List<AxisAlignedBB> getPieces() {
		return this.pieces;
	}

	private static AxisAlignedBB pixels(double left, double bottom, double rear, double right, double top, double front) {
		return new AxisAlignedBB(left / 16, bottom / 16, rear / 16, right / 16, top / 16, front / 16);
	}

	/**
	 * Declares a vertical stem and optional leaves that must fit between its lower and upper ends.
	 */
	public static final class Builder {
		private double width = 0.5;
		private double bottom;
		private double top = 8;
		private final List<Leaf> leaves = new ArrayList<>();

		private Builder() { }

		/**
		 * Sets the square stem width; defaults to half a pixel.
		 * @param value positive finite width in pixels
		 * @return this builder
		 */
		public Builder widthPixels(double value) {
			this.width = positive(value);
			return this;
		}

		/**
		 * Sets stem-bottom height; defaults to zero.
		 * @param value finite non-negative height in pixels
		 * @return this builder
		 */
		public Builder bottomPixels(double value) {
			this.bottom = nonNegative(value);
			return this;
		}

		/**
		 * Sets stem-top height; defaults to eight pixels.
		 * @param value positive finite height above the bottom in pixels
		 * @return this builder
		 */
		public Builder topPixels(double value) {
			this.top = positive(value);
			return this;
		}

		/**
		 * Begins a side leaf; finish with add() to include it in the plant.
		 * @param side non-null left or right side
		 * @return the leaf builder
		 */
		public Leaf leaf(Side side) {
			return new Leaf(this, java.util.Objects.requireNonNull(side));
		}

		/**
		 * Validates stem/leaf contact and creates the solid cuboids.
		 * @return the plant construction
		 * @throws IllegalArgumentException if the stem has no height or a leaf misses or exceeds it
		 */
		public PlantStemDefinition build() {
			return new PlantStemDefinition(this);
		}
	}

	/**
	 * One solid side leaf attached to the stem, with optional depth inferred from stem thickness.
	 */
	public static final class Leaf {
		private final Builder owner;
		private final Side side;
		private double bottom;
		private double top;
		private double reach;
		private double thickness = Double.NaN;

		private Leaf(Builder owner, Side side) {
			this.owner = owner;
			this.side = side;
		}

		/**
		 * Sets the leaf's lower edge.
		 * @param value finite non-negative height within the stem's ends, in pixels
		 * @return this leaf builder
		 */
		public Leaf bottomPixels(double value) {
			this.bottom = nonNegative(value);
			return this;
		}

		/**
		 * Sets the leaf's upper edge.
		 * @param value positive finite height above its lower edge and within the stem, in pixels
		 * @return this leaf builder
		 */
		public Leaf topPixels(double value) {
			this.top = positive(value);
			return this;
		}

		/**
		 * Sets horizontal reach from the stem centre, including the stem's half-width.
		 * @param value positive finite reach extending beyond the stem edge, in pixels
		 * @return this leaf builder
		 */
		public Leaf reachFromCentrePixels(double value) {
			this.reach = positive(value);
			return this;
		}

		/**
		 * Overrides front-to-back leaf thickness; otherwise it is two thirds of stem width.
		 * @param value positive finite thickness in pixels
		 * @return this leaf builder
		 */
		public Leaf thicknessPixels(double value) {
			this.thickness = positive(value);
			return this;
		}

		/**
		 * Adds this leaf to its plant; geometry is validated when the plant is built.
		 * @return the parent plant builder
		 */
		public Builder add() {
			this.owner.leaves.add(this);
			return this.owner;
		}
	}

	private static double nonNegative(double value) {
		if (!Double.isFinite(value) || value < 0) {
			throw new IllegalArgumentException("Plant dimensions must be finite and non-negative");
		}
		return value;
	}

	private static double positive(double value) {
		if (nonNegative(value) == 0) {
			throw new IllegalArgumentException("Plant dimensions must be positive");
		}
		return value;
	}
}
