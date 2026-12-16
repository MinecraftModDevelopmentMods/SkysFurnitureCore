package zone.moddev.mc.skysfurniturecore.api.surface;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceContentRegistry.Descriptor;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Vanilla items with dedicated models on modular shelves. */
public enum VanillaShelfDisplay {
	/**
	 * Egg display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	EGG(Items.EGG, ShelfLayout.PRODUCE_TRAY, 4.6D, 4.6D, 5.6D),

	/**
	 * Red mushroom display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	RED_MUSHROOM(Item.getItemFromBlock(Blocks.RED_MUSHROOM), ShelfLayout.PRODUCE_TRAY, 5.6D, 5.6D, 4.8D),

	/**
	 * Brown mushroom display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	BROWN_MUSHROOM(Item.getItemFromBlock(Blocks.BROWN_MUSHROOM), ShelfLayout.PRODUCE_TRAY, 5.6D, 5.6D, 4.8D),

	/**
	 * Wheat display using {@link ShelfLayout#BUNDLE_TRAY} for its grouping and authored footprint.
	 */
	WHEAT(Items.WHEAT, ShelfLayout.BUNDLE_TRAY, 5.8D, 9.2D, 3.4D),

	/**
	 * Sugar cane display using {@link ShelfLayout#BUNDLE_TRAY} for its grouping and authored footprint.
	 */
	SUGAR_CANE(Items.REEDS, ShelfLayout.BUNDLE_TRAY, 5.8D, 9.2D, 2.5D),

	/**
	 * Sugar display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	SUGAR(Items.SUGAR, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Cocoa beans display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	COCOA_BEANS("pantry", EnumDyeColor.BROWN.getDyeDamage(), ShelfLayout.INGREDIENT_BOWL_MODEL, Items.DYE),

	/**
	 * Wheat seeds display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	WHEAT_SEEDS(Items.WHEAT_SEEDS, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Pumpkin seeds display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	PUMPKIN_SEEDS(Items.PUMPKIN_SEEDS, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Melon seeds display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	MELON_SEEDS(Items.MELON_SEEDS, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Beetroot seeds display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	BEETROOT_SEEDS(Items.BEETROOT_SEEDS, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Milk bucket display using {@link ShelfLayout#BUCKET_MODEL} for its grouping and authored footprint.
	 */
	MILK_BUCKET(Items.MILK_BUCKET, "pantry", ShelfLayout.BUCKET_MODEL),

	/**
	 * Redstone display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	REDSTONE(Items.REDSTONE, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Glowstone dust display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	GLOWSTONE_DUST(Items.GLOWSTONE_DUST, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Gunpowder display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	GUNPOWDER(Items.GUNPOWDER, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Blaze powder display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	BLAZE_POWDER(Items.BLAZE_POWDER, "pantry", ShelfLayout.INGREDIENT_BOWL_MODEL),

	/**
	 * Nether wart display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	NETHER_WART(Items.NETHER_WART, ShelfLayout.PRODUCE_TRAY, 5.2D, 4.8D, 3.6D),

	/**
	 * Fermented spider eye display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	FERMENTED_SPIDER_EYE(Items.FERMENTED_SPIDER_EYE, ShelfLayout.PRODUCE_TRAY, 4.8D, 5.0D, 3.7D),

	/**
	 * Magma cream display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	MAGMA_CREAM(Items.MAGMA_CREAM, ShelfLayout.PRODUCE_TRAY, 5.2D, 5.2D, 4.2D),

	/**
	 * Ghast tear display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	GHAST_TEAR(Items.GHAST_TEAR, ShelfLayout.PRODUCE_TRAY, 3.6D, 3.6D, 5.0D),

	/**
	 * Speckled melon display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	SPECKLED_MELON(Items.SPECKLED_MELON, ShelfLayout.PRODUCE_TRAY, 7.4D, 5.0D, 4.32D),

	/**
	 * Rabbit foot display using {@link ShelfLayout#BUNDLE_TRAY} for its grouping and authored footprint.
	 */
	RABBIT_FOOT(Items.RABBIT_FOOT, ShelfLayout.BUNDLE_TRAY, 5.4D, 8.9D, 3.2D),

	/**
	 * Iron ingot display using {@link ShelfLayout#INGOT_MODEL} for its grouping and authored footprint.
	 */
	IRON_INGOT(Items.IRON_INGOT, "materials", ShelfLayout.INGOT_MODEL),

	/**
	 * Gold ingot display using {@link ShelfLayout#INGOT_MODEL} for its grouping and authored footprint.
	 */
	GOLD_INGOT(Items.GOLD_INGOT, "materials", ShelfLayout.INGOT_MODEL),

