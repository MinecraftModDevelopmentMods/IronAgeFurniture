# Surface displays

Tables, low tables, cabinets, wall shelves and shelving units use Skys Furniture
Core's surface APIs. Items keep their real `ItemStack` data, including names,
variants, damage and enchantments. Rendering does not replace them with a
separate decorative item.

## Using furniture surfaces

Right-click a display surface with an item to place it. Empty-hand interaction
retrieves the targeted item; books, music discs and bottles on shelving units
use a picker so players can choose the exact stored item. The picker remains
open after a withdrawal. Food and other homogeneous arrangements use direct
pickup instead.

Each level of a shelving unit has its own contents. Matching units can join
beside one another or stack vertically without combining their saved items.
Shelving levels can hold five books, ten records or eight bottles; specialised
item layouts supply their own quantities. For example, bread uses five loaves,
apples use nine fruit, and carrots use a reducing fifteen-carrot pile.

A homogeneous arrangement matches the first item's type, metadata and NBT.
Each placement adds one item, and a full display leaves the held stack alone.
Direct arrangement pickup fills a matching inventory stack or a free slot; if
neither is available, the item stays on the shelf.

Glass vases work on these surfaces, including two independently planted vases
on a shelving level. Click either with a supported plant to fill it. An
empty-hand click removes its plant before retrieving the vase. Survival drops
return the vase and plant separately; Creative display mining removes the
display rather than the furniture beneath it.

## Registering addon items

Common registration lives in `zone.moddev.mc.skysfurniturecore.api.surface`.
Register an item's `SurfaceContentRegistry.Provider` during pre-initialization
or initialization, after the item exists and before Core closes registration
in post-initialization.

A provider describes an exact stack without modifying it. It supplies a
category and bounds, and can select a shelf layout and opt into produce trays:

```java
SurfaceContentRegistry.register(item, stack ->
    new SurfaceContentRegistry.Descriptor(Category.MEAL, 0.4D, 0.2D)
        .withShelfLayout(ShelfLayout.PRODUCE_TRAY)
        .withProduceTray());
```

Here the descriptor has a square 0.4-block footprint and is 0.2 blocks high.
`PRODUCE_TRAY` holds six items in two rows of three. The item must have a suitable
renderer; choosing a layout does not create a new 3D model.

For an irregular or rectangular object, use the descriptor constructor taking
an `AxisAlignedBB`. Coordinates are in block units, relative to the item's
centre in X/Z, resting at Y zero and facing north. The surface system rotates
these bounds with the saved facing for targeting and selection.

Use `SurfaceContentRegistry.registerFallback` for an item family rather than
registering every material variant separately. Exact item registrations take
priority; fallback providers are checked in order. Return null when a provider
does not describe that stack. Duplicate exact-item registrations are rejected.

## Layouts, renderers and effects

A descriptor's optional `ShelfLayout` supplies capacity, position, rotation,
scale and bounds for each item in an arrangement. The shelf uses those same
coordinates for rendering and hit detection. Produce trays reuse the layout
within their wooden frame, keeping the contents homogeneous.

Register custom drawing through
`zone.moddev.mc.skysfurniturecore.client.render.SurfaceRenderRegistry` during
client initialization. Its renderer receives the exact stack and a
`SurfaceRenderContext`. Honour that placement context so the drawing agrees
with the descriptor's bounds. Keep renderer classes and their registrations
out of common initialization and dedicated-server code.

An explicit item renderer takes priority. Otherwise bottle descriptors can use
the common upright bottle renderer, which reads fluid capabilities or potion
color. Other items use the generic item-model fallback. An addon can therefore
register bounds and a layout before it has a specialised renderer, then improve
the drawing without changing the saved contents.

Client `SurfaceEffectRegistry` callbacks receive the display origin, rotation,
scale and placement category. IAF uses them for candle flames and lamp effects;
other mods can provide their own particles or sounds. Emitted block light and
built-in attachment state are configured separately through
`SurfaceAttachmentDefinition` and the host's light calculation.

