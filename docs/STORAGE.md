# Storage definitions

Core manages inventories, viewer state, moving panels, interaction, automation
and drops. The content mod defines compartment names, capacities, dimensions,
appearance and translations. Use a small definition-driven block rather than
copying an inventory implementation or manually wiring drawer-open properties.

## A two-drawer unit

This example derives drawer widths, depths, evenly divided front heights,
divider placement and opening travel from one panelled frame. The top placement
surface uses the same top panel. The example omits registry and model setup;
those belong in the content mod's normal initialization.

```java
package examplefurniture;

import zone.moddev.mc.skysfurniturecore.api.block.StorageBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.DrawerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.PanelledFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageTile;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public final class OakDrawers extends StorageBlock {

    private static final StorageDefinition DESIGN = StorageDefinition.builder()
        .frame(PanelledFrameDefinition.builder()
            .bodyWidthPixels(12)
            .heightPixels(12)
            .topThicknessPixels(1.5)
            .topOverhangPixels(1)
            .cornerFeetPixels(2)
            .build())
        .drawer(DrawerDefinition.builder("upper")
            .titleKey("container.examplefurniture.upper_drawer")
            .inventoryRows(1)
            .build())
        .drawer(DrawerDefinition.builder("lower")
            .titleKey("container.examplefurniture.lower_drawer")
            .inventoryRows(1)
            .build())
        .topSurface("top")
        .build();

    public OakDrawers() {
        super(Material.WOOD, 5, 2);
    }

    @Override
    protected StorageDefinition getStorageDefinition() {
        return DESIGN;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new Tile();
    }

    public static final class Tile extends StorageTile {

        public Tile() {
            super(DESIGN);
        }
    }
}
```

Register the block, its ItemBlock and `OakDrawers.Tile` under your namespace.
The tile needs a public no-argument constructor for world loading. Return a
static definition because Minecraft asks for block-state properties before
the subclass constructor runs.

Define these entries in the content mod's language file:

```properties
container.examplefurniture.upper_drawer=Upper Drawer
container.examplefurniture.lower_drawer=Lower Drawer
```

Drawer keys (`upper`, `lower`) identify saved inventories. Their declaration
order runs from top to bottom. Keep keys stable even when changing the visible
title or appearance. Set an explicit front height for an uneven split; other
drawers divide the remaining space. Named overrides also cover drawer depth,
handle depth, clearance and travel.

## Open states and model geometry

Core creates the `<key>_open` properties and updates them from inventory viewers.
The block subclass does not need `UPPER_OPEN` aliases, viewer counters or a
second collision implementation. Open drawers use the resolved travel distance.

`StorageDefinition.getFrameParts()` exposes named immutable frame boxes, and
resolved drawer definitions expose their fronts, bodies and movement. A content
model generator can read those values. Reuse the same `FurnitureAppearance`
for texture assignment. Core does not write the static JSON assets for you.

For multipart JSON whose cases are driven by these properties, use the
client-only `FurnitureClient.registerMultipartModel(block)` state mapper.
Keep model generation and render binding out of common/server initialization.

## Joining and other containers

| Requirement | API |
| --- | --- |
| Drawers that join | `JoinedStorageBlock` and `JoinedStorageTile`, with named `StorageDefinition` drawers |
| A cupboard inventory | `CabinetBlock` and `CabinetTile`, with `ContainerDefinition` |
| A portable crate | `CrateBlock`, `CrateTile` and `ItemBlockCrate` |
| A storage bench | `StorageBenchBlock`, `StorageBenchTile` and its packed item format |
| A dry/fluid barrel | `StorageBarrelBlock` and `VesselDefinition`; see [vessels](VESSELS.md) |

`ContainerDefinition` declares inventory rows and columns, body dimensions,
access policy, optional top surface, joining axes, appearance and label pose.
A portable container's specialised ItemBlock preserves its packed state; a
plain ItemBlock is not a substitute.

Joined drawers keep each block's inventory ownership. A combined GUI presents
the pair without transferring the stored items into one temporary owner.
Content should use the shared pairing logic rather than create another copy
of the inventories when a neighbour appears.

Placing a joined drawer unit while sneaking keeps that unit horizontally
separate. The preference is saved by `JoinedStorageTile`, so replacing a
neighbour or reloading the world does not join it later. Vertical connections
still follow the matching blocks above and below. Existing saves without this
preference retain ordinary automatic pairing.

## Larger layouts

Use `StorageLayoutDefinition` for furniture with several rows, columns and
independently accessible cells. Column indices start at zero. Each cell has a
stable key and occupies a named row and one or more columns. Rows are declared
from bottom to top:

```java
StorageLayoutDefinition layout = StorageLayoutDefinition.builder()
    .columns(3)
    .depthPixels(14)
    .appearance(FurnitureAppearance.builder()
        .woodTexture("minecraft:blocks/planks_oak")
        .handleTexture("minecraft:blocks/iron_block")
        .build())
    .row("drawers").heightPixels(8)
    .row("cupboards").heightBlocks(2)
    .cell(StorageCellDefinition.drawer("left_drawer")
        .row("drawers").column(0).inventoryRows(1).build())
    .cell(StorageCellDefinition.drawer("middle_drawer")
        .row("drawers").column(1).inventoryRows(1).build())
    .cell(StorageCellDefinition.drawer("right_drawer")
        .row("drawers").column(2).inventoryRows(1).build())
    .cell(StorageCellDefinition.cupboard("wide_cupboard")
        .row("cupboards").column(0).columnsWide(2)
        .chestCapacity(4).doubleDoors().build())
    .cell(StorageCellDefinition.cupboard("narrow_cupboard")
        .row("cupboards").column(2)
        .chestCapacity(2).internalShelves(3).build())
    .build();
```

Add a content-owned `titleKey` to each cell for translated GUI titles. Internal
shelves are visual divisions; they do not create extra inventory ownership.
`chestCapacity(4)` means 108 stacks. Inventories larger than six rows use the
shared paged screen.

The builder validates complete row coverage without overlaps. Layouts allow
1–8 columns, up to eight blocks of total row height, at most 64 cells, and
1–24 nine-slot inventory rows per cell. The 216-slot limit retains the saved
byte slot indices. A drawer cannot declare cupboard shelves.

Extend `GridStorageBlock` and `GridStorageTile` for your content identity and
register `ItemBlockGridStorage`. Also register a hidden `StoragePartBlock` and
its tile under content-owned IDs, without an item. Core checks the whole
footprint before placement, keeps inventories in one controller, routes part
interactions and hopper access, and dismantles the unit once. Part tiles store
their controller reference rather than copies of the contents. Rendering uses
resolved panels instead of baking every possible open-state combination.

## Automation and exact items

Use the tile's Forge `ITEM_HANDLER_CAPABILITY`. Access and insertion rules vary
by container and face; front access to a drawer is not the same policy as its
feeding faces. Do not bypass those rules by changing backing lists directly.

`IItemHandler.insertItem` returns the unaccepted remainder in this Minecraft
version, or `null` when all items were accepted. A simulated operation must not
change an inventory. Respect exact metadata and NBT when merging stacks.
Shared tiles mark and synchronize accepted changes; content-specific mutations
must also notify the owning tile.

Keep unsupported saved contents recoverable. Missing addon items should not be
converted into empty slots merely because their provider is temporarily absent.
Test insertion, extraction, pairing, packed drops, breakage and reload with
named or enchanted items, as described in [saving and validation](SAVING_AND_TESTING.md).
