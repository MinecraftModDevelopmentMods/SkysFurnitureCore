package zone.moddev.mc.skysfurniturecore.client.render;

import net.minecraft.util.math.BlockPos;

/** Location and orientation supplied to a client-only surface renderer. */
public final class SurfaceRenderContext {

	/**
	 * Camera-relative block origin x/y/z and block-local itemX/itemY/itemZ, all in block units. blockSurfaceY is the physical surface height used to lift block models.
	 */
	public final double x, y, z, itemX, itemY, itemZ, blockSurfaceY;
	/**
	 * Display yaw in degrees around the vertical axis.
	 */
	public final float yaw;
	/** Host position for world-dependent displays such as maps and compasses; null when unavailable. */
	public final BlockPos blockPos;
	/** Fraction of the current client tick used by animated displays. */
	public final float partialTicks;

	/**
	 * Creates an immutable client placement context without changing the current rendering matrix.
	 * @param x camera-relative block X
	 * @param y camera-relative block Y
	 * @param z camera-relative block Z
	 * @param itemX block-local item X
	 * @param itemY block-local ordinary item Y
	 * @param itemZ block-local item Z
	 * @param blockSurfaceY block-local physical surface height
	 * @param yaw display yaw in degrees
	 */
	public SurfaceRenderContext(double x, double y, double z, double itemX, double itemY,
			double itemZ, double blockSurfaceY, float yaw) {
		this(x, y, z, itemX, itemY, itemZ, blockSurfaceY, yaw, null, 0);
	}

	/**
	 * Creates a surface context including the host location and animation time.
	 * @param x camera-relative block X
	 * @param y camera-relative block Y
	 * @param z camera-relative block Z
	 * @param itemX block-local item X
	 * @param itemY block-local ordinary item Y
	 * @param itemZ block-local item Z
	 * @param blockSurfaceY physical surface height
	 * @param yaw display yaw in degrees
	 * @param blockPos host position, or null when unavailable
	 * @param partialTicks fraction of the current client tick
	 */
	public SurfaceRenderContext(double x, double y, double z, double itemX, double itemY,
			double itemZ, double blockSurfaceY, float yaw, BlockPos blockPos, float partialTicks) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.itemX = itemX;
		this.itemY = itemY;
		this.itemZ = itemZ;
		this.blockSurfaceY = blockSurfaceY;
		this.yaw = yaw;
		this.blockPos = blockPos;
		this.partialTicks = partialTicks;
	}
}
