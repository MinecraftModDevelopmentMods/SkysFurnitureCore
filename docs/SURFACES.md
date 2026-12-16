# Surface content and addon rendering

Surface support has three independent parts: a common descriptor says where
an item fits, a client renderer draws it, and an optional interaction handler
changes its state when clicked. Keep the descriptor usable on a dedicated
server even when the item's renderer is absent.

## Registering addon produce

Register an exact item provider during common initialization, before Core's
post-initialization freeze. This fragment assumes `radish` is the addon's
already registered item:

```java
SurfaceContentRegistry.register(radish, stack ->
    new SurfaceContentRegistry.Descriptor(SurfaceSetting.Category.MEAL, 0.22, 0.18)
        .withShelfLayout(ShelfLayout.PRODUCE_TRAY)
        .withProduceTray());
```

The descriptor uses block units: a 0.22-block square footprint and a top
0.18 blocks above its placement plane. It opts into the six-position produce
layout and separately permits portable produce trays. The provider receives
the exact stack, so it can choose a different shape for a metadata or NBT
variant. Do not modify that stack while describing it.

Use the `AxisAlignedBB` descriptor constructor for a non-square shape. Its
bounds are centred on X/Z zero, start at Y zero and face north. Those same
bounds feed rotated selection, not just rendering. See [units and coordinates](API_CONVENTIONS.md).

The category controls ordinary surface grouping; it is not a shelf capacity.
For example, `MEAL` can share a table arrangement with a drink, `BOTTLE` uses
bottle placement, and `SINGLETON` occupies a loose arrangement by itself.

Exact item registrations take precedence over fallback providers. Use
`registerFallback` for a genuinely shared family and return `null` for items
the provider does not recognise. Duplicate exact registrations and late
registrations are errors. Avoid a catch-all provider that claims every mod's
food or every item with a vaguely matching registry name.

## Layouts and quantities

`ShelfLayout` supplies positions, orientation, scale and selection bounds for
a modular shelf level. Reuse a preset when it fits the item's physical shape:

| Layout | Quantity | Arrangement |
| --- | ---: | --- |
| `BREAD_ROWS` | 5 | Three loaves in front, two behind |
| `APPLE_TRAY` | 9 | Six below and three nested above |
| `PRODUCE_TRAY` | 6 | Two rows of three |
| `CARROT_TRAY` | 15 | Offset layers of six, five and four |
| `COOKIE_STACKS` | 6 | Two stacks of three |
| `INGOT_STACK` | 6 | A narrowing, offset pile |
| `GEM_PLATTER` | 6 | Individually selectable gems on an inclined platter |
| `SIDE_BY_SIDE` | 2 | Two items at their authored horizontal scale |
| `TOOL` | 1 | One tool across the shelf |

The enum documents the other layouts. It is a finite set of shared presets,
not a registry for adding arbitrary new coordinate arrays. A new arrangement
that none of these presets can describe needs a Core API change. An addon can
already select different presets per variant and supply its own item renderer.

Use `withShelfHeightScale` when vertical fitting is needed; the same factor
adjusts the selection bounds. `withFittedShelfModel` opts an authored model
into fitted shelf presentation. Check its bounds and appearance in Minecraft
rather than fixing clipping with a descriptor that no longer matches the model.

Shelf capacity, ordinary table grouping, produce-tray capacity and bulk-barrel
capacity are different host contracts. `withProduceTray()` allows a tray to
reuse the descriptor's layout and quantity. A bulk barrel needs its own
[eligibility and capacity registration](VESSELS.md#dry-goods).

Homogeneous food displays match the first item's type, metadata and NBT.
Placement adds one item per click. Direct pickup leaves the item in place
when it cannot fit in the player's inventory. Books, records, bottles and
mixed gem displays retain their own picker rules. Ordinary loose surfaces
have different retrieval behaviour, including dropping an item when required;
do not assume every surface uses the pantry pickup policy.

## Client rendering

Register an item's renderer through
`client.render.SurfaceRenderRegistry.register(item, renderer)` from client
setup. A renderer implements:

```java
public void render(ItemStack stack, SurfaceRenderContext context)
```

The stack is read-only. `SurfaceRenderContext` supplies a camera-relative
block origin, block-local item position, physical surface height and yaw in
degrees. It does not change the current matrix for the callback. Preserve
matrix and render state, apply the supplied transform and draw your model.
Shelf and tray callers apply their own layout transforms, so use the context
rather than hard-coding world coordinates or assuming the host is a table.

[VanillaFoodRenderer](../src/main/java/zone/moddev/mc/skysfurniturecore/client/render/VanillaFoodRenderer.java)
shows the complete atlas-stitch, model-bake and render lifecycle.
`SurfaceRenderer.renderBakedItem` draws a baked model with the displayed
stack, including its item data. Keep an addon's artwork and specialised shape
renderer in that addon; Core need not depend on HarvestCraft or Brewing.

Without a custom renderer, Core uses its generic item fallback. Block models
remain three-dimensional; ordinary sprite items may look flat. Bottle handling
has a shared three-dimensional fallback, but an addon may register a more
specific renderer for its own bottle. A layout supplies placement, not missing
artwork.

## Interactions and flower containers

`SurfaceInteractionRegistry` handlers decide whether they handle a displayed
item, process its server-side click, and expose its exact drops. Keep display
NBT on the stored stack and synchronize the owning host after a successful
change. Inspect without mutating when deciding whether a handler applies.

Flower containers use a common definition and client renderer. Register the
container item with `GlassVaseSurface.register(item, definition)`, then use `GlassVaseRenderer`
or your own client renderer. Each saved vase retains its own flower; a host
with two vases must interact with the selected vase, not a shared plant field.

## Attachments, light and effects

`SurfaceAttachments.register(namespace, definition)` associates a content-owned
saved state name with an exact item template, light level and optional built-in
host arrangement. `SurfaceAttachmentDefinition` starts dark and non-embedded.
Call `allowEmbedding()` only if the host's model states support that attachment
name. Reserve `restoreLegacyItem()` for a documented old state-only save format;
it can recreate an item and must not be enabled for unrelated new states.

An attachment's block light is common/server state. Particle and sound callbacks
belong in the client-only `SurfaceEffectRegistry`, registered per item. Its
context provides origin, yaw and horizontal/vertical scales, with `at` for
authored effect positions. This keeps a candle flame or lamp sound attached to
the actual displayed model without teaching Core what that content represents.

## Furniture hosts

The existing table, storage, shelf and tray bases already connect their host
data to the shared renderer. A new host implements `SurfaceSettingHost` and
supplies its surface height, offsets, orientation and dirty/update callbacks.
Use `SurfaceDefinition` for a named placement plane. Store exact stacks and
notify the host after interactions; a render callback must never own inventory.

When a display needs the block above reserved, register one hidden
`SurfaceDisplayBlocker` under the content namespace, then bind it with
`SurfaceDisplayBlocker.register(namespace, block)`. Do not register an ItemBlock
or creative entry. Reservation ownership follows the host namespace, allowing
two furniture mods to coexist.

Placement on ordinary vanilla blocks is a separate opt-in through
`KnownFoodDisplayBlock` and `VanillaFoodPlacement`. It is deliberately restricted
to recognised vanilla foods and suitable surfaces. Do not turn an addon surface
registration into a global right-click interceptor for arbitrary mod items.