	/**
	 * Gold nugget display using {@link ShelfLayout#NUGGET_MODEL} for its grouping and authored footprint.
	 */
	GOLD_NUGGET(Items.GOLD_NUGGET, "materials", ShelfLayout.NUGGET_MODEL),

	/**
	 * Coal display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	COAL(Items.COAL, "materials", 0, ShelfLayout.PRODUCE_TRAY, 5.8D, 5.6D, 4.6D),

	/**
	 * Charcoal display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	CHARCOAL(Items.COAL, "materials", 1, ShelfLayout.PRODUCE_TRAY, 5.8D, 5.6D, 3.8D),

	/**
	 * Diamond display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	DIAMOND(Items.DIAMOND, "materials", -1, ShelfLayout.PRODUCE_TRAY, 6.4D, 5.2D, 4.2D),

	/**
	 * Emerald display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	EMERALD(Items.EMERALD, "materials", -1, ShelfLayout.PRODUCE_TRAY, 4.8D, 4.6D, 6.2D),

	/**
	 * Quartz display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	QUARTZ(Items.QUARTZ, "materials", -1, ShelfLayout.PRODUCE_TRAY, 5.6D, 5.2D, 5.8D),

	/**
	 * Bone display using {@link ShelfLayout#CROSSWISE_TRAY} for its grouping and authored footprint.
	 */
	BONE(Items.BONE, "materials", -1, ShelfLayout.CROSSWISE_TRAY, 3.56D, 12.40D, 1.98D),

	/**
	 * Blaze rod display using {@link ShelfLayout#CROSSWISE_TRAY} for its grouping and authored footprint.
	 */
	BLAZE_ROD(Items.BLAZE_ROD, "materials", -1, ShelfLayout.CROSSWISE_TRAY, 2.58D, 11.04D, 2.37D),

	/**
	 * Flint display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	FLINT(Items.FLINT, "materials", -1, ShelfLayout.PRODUCE_TRAY, 5.23D, 5.18D, 3.60D),

	/**
	 * Clay ball display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	CLAY_BALL(Items.CLAY_BALL, "materials", -1, ShelfLayout.PRODUCE_TRAY, 5.52D, 5.34D, 3.88D),

	/**
	 * Slime ball display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	SLIME_BALL(Items.SLIME_BALL, "materials", -1, ShelfLayout.PRODUCE_TRAY, 4.96D, 4.58D, 4.15D),

	/**
	 * Snowball display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	SNOWBALL(Items.SNOWBALL, "materials", -1, ShelfLayout.PRODUCE_TRAY, 4.92D, 4.92D, 4.56D),

	/**
	 * Prismarine shard display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	PRISMARINE_SHARD(Items.PRISMARINE_SHARD, "materials", -1, ShelfLayout.PRODUCE_TRAY, 3.88D, 5.02D, 4.37D),

	/**
	 * Prismarine crystals display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	PRISMARINE_CRYSTALS(Items.PRISMARINE_CRYSTALS, "materials", -1, ShelfLayout.PRODUCE_TRAY, 5.76D, 5.58D, 5.28D),

	/**
	 * Popped chorus fruit display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	POPPED_CHORUS_FRUIT(Items.CHORUS_FRUIT_POPPED, "materials", -1, ShelfLayout.PRODUCE_TRAY, 6.09D, 4.50D, 3.96D),

	/**
	 * Ender pearl display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	ENDER_PEARL(Items.ENDER_PEARL, "magic", -1, ShelfLayout.PRODUCE_TRAY, 4.70D, 4.70D, 4.65D),

	/**
	 * Eye of ender display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	EYE_OF_ENDER(Items.ENDER_EYE, "magic", -1, ShelfLayout.PRODUCE_TRAY, 4.68D, 5.30D, 5.12D),

	/**
	 * End crystal display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	END_CRYSTAL(Items.END_CRYSTAL, "magic", -1, ShelfLayout.CENTRED_FOOD, 7.56D, 7.56D, 8.38D),

	/**
	 * Nether star display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	NETHER_STAR(Items.NETHER_STAR, "magic", -1, ShelfLayout.CENTRED_FOOD, 8.78D, 2.80D, 8.88D),

	/**
	 * Fire charge display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	FIRE_CHARGE(Items.FIRE_CHARGE, "magic", -1, ShelfLayout.PRODUCE_TRAY, 4.72D, 4.78D, 4.27D),

	/**
	 * Firework rocket display using {@link ShelfLayout#CROSSWISE_TRAY} for its grouping and authored footprint.
	 */
	FIREWORK_ROCKET(Items.FIREWORKS, "magic", -1, ShelfLayout.CROSSWISE_TRAY, 2.90D, 13.08D, 2.81D),

