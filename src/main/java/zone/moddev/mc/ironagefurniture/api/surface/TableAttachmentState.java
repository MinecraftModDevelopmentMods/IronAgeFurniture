package zone.moddev.mc.ironagefurniture.api.surface;

import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceAttachmentStates;
import net.minecraft.util.IStringSerializable;

/**
 * Values of the low table's {@code contents} model property.
 * The strings are also stored in {@code EmbeddedContent} NBT, so renaming a value requires a save migration.
 */
public enum TableAttachmentState implements IStringSerializable {
	NONE("none"), GLOW("glow"), LAVA("lava"), ROCK_SALT("rock_salt"), CANDLE("candle"), FLOWER_POT("flower_pot");

	public static final SurfaceAttachmentStates<TableAttachmentState> STATES = new SurfaceAttachmentStates<>(TableAttachmentState.class);
	private final String name;

	TableAttachmentState(String name) {
		this.name = name;
	}

	@Override
	public String getName() {
		return this.name;
	}

	@Override
	public String toString() {
		return this.name;
	}
}
