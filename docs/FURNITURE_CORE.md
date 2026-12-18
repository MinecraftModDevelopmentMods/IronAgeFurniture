# Skys Furniture Core

Iron Age Furniture 0.5.0.110021 uses Skys Furniture Core for shared furniture
behaviour. Install both runtime JARs on the client and server. The build pins
Core 0.1.0.110021 in `gradle.properties`, using the development coordinate
`zone.moddev.mc:skys-furniture-core:0.1.0.110021:deobf` for compilation.

Core provides placement, interaction, storage, collision and rendering
mechanisms. A furniture mod supplies the designs: dimensions, materials,
models, registry names, recipes and translations. Iron Age Furniture's block
classes are examples of that division; they describe the furniture while
inheriting the common behaviour.

## Building with Core

The default development layout places the projects beside one another:

```text
IAF110/IronAgeFurniture
SkysFurnitureCore110/SkysFurnitureCore
```

`prepareEclipse` builds the sibling Core development JAR. The addon setup task
also uses this checkout; see the [Eclipse integration profiles](../gradle/README.md#eclipse-integration-profiles).
To select another Core checkout, pass `-PfurnitureCoreDir=<path>`.

To use an existing build, pass `-PfurnitureCoreDeobfJar=<path>` and its matching
`-PfurnitureCoreSourcesJar=<path>`. Packaged server tests also need
`-PfurnitureCoreRuntimeJar=<path>`: a development JAR is not the distributable
runtime JAR.

Clean checkouts, CI and release builds resolve Core from
[MMD Maven](https://maven.moddev.zone/releases/zone/moddev/mc/skys-furniture-core/0.1.0.110021/).
The build checks both SHA-256 values before compiling. The runtime matches
the approved CurseForge file and the development JAR matches the Maven
`deobf` classifier. To use the published build with a sibling checkout present,
pass `-PfurnitureCoreMavenUrl=https://maven.moddev.zone/releases`. The same
option or `FURNITURE_CORE_MAVEN_URL` can select a mirror that carries the
runtime, `deobf` and `sources` artifacts.

## Choosing a furniture base

| Furniture | Core base and definition | The content mod supplies |
| --- | --- | --- |
| Chairs and benches | `ChairBlock`, `BenchBlock`, `BackBenchBlock`; `SeatDefinition` and `SeatFrameDefinition` | Seat, legs, back, arms, padding and the registered seat-entity factory |
| Tall chairs | `MultiPartChairBlock`; `UpholsteredSeatDefinition` and `BackrestDefinition` | Ordered part enum, dimensions and decorative artwork |
| Beds | `MultipartBedBlock`; `BedDefinition`, `BedFrameDefinition` and `BedStateDefinition` | Named cells, frame dimensions, sleeping positions and metadata encoding |
| Tables | `TableBlock` or `LowTableBlock`; `TableDefinition` | Top, supports, optional lower shelf and materials |
| Drawer units | `StorageBlock` or `JoinedStorageBlock`; `StorageDefinition` and `DrawerDefinition` | Frame, named drawers, capacities and optional top surface |
| Cupboards, crates and storage benches | `CabinetBlock`, `CrateBlock`, `StorageBenchBlock`; `ContainerDefinition` | Capacity, body, access region, joining policy, labels and seating geometry where needed |
| Shelves | `WallShelfBlock` or `ShelvingUnitBlock`; `WallShelfDefinition`, `ShelvingDefinition` and `ShelfDisplayDefinition` | Boards, levels, saved level keys, available display space and media capacities |
| Bottle and tool racks | `BottleRackBlock` or `ToolRackBlock`; `DisplayGridDefinition` | Slot positions, accepted items and geometry |
| Produce trays and racks | `ProduceFurnitureBlock`; `ProduceFurnitureDefinition` | Tray dimensions, frame, socket heights, tilts and model names |
| Flower vessels | `FlowerContainerBlock`; `FlowerContainerDefinition`, `HollowVesselDefinition` and `PlantStemDefinition` | Glass panels, dye support, stems and flower position |
| Lights and mounts | `SupportedLightBlock` and the light-mount bases; `LightDefinition` and `LightGeometry` | Source items, state links, light level, geometry, ignition and effects |
| Fluid vessels | `BarrelBlock`, `FurnitureBarrelBlock` or `HorizontalVesselBlock`; `VesselDefinition` | Capacity, shape, labels and explicit dry-storage or processing options |

Shield storage on chairs and falling lava-lamp behaviour belong to Iron Age
Furniture. Another content mod can use the common chair and lighting bases
without inheriting those features.

## Defining storage

A drawer needs a stable key, a title and an inventory size. The frame and
storage definition derive the drawer body, click region and opening travel.
For example, the [bedside cabinet](../src/main/java/zone/moddev/mc/ironagefurniture/api/Blocks/BedsideCabinet.java)
declares its two drawers as follows:

```java
.drawer(DrawerDefinition.builder("upper")
    .titleKey("container.ironagefurniture.upper_drawer")
    .inventoryRows(1)
    .build())
.drawer(DrawerDefinition.builder("lower")
    .titleKey("container.ironagefurniture.lower_drawer")
    .inventoryRows(1)
    .build())
```

`StorageDefinition` supplies the frame dimensions, appearance, drawer defaults
and `.topSurface("top")`. `StorageTile` creates the inventories and tracks their
viewers. Opening a drawer updates its `<key>_open` property in Core; the content
class does not need to maintain a second open/closed flag.

Use `FurnitureClient.registerMultipartModel(block)` during client model
registration when multipart JSON selects drawer artwork from actual state.
For larger furniture, `StorageLayoutDefinition` describes a grid of named
storage cells with drawers or single/double doors. Core manages its controller,
hidden parts, inventories, targeting and panel movement.

Keep inventory and cell keys stable once a world has used them. IAF's small
tile subclasses bind its definitions to `ironagefurniture` tile IDs. Moving the
implementation to Core does not require changing those saved identities.

## Dimensions, materials and models

Named dimension methods ending in `Pixels` use sixteen model pixels per block.
Bounding boxes and surface offsets returned to Minecraft use block units.
The definition builders infer related values where possible: depth can follow
width, and drawer interiors follow the frame. The API Javadocs describe each
default and the available overrides.

`FurnitureAppearance` selects wood, frame, feet and handle textures. Static
models can use slots such as `#planks` and `#log`, which each wood wrapper binds
to its resources. A dynamically rendered storage layout needs concrete texture
resources. The appearance definition tells the geometry generator or renderer
which material belongs to each part.

IAF keeps ordinary model templates under `gradle/furniture-assets`. Its Java
definitions and those templates share dimensions; templates retain decorative
shapes, UVs and inventory presentation. After changing dimensions, use the
appropriate task:

```text
gradlew.bat updateSeatingModelDimensions
gradlew.bat updateBedModelDimensions
gradlew.bat updateConstructionModelDimensions
```

`updateWoodFurnitureAssets` runs these generators as part of the complete wood
asset update. Normal `check` runs verify the checked-in models without rewriting
them. See the [build guide](../gradle/README.md) for catalogue updates.

## Multipart beds and chairs

`SingleWoodBed`, `DoubleWoodBed`, `SingleCanopyBed` and `DoubleCanopyBed` each
own their design and inherit `MultipartBedBlock`. A bed definition describes
named cells, offsets, support and sleeping targets. Its state definition keeps
facing in the low two metadata bits; the remaining bits retain the existing
part and side encoding.

A double canopy bed needs a separate hidden right-side block because its part
states already use the available metadata. The definition declares that block
with `hiddenBlock("right", id)`. Core creates it using the owner's state codec,
tile factory, layout and item. Register the visible bed first, then call
`registerHiddenBlocks` with the content catalogue callback to keep registration
order stable. Hidden parts have no item or creative-tab entry.

`WingbackChair` and `ThroneChair` likewise own their part enums and dimensions.
Core handles placement, seating and removal. Wingback's reserved `middle` enum
value keeps older metadata readable; normal placement uses two parts.

## Lighting and surface attachments

Each IAF light block owns its `LightDefinition`. Closely related variants can
inherit a definition builder and override the differences. Links resolve the
registered blocks for lit, unlit, empty, wall and item forms; insertion rules
and use actions determine whether an item is consumed or a tool takes damage.
Core applies those rules and handles support, counted sources and state changes.

`IafLighting` resolves IAF's blocks and common holder/source predicates. Model
geometry, lava behaviour and the choice of valid igniters remain content-owned.
Client effect registrations use the position, orientation and scale supplied by
Core to place flames, smoke and sounds.

Surface attachments are separate from the placed light blocks. IAF registers
its lamp and candle attachments in `FurnitureCoreBindings`, chooses their shelf
bounds in `FurnitureSurfaceDisplay`, and defines effects in
`FurnitureSurfaceEffects`. A different mod can register other sources and
visuals through the same Core callbacks. See [surface displays](SURFACE_DISPLAYS.md)
for the descriptor, interaction and rendering APIs.

For flower vessels, both registration calls take the same shape definition:

```java
GlassVaseSurface.register(item, definition); // Common initialization.
GlassVaseRenderer.register(item, definition); // Client initialization only.
```

## Barrel ageing and processing

Generic fluid ageing belongs in Core's `FluidAgingRegistry`. A fluid owner
supplies a policy that reads and updates its fluid-stack NBT. This can describe
milk ageing or other non-brewing processes without depending on Iron Age Brewing.

Use `BarrelAgingRegistry.register(new BarrelRecipe(...))` for a sealed batch
that consumes fluid and an optional item and produces fluid, an item, or both.
The recipe has a namespaced ID, a vessel category, quantities and a duration in
loaded server ticks. `BarrelRecipe.BARREL` is the standard vessel category.
Item matching includes metadata and NBT; an input fluid with no tag accepts
any tag for that fluid type.

Item processing is opt-in. A vessel needs both a processing-enabled definition
and a matching recipe before ingredient/result slots and item automation become
available. Registering a recipe alone does not change IAF's barrel screen.
Ordinary IAF barrels keep their compact fluid screen, including with Brewing
installed. Dry-goods storage is a separate option.

Batch state is saved with the vessel and its portable item. Ambiguous recipes,
a missing recipe or blocked outputs do not consume the stored inputs. If an
addon supplying batch recipes is removed, its inventory data remains saved;
reinstalling it makes the processing slots available again.

Drink definitions, nourishment, alcohol strength, drink-ageing stages and
brewing/distilling recipes belong in Iron Age Brewing's
`BrewingContributionRegistry`. Register drinks there rather than encoding drink
semantics in Core's generic barrel API. The HarvestCraft addon registers surface
content without Brewing and adds brewing contributions only when Brewing is
loaded.

## Registration and translations

Register common surface, interaction, fluid and barrel contributions during
Forge pre-initialization or initialization, after their items and fluids exist.
Core closes those registries during post-initialization. Register client
renderers during client initialization. Brewing builds its recipe catalogue
in post-initialization after addon contributions.

Content names belong in the content mod's language files. Definitions accept
`titleKey`, `bulkStorageTitleKey` and `bottlePickerTitleKey`; shared item classes
also accept `colourNamePrefix`, `paddedNameKey`, `packedTooltipKey` and
`unavailableContentsTooltipKey`. Core translates the supplied keys and owns
only its shared controls and status messages.

## Eclipse source and Javadoc help

Gradle attaches the active sibling Core checkout's `src/main/java` directory to
its development JAR in Buildship's project model. Refresh the Gradle project to
make those sources available to Eclipse hovers and Open Declaration.

Maven dependencies use the matching `sources` classifier. An explicit
`furnitureCoreDeobfJar` override needs its matching `furnitureCoreSourcesJar`;
the build does not guess that an unrelated checkout has the right sources.
Sources are attached for the IDE and do not enter IAF's runtime classpath.

In Core, `gradlew.bat javadoc sourcesJar` generates the HTML API reference under
`build/docs/javadoc` and the source archive under `build/libs`. Core's `check`
verifies documentation coverage and Javadoc links. The examples under
`src/probe/java/fixture/furniture` show independent furniture definitions and
barrel-recipe contributions.

## Publishing dependencies

Publish Core on CurseForge and MMD Maven before releasing Furniture. Record
the Core version, CurseForge project, file ID and runtime SHA-256 in
`gradle.properties`. Forge requires the same version on both sides.
CurseForge links to the required [Core project](https://www.curseforge.com/minecraft/mc-mods/skysfurniturecore)
using its slug, `skysfurniturecore`.

The release workflow defers Modrinth for builds that depend on Core until
`FURNITURE_CORE_MODRINTH_ID` is set. Once the matching Core release is
available there, set that repository variable to Core's Modrinth project ID
and run the separate Modrinth workflow for the existing Furniture release.
