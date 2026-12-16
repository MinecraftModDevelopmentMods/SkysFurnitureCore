package zone.moddev.mc.skysfurniturecore.api.geometry;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

/** Named model-pixel dimensions for a box, centred in the block unless positioned explicitly. */
public final class FurnitureBounds {

	private FurnitureBounds() { }
	/**
	 * Starts a full-block box centred at X/Z 8 pixels, with its bottom at zero.
	 * @return a builder whose dimensions and positions are in model pixels
	 */
	public static Builder builder() { return new Builder(); }

	/** Model geometry faces south; metadata and model rotations use the same convention. */
	public static AxisAlignedBB rotate(AxisAlignedBB box, EnumFacing facing) {
		switch (facing) {
		case NORTH: return new AxisAlignedBB(1 - box.maxX, box.minY, 1 - box.maxZ, 1 - box.minX, box.maxY, 1 - box.minZ);
		case EAST: return new AxisAlignedBB(box.minZ, box.minY, 1 - box.maxX, box.maxZ, box.maxY, 1 - box.minX);
		case WEST: return new AxisAlignedBB(1 - box.maxZ, box.minY, box.minX, 1 - box.minZ, box.maxY, box.maxX);
		default: return box;
		}
	}

	/**
	 * Box dimensions and position in model pixels; sixteen pixels equal one block.
	 */
	public static final class Builder {
		private double width = 16;
		private double depth = 16;
		private double height = 16;
		private double bottom;
		private double centreX = 8;
		private double centreZ = 8;

		private Builder() { }
		/**
		 * Sets the X span; defaults to 16 pixels.
		 * @param width positive finite width in pixels
		 * @return this builder
		 */
		public Builder widthPixels(double width) { this.width = positive(width); return this; }
		/**
		 * Sets the Z span; defaults to 16 pixels.
		 * @param depth positive finite depth in pixels
		 * @return this builder
		 */
		public Builder depthPixels(double depth) { this.depth = positive(depth); return this; }
		/**
		 * Sets the vertical span; defaults to 16 pixels.
		 * @param height positive finite height in pixels
		 * @return this builder
		 */
		public Builder heightPixels(double height) { this.height = positive(height); return this; }
		/**
		 * Positions the bottom face relative to the block bottom; defaults to zero.
		 * @param bottom finite vertical coordinate in pixels; negative coordinates are allowed
		 * @return this builder
		 */
		public Builder bottomPixels(double bottom) { this.bottom = finite(bottom); return this; }
		/**
		 * Moves the horizontal centre along X; defaults to 8 pixels.
		 * @param centre finite X coordinate in model pixels
		 * @return this builder
		 */
		public Builder centreXPixels(double centre) { this.centreX = finite(centre); return this; }
		/**
		 * Moves the horizontal centre along Z; defaults to 8 pixels.
		 * @param centre finite Z coordinate in model pixels
		 * @return this builder
		 */
		public Builder centreZPixels(double centre) { this.centreZ = finite(centre); return this; }

		/**
		 * Converts the named pixel dimensions to Minecraft block coordinates.
		 * @return a new box with sixteen pixels represented by one block unit
		 */
		public AxisAlignedBB build() {
			return new AxisAlignedBB((this.centreX - this.width / 2) / 16, this.bottom / 16,
				(this.centreZ - this.depth / 2) / 16, (this.centreX + this.width / 2) / 16,
				(this.bottom + this.height) / 16, (this.centreZ + this.depth / 2) / 16);
		}

		private static double finite(double value) {
			if (!Double.isFinite(value)) throw new IllegalArgumentException("Geometry must use finite model-pixel dimensions");
			return value;
		}
		private static double positive(double value) {
			if (finite(value) <= 0) throw new IllegalArgumentException("Box dimensions must be positive");
			return value;
		}
	}
}
