# Vessels, dry goods and ageing

A vessel definition controls capacity and available behaviour. Registering a
recipe must not add an ingredient inventory or processing screen to a fluid
container that did not opt into processing.

## Start with the vessel

```java
VesselDefinition vessel = VesselDefinition.builder()
    .fluidCapacityBuckets(16)
    .titleKey("container.examplefurniture.barrel")
    .build();
```

This is a fluid vessel. `allowBulkStorage()` and `allowItemProcessing()` are
independent, disabled-by-default capabilities. Enable only the behaviour your
block is meant to expose. The default empty item stack limit is one; a named
override can choose another limit.

Choose `FurnitureBarrelBlock`, `HorizontalVesselBlock` or `StorageBarrelBlock`
for the content's host behaviour. Supply the same definition to its
`BarrelTile` or storage-barrel tile. Shape, appearance, bulk rendering volume
and labels are content choices. Core supplies no ordinary craftable barrel
and does not decide its recipe.

## Which registration belongs where?

| Extension | Register with |
| --- | --- |
| A dry crop, seed or other homogeneous bulk item | Core's `BarrelBulkStorage` |
| Fluid-only ageing, with progress or stages stored on the fluid | Core's `FluidAgingRegistry` |
| A sealed fluid/item transformation, such as milk to curd or tanning | Core's `BarrelAgingRegistry` |
| A drink type, brewing ingredient, strength or Brewing-specific ageing stage | Iron Age Brewing's `BrewingContributionRegistry` |
| The item's shelf/tray eligibility, layout and visual model | Core's common surface registry and the addon's client renderer |

Use Brewing's contribution API for Brewing semantics so its catalogue remains
coherent. An independent dairy or leather mod can use Core's generic vessel
APIs without depending on Brewing. Neither Core nor a recipe registration
implicitly enables brewing in Iron Age Furniture's ordinary barrel.

Register common contributions during initialization. Core freezes its vessel
registries in post-initialization; do not register from world-load callbacks.
An addon that optionally contributes to Brewing must also honour Brewing's
catalogue-finalisation lifecycle and keep those references behind its dependency
guard.

## Dry goods

An addon can register an item and its barrel capacity:

```java
BarrelBulkStorage.registerItem(radish, 512);
BarrelBulkStorage.registerGranularItem(radishSeeds, 1024, 0xB8A26E);
```

Here `radish` and `radishSeeds` are already registered addon items. These
registrations make them eligible for hosts that allow bulk storage. They do
not enable processing, add inventory slots to a fluid-only vessel or make the
items valid for produce trays.

The stored sample retains metadata and NBT, and one barrel holds one matching
type. Registered capacities range from 1 to 4,096 items and count stored items
rather than visual copies. A granular registration
provides a continuous-fill colour for seeds or grain; it avoids the air gaps
that would result from scattering vegetable-sized models through a barrel.
For larger goods, provide a surface descriptor and client renderer so the
barrel can reuse the item's three-dimensional form. `BulkDisplayDefinition`
describes the display volume; `octagonalPile()` is an optional preset, not a
required barrel shape.

## Fluid-only ageing

Register one `FluidAgingRegistry.Policy` for a fluid, or a provider for a
family of fluids. Exact registrations win; family providers are consulted in
order. A policy implements:

| Method | Responsibility |
| --- | --- |
| `age(stack, ticks)` | Advance the live stored fluid and its NBT; return whether it changed |
| `resetToCurrentLevel(stack)` | Discard partial progress while retaining completed stages |
| `progress(stack)` / `progressTotal(stack)` | Report elapsed and required ticks |
| `nextLevelName(stack)` | Supply display text for the next stage |
| `canAgeFurther(stack)` | Report whether another stage remains |

Keep progress under a stable, content-owned NBT key. The policy receives the
live stack when advancing ageing; read-only lookup methods must not advance it.
A sealed vessel supplies elapsed ticks. Reopening resets incomplete progress
through the policy. `copyAtCurrentLevel` creates an independent copy without
partial progress, which is useful for transfer or comparison rules.

`BarrelTile.getFluid()` returns a copy. Use the supported vessel operations to
change its contents; changing that copy does not update the tank. Subclasses
using a protected live-fluid accessor must also handle dirty state and client
synchronization.

## Sealed processing recipes

Use a `BarrelRecipe` when a batch consumes fluid, optionally consumes an item,
and produces fluid and/or an item. This common initialization fragment assumes
the mod has registered `milk` and `curd`:

```java
BarrelAgingRegistry.register(new BarrelRecipe(
    new ResourceLocation("examplefurniture", "milk_to_curd"),
    BarrelRecipe.BARREL,
    new FluidStack(milk, 1000),
    null,
    20 * 60,
    null,
    new ItemStack(curd)));
```

The arguments are recipe ID, vessel category, fluid input, optional ingredient,
sealed duration in ticks, optional fluid result and optional item result. This
example consumes one bucket after one minute of ticking and produces one curd.
At least one result is required. The recipe copies all input/output stacks.

Ingredient matching includes item, metadata and NBT. A fluid input with no NBT
matches that fluid regardless of NBT; supply an input tag when a particular
state matters. Keep recipe IDs stable because saved batches refer to them.

The default category is `BarrelRecipe.BARREL`. Override
`BarrelTile.getAgingVesselType()` to restrict a specialised vessel to a
content-owned category. Processing controls appear only when the vessel opted
into item processing and a recipe exists for its category. Ingredient insertion
uses the upper item capability; the result is extracted below when that
processing capability is active.

Multiple matching recipes are a conflict, not a first-registration-wins choice.
A competing fluid-ageing policy also prevents the batch from silently applying
both processes. Missing recipes, ambiguity or blocked results preserve the
batch data for recovery. Test those cases as well as the successful path.

[BarrelRecipeExample](../src/probe/java/fixture/furniture/BarrelRecipeExample.java)
shows an independent recipe contributor. Its named vanilla items and short
durations are test fixtures, not built-in Core content. Supply actual items,
fluid assets and balanced durations in a playable addon.

## Save and interaction checks

Test sealing, reopening, partial progress, completion, full outputs, breaking
and replacing the vessel, and transfer through supported item/fluid capabilities.
Check exact fluid NBT and item damage, names and enchantments. Run a recipe
addon absent/present pair: removing the contributor must not turn unresolved
batch contents into empty inventory or enable a different process unexpectedly.
