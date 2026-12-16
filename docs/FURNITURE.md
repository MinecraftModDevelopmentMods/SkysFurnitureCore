# Defining furniture

A content block chooses a Core base for its behaviour and supplies an immutable
definition for its shape. Keep each recognisable design in its own class: a
wingback chair and a throne can share seating machinery without sharing one
class that branches on a style name.

See [API conventions](API_CONVENTIONS.md) before defining dimensions. Methods
ending in `Pixels` use model pixels, with 16 pixels to a block.

## Choose a base

| Furniture | Base and definition |
| --- | --- |
| Chair | `ChairBlock` with `SeatDefinition` |
| Backless or backed bench | `BenchBlock` or `BackBenchBlock` with `SeatDefinition` |
| Upholstered bench | `PaddedBenchBlock` or `PaddedBackBenchBlock` |
| Dining chair | `DiningChairBlock`, including its tuck distance |
| Tall multipart chair | `MultiPartChairBlock` with content-owned part states |
| Multipart bed | `MultipartBedBlock` with `BedDefinition` and `BedFrameDefinition` |
| Table or low table | `TableBlock` or `LowTableBlock` with `TableDefinition` |
| Wall shelf | `WallShelfBlock` with `WallShelfDefinition` |
| Shelving unit | `ShelvingUnitBlock` with `ShelvingDefinition` |
| Bottle or tool rack | `BottleRackBlock` or `ToolRackBlock` with `DisplayGridDefinition` |
| Portable produce tray or rack | `ProduceFurnitureBlock` with `ProduceFurnitureDefinition` |
| Vase or other flower container | `FlowerContainerBlock` with `FlowerContainerDefinition` |

Drawers, cupboards, crates and storage benches are covered in
[storage](STORAGE.md). Lamps and mounted lights have their own
[lighting guide](LIGHTING.md).

## Seating

Use `SeatFrameDefinition` to describe the physical construction. This frame
has a 14-pixel square seat, a seat top seven pixels above the floor, a back
nine pixels above the seat, and outside arms:

```java
SeatDefinition design = SeatDefinition.builder()
    .frame(SeatFrameDefinition.builder()
        .seatWidthPixels(14)
        .seatTopHeightPixels(7)
        .backHeightAboveSeatPixels(9)
        .armHeightAboveSeatPixels(4)
        .armsOutsideSeat()
        .build())
    .build();
```

Depth defaults to width. The frame derives support positions, joining shapes,
selection and collision boxes, and rider height. Named frame parts are available
to a content model generator, so the rendered legs and physical legs can use
the same dimensions. Slats, rails, padding and explicit shape overrides allow
other constructions without changing the seating implementation.

`BenchBlock` and `BackBenchBlock` are independent public bases. Both use
`ConnectedBenchBlock` for joins and facing metadata. Use `entityFactory` when
retaining an existing content-owned seat entity. Shield storage and shield-chair
artwork belong in the content mod that provides those features.

For upholstery, register your namespace with the client-only
`PaddedBenchModelLoader`. Multipart upholstered models use
`UpholsteryModelLoader.register(namespace, inventoryModelName)`. Supply your
models and naming convention; the loaders handle colour baking and item
overrides. Do not assign another registered block to every upholstery colour.

### Multipart chairs

The content class supplies its part property, ordered vertical parts and their
geometry. Core places and removes the whole chair and finds its seating part.
The default metadata codec uses two facing bits and two part bits, allowing
four parts. Override the codec when preserving a different existing format.

[TallSeatExample](../src/probe/java/fixture/furniture/TallSeatExample.java)
shows a four-part chair with its own enum. There is no required set of
lower/middle/upper class names.

## Beds

`BedFrameDefinition` names mattress width, depth, bottom, thickness and pillow
dimensions. Optional canopy dimensions add upper geometry. It derives rails,
posts and joined edges and exposes named pieces for model generation.

`BedDefinition` describes the occupied cells: their offsets, states, shape,
support requirements and sleeping targets. Use `column` for rectangular
head/foot pairs; add upper states for a canopy. Custom layouts can declare
individual parts instead. Pass frame-derived bounds into those cells so the
model and collision do not acquire separate dimension lists.