	/**
	 * Firework star display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	FIREWORK_STAR(Items.FIREWORK_CHARGE, "magic", -1, ShelfLayout.PRODUCE_TRAY, 4.88D, 4.74D, 4.34D),

	/**
	 * Spawn egg display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	SPAWN_EGG(Items.SPAWN_EGG, "magic", -1, ShelfLayout.PRODUCE_TRAY, 4.52D, 4.44D, 5.88D),

	/**
	 * Bowl display using {@link ShelfLayout#BOWL_STACK} for its grouping and authored footprint.
	 */
	BOWL(Items.BOWL, "containers", -1, ShelfLayout.BOWL_STACK, 7.72D, 7.72D, 3.6D),

	/**
	 * Bucket display using {@link ShelfLayout#BUCKET_MODEL} for its grouping and authored footprint.
	 */
	BUCKET(Items.BUCKET, "containers", ShelfLayout.BUCKET_MODEL),

	/**
	 * Water bucket display using {@link ShelfLayout#BUCKET_MODEL} for its grouping and authored footprint.
	 */
	WATER_BUCKET(Items.WATER_BUCKET, "containers", ShelfLayout.BUCKET_MODEL),

	/**
	 * Lava bucket display using {@link ShelfLayout#BUCKET_MODEL} for its grouping and authored footprint.
	 */
	LAVA_BUCKET(Items.LAVA_BUCKET, "containers", ShelfLayout.BUCKET_MODEL),

	/**
	 * Leather display using {@link ShelfLayout#FOOD_PAIR} for its grouping and authored footprint.
	 */
	LEATHER(Items.LEATHER, "crafting", -1, ShelfLayout.FOOD_PAIR, 10.9D, 10.4D, 3.06D),

	/**
	 * Rabbit hide display using {@link ShelfLayout#FOOD_PAIR} for its grouping and authored footprint.
	 */
	RABBIT_HIDE(Items.RABBIT_HIDE, "crafting", -1, ShelfLayout.FOOD_PAIR, 10.0D, 10.1D, 2.93D),

	/**
	 * String display using {@link ShelfLayout#BUNDLE_TRAY} for its grouping and authored footprint.
	 */
	STRING(Items.STRING, "crafting", -1, ShelfLayout.BUNDLE_TRAY, 5.2D, 6.1D, 6.04D),

	/**
	 * Stick display using {@link ShelfLayout#BUNDLE_TRAY} for its grouping and authored footprint.
	 */
	STICK(Items.STICK, "crafting", -1, ShelfLayout.BUNDLE_TRAY, 5.0D, 11.2D, 2.66D),

	/**
	 * Feather display using {@link ShelfLayout#BUNDLE_TRAY} for its grouping and authored footprint.
	 */
	FEATHER(Items.FEATHER, "crafting", -1, ShelfLayout.BUNDLE_TRAY, 5.19D, 10.55D, 0.48D),

	/**
	 * Paper display using {@link ShelfLayout#COOKIE_STACKS} for its grouping and authored footprint.
	 */
	PAPER(Items.PAPER, "crafting", -1, ShelfLayout.COOKIE_STACKS, 9.31D, 9.18D, 0.61D),

	/**
	 * Name tag display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	NAME_TAG(Items.NAME_TAG, "crafting", -1, ShelfLayout.CENTRED_FOOD, 12.18D, 5.2D, 4.9D),

	/**
	 * Ink sac display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	INK_SAC(Items.DYE, "dyes", EnumDyeColor.BLACK.getDyeDamage(), ShelfLayout.PRODUCE_TRAY, 4.64D, 4.9D, 4.15D),

	/**
	 * Lapis lazuli display using {@link ShelfLayout#PRODUCE_TRAY} for its grouping and authored footprint.
	 */
	LAPIS_LAZULI(Items.DYE, "dyes", EnumDyeColor.BLUE.getDyeDamage(), ShelfLayout.PRODUCE_TRAY, 5.62D, 4.50D, 4.23D),

