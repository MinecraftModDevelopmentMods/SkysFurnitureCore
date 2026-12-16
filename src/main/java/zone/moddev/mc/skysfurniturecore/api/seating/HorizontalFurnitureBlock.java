package zone.moddev.mc.skysfurniturecore.api.seating;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

/**
 * Shared horizontal-facing block base with bounding-box rotation helpers.
 *
 * @author SkyBlade1978
 */
public class HorizontalFurnitureBlock extends BlockHorizontal {

	/**
	 * Creates a block using the shared horizontal facing property.
	 * @param materialIn Minecraft material
	 */
	public HorizontalFurnitureBlock(Material materialIn) {
		super(materialIn);
	}

	/**
	 * Rotates canonical north-facing geometry around the horizontal block center.
	 * @param box block-local box in block units
	 * @param facing target horizontal facing
	 * @return rotated box
	 */
	public static AxisAlignedBB rotateNorthBounds(AxisAlignedBB box, EnumFacing facing) {
		switch (facing) {
		case EAST:
			return new AxisAlignedBB(1 - box.maxZ, box.minY, box.minX, 1 - box.minZ, box.maxY, box.maxX);
		case SOUTH:
			return new AxisAlignedBB(1 - box.maxX, box.minY, 1 - box.maxZ, 1 - box.minX, box.maxY, 1 - box.minZ);
		case WEST:
			return new AxisAlignedBB(box.minZ, box.minY, 1 - box.maxX, box.maxZ, box.maxY, 1 - box.minX);
		default:
			return box;
		}
	}

	/**
	 * Applies the historical Rotation-based box transform retained for existing callers. New geometry should use rotateNorthBounds with an explicit facing.
	 * @param rotation legacy rotation value
	 * @param bbIn input box
	 * @return legacy transformed box
	 */
	public static AxisAlignedBB RotateBB(Rotation rotation, AxisAlignedBB bbIn)
	{
		switch (rotation)
		{
			case Ninty:
				return new AxisAlignedBB(bbIn.minZ, bbIn.minY, 1.0F - bbIn.maxX, bbIn.maxY, bbIn.maxY, 1.0F - bbIn.minX);
			case OneEighty:
				return new AxisAlignedBB(1.0F - bbIn.maxY, bbIn.minY, bbIn.minX, 1.0F - bbIn.minZ, bbIn.maxY, bbIn.maxX);
			case TwoSeventy:
				return new AxisAlignedBB(1.0F - bbIn.maxX, bbIn.minY, 1.0F - bbIn.maxY, 1.0F - bbIn.minX, bbIn.maxY, 1.0F - bbIn.minZ);
			default:
				return bbIn;
		}
	}
}