Keep each bed design in a content subclass. `BedStateDefinition` supplies a
compact facing/part/side codec, but existing content must retain its own saved
metadata interpretation. A Java refactor is not a reason to change block IDs
or allocate one block per colour.

When a layout needs another registered state carrier, declare it with
`BedDefinition.builder(owner).hiddenBlock(key, registryId)` and assign the
appropriate column or cells to that key. After registering the visible bed,
call `registerHiddenBlocks` and supply your catalog callback. Core creates the
hidden block with the owner's state schema and delegates metadata and tile
creation to the owner. Register no item or creative entry for that carrier.
This preserves a content namespace without requiring an otherwise empty Java
class for the hidden half.

## Tables

Return a `TableDefinition` from the table subclass. For example:

```java
TableDefinition design = TableDefinition.builder()
    .topWidthPixels(14)
    .topHeightPixels(12)
    .topThicknessPixels(2)
    .cornerLegWidthPixels(2)
    .legInsetPixels(2)
    .build();
```

Top depth defaults to width. The definition also supports pedestal designs
and a lower shelf. Bounds, joins, supports and the placement surface follow
the definition. The content mod supplies static model artwork or generates
it from these dimensions; the definition alone does not create JSON models.

New content can use the shared `TableTile`. Existing furniture can retain its
tile ID through a small subclass. Register a content-owned surface reservation
block as described in [surface hosts](SURFACES.md#furniture-hosts).

## Shelves and racks

A `ShelvingDefinition` describes the case dimensions and ordered shelf levels.
Give each level a stable name and board height:

```java
ShelvingDefinition design = ShelvingDefinition.builder()
    .depthPixels(10)
    .boardThicknessPixels(0.5)
    .level("lower").surfaceHeightPixels(1).add()
    .level("upper").surfaceHeightPixels(9).add()
    .build();
```

The default save tag is the level name. The tile, renderer, click targeting,
automation, labels and pickers resolve those same levels. Renaming a level
therefore needs a saved-data migration.

`ShelfDisplayDefinition` configures book/disc quantities and presentation,
bottle positions and available display space. Item descriptors add pantry or
tool layouts without another shelf inventory. A `DisplayGridDefinition`
instead supplies fixed positions and accepted-item rules for a bottle or tool
rack. `WallShelfDefinition` derives straight and corner boards from shared
dimensions. Use your own models for the resulting geometry.

## Produce trays and racks

`ProduceFurnitureDefinition.trayStack()` describes a portable tray; `.rack()`
describes a host with tray sockets. Use named tray width, depth and height
settings instead of repeating bounding boxes. A rack can reuse the tray's
geometry with `trayDefinition(trayDefinition)` and declare each socket's
height and tilt. Model prefixes select the content-owned tray/frame assets.

The tile stores independent tray payloads. Racks accept the tray returned by
their `getTrayBlock` hook; floor stacks accept their own tray type. Override
that hook for your content's tray, so two furniture mods cannot silently
exchange tray identities when a player retrieves or breaks them.

An addon item needs both a shelf layout and `withProduceTray()` opt-in before
it can fill a tray. A surface renderer by itself does not make an item valid
produce. See the [addon registration example](SURFACES.md#registering-addon-produce).

## Vases and flower containers

`FlowerContainerDefinition` describes the container bounds and plant
presentation. Use the same definition for the placed block and its client
surface renderer. The saved item retains its variant and plant data, allowing
two vases on a shelf to contain different flowers.

Register the item with the common `GlassVaseSurface` registry, and
register its `GlassVaseRenderer` on the client. A custom container renderer can
use the same definition without adopting the stock glass appearance.

## Appearance and models

`FurnitureAppearance` separates material choices from geometry. Its builder
accepts `woodTexture`, `frameTexture`, `feetTexture` and `handleTexture`.
Frame defaults to wood; feet and handles default to frame.

For generated static JSON, texture references such as `#planks` and `#log`
let your normal parent models select a wood variant. A generator must resolve
those references through the parent model's texture map.

Dynamic storage layouts need concrete atlas resources, such as
`minecraft:blocks/planks_oak`; unresolved `#` slots are rejected. Their panel
renderer uses the layout and appearance directly. Most other furniture still
needs content-owned blockstates, block/item models and model registration.
Keeping generation tied to the definition avoids a second set of dimensions
that can drift away from collision or interaction geometry.