	/**
	 * Rose red display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	ROSE_RED(EnumDyeColor.RED),

	/**
	 * Cactus green display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	CACTUS_GREEN(EnumDyeColor.GREEN),

	/**
	 * Purple dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	PURPLE_DYE(EnumDyeColor.PURPLE),

	/**
	 * Cyan dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	CYAN_DYE(EnumDyeColor.CYAN),

	/**
	 * Light gray dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	LIGHT_GRAY_DYE(EnumDyeColor.SILVER),

	/**
	 * Gray dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	GRAY_DYE(EnumDyeColor.GRAY),

	/**
	 * Pink dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	PINK_DYE(EnumDyeColor.PINK),

	/**
	 * Lime dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	LIME_DYE(EnumDyeColor.LIME),

	/**
	 * Dandelion yellow display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	DANDELION_YELLOW(EnumDyeColor.YELLOW),

	/**
	 * Light blue dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	LIGHT_BLUE_DYE(EnumDyeColor.LIGHT_BLUE),

	/**
	 * Magenta dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	MAGENTA_DYE(EnumDyeColor.MAGENTA),

	/**
	 * Orange dye display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	ORANGE_DYE(EnumDyeColor.ORANGE),

	/**
	 * Bone meal display using {@link ShelfLayout#INGREDIENT_BOWL_MODEL} for its grouping and authored footprint.
	 */
	BONE_MEAL(EnumDyeColor.WHITE),

	/**
	 * Clock display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	CLOCK(Items.CLOCK, "travel", -1, ShelfLayout.CENTRED_FOOD, 9.4D, 7.4D, 7.72D),

	/**
	 * Compass display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	COMPASS(Items.COMPASS, "travel", -1, ShelfLayout.CENTRED_FOOD, 9.4D, 9.4D, 2.2D),

	/**
	 * Map display using {@link ShelfLayout#BUNDLE_TRAY} for its grouping and authored footprint.
	 */
	MAP(Items.MAP, "travel", -1, ShelfLayout.BUNDLE_TRAY, 4.2D, 8.8D, 3.0D),

	/**
	 * Filled map display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	FILLED_MAP(Items.FILLED_MAP, "travel", -1, ShelfLayout.CENTRED_FOOD, 9.4D, 7.4D, 7.5D),

	/**
	 * Lead display using {@link ShelfLayout#FOOD_PAIR} for its grouping and authored footprint.
	 */
	LEAD(Items.LEAD, "travel", -1, ShelfLayout.FOOD_PAIR, 7.3D, 6.7D, 1.8D),

	/**
	 * Saddle display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	SADDLE(Items.SADDLE, "travel", -1, ShelfLayout.CENTRED_FOOD, 12.4D, 8.2D, 6.5D),

	/**
	 * Helmet display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	HELMET("armour", -1, ShelfLayout.CENTRED_FOOD, 7.4D, 7.4D, 8.2D,
		Items.LEATHER_HELMET, Items.CHAINMAIL_HELMET, Items.IRON_HELMET, Items.GOLDEN_HELMET, Items.DIAMOND_HELMET),

	/**
	 * Chestplate display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	CHESTPLATE("armour", -1, ShelfLayout.CENTRED_FOOD, 9.2D, 6.2D, 7.2D,
		Items.LEATHER_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE, Items.IRON_CHESTPLATE, Items.GOLDEN_CHESTPLATE, Items.DIAMOND_CHESTPLATE),

	/**
	 * Leggings display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	LEGGINGS("armour", -1, ShelfLayout.CENTRED_FOOD, 6.8D, 8.2D, 7.6D,
		Items.LEATHER_LEGGINGS, Items.IRON_LEGGINGS, Items.GOLDEN_LEGGINGS, Items.DIAMOND_LEGGINGS),

	/**
	 * Boots display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	BOOTS("armour", -1, ShelfLayout.CENTRED_FOOD, 6.8D, 5.4D, 7.8D,
		Items.LEATHER_BOOTS, Items.IRON_BOOTS, Items.GOLDEN_BOOTS, Items.DIAMOND_BOOTS),

	/**
	 * Chainmail leggings display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	CHAINMAIL_LEGGINGS(Items.CHAINMAIL_LEGGINGS, "armour", -1, ShelfLayout.CENTRED_FOOD, 9.8D, 8.2D, 8.55D),

	/**
	 * Chainmail boots display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	CHAINMAIL_BOOTS(Items.CHAINMAIL_BOOTS, "armour", -1, ShelfLayout.CENTRED_FOOD, 10.4D, 7.4D, 5.6D),

	/**
	 * Iron horse armour display using {@link ShelfLayout#HORSE_ARMOUR_MODEL} for its grouping and authored footprint.
	 */
	IRON_HORSE_ARMOUR(Items.IRON_HORSE_ARMOR),

	/**
	 * Gold horse armour display using {@link ShelfLayout#HORSE_ARMOUR_MODEL} for its grouping and authored footprint.
	 */
	GOLD_HORSE_ARMOUR(Items.GOLDEN_HORSE_ARMOR),

	/**
	 * Diamond horse armour display using {@link ShelfLayout#HORSE_ARMOUR_MODEL} for its grouping and authored footprint.
	 */
	DIAMOND_HORSE_ARMOUR(Items.DIAMOND_HORSE_ARMOR),

