package zone.moddev.mc.ironagefurniture.api.entity;

import io.netty.buffer.ByteBuf;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Lava vial falling out of a wall sconce.
 * Unlike an ordinary falling block, it spawns below an occupied source cell and ignores collision until it clears the holder.
 */
public class EntityReleasedLavaLamp extends EntityFallingMetalBlock {

	private static final float VIAL_WIDTH = 4.0F / 16.0F;
	private static final float VIAL_HEIGHT = 6.0F / 16.0F;
	private static final double HOLDER_BOTTOM_Y = 9.0D / 16.0D;
	private static final ThreadLocal<EntityReleasedLavaLamp> CURRENT_FALL = new ThreadLocal<>();

	private int sourceY;
	private boolean preserveOnLanding;

	public EntityReleasedLavaLamp(World world) {
		super(world);
		resizeToVial();
		// Skip vanilla's source-block removal tick: the source contains the sconce, not this vial.
		this.fallTime = 1;
		this.noClip = true;
	}

	public EntityReleasedLavaLamp(World world, double x, double y, double z, IBlockState lampState,
			int sourceY, boolean preserveOnLanding) {
		super(world, x, y, z, lampState);
		resizeToVial();
		this.sourceY = sourceY;
		this.preserveOnLanding = preserveOnLanding;
		// The empty sconce occupies the source cell, so vanilla must not try to remove a source block.
		this.fallTime = 1;
		this.noClip = true;
	}

	private void resizeToVial() {
		this.setSize(VIAL_WIDTH, VIAL_HEIGHT);
		// setSize keeps the old bounding-box corner; recenter it around the lamp.
		this.setPosition(this.posX, this.posY, this.posZ);
	}

	@Override
	public void onUpdate() {
		// Ignore the holder's ring during release, then enable collision before the vial can hit the floor.
		if (this.noClip && hasClearedHolder(this.posY, this.sourceY)) {
			this.noClip = false;
		}

		EntityReleasedLavaLamp previous = CURRENT_FALL.get();
		CURRENT_FALL.set(this);
		try {
			super.onUpdate();
		} finally {
			if (previous == null) {
				CURRENT_FALL.remove();
			} else {
				CURRENT_FALL.set(previous);
			}
		}
	}

	static boolean hasClearedHolder(double lampBottomY, int sourceY) {
		return lampBottomY + VIAL_HEIGHT < sourceY + HOLDER_BOTTOM_Y;
	}

	/** Returns this release's intact-landing override, or null when the landing is not part of a sconce release. */
	public static Boolean preserveCurrentLanding(World world, BlockPos landingPos) {
		EntityReleasedLavaLamp falling = CURRENT_FALL.get();
		return falling != null && falling.world == world && new BlockPos(falling).equals(landingPos)
			? Boolean.valueOf(falling.preserveOnLanding) : null;
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		super.writeSpawnData(buffer);
		buffer.writeInt(this.sourceY);
		buffer.writeBoolean(this.preserveOnLanding);
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		super.readSpawnData(buffer);
		this.sourceY = buffer.readInt();
		this.preserveOnLanding = buffer.readBoolean();
		this.fallTime = 1;
		this.noClip = true;
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		compound.setInteger("SconceSourceY", this.sourceY);
		compound.setBoolean("PreserveOnLanding", this.preserveOnLanding);
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound) {
		super.readEntityFromNBT(compound);
		this.sourceY = compound.hasKey("SconceSourceY")
			? compound.getInteger("SconceSourceY") : (int)Math.floor(this.posY);
		this.preserveOnLanding = compound.getBoolean("PreserveOnLanding");
		this.noClip = true;
	}
}
