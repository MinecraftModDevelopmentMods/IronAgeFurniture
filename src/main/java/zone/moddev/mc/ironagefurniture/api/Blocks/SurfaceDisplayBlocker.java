package zone.moddev.mc.ironagefurniture.api.Blocks;

/** Invisible reservation for a surface display, so another placement cannot overlap its items. */
public final class SurfaceDisplayBlocker extends zone.moddev.mc.skysfurniturecore.api.surface.SurfaceDisplayBlocker {

	public SurfaceDisplayBlocker() {
		register("ironagefurniture", this);
	}
}