	/**
	 * Elytra display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	ELYTRA(Items.ELYTRA, "armour", -1, ShelfLayout.CENTRED_FOOD, 8.13D, 5.4D, 9.46D),

	/**
	 * Banner display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	BANNER(Items.BANNER, "armour", -1, ShelfLayout.CENTRED_FOOD, 16.0D, 5.61D, 8.48D),

	/**
	 * Armour stand display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	ARMOUR_STAND(Items.ARMOR_STAND, "armour", -1, ShelfLayout.CENTRED_FOOD, 6.8D, 5.4D, 7.5D),

	/**
	 * Dragon head display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	DRAGON_HEAD(Items.SKULL, "armour", 5, ShelfLayout.CENTRED_FOOD, 5.8D, 9.6D, 7.8D),

	/**
	 * Skull display using {@link ShelfLayout#CENTRED_FOOD} for its grouping and authored footprint.
	 */
	SKULL(Items.SKULL, "armour", -1, ShelfLayout.CENTRED_FOOD, 8.6D, 8.6D, 7.7D),

	/**
	 * Oak boat presentation fitted as one centred shelf item.
	 */
	OAK_BOAT(Items.BOAT, "transport", 14.0D, 8.4D, 3.4D),

	/**
	 * Spruce boat presentation fitted as one centred shelf item.
	 */
	SPRUCE_BOAT(Items.SPRUCE_BOAT, "transport", 14.0D, 8.4D, 3.4D),

	/**
	 * Birch boat presentation fitted as one centred shelf item.
	 */
	BIRCH_BOAT(Items.BIRCH_BOAT, "transport", 14.0D, 8.4D, 3.4D),

	/**
	 * Jungle boat presentation fitted as one centred shelf item.
	 */
	JUNGLE_BOAT(Items.JUNGLE_BOAT, "transport", 14.0D, 8.4D, 3.4D),

	/**
	 * Acacia boat presentation fitted as one centred shelf item.
	 */
	ACACIA_BOAT(Items.ACACIA_BOAT, "transport", 14.0D, 8.4D, 3.4D),

	/**
	 * Dark oak boat presentation fitted as one centred shelf item.
	 */
	DARK_OAK_BOAT(Items.DARK_OAK_BOAT, "transport", 14.0D, 8.4D, 3.4D),

	/**
	 * Minecart presentation fitted as one centred shelf item.
	 */
	MINECART(Items.MINECART, "transport", 10.2D, 7.6D, 4.6D),

	/**
	 * Chest minecart presentation fitted as one centred shelf item.
	 */
	CHEST_MINECART(Items.CHEST_MINECART, "transport", 10.2D, 7.6D, 6.5D),

	/**
	 * Furnace minecart presentation fitted as one centred shelf item.
	 */
	FURNACE_MINECART(Items.FURNACE_MINECART, "transport", 10.2D, 7.6D, 6.7D),

	/**
	 * Tnt minecart presentation fitted as one centred shelf item.
	 */
	TNT_MINECART(Items.TNT_MINECART, "transport", 10.2D, 7.6D, 6.7D),

	/**
	 * Hopper minecart presentation fitted as one centred shelf item.
	 */
	HOPPER_MINECART(Items.HOPPER_MINECART, "transport", 10.2D, 7.6D, 6.5D),

	/**
	 * Command block minecart presentation fitted as one centred shelf item.
	 */
	COMMAND_BLOCK_MINECART(Items.COMMAND_BLOCK_MINECART, "transport", 10.2D, 7.6D, 6.7D),

	/**
	 * Painting presentation fitted as one centred shelf item.
	 */
	PAINTING(Items.PAINTING, "decor", 10.4D, 5.6D, 8.6D),

	/**
	 * Item frame presentation fitted as one centred shelf item.
	 */
	ITEM_FRAME(Items.ITEM_FRAME, "decor", 8.4D, 5.6D, 8.2D),

	/**
	 * Brewing stand presentation fitted as one centred shelf item.
	 */
	BREWING_STAND(Items.BREWING_STAND, "utility", 8.8D, 6.4D, 8.1D),

	/**
	 * Cauldron presentation fitted as one centred shelf item.
	 */
	CAULDRON(Items.CAULDRON, "utility", 8.0D, 8.0D, 7.4D),

	/**
	 * Bed presentation fitted as one centred shelf item.
	 */
	BED(Items.BED, "utility", 13.8D, 7.64D, 4.6D),

