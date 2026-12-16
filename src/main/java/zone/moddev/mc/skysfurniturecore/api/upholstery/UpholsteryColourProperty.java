package zone.moddev.mc.skysfurniturecore.api.upholstery;

import net.minecraftforge.common.property.IUnlistedProperty;

/**
 * Unlisted render property for tile-backed color; it does not consume saved block metadata.
 */
public final class UpholsteryColourProperty implements IUnlistedProperty<UpholsteryColour> {

	/**
	 * Tile color supplied to the extended baked-model state.
	 */
	public static final UpholsteryColourProperty COLOUR = new UpholsteryColourProperty();
	private UpholsteryColourProperty() { }
	@Override public String getName() { return "upholstery_colour"; }
	@Override public boolean isValid(UpholsteryColour value) { return value != null; }
	@Override public Class<UpholsteryColour> getType() { return UpholsteryColour.class; }
	@Override public String valueToString(UpholsteryColour value) {
		return (value == null ? UpholsteryColour.RED : value).getSerializedName();
	}
}
