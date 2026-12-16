package zone.moddev.mc.skysfurniturecore.api.storage;

import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance.Part;

import net.minecraft.util.math.AxisAlignedBB;

/** One wooden panel or handle. The same hinge transform is used for rendering, targeting and collision. */
public final class StoragePanel {

	/**
	 * Untransformed panel geometry in block-local block units.
	 */
	public final AxisAlignedBB box;
	/**
	 * Appearance texture reference used to render the panel.
	 */
	public final Part texture;
	/**
	 * Owning storage-cell key for animation and interaction.
	 */
	public final String cell;
	private final int turn;
	private final double pivotX;
	private final double pivotZ;
	private final AxisAlignedBB bounds;

	StoragePanel(AxisAlignedBB box, Part texture, String cell) {
		this(box, texture, cell, 0, 0, 0);
	}

	StoragePanel(AxisAlignedBB box, Part texture, String cell, int turn, double pivotX, double pivotZ) {
		this.box = box;
		this.texture = texture;
		this.cell = cell;
		this.turn = turn;
		this.pivotX = pivotX;
		this.pivotZ = pivotZ;
		double x1 = this.transformX(box.minX, box.minZ);
		double x2 = this.transformX(box.maxX, box.maxZ);
		double z1 = this.transformZ(box.minX, box.minZ);
		double z2 = this.transformZ(box.maxX, box.maxZ);
		this.bounds = new AxisAlignedBB(Math.min(x1, x2), box.minY, Math.min(z1, z2),
			Math.max(x1, x2), box.maxY, Math.max(z1, z2));
	}

	/**
	 * Gets the panel's current transformed collision box.
	 * @return bounds in block units
	 */
	public AxisAlignedBB getBounds() {
		return this.bounds;
	}
	/**
	 * Gets the signed quarter-turn applied around the panel hinge.
	 * @return zero when closed, otherwise signed rotation step
	 */
	public int getQuarterTurn() {
		return this.turn;
	}

	/**
	 * Transforms a model-space point around the panel hinge.
	 * @param x input X coordinate in block units
	 * @param z input Z coordinate in block units
	 * @return transformed X coordinate in block units
	 */
	public double transformX(double x, double z) {
		return this.turn == 0 ? x : this.pivotX + this.turn * (z - this.pivotZ);
	}

	/**
	 * Transforms a model-space point around the panel hinge.
	 * @param x input X coordinate in block units
	 * @param z input Z coordinate in block units
	 * @return transformed Z coordinate in block units
	 */
	public double transformZ(double x, double z) {
		return this.turn == 0 ? z : this.pivotZ - this.turn * (x - this.pivotX);
	}
}