	/**
	 * Oak door presentation fitted as one centred shelf item.
	 */
	OAK_DOOR(Items.OAK_DOOR, "utility", 6.8D, 3.6D, 11.2D),

	/**
	 * Spruce door presentation fitted as one centred shelf item.
	 */
	SPRUCE_DOOR(Items.SPRUCE_DOOR, "utility", 6.8D, 3.6D, 11.2D),

	/**
	 * Birch door presentation fitted as one centred shelf item.
	 */
	BIRCH_DOOR(Items.BIRCH_DOOR, "utility", 6.8D, 3.6D, 11.2D),

	/**
	 * Jungle door presentation fitted as one centred shelf item.
	 */
	JUNGLE_DOOR(Items.JUNGLE_DOOR, "utility", 6.8D, 3.6D, 11.2D),

	/**
	 * Acacia door presentation fitted as one centred shelf item.
	 */
	ACACIA_DOOR(Items.ACACIA_DOOR, "utility", 6.8D, 3.6D, 11.2D),

	/**
	 * Dark oak door presentation fitted as one centred shelf item.
	 */
	DARK_OAK_DOOR(Items.DARK_OAK_DOOR, "utility", 6.8D, 3.6D, 11.2D),

	/**
	 * Iron door presentation fitted as one centred shelf item.
	 */
	IRON_DOOR(Items.IRON_DOOR, "utility", 6.8D, 3.6D, 11.2D),

	/**
	 * Repeater presentation fitted as one centred shelf item.
	 */
	REPEATER(Items.REPEATER, "utility", 10.2D, 6.6D, 4.1D),

	/**
	 * Comparator presentation fitted as one centred shelf item.
	 */
	COMPARATOR(Items.COMPARATOR, "utility", 10.2D, 6.6D, 4.1D),

	/**
	 * Brick display using {@link ShelfLayout#INGOT_STACK} for its grouping and authored footprint.
	 */
	BRICK(Items.BRICK, "objects", -1, ShelfLayout.INGOT_STACK, 7.4D, 4.8D, 2.4D),

	/**
	 * Netherbrick display using {@link ShelfLayout#INGOT_STACK} for its grouping and authored footprint.
	 */
	NETHERBRICK(Items.NETHERBRICK, "objects", -1, ShelfLayout.INGOT_STACK, 7.4D, 4.8D, 2.4D),

	/**
	 * Torch display using {@link ShelfLayout#HARDWARE_ROW} for its grouping and authored footprint.
	 */
	TORCH(Blocks.TORCH, "objects", ShelfLayout.HARDWARE_ROW, 3.0D, 3.0D, 10.0D),

	/**
	 * Redstone torch display using {@link ShelfLayout#HARDWARE_ROW} for its grouping and authored footprint.
	 */
	REDSTONE_TORCH(Blocks.REDSTONE_TORCH, "objects", ShelfLayout.HARDWARE_ROW, 3.0D, 3.0D, 10.0D),

	/**
	 * Lever display using {@link ShelfLayout#HARDWARE_ROW} for its grouping and authored footprint.
	 */
	LEVER(Blocks.LEVER, ShelfLayout.HARDWARE_ROW, 6.0D, 8.0D, 6.0D),

	/**
	 * Tripwire hook display using {@link ShelfLayout#HARDWARE_ROW} for its grouping and authored footprint.
	 */
	TRIPWIRE_HOOK(Blocks.TRIPWIRE_HOOK, ShelfLayout.HARDWARE_ROW, 6.0D, 6.0D, 7.0D),

	/**
	 * Ladder display using {@link ShelfLayout#PANEL_STACK} for its grouping and authored footprint.
	 */
	LADDER(Blocks.LADDER, "objects", ShelfLayout.PANEL_STACK, 11.0D, 1.25D, 9.0D),

	/**
	 * Iron bars display using {@link ShelfLayout#PANEL_STACK} for its grouping and authored footprint.
	 */
	IRON_BARS(Blocks.IRON_BARS, ShelfLayout.PANEL_STACK, 9.8D, 2.0D, 8.2D),

	/**
	 * Hopper presentation fitted as one centred shelf item.
	 */
	HOPPER(Blocks.HOPPER, 8.0D, 8.0D, 8.0D),

	/**
	 * Glass pane display using {@link ShelfLayout#PANEL_STACK} for its grouping and authored footprint.
	 */
	GLASS_PANE(Blocks.GLASS_PANE, ShelfLayout.PANEL_STACK, 9.8D, 2.0D, 8.2D),

	/**
	 * Stained glass pane display using {@link ShelfLayout#PANEL_STACK} for its grouping and authored footprint.
	 */
	STAINED_GLASS_PANE(Blocks.STAINED_GLASS_PANE, ShelfLayout.PANEL_STACK, 9.8D, 2.0D, 8.2D),

