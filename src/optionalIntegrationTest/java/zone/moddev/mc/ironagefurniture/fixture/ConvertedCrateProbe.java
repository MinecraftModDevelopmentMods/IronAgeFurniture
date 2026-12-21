package zone.moddev.mc.ironagefurniture.fixture;

import java.util.UUID;

import com.mojang.authlib.GameProfile;
import zone.moddev.mc.ironagefurniture.api.Blocks.StorageCrate;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityCrate;
import zone.moddev.mc.skysfurniturecore.api.container.ContainerCrate;
import zone.moddev.mc.skysfurniturecore.api.storage.StorageGuiHandler;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Use the normal right-click and server menu paths without needing a connected client. */
public final class ConvertedCrateProbe extends EntityPlayer {
	private boolean opened;

	public ConvertedCrateProbe(World world) {
		super(world, new GameProfile(UUID.randomUUID(), "CrateTest"));
	}

	@Override
	public boolean isSpectator() {
		return false;
	}

	@Override
	public boolean isCreative() {
		return false;
	}

	@Override
	public void openGui(Object mod, int id, World target, int x, int y, int z) {
		Object menu = new StorageGuiHandler().getServerGuiElement(id, this, target, x, y, z);
		require(menu instanceof ContainerCrate && ((ContainerCrate)menu).canInteractWith(this),
				"Could not open the crate inventory");
		this.opened = true;
	}

	public void check(BlockPos pos, EnumFacing front, boolean firstUse) {
		TileEntityCrate crate = (TileEntityCrate)this.world.getTileEntity(pos);
		boolean sealed = crate.isSealed();
		NBTTagCompound before = crate.writeToNBT(new NBTTagCompound());
		before.removeTag("CfmNeedsFront");
		require(crate.needsFront() == firstUse, "Unexpected first-use state at " + pos);
		checkClientFlag(crate, firstUse);
		this.setPosition(pos.getX() + 0.5D + front.getFrontOffsetX(), pos.getY(),
				pos.getZ() + 0.5D + front.getFrontOffsetZ());
		require(!use(pos, EnumFacing.UP) && !use(pos, EnumFacing.DOWN), "Vertical click accepted");
		if (firstUse) {
			this.capabilities.allowEdit = false;
			require(!use(pos, front), "Protected click accepted");
			this.capabilities.allowEdit = true;
			this.setSneaking(true);
			require(!use(pos, front), "Sneaking set the front");
			this.setSneaking(false);
			require(crate.needsFront(), "An ignored click set the front");
		}
		require(use(pos, front) && this.opened == !sealed, "Wrong menu result at " + pos);
		require(!crate.needsFront() && this.world.getBlockState(pos).getValue(StorageCrate.FACING) == front,
				"Wrong facing at " + pos);
		checkClientFlag(crate, false);
		for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
			if (side != front) {
				require(!use(pos, side) && !this.opened, "Another side opened the crate");
			}
		}
		require(use(pos, front) && this.opened == !sealed, "The original side stopped working");
		require(crate == this.world.getTileEntity(pos) && before.equals(crate.writeToNBT(new NBTTagCompound())),
				"Choosing a front changed the crate contents at " + pos);
	}

	private boolean use(BlockPos pos, EnumFacing side) {
		this.opened = false;
		IBlockState state = this.world.getBlockState(pos);
		return state.getBlock().onBlockActivated(this.world, pos, state, this, EnumHand.MAIN_HAND, null,
				side, 0.5F, 0.5F, 0.5F);
	}

	private static void checkClientFlag(TileEntityCrate crate, boolean expected) {
		NBTTagCompound tag = crate.getUpdateTag();
		require(!tag.hasKey("Items"), "Client update included the inventory");
		TileEntityCrate client = new TileEntityCrate();
		client.handleUpdateTag(tag);
		require(client.needsFront() == expected, "Client and server disagree about the front");
	}

	private static void require(boolean passed, String message) {
		if (!passed) throw new IllegalStateException(message);
	}
}
