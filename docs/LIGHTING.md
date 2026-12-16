# Lighting and effects

Core provides support checks, shapes, linked state changes and reusable client
effects. A content mod decides what the light is, what activates it, how bright
it is and which models it uses. Candles, burning oil, lava traps or a particular
metal catalogue are content decisions.

## Choosing a base

| Requirement | Base |
| --- | --- |
| One registered block with a lit metadata flag | `LampBlock` |
| Separate floor/wall/lit/unlit blocks with facing metadata | `SupportedLightBlock` |
| A mount with replaceable contents | `LightMountBlock` / `WallLightMountBlock` and removable variants |
| Several sources in one mount | `ClusterLightMountBlock` / `WallClusterLightMountBlock` |
| Signal-driven or falling behaviour | The signal/falling bases and content-specific overrides |

Do not use a new registered block merely to represent a paint or metal variant
that an existing saved format already stores in a tile. `LightAppearance`
preserves content appearance through linked transitions; the content mod owns
its actual material identities and models.

## Define the shape once

`LightGeometry` supplies the outline, collision and click target. For a model
authored facing north, this creates all four rotations:

```java
LightGeometry geometry = LightGeometry.rotated(EnumFacing.NORTH,
    new AxisAlignedBB(0.25, 0, 0.25, 0.75, 0.75, 0.75));
```

These are block coordinates. Use the overload with a separate click target
for a small light that needs a forgiving interaction area. The per-facing
builder also supports separate collision boxes, including no collision.
Always supply the model's actual canonical facing; a larger target must not
accidentally enlarge physical collision.

## Relationships and activation

Each content class owns its `LightDefinition`. Closely related forms can
inherit a definition builder and override only the parts that differ. Lazy
block suppliers allow linked forms to be registered in the content mod's
normal order without dereferencing unfinished fields.

| Definition setting | Meaning |
| --- | --- |
| `link(Link.ITEM, supplier)` | Public item form |
| `link(Link.WALL, supplier)` | Wall-mounted form |
| `link(Link.LIT, supplier)` / `UNLIT` | Linked on/off form |
| `link(Link.EMPTY, supplier)` | Empty mount |
| `link(Link.CONTENT, supplier)` | Contained source item |
| `useItem(predicate, target)` | Change to a linked form without consuming the held item |
| `useTool(predicate, target, damage)` | Change form and apply tool durability cost outside Creative |
| `poweredTransition(target, delay)` | Schedule the declared transition after a signal |
| `ignoreItems(predicate)` | Handle a matching click without consuming or changing it |

There is no implicit rule that all unlit lights accept only flint and steel,
nor that all lights extinguish with the same item. Supply those predicates
in the content definition. Empty mounts declare insertion results; filled
mounts can declare `sourceItems` solely for interaction guards.

Brightness is a 0–15 design value. `SupportedLightBlock` reads it from the
definition. Bases that use Minecraft's configured block light level also need
`setLightLevel(brightness / 15.0F)` in their content setup; check the chosen base
rather than assuming a definition updates every block API automatically.

## Counted sources

A clustered mount declares current `contentCount`, `capacity`, contained item,
empty/holder forms and `countVariants`. Those callbacks select the correct
registered form when a source is added or removed. Lit/unlit variants can use
the same block base with different definitions; a class named for a particular
fuel is unnecessary in Core.

[ClusterLightExample](../src/probe/java/fixture/furniture/ClusterLightExample.java)
is a complete independent example: six sea-lantern sources, snowball and axe
activation, and a delayed signal transition. Its choices demonstrate content
ownership rather than defaults to apply to every mount.

## Client flames and other effects

Register a `LightEffectRegistry` callback under the definition's `effectKey`
from client initialization. A reusable `FlameEffect` can emit one or more
flames at named pixel positions:

```java
FlameEffect flame = FlameEffect.builder()
    .position(LightEffectPosition.builder()
        .xPixels(8).heightPixels(12).zPixels(8).build())
    .flameScale(0.7F)
    .smokeChance(4)
    .smokeRisePixels(1)
    .build();
```

Positions rotate with the block. `modelFacing(EnumFacing.SOUTH)` accounts for effects
authored for that canonical model direction. A light with no callback has no
particles; light output does not require a flame.

Displayed lamps and candles use the separate per-item
`SurfaceEffectRegistry`, because a shelf transforms them independently of
the containing block. Their common attachment light and client particles must
agree on which exact item is present. See [surface attachments](SURFACES.md#attachments-light-and-effects).

## Validate content behaviour

Mounted lights allow harvesting by hand. Their digging progress uses the same
`canHarvestBlock` permission as their drops, so an iron material does not apply
an unsuitable-tool penalty after the block has allowed hand harvesting.
Override that permission for a content design that requires a tool. Hardness,
tool efficiency and player digging-speed effects still apply.

Check all facings, support removal, source insertion/removal, exact drops,
Creative interactions and powered transitions on both client and server.
Test linked variants with appearance data as well as a default item. A falling
light's intact landing, damage, shattering or fire policy belongs to its content
implementation and needs its own gameplay tests.