	/**
	 * Rail display using {@link ShelfLayout#FLAT_STACK} for its grouping and authored footprint.
	 */
	RAIL(Blocks.RAIL, "objects", ShelfLayout.FLAT_STACK, 12.0D, 6.4D, 1.5D),

	/**
	 * Golden rail display using {@link ShelfLayout#FLAT_STACK} for its grouping and authored footprint.
	 */
	GOLDEN_RAIL(Blocks.GOLDEN_RAIL, "objects", ShelfLayout.FLAT_STACK, 12.0D, 6.4D, 1.5D),

	/**
	 * Detector rail display using {@link ShelfLayout#FLAT_STACK} for its grouping and authored footprint.
	 */
	DETECTOR_RAIL(Blocks.DETECTOR_RAIL, "objects", ShelfLayout.FLAT_STACK, 12.0D, 6.4D, 1.5D),

	/**
	 * Activator rail display using {@link ShelfLayout#FLAT_STACK} for its grouping and authored footprint.
	 */
	ACTIVATOR_RAIL(Blocks.ACTIVATOR_RAIL, "objects", ShelfLayout.FLAT_STACK, 12.0D, 6.4D, 1.5D),

	/**
	 * Deadbush display using {@link ShelfLayout#CUTTINGS} for its grouping and authored footprint.
	 */
	DEADBUSH(Blocks.DEADBUSH, ShelfLayout.CUTTINGS, 1.7D, 4.6D, 1.55D),

	/**
	 * Double plant display using {@link ShelfLayout#CUTTINGS} for its grouping and authored footprint.
	 */
	DOUBLE_PLANT(Blocks.DOUBLE_PLANT, ShelfLayout.CUTTINGS, 1.9D, 6.0D, 1.85D),

	/**
	 * Red flower display using {@link ShelfLayout#CUTTINGS} for its grouping and authored footprint.
	 */
	RED_FLOWER(Blocks.RED_FLOWER, ShelfLayout.CUTTINGS, 1.8D, 5.6D, 1.8D),

	/**
	 * Yellow flower display using {@link ShelfLayout#CUTTINGS} for its grouping and authored footprint.
	 */
	YELLOW_FLOWER(Blocks.YELLOW_FLOWER, ShelfLayout.CUTTINGS, 1.8D, 5.6D, 1.7D),

	/**
	 * Sapling display using {@link ShelfLayout#CUTTINGS} for its grouping and authored footprint.
	 */
	SAPLING(Blocks.SAPLING, ShelfLayout.CUTTINGS, 1.9D, 5.4D, 1.85D),

	/**
	 * Tallgrass display using {@link ShelfLayout#CUTTINGS} for its grouping and authored footprint.
	 */
	TALLGRASS(Blocks.TALLGRASS, ShelfLayout.CUTTINGS, 1.85D, 5.3D, 1.6D),

	/**
	 * Vine display using {@link ShelfLayout#CUTTINGS} for its grouping and authored footprint.
	 */
	VINE(Blocks.VINE, ShelfLayout.CUTTINGS, 1.9D, 5.6D, 1.3D),

	/**
	 * Waterlily display using {@link ShelfLayout#FLAT_STACK} for its grouping and authored footprint.
	 */
	WATERLILY(Blocks.WATERLILY, "objects", ShelfLayout.FLAT_STACK, 9.6D, 6.4D, 0.75D),

	/**
	 * Web presentation fitted as one centred shelf item.
	 */
	WEB(Blocks.WEB, 8.0D, 6.4D, 8.0D),

	/**
	 * Barrier presentation fitted as one centred shelf item.
	 */
	BARRIER(Blocks.BARRIER, "objects", 7.0D, 3.0D, 7.5D),

	/**
	 * Structure void presentation fitted as one centred shelf item.
	 */
	STRUCTURE_VOID(Blocks.STRUCTURE_VOID, "objects", 7.0D, 3.0D, 7.5D);

	private static final Map<Item, List<VanillaShelfDisplay>> BY_ITEM = new IdentityHashMap<>();

	static {
		for (VanillaShelfDisplay display : values()) {
			for (Item item : display.items) {
				BY_ITEM.computeIfAbsent(item, key -> new ArrayList<>()).add(display);
			}
		}
	}

	private final Item[] items;
	private final int metadata;
	private final String modelPath;
	private final boolean shelfObject;
	private final Descriptor shelfModel;
	private final Descriptor surfaceDescriptor;

	VanillaShelfDisplay(Item horseArmour) {
		this(horseArmour, "armour", ShelfLayout.HORSE_ARMOUR_MODEL);
	}

