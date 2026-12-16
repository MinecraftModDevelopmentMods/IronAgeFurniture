package zone.moddev.mc.ironagefurniture.api.surface;

import zone.moddev.mc.skysfurniturecore.api.surface.SurfaceAttachmentStates;
import net.minecraft.util.IStringSerializable;

/**
 * Selects the wall shelf's built-in attachment and media models.
 * Attachment names also appear in {@code EmbeddedKind} NBT; book and record suffixes describe the number of items shown by the model.
 */
public enum ShelfAttachmentState implements IStringSerializable {
	NONE("none"), GLOW("glow"), LAVA("lava"), ROCK_SALT("rock_salt"), CANDLE("candle"), FLOWER_POT("flower_pot"), BOOKS_1("books_1"), BOOKS_2("books_2"), BOOKS_3(
			"books_3"), BOOKS_4("books_4"), BOOKS_5(
					"books_5"), RECORDS_1("records_1"), RECORDS_2("records_2"), RECORDS_3("records_3"), RECORDS_4("records_4"), RECORDS_5("records_5"), RECORDS_6("records_6");

	public static final SurfaceAttachmentStates<ShelfAttachmentState> STATES = new SurfaceAttachmentStates<>(ShelfAttachmentState.class);
	private final String name;

	ShelfAttachmentState(String name) {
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
