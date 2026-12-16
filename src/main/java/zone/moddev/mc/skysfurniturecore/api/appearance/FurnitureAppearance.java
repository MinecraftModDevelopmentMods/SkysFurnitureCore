package zone.moddev.mc.skysfurniturecore.api.appearance;

import java.util.EnumMap;
import java.util.Objects;

import net.minecraft.util.ResourceLocation;

/** Content-owned materials, shared by generated models and dynamic renderers. */
public final class FurnitureAppearance {

	/**
	 * Texture roles used by generated furniture models and dynamic renderers.
	 */
	public enum Part {
		/**
		 * Main wooden panels; this texture must be supplied.
		 */
		WOOD,

		/**
		 * Structural frame; defaults to the main wood texture.
		 */
		FRAME,

		/**
		 * Handles and pulls; defaults to the frame texture.
		 */
		HANDLE,

		/**
		 * Feet and legs; defaults to the frame texture.
		 */
		FEET
	}

	private final EnumMap<Part, String> textures = new EnumMap<>(Part.class);
	private final EnumMap<Part, ResourceLocation> sprites = new EnumMap<>(Part.class);

	private FurnitureAppearance(Builder builder) {
		String wood = Objects.requireNonNull(builder.wood, "Supply a wood texture");
		String frame = builder.frame == null ? wood : builder.frame;
		this.textures.put(Part.WOOD, wood);
		this.textures.put(Part.FRAME, frame);
		this.textures.put(Part.HANDLE, builder.handle == null ? frame : builder.handle);
		this.textures.put(Part.FEET, builder.feet == null ? frame : builder.feet);

		this.textures.forEach((part, texture) -> {
			if (!texture.startsWith("#")) {
				this.sprites.put(part, new ResourceLocation(texture));
			}
		});
	}

	/**
	 * Starts an appearance with a required wood texture and optional frame, handle and foot overrides.
	 * @return a new appearance builder
	 */
	public static Builder builder() {
		return new Builder();
	}

	/** A texture resource or a Minecraft model slot such as #planks, bound per wood variant. */
	public String getTexture(Part part) {
		return this.textures.get(Objects.requireNonNull(part));
	}

	/** Dynamic rendering needs concrete resources; model slots are resolved by the model system. */
	public ResourceLocation getSprite(Part part) {
		ResourceLocation sprite = this.sprites.get(Objects.requireNonNull(part));
		if (sprite == null) {
			throw new IllegalStateException("Dynamic rendering needs a texture resource for " + part + ", not " + this.getTexture(part));
		}

		return sprite;
	}

	/** Frame defaults to wood; feet and handles default to frame unless overridden. */
	public static final class Builder {
		private String wood;
		private String frame;
		private String feet;
		private String handle;

		private Builder() { }

		/**
		 * Sets the required texture for the main wooden panels.
		 * @param texture resource such as {@code minecraft:blocks/planks_oak}, or a model slot such as {@code #planks}
		 * @return this builder
		 */
		public Builder woodTexture(String texture) {
			this.wood = texture(texture);
			return this;
		}

		/**
		 * Overrides the structural frame texture; otherwise it uses the wood texture.
		 * @param texture concrete texture resource or named model slot
		 * @return this builder
		 */
		public Builder frameTexture(String texture) {
			this.frame = texture(texture);
			return this;
		}

		/**
		 * Overrides the feet texture; otherwise it uses the frame texture.
		 * @param texture concrete texture resource or named model slot
		 * @return this builder
		 */
		public Builder feetTexture(String texture) {
			this.feet = texture(texture);
			return this;
		}

		/**
		 * Overrides the handle texture; otherwise it uses the frame texture.
		 * @param texture concrete texture resource or named model slot
		 * @return this builder
		 */
		public Builder handleTexture(String texture) {
			this.handle = texture(texture);
			return this;
		}

		/**
		 * Resolves the material fallbacks and creates the appearance.
		 * @return an appearance usable by generated models; dynamic sprite lookup requires concrete resources
		 * @throws NullPointerException if no wood texture was supplied
		 */
		public FurnitureAppearance build() {
			return new FurnitureAppearance(this);
		}

		private static String texture(String texture) {
			Objects.requireNonNull(texture, "Texture cannot be null");
			if (!texture.matches("#[a-zA-Z0-9_./-]+|(?:[a-z0-9_.-]+:)?[a-z0-9_./-]+")) {
				throw new IllegalArgumentException("Use a texture resource or a named model slot: " + texture);
			}

			return texture;
		}
	}
}