	VanillaShelfDisplay(EnumDyeColor colour) {
		this("dyes", colour.getDyeDamage(), ShelfLayout.INGREDIENT_BOWL_MODEL, Items.DYE);
	}

	VanillaShelfDisplay(Item item, ShelfLayout layout, double width, double depth, double height) {
		this(item, "pantry", -1, layout, width, depth, height);
	}

	VanillaShelfDisplay(Item item, String folder, Descriptor model) {
		this(folder, -1, model, item);
	}

	VanillaShelfDisplay(Item item, String folder, double width, double depth, double height) {
		this(item, folder, -1, ShelfLayout.CENTRED_FOOD, width, depth, height);
	}

	VanillaShelfDisplay(Block block, double width, double depth, double height) {
		this(block, ShelfLayout.CENTRED_FOOD, width, depth, height);
	}

	VanillaShelfDisplay(Block block, String folder, double width, double depth, double height) {
		this(block, folder, ShelfLayout.CENTRED_FOOD, width, depth, height);
	}

	VanillaShelfDisplay(Block block, ShelfLayout layout, double width, double depth, double height) {
		this(block, null, layout, width, depth, height);
	}

	VanillaShelfDisplay(Block block, String folder, ShelfLayout layout, double width, double depth, double height) {
		this(Item.getItemFromBlock(block), folder, -1, layout, width, depth, height);
	}

	VanillaShelfDisplay(Item item, String folder, int metadata, ShelfLayout layout,
			double width, double depth, double height) {
		this(folder, metadata, layout, width, depth, height, item);
	}

	VanillaShelfDisplay(String folder, int metadata, ShelfLayout layout,
			double width, double depth, double height, Item... items) {
		this(folder, metadata, ShelfLayout.model(layout, width, depth, height), items);
	}

	VanillaShelfDisplay(String folder, int metadata, Descriptor model, Item... items) {
		this.items = items;
		this.metadata = metadata;
		this.modelPath = folder == null ? null : "shelving_media/" + folder + "/" + this.name().toLowerCase(Locale.ROOT);
		this.shelfObject = folder == null || "objects".equals(folder);
		this.shelfModel = model.withShelfLayout(ShelfLayout.NONE);
		// Loose surfaces and shelf arrangements share the authored item's shape.
		Descriptor descriptor = model;
		this.surfaceDescriptor = "pantry".equals(folder) && isProduceIngredient() ? descriptor.withProduceTray() : descriptor;
	}

	private boolean isProduceIngredient() {
		switch (this.name()) {
		case "REDSTONE":
		case "GLOWSTONE_DUST":
		case "GUNPOWDER":
		case "BLAZE_POWDER":
			return false;
		default:
			return true;
		}
	}

	/**
	 * @return the specialised model path relative to Core's model root, or null when the block model is used
	 */
	public String getModelPath() {
		return this.modelPath;
	}

	/**
	 * @return whether this preset renders the block model rather than a separate shelf model
	 */
	public boolean usesBlockModel() {
		return this.modelPath == null;
	}

	/**
	 * @return whether this preset belongs to the shelf-object renderer rather than a food/material renderer
	 */
	public boolean isShelfObject() {
		return this.shelfObject;
	}

	/**
	 * @return authored bounds for the specialised shelf model, without an additional shelf layout
	 */
	public Descriptor getShelfModel() {
		return this.shelfModel;
	}

	/**
	 * Selects a vanilla display by item and supported metadata; invalid skull variants are rejected.
	 * @param stack stack whose item and damage identify the preset; may be null
	 * @return the matching display, or null if unsupported
	 */
	public static VanillaShelfDisplay find(ItemStack stack) {
		if (stack == null) {
			return null;
		}

		if (stack.getItem() == Items.SKULL && (stack.getMetadata() < 0 || stack.getMetadata() > 5)) {
			return null;
		}

		List<VanillaShelfDisplay> variants = BY_ITEM.get(stack.getItem());
		if (variants != null) {
			for (VanillaShelfDisplay display : variants) {
				if (display.metadata < 0 || stack.getMetadata() == display.metadata) {
					return display;
				}
			}
		}

		return null;
	}

	private static boolean registered;

	/**
	 * Registers the vanilla item providers once during common init, before SurfaceContentRegistry is frozen.
	 */
	public static void register() {
		if (registered) return;
		registered = true;
		for (Item item : BY_ITEM.keySet()) {
			SurfaceContentRegistry.register(item, stack -> {
				VanillaShelfDisplay display = find(stack);
				return display == null ? null : display.surfaceDescriptor;
			});
		}
	}
}
