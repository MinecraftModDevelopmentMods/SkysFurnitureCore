package zone.moddev.mc.skysfurniturecore.api.surface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import zone.moddev.mc.skysfurniturecore.api.geometry.HollowVesselDefinition;

import net.minecraft.util.math.AxisAlignedBB;

/** Container bounds and a plant presentation shared by block, item display and targeting. */
public final class FlowerContainerDefinition {
	private final AxisAlignedBB bounds;
	private final HollowVesselDefinition shape;
	private final List<AxisAlignedBB> stems;
	private final double displayScale, plantScale, flowerHeight, plantedWidth, plantedHeight;
	private final int stemColour;
	private final boolean dyeColours;

	private FlowerContainerDefinition(Builder builder) {
		this.shape = builder.shape;
		this.bounds = builder.bounds != null ? builder.bounds
			: Objects.requireNonNull(this.shape, "Supply the container shape or bounds").getBounds();
		this.stems = Collections.unmodifiableList(new ArrayList<>(builder.stems));
		this.displayScale = builder.displayScale;
		this.plantScale = builder.plantScale;
		this.flowerHeight = builder.flowerHeight / 16;
		this.plantedWidth = builder.plantedWidth / 16;
		this.plantedHeight = builder.plantedHeight / 16;
		this.stemColour = builder.stemColour;
		this.dyeColours = builder.dyeColours;
	}

	/**
	 * Starts a flower-container presentation with unit scales, flower height eight pixels and no body geometry.
	 * @return a builder requiring either bounds or a hollow shape
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * @return unrotated container bounds in block units; explicit bounds override the hollow shape's bounds
	 */
	public AxisAlignedBB getBounds() {
		return this.bounds;
	}

	/**
	 * @return optional hollow-body construction, or null when only custom bounds were supplied
	 */
	public HollowVesselDefinition getShape() {
		return this.shape;
	}

	/**
	 * @return an unmodifiable list of stem/leaf cuboids relative to the plant centre, in block units
	 */
	public List<AxisAlignedBB> getStems() {
		return this.stems;
	}

	/**
	 * @return uniform scale of the displayed container and its targeting dimensions
	 */
	public double getDisplayScale() {
		return this.displayScale;
	}

	/**
	 * @return additional scale for the plant artwork
	 */
	public double getPlantScale() {
		return this.plantScale;
	}

	/**
	 * @return flower placement height in block units, before the display transform
	 */
	public double getFlowerHeight() {
		return this.flowerHeight;
	}

	/**
	 * @return RGB colour used for solid stem and leaf geometry
	 */
	public int getStemColour() {
		return this.stemColour;
	}

	/**
	 * @return whether the container exposes all sixteen vanilla dye colours
	 */
	public boolean hasVanillaDyeColours() {
		return this.dyeColours;
	}

	/**
	 * Resolves display width for an empty or planted container.
	 * @param planted whether to use the planted display envelope
	 * @return the larger horizontal span multiplied by display scale, in block units
	 */
	public double getDisplayWidth(boolean planted) {
		return (planted ? this.plantedWidth : Math.max(this.bounds.maxX - this.bounds.minX, this.bounds.maxZ - this.bounds.minZ)) * this.displayScale;
	}

	/**
	 * Resolves display height for an empty or planted container.
	 * @param planted whether to use the planted display envelope
	 * @return top height multiplied by display scale, in block units
	 */
	public double getDisplayHeight(boolean planted) {
		return (planted ? this.plantedHeight : this.bounds.maxY) * this.displayScale;
	}


	/**
	 * Declares the container shape, plant geometry, colour and display envelopes shared by block and surface rendering.
	 */
	public static final class Builder {
		private AxisAlignedBB bounds;
		private HollowVesselDefinition shape;
		private final List<AxisAlignedBB> stems = new ArrayList<>();
		private double displayScale = 1, plantScale = 1, flowerHeight = 8, plantedWidth = 16, plantedHeight = 16;
		private int stemColour = 0x145714;
		private boolean dyeColours;
		/**
		 * Enables the sixteen-colour vanilla dye palette for the container.
		 * @return this builder
		 */
		public Builder vanillaDyeColours() {
			this.dyeColours = true;
			return this;
		}

		/**
		 * Overrides the body envelope independently of hollow construction panels.
		 * @param bounds local block-space bounds, or null to derive them from shape
		 * @return this builder
		 */
		public Builder bounds(AxisAlignedBB bounds) {
			this.bounds = bounds;
			return this;
		}

		/**
		 * Supplies hollow construction panels and default outer bounds.
		 * @param shape non-null hollow-vessel definition
		 * @return this builder
		 */
		public Builder shape(HollowVesselDefinition shape) {
			this.shape = Objects.requireNonNull(shape);
			return this;
		}

		/**
		 * Adds all stem/leaf pieces from a named plant definition.
		 * @param stem non-null stem construction
		 * @return this builder
		 */
		public Builder stem(PlantStemDefinition stem) {
			this.stems.addAll(Objects.requireNonNull(stem).getPieces());
			return this;
		}

		/**
		 * Sets uniform container display scale; defaults to one.
		 * @param scale positive finite scale factor
		 * @return this builder
		 */
		public Builder displayScale(double scale) {
			this.displayScale = positive(scale);
			return this;
		}

		/**
		 * Scales the plant artwork separately from the container; defaults to one.
		 * @param scale positive finite scale factor
		 * @return this builder
		 */
		public Builder plantScale(double scale) {
			this.plantScale = positive(scale);
			return this;
		}

		/**
		 * Positions the flower above the local origin; defaults to eight pixels.
		 * @param height positive finite height in pixels
		 * @return this builder
		 */
		public Builder flowerHeightPixels(double height) {
			this.flowerHeight = positive(height);
			return this;
		}

		/**
		 * Sets the selection envelope for a planted display; defaults to 16 pixels.
		 * @param width positive finite width in pixels
		 * @return this builder
		 */
		public Builder plantedWidthPixels(double width) {
			this.plantedWidth = positive(width);
			return this;
		}

		/**
		 * Sets the planted display's top height; defaults to 16 pixels.
		 * @param height positive finite height in pixels
		 * @return this builder
		 */
		public Builder plantedHeightPixels(double height) {
			this.plantedHeight = positive(height);
			return this;
		}

		/**
		 * Sets the solid stem/leaf tint; defaults to dark green, RGB 0x145714.
		 * @param rgb packed RGB colour; no alpha component is required
		 * @return this builder
		 */
		public Builder stemColour(int rgb) {
			this.stemColour = rgb;
			return this;
		}

		/**
		 * Adds one custom solid plant piece.
		 * @param stem non-null cuboid relative to the plant centre, in block units
		 * @return this builder
		 */
		public Builder stem(AxisAlignedBB stem) {
			this.stems.add(Objects.requireNonNull(stem));
			return this;
		}

		/**
		 * Copies the plant pieces and resolves the container's display bounds.
		 * @return the flower-container definition
		 * @throws NullPointerException if neither explicit bounds nor a hollow shape was supplied
		 */
		public FlowerContainerDefinition build() {
			return new FlowerContainerDefinition(this);
		}

		private static double positive(double value) {
			if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Value must be positive and finite"); return value;
		}

	}
}
