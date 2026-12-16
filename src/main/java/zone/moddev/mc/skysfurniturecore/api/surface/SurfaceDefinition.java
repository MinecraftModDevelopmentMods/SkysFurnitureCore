package zone.moddev.mc.skysfurniturecore.api.surface;

import java.util.Objects;

import zone.moddev.mc.skysfurniturecore.api.seating.HorizontalFurnitureBlock;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

/** A content-owned horizontal placement region in local block coordinates. */
public final class SurfaceDefinition {

	private final String key;
	private final AxisAlignedBB bounds;

	/**
	 * Defines a named placement region directly in local block coordinates.
	 * @param key stable, non-empty surface identity used by the host
	 * @param bounds placement bounds whose maximum Y is the surface height
	 * @throws IllegalArgumentException if key is null or empty
	 * @throws NullPointerException if bounds is null
	 */
	public SurfaceDefinition(String key, AxisAlignedBB bounds) {
		if (key == null || key.isEmpty()) {
			throw new IllegalArgumentException("A surface needs a stable key");
		}

		this.key = key;
		this.bounds = Objects.requireNonNull(bounds);
	}

	/**
	 * @return the stable identity by which the host distinguishes this surface
	 */
	public String getKey() {
		return this.key;
	}

	/** Named dimensions use model pixels: 16 pixels equal one block. Placement is centred by default. */
	public static Builder builder(String key) {
		return new Builder(key);
	}

	/**
	 * @return usable X span in model pixels
	 */
	public double getTopWidthPixels() {
		return (this.bounds.maxX - this.bounds.minX) * 16;
	}

	/**
	 * @return usable Z span in model pixels
	 */
	public double getTopDepthPixels() {
		return (this.bounds.maxZ - this.bounds.minZ) * 16;
	}

	/**
	 * @return surface height above the block bottom in model pixels
	 */
	public double getHeightPixels() {
		return this.getHeight() * 16;
	}

	/**
	 * @return surface height above the block bottom in block units
	 */
	public double getHeight() {
		return this.bounds.maxY;
	}

	/**
	 * @return the unrotated local placement bounds in block units
	 */
	public AxisAlignedBB getBounds() {
		return this.bounds;
	}

	/** Storage model coordinates face south before the host's facing is applied. */
	public AxisAlignedBB getBounds(EnumFacing facing) {
		return HorizontalFurnitureBlock.rotateNorthBounds(this.bounds, facing.getOpposite());
	}

	/**
	 * Finds the surface centre relative to the host centre after rotation.
	 * @param facing host block facing
	 * @return horizontal X offset in block units
	 */
	public double getOffsetX(EnumFacing facing) {
		AxisAlignedBB rotated = this.getBounds(facing);
		return (rotated.minX + rotated.maxX) / 2 - 0.5D;
	}

	/**
	 * Finds the surface centre relative to the host centre after rotation.
	 * @param facing host block facing
	 * @return horizontal Z offset in block units
	 */
	public double getOffsetZ(EnumFacing facing) {
		AxisAlignedBB rotated = this.getBounds(facing);
		return (rotated.minZ + rotated.maxZ) / 2 - 0.5D;
	}

	/**
	 * Tests a hit against the unrotated footprint at or above the placement plane, with a 0.001-block tolerance.
	 * @param x local X coordinate in block units
	 * @param y local height in block units
	 * @param z local Z coordinate in block units
	 * @return whether the point is horizontally inside and no lower than the surface plane
	 */
	public boolean contains(double x, double y, double z) {
		return y >= this.getHeight() - 0.001D && x >= this.bounds.minX - 0.001D
			&& x <= this.bounds.maxX + 0.001D && z >= this.bounds.minZ - 0.001D && z <= this.bounds.maxZ + 0.001D;
	}

	/**
	 * Named dimensions for a centred placement plane; height must be supplied explicitly.
	 */
	public static final class Builder {
		private final String key;
		private double width = 16;
		private double depth = 16;
		private double height = Double.NaN;
		private double offsetX;
		private double offsetZ;

		private Builder(String key) {
			this.key = key;
		}

		/**
		 * Sets usable X width; defaults to 16 pixels.
		 * @param width positive finite width in pixels
		 * @return this builder
		 */
		public Builder topWidthPixels(double width) {
			this.width = width;
			return this;
		}

		/**
		 * Sets usable Z depth; defaults to 16 pixels.
		 * @param depth positive finite depth in pixels
		 * @return this builder
		 */
		public Builder topDepthPixels(double depth) {
			this.depth = depth;
			return this;
		}

		/**
		 * Sets the placement plane above the block bottom; there is no default height.
		 * @param height finite non-negative height in pixels
		 * @return this builder
		 */
		public Builder heightPixels(double height) {
			this.height = height;
			return this;
		}

		/**
		 * Offsets the plane from the block centre along X; defaults to zero.
		 * @param offset finite horizontal offset in pixels
		 * @return this builder
		 */
		public Builder offsetXPixels(double offset) {
			this.offsetX = offset;
			return this;
		}

		/**
		 * Offsets the plane from the block centre along Z; defaults to zero.
		 * @param offset finite horizontal offset in pixels
		 * @return this builder
		 */
		public Builder offsetZPixels(double offset) {
			this.offsetZ = offset;
			return this;
		}

		/**
		 * Validates dimensions and creates a zero-thickness placement plane.
		 * @return the new surface definition
		 * @throws IllegalArgumentException if dimensions are non-finite, width/depth are not positive, or height is missing or negative
		 */
		public SurfaceDefinition build() {
			if (!Double.isFinite(this.width) || this.width <= 0 || !Double.isFinite(this.depth) || this.depth <= 0
					|| !Double.isFinite(this.height) || this.height < 0
					|| !Double.isFinite(this.offsetX) || !Double.isFinite(this.offsetZ)) {
				throw new IllegalArgumentException("A surface needs positive width/depth and an explicit non-negative height in pixels");
			}

			double centreX = 8 + this.offsetX;
			double centreZ = 8 + this.offsetZ;
			return new SurfaceDefinition(this.key, new AxisAlignedBB((centreX - this.width / 2) / 16, this.height / 16,
				(centreZ - this.depth / 2) / 16, (centreX + this.width / 2) / 16, this.height / 16,
				(centreZ + this.depth / 2) / 16));
		}
	}
}
