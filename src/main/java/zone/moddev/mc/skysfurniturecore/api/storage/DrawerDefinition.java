package zone.moddev.mc.skysfurniturecore.api.storage;

import java.util.Objects;

import net.minecraft.util.math.AxisAlignedBB;

/** A named inventory and the area of a north-facing unit that opens it. */
public final class DrawerDefinition {
	final String key;
	final String title;
	final int slots;
	final AxisAlignedBB handle;
	final String inventoryTag;
	final String openTag;

	public DrawerDefinition(String key, String title, int slots, AxisAlignedBB handle) {
		this(key, title, slots, handle, "Drawer:" + key, "Open:" + key);
	}

	/** Supply the historic tag names when adapting an existing drawer. */
	public DrawerDefinition(String key, String title, int slots, AxisAlignedBB handle, String inventoryTag, String openTag) {
		if (key == null || key.isEmpty() || slots < 9 || slots > 54 || slots % 9 != 0) {
			throw new IllegalArgumentException("Drawers use 9 to 54 slots in rows of nine");
		}
		this.key = key;
		this.title = Objects.requireNonNull(title);
		this.slots = slots;
		this.handle = Objects.requireNonNull(handle);
		this.inventoryTag = Objects.requireNonNull(inventoryTag);
		this.openTag = Objects.requireNonNull(openTag);
	}
}
