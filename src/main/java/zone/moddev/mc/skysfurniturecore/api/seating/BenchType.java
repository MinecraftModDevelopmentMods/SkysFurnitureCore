package zone.moddev.mc.skysfurniturecore.api.seating;

import net.minecraft.util.IStringSerializable;

/**
 * Join position of one bench section; enum order participates in the saved metadata layout.
 */
public enum BenchType implements IStringSerializable {
	/**
	 * An unjoined section with both outside ends exposed.
	 */
	SINGLE("single"),

	/**
	 * A section joined on both ends, without outside armrests.
	 */
	MIDDLE("middle"),

	/**
	 * Left end of a run, joined to the next section on its right.
	 */
	LEFT("left"),

	/**
	 * Right end of a run, joined to the previous section on its left.
	 */
	RIGHT("right");

	 private final String name;

	 private BenchType(String name)
	 {
		 this.name = name;
	 }

	 /**
	  * @return the lower-case model-state name of this join position
	  */
	 public String toString()
	 {
		 return this.name;
	 }

	 /**
	  * @return the stable lower-case name used by blockstate models
	  */
	 public String getName()
	 {
		 return this.name;
	 }
}
