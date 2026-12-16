package zone.moddev.mc.skysfurniturecore.api.lighting;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import zone.moddev.mc.skysfurniturecore.api.seating.HorizontalFurnitureBlock;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

/** One shared source for a light's outline, physical collision and forgiving click target. */
public final class LightGeometry {

	private final Map<EnumFacing, Shape> shapes;

	private LightGeometry(Builder builder) {
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			if (!builder.shapes.containsKey(facing)) {
				throw new IllegalArgumentException("Missing light geometry: " + facing);
			}
		}
		this.shapes = Collections.unmodifiableMap(new EnumMap<>(builder.shapes));
	}

	/** @return a builder for individually specified horizontal facings */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Returns the shapes for a horizontal block orientation.
	 *
	 * @param facing block facing, not the face clicked by the player
	 * @return that facing's shapes, or null for a vertical facing
	 */
	public Shape get(EnumFacing facing) {
		return this.shapes.get(facing);
	}

	/**
	 * Rotates a model's outline into all four facings, using it for click targeting and collision too.
	 *
	 * @param canonical horizontal direction in which the supplied model faces
	 * @param outline local block-space box, where one block is 1.0 on each axis
	 * @return geometry for every horizontal facing
	 */
	public static LightGeometry rotated(EnumFacing canonical, AxisAlignedBB outline) {
		return rotated(canonical, outline, outline);
	}

	/**
	 * Rotates a model's outline and click target into all four horizontal facings.
	 * Collision defaults to the outline; use the per-facing builder for separate physical collision shapes.
	 *
	 * @param canonical horizontal direction in which the supplied model faces
	 * @param outline selection outline in local block coordinates
	 * @param clickTarget interaction target in the same coordinates; may be larger than the outline
	 * @return geometry for every horizontal facing
	 * @throws IllegalArgumentException if canonical is vertical
	 */
	public static LightGeometry rotated(EnumFacing canonical, AxisAlignedBB outline, AxisAlignedBB clickTarget) {
		if (!canonical.getAxis().isHorizontal()) {
			throw new IllegalArgumentException("Lights face horizontally");
		}
		EnumFacing toNorth = canonical == EnumFacing.EAST ? EnumFacing.WEST : canonical == EnumFacing.WEST ? EnumFacing.EAST : canonical;
		AxisAlignedBB northOutline = HorizontalFurnitureBlock.rotateNorthBounds(Objects.requireNonNull(outline), toNorth);
		AxisAlignedBB northTarget = HorizontalFurnitureBlock.rotateNorthBounds(Objects.requireNonNull(clickTarget), toNorth);
		Builder geometry = builder();
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			geometry.facing(facing).outline(HorizontalFurnitureBlock.rotateNorthBounds(northOutline, facing))
					.clickTarget(HorizontalFurnitureBlock.rotateNorthBounds(northTarget, facing)).add();
		}
		return geometry.build();
	}

	/** Selection, interaction and physical collision boxes for one horizontal facing. */
	public static final class Shape {
		/**
		 * Selection outline and clickTarget interaction envelope, both in local block units; clickTarget may be larger without changing collision.
		 */
		public final AxisAlignedBB outline, clickTarget;
		/**
		 * Unmodifiable physical collision boxes in local block units; an empty list allows entities through the light.
		 */
		public final List<AxisAlignedBB> collision;

		private Shape(Face face) {
			this.outline = Objects.requireNonNull(face.outline, "Supply an outline");
			this.clickTarget = face.clickTarget == null ? this.outline : face.clickTarget;
			this.collision = Collections.unmodifiableList(Arrays.asList(face.collision == null ? new AxisAlignedBB[]{this.outline} : face.collision.clone()));
			for (AxisAlignedBB box : this.collision) {
				Objects.requireNonNull(box, "Null collision shape");
			}
		}
	}

	/** Collects one shape definition for each of the four horizontal facings. */
	public static final class Builder {
		private final Map<EnumFacing, Shape> shapes = new EnumMap<>(EnumFacing.class);

		/**
		 * Begins a shape definition; finish it with {@link Face#add()} before building the geometry.
		 *
		 * @param facing horizontal block orientation
		 * @return a new facing definition
		 * @throws IllegalArgumentException if facing is vertical
		 */
		public Face facing(EnumFacing facing) {
			return new Face(this, facing);
		}

		/**
		 * Creates the geometry after all horizontal facings have been added.
		 *
		 * @return the complete geometry
		 * @throws IllegalArgumentException if any horizontal facing is missing
		 */
		public LightGeometry build() {
			return new LightGeometry(this);
		}

	}

	/** Shape builder for a single facing; all boxes use local block coordinates, not pixels. */
	public static final class Face {
		private final Builder owner;
		private final EnumFacing facing;
		private AxisAlignedBB outline, clickTarget;
		private AxisAlignedBB[] collision;

		private Face(Builder owner, EnumFacing facing) {
			if (!facing.getAxis().isHorizontal()) {
				throw new IllegalArgumentException("Lights face horizontally");
			}
			this.owner = owner;
			this.facing = facing;
		}

		/**
		 * Sets the visible selection outline, also used as the default click target and collision box.
		 *
		 * @param outline required selection box in local block coordinates
		 * @return this facing definition
		 */
		public Face outline(AxisAlignedBB outline) {
			this.outline = outline;
			return this;
		}

		/**
		 * Overrides the interaction target without enlarging physical collision.
		 *
		 * @param target local interaction box, or null to use the outline
		 * @return this facing definition
		 */
		public Face clickTarget(AxisAlignedBB target) {
			this.clickTarget = target;
			return this;
		}

		/**
		 * Overrides physical collision; omitting this call uses the outline as a single collision box.
		 *
		 * @param boxes local collision boxes; an empty argument list makes the light non-colliding
		 * @return this facing definition
		 */
		public Face collision(AxisAlignedBB... boxes) {
			this.collision = boxes;
			return this;
		}

		/**
		 * Adds this facing to the parent builder, replacing an earlier definition for the same facing.
		 *
		 * @return the parent builder for the next facing
		 * @throws NullPointerException if no outline was supplied or a collision box is null
		 */
		public Builder add() {
			this.owner.shapes.put(this.facing, new Shape(this));
			return this.owner;
		}

	}
}
