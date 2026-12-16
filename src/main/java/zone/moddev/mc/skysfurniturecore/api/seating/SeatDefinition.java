package zone.moddev.mc.skysfurniturecore.api.seating;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Content-owned seating geometry; padding raises the outline and sitting position together. */
public final class SeatDefinition {

	/**
	 * Creates the riding entity used by a content mod's seats; Core mounts the player on that entity.
	 */
	@FunctionalInterface
	public interface SeatEntityFactory {
		/**
		 * Creates a seat entity without spawning it into the world.
		 * @param world world receiving the seat
		 * @param position owning furniture block position
		 * @param height rider mount height above the block bottom, in block units
		 * @return the new riding entity
		 */
		FurnitureSeat create(World world, BlockPos position, double height);
	}

	private final AxisAlignedBB outline;
	private final List<AxisAlignedBB> collision;
	private final double height;
	private final double cushion;
	private final Map<EnumFacing, List<AxisAlignedBB>> facingCollision;
	private final boolean rotate;
	private final double tuckDistance;
	private final SeatFrameDefinition frame;
	private final SeatEntityFactory entityFactory;

	private SeatDefinition(Builder builder) {
		this.frame = builder.frame;
		this.entityFactory = builder.entityFactory;
		List<AxisAlignedBB> collisions;
		double inferredHeight;
		if (this.frame == null) {
			this.outline = Objects.requireNonNull(builder.outline, "Supply a seat frame or outline");
			collisions = Collections.singletonList(this.outline);
			inferredHeight = this.outline.maxY - 3D / 16;
		} else {
			this.outline = this.frame.getOutline();
			collisions = this.frame.getCollisions();
			inferredHeight = this.frame.getSittingHeight();
		}

		if (builder.collision != null) {
			collisions = Arrays.asList(builder.collision.clone());
		}

		this.collision = Collections.unmodifiableList(collisions);
		this.height = Double.isNaN(builder.height) ? inferredHeight : builder.height / 16;
		this.cushion = builder.cushion / 16;
		if (this.height < 0) {
			throw new IllegalArgumentException("Seat height cannot be below the block");
		}

		for (AxisAlignedBB box : this.collision) {
			Objects.requireNonNull(box, "Null collision box");
		}

		this.rotate = builder.rotate;
		this.tuckDistance = builder.tuckDistance / 16;
		Map<EnumFacing, List<AxisAlignedBB>> facingCollisions = new EnumMap<>(EnumFacing.class);
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			List<AxisAlignedBB> shapes = builder.facingCollision.get(facing);
			if (shapes == null) {
				shapes = new ArrayList<>();
				for (AxisAlignedBB box : this.collision) {
					shapes.add(this.rotate ? HorizontalFurnitureBlock.rotateNorthBounds(box, facing) : box);
				}
			}
			facingCollisions.put(facing, Collections.unmodifiableList(shapes));
		}
		this.facingCollision = Collections.unmodifiableMap(facingCollisions);
	}

	/**
	 * Starts seating with facing rotation enabled and Core's standard riding entity.
	 * @return a builder; supply a frame or explicit outline before building
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Returns the unrotated outline with optional added padding height.
	 * @param padded whether to include the extra cushion thickness
	 * @return local outline in block units
	 */
	public AxisAlignedBB getOutline(boolean padded) {
		return padded ? this.outline.setMaxY(this.outline.maxY + this.cushion) : this.outline;
	}

	/**
	 * @return unmodifiable unrotated collision boxes in block units
	 */
	public List<AxisAlignedBB> getCollision() {
		return this.collision;
	}

	/**
	 * Calculates rider mount height with optional padding.
	 * @param padded whether to add the extra cushion thickness
	 * @return mount height above the block bottom in block units
	 */
	public double getHeight(boolean padded) {
		return this.height + (padded ? this.cushion : 0);
	}

	/**
	 * @return how far the seat can tuck towards adjacent furniture, in block units
	 */
	public double getTuckDistance() {
		return this.tuckDistance;
	}

	/**
	 * @return optional shared frame geometry, or null for a custom outlined seat
	 */
	public SeatFrameDefinition getFrame() {
		return this.frame;
	}

	/**
	 * Invokes the configured entity factory without spawning its result.
	 * @param world target world
	 * @param pos owning block position
	 * @param height mount height above the block bottom in block units
	 * @return the created riding entity
	 */
	public FurnitureSeat createSeat(World world, BlockPos pos, double height) {
		return this.entityFactory.create(world, pos, height);
	}

	/**
	 * Returns an outline rotated for the host, unless rotation was disabled.
	 * @param facing horizontal host facing
	 * @return local outline in block units
	 */
	public AxisAlignedBB getOutline(EnumFacing facing) {
		return this.rotate ? HorizontalFurnitureBlock.rotateNorthBounds(this.outline, facing) : this.outline;
	}

	/**
	 * Returns physical collision for a host facing, including explicit per-facing overrides.
	 * @param facing host facing
	 * @return unmodifiable local collision boxes in block units
	 */
	public List<AxisAlignedBB> getCollision(EnumFacing facing) {
		return this.facingCollision.getOrDefault(facing, this.collision);
	}

	/**
	 * Combines seat geometry, rider height, collision and the content mod's riding entity factory.
	 */
	public static final class Builder {
		private AxisAlignedBB outline;
		private AxisAlignedBB[] collision;
		private double height = Double.NaN;
		private double cushion;
		private boolean rotate = true;
		private double tuckDistance;
		private SeatFrameDefinition frame;
		private SeatEntityFactory entityFactory = FurnitureSeat::new;
		private final Map<EnumFacing, List<AxisAlignedBB>> facingCollision =
			new EnumMap<>(EnumFacing.class);

		private Builder() { }

		/**
		 * Supplies custom selection geometry when no shared frame is used.
		 * @param outline non-null north-facing box in local block units
		 * @return this builder
		 */
		public Builder outline(AxisAlignedBB outline) {
			this.outline = Objects.requireNonNull(outline);
			return this;
		}

		/**
		 * Derives selection, collision and rider height from a shared frame.
		 * @param frame non-null frame definition; takes precedence over an explicit outline
		 * @return this builder
		 */
		public Builder frame(SeatFrameDefinition frame) {
			this.frame = Objects.requireNonNull(frame);
			return this;
		}

		/**
		 * Uses a content mod's registered entity type for sitting.
		 * @param factory non-null factory; defaults to FurnitureSeat's constructor
		 * @return this builder
		 */
		public Builder entityFactory(SeatEntityFactory factory) {
			this.entityFactory = Objects.requireNonNull(factory);
			return this;
		}

		/**
		 * Overrides physical collision independently of the outline; the array is copied.
		 * @param shapes local north-facing boxes in block units; an empty list disables collision
		 * @return this builder
		 */
		public Builder collision(AxisAlignedBB... shapes) {
			this.collision = shapes.clone();
			return this;
		}

		/**
		 * Overrides the rider mount height inferred from the frame or outline.
		 * @param height finite non-negative height in pixels
		 * @return this builder
		 */
		public Builder seatHeightPixels(double height) {
			this.height = finite(height);
			return this;
		}

		/**
		 * Adds optional padding to padded outline and mount-height queries.
		 * @param thickness finite non-negative padding thickness in pixels; defaults to zero
		 * @return this builder
		 */
		public Builder cushionThicknessPixels(double thickness) {
			this.cushion = finite(thickness);
			return this;
		}

		/**
		 * Sets how far the chair may move towards an adjacent table.
		 * @param distance finite non-negative distance in pixels; defaults to zero
		 * @return this builder
		 */
		public Builder tuckDistancePixels(double distance) {
			this.tuckDistance = finite(distance);
			return this;
		}

		/**
		 * Controls automatic rotation of the outline and default collision boxes.
		 * @param rotate true to rotate with horizontal facing; defaults to true
		 * @return this builder
		 */
		public Builder rotateWithFacing(boolean rotate) {
			this.rotate = rotate;
			return this;
		}

		/**
		 * Overrides collision for a single facing without affecting other facings.
		 * @param facing horizontal block facing
		 * @param shapes already oriented local boxes in block units; the array is copied
		 * @return this builder
		 * @throws IllegalArgumentException if facing is vertical
		 */
		public Builder collisionForFacing(EnumFacing facing, AxisAlignedBB... shapes) {
			if (!facing.getAxis().isHorizontal()) throw new IllegalArgumentException("Seats face horizontally");
			for (AxisAlignedBB box : shapes) Objects.requireNonNull(box, "Null collision box");
			this.facingCollision.put(facing, Collections.unmodifiableList(Arrays.asList(shapes.clone())));
			return this;
		}

		/**
		 * Resolves geometry and height, then caches facing-specific collision.
		 * @return the seating definition
		 * @throws NullPointerException if neither a frame nor an outline was supplied
		 * @throws IllegalArgumentException if the mount height is below the block
		 */
		public SeatDefinition build() {
			return new SeatDefinition(this);
		}

		private static double finite(double value) {
			if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException("Seat dimensions must be finite and non-negative");
			return value;
		}
	}
}
