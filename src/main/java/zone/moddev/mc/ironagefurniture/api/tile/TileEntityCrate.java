package zone.moddev.mc.ironagefurniture.api.tile;

import zone.moddev.mc.ironagefurniture.api.Blocks.StorageCrate;
import zone.moddev.mc.skysfurniturecore.api.storage.CrateTile;

import net.minecraft.nbt.NBTTagCompound;

public class TileEntityCrate extends CrateTile {

	private static final String NEEDS_FRONT = "CfmNeedsFront";
	private boolean needsFront;

	public TileEntityCrate() { super(StorageCrate.DESIGN); }

	public void awaitFirstUse() {
		this.needsFront = true;
	}

	public boolean needsFront() {
		return this.needsFront;
	}

	public void confirmFront() {
		this.needsFront = false;
		this.markDirty();
	}

	@Override
	public void readFromNBT(NBTTagCompound data) {
		super.readFromNBT(data);
		this.needsFront = data.getBoolean(NEEDS_FRONT);
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound data) {
		return writeFrontFlag(super.writeToNBT(data));
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		// Core sends just the appearance to the client. Keep the inventory off the wire.
		return writeFrontFlag(super.getUpdateTag());
	}

	@Override
	public void handleUpdateTag(NBTTagCompound tag) {
		super.handleUpdateTag(tag);
		this.needsFront = tag.getBoolean(NEEDS_FRONT);
	}

	private NBTTagCompound writeFrontFlag(NBTTagCompound tag) {
		if (this.needsFront) {
			tag.setBoolean(NEEDS_FRONT, true);
		} else {
			tag.removeTag(NEEDS_FRONT);
		}
		return tag;
	}
}
