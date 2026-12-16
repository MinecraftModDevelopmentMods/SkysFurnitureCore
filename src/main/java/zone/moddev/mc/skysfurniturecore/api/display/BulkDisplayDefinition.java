package zone.moddev.mc.skysfurniturecore.api.display;

import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;

import net.minecraft.util.math.AxisAlignedBB;

/** Optional reusable pile artwork, fitted to a content-supplied display volume. */
public final class BulkDisplayDefinition {
	private final AxisAlignedBB volume;
	private BulkDisplayDefinition(Builder builder) {
		this.volume = FurnitureBounds.builder().widthPixels(builder.width).depthPixels(builder.depth)
			.heightPixels(builder.height).bottomPixels(builder.bottom).build();
	}
	/**
	 * Starts an octagonal contents pile fitted to a centred full-block volume.
	 * @return a builder for the usable pile volume, specified in pixels
	 */
	public static Builder octagonalPile() { return new Builder(); }
	/**
	 * @return local block-space bounds inside which the pile is fitted
	 */
	public AxisAlignedBB getVolume() { return this.volume; }

	/**
	 * Bounds the reusable pile artwork; these dimensions do not change storage capacity.
	 */
	public static final class Builder {
		private double width = 16, depth = 16, height = 16, bottom;
		/**
		 * Sets the pile volume's X span; defaults to 16 pixels.
		 * @param width positive finite width in pixels
		 * @return this builder
		 */
		public Builder widthPixels(double width) { this.width = width; return this; }
		/**
		 * Sets the pile volume's Z span; defaults to 16 pixels.
		 * @param depth positive finite depth in pixels
		 * @return this builder
		 */
		public Builder depthPixels(double depth) { this.depth = depth; return this; }
		/**
		 * Sets the pile volume's vertical span; defaults to 16 pixels.
		 * @param height positive finite height in pixels
		 * @return this builder
		 */
		public Builder heightPixels(double height) { this.height = height; return this; }
		/**
		 * Positions the volume's bottom; defaults to zero.
		 * @param bottom finite vertical coordinate in pixels
		 * @return this builder
		 */
		public Builder bottomPixels(double bottom) { this.bottom = bottom; return this; }
		/**
		 * Creates the pile volume using FurnitureBounds' dimension validation.
		 * @return the bulk display definition
		 */
		public BulkDisplayDefinition build() { return new BulkDisplayDefinition(this); }
	}
}