Core's vanilla food catalogue is
`assets/skysfurniturecore/surface_foods.json`. Its models and bounds cover
vanilla foods and their variants. IAF registers its own lamp, candle and
furniture-item descriptors; HarvestCraft models, assets and registrations
belong to the HarvestCraft addon.

## Item interactions and containers

`SurfaceInteractionRegistry` adds interactions for an already displayed item,
such as adding or removing a plant from a vase. The handler decides whether it
accepts the held item and performs mutations on the server. Its drop method
can return contained items separately from their vessel. The registry passes
a copy to drop handling so inspecting drops does not mutate the saved stack.

Flower-container registration uses a shared definition on both sides:
`GlassVaseSurface.register(item, definition)` registers common bounds and
interaction; `GlassVaseRenderer.register(item, definition)` registers client
rendering. IAF's `GlassVaseBlock.DESIGN` supplies that definition.

## Implementing a surface host

An existing tile can implement `SurfaceSettingHost` and own a `SurfaceSetting`.
The host supplies its height, horizontal offsets and grouping axis, saves its
contents, and calls `markSurfaceSettingChanged` after server changes. A simple
new host can use `FurnitureBlocks.surface`; storage and table bases already
provide the surface behaviour.

The furniture inventory and displayed items are separate. Breaking furniture
returns both through their appropriate drop paths. Below-ceiling displays take
part in their owner's ray tracing and mining so removing an item leaves the
furniture intact.

For displays needing the block above the furniture, a hidden
`SurfaceDisplayBlocker` reserves the space and forwards interactions to its
owner. A content mod registers its own blocker and binds it with
`SurfaceDisplayBlocker.register(namespace, block)`. Reservations are resolved
from the host namespace, so independent furniture mods can coexist.

Wall shelves, bottle racks and shelving units expose item insertion even when
empty. Automation uses the normal item acceptance and capacity rules, accepts
one displayed item per insertion, and supports simulation without changing
storage or the world. Display-only item handling does not expose the separate
cabinet inventory as part of the surface.

## Saved display data

Loose displays use `SurfaceItems` and `SurfaceAxis`, with the stable slot names
`GUEST_A`, `CENTER` and `GUEST_B`. Older `DisplayedItem` data loads into the
current surface representation. Saved stacks retain their item data and facing;
they do not contain renderer names.

IAF shelving units save their levels under `LowerShelf` and `UpperShelf`, each
with independent surface, media and label data. Homogeneous arrangements use
`MediaItems`; compatible older loose displays can become an arrangement on
load only when the whole level qualifies. Mixed displays retain the ordinary
surface interaction.

Wall shelves keep `EmbeddedKind` and `EmbeddedItems`. Low tables keep
`EmbeddedContent`, `EmbeddedItem` and `EmbeddedFlowerPotPlant` for built-in
arrangements. These names remain readable after the implementation moves to
Core. Portable produce trays save their wood and exact contents in item NBT;
unresolved item data is retained if the supplying mod is missing.

## Food on vanilla blocks

With `options.VANILLA_FOOD_SURFACES=true`, sneak-right-click the top of a solid
full-height vanilla block with a known vanilla food in the main hand and an
empty offhand. Ordinary clicks retain normal Minecraft behaviour. Containers,
crafting tables, modded blocks, partial-height supports and occupied display
positions are excluded. Cake keeps its native block placement and eating.

The handler honours cancelled interactions, explicit block/item-use results,
edit permissions and the world border. Fake-player interaction is left to the
owning mod. A short item cooldown prevents the same gesture from immediately
eating the food after it is placed.

One portion is saved in IAF's hidden `vanilla_food_display` block above the
unchanged support. It has no collision. Empty-hand interaction retrieves it;
Survival breaking or support loss drops it, while Creative mining removes it.
Disabling new vanilla-surface placement leaves existing displays retrievable.
This deliberately narrow allowlist does not let arbitrary addon items or foods
intercept clicks on vanilla blocks.
