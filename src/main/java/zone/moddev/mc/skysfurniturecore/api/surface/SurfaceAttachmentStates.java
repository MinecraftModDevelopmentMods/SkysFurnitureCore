package zone.moddev.mc.skysfurniturecore.api.surface;

import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.IStringSerializable;

/** Binds a content mod's existing model-state enum to the shared attachment mechanisms. */
public final class SurfaceAttachmentStates<S extends Enum<S> & IStringSerializable> {

	private enum Empty implements IStringSerializable {
		NONE;
		@Override
		public String getName() {
			return "none";
		}
	}

	/**
	 * Reserved model-state name for no built-in attachment.
	 */
	public static final String NONE = "none";
	/**
	 * Model-state name used by the standard built-in flower-pot arrangement.
	 */
	public static final String FLOWER_POT = "flower_pot";
	/**
	 * State set for a host with no built-in arrangements; contains only {@code none}.
	 */
	public static final SurfaceAttachmentStates<?> EMPTY = new SurfaceAttachmentStates<>(Empty.class);
	private final PropertyEnum<S> property;
	private final S empty;

	/**
	 * Creates the {@code contents} property from a content-owned model enum.
	 * @param states enum class containing a value whose serialised name is {@code none}
	 * @throws IllegalArgumentException if the required empty value is absent
	 */
	public SurfaceAttachmentStates(Class<S> states) {
		this.property = PropertyEnum.create("contents", states);
		S empty = null;

		for (S state : states.getEnumConstants()) {
			if (NONE.equals(state.getName()))
				empty = state;
		}

		if (empty == null)
			throw new IllegalArgumentException("Attachment states need a 'none' value");
		this.empty = empty;
	}

	/**
	 * @return the listed contents property to include in the host's state container
	 */
	public PropertyEnum<S> getProperty() {
		return this.property;
	}

	/**
	 * Checks whether a saved name has a model state in this host.
	 * @param name serialised attachment name
	 * @return whether any allowed value has that exact name
	 */
	public boolean contains(String name) {
		for (S value : this.property.getAllowedValues()) {
			if (value.getName().equals(name))
				return true;
		}
		return false;
	}

	/**
	 * Applies a saved attachment name to the host's model property; unsupported names display the empty model.
	 * @param state host state containing this contents property
	 * @param name serialised attachment name
	 * @return a state using the matching model value or {@code none}; no saved item data is changed
	 */
	public IBlockState apply(IBlockState state, String name) {
		for (S value : this.property.getAllowedValues()) {
			if (value.getName().equals(name))
				return state.withProperty(this.property, value);
		}
		return state.withProperty(this.property, this.empty);
	}

	/**
	 * Tests the model's empty attachment value.
	 * @param state host state containing this contents property
	 * @return whether the model represents no built-in attachment
	 */
	public boolean isEmpty(IBlockState state) {
		return state.getValue(this.property) == this.empty;
	}
}
