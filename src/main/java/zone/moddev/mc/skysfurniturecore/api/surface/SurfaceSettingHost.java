package zone.moddev.mc.skysfurniturecore.api.surface;

import net.minecraft.util.EnumFacing.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/**
 * A tile or other host exposing a placement surface and its saved display setting to Core's interaction code.
 */
public interface SurfaceSettingHost {
	/**
	 * @return the host's mutable display setting; interactions operate on this saved instance
	 */
	SurfaceSetting getSurfaceSetting();

	/**
	 * Persists and synchronises a changed setting; the host must mark its storage dirty and notify clients as appropriate.
	 */
	void markSurfaceSettingChanged();

	/**
	 * @return placement height above the block bottom in block units; defaults to one full block
	 */
	default double getSurfaceHeight() { return 1.0D; }
	/**
	 * @return placement-plane X offset from the block centre in block units; defaults to zero
	 */
	default double getSurfaceOffsetX() { return 0.0D; }
	/**
	 * @return placement-plane Z offset from the block centre in block units; defaults to zero
	 */
	default double getSurfaceOffsetZ() { return 0.0D; }
	/**
	 * @return the axis constraining surface orientation, or null when no axis restriction is required
	 */
	default Axis getSurfaceAxis() { return null; }

	/** A stacked wall shelf can share the reserved cell with the shelf below it. */
	default boolean allowsSurfaceAbove(IBlockAccess world, BlockPos pos) {
		return false;
	}

	/** Allows hosts with lazy data to discard an empty tile after an interaction. */
	default void afterSurfaceInteraction() {
	}
}
