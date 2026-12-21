package zone.moddev.mc.ironagefurniture.api.Blocks;

import zone.moddev.mc.ironagefurniture.api.tile.TileEntityCrate;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.appearance.FurnitureAppearance;
import zone.moddev.mc.skysfurniturecore.api.block.CrateBlock;
import zone.moddev.mc.skysfurniturecore.api.storage.ContainerDefinition;
import zone.moddev.mc.skysfurniturecore.api.storage.LabelDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;

/** Sealable crate with a sixteen-slot inventory; packing it stores its contents and label on the item. */
public class StorageCrate extends CrateBlock {

	public static final ContainerDefinition DESIGN = ContainerDefinition.builder("container.ironagefurniture.crate")
		.label(LabelDefinition.builder().heightPixels(6.5).distanceFromCentrePixels(6.75).scale(0.78).build())
		.inventoryRows(4)
		.inventoryColumns(4)
		.widthPixels(14).depthPixels(14).centreZPixels(8)
		.appearance(FurnitureAppearance.builder()
			.woodTexture("#planks")
			.frameTexture("#log")
			.build())
		.build();

	@Override
	public ContainerDefinition getContainerDefinition() {
		return DESIGN;
	}

	public StorageCrate() {
		super(Material.WOOD, 10, 1.5F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityCrate();
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
			EnumHand hand, ItemStack held, EnumFacing side, float hitX, float hitY, float hitZ) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof TileEntityCrate && ((TileEntityCrate)tile).needsFront()) {
			// The first player to use the crate knows which side of the stack faces the aisle.
			if (!side.getAxis().isHorizontal() || player.isSneaking() || player.isSpectator()
					|| player instanceof FakePlayer || !player.capabilities.allowEdit || !world.isBlockModifiable(player, pos)) {
				return false;
			}
			if (world.isRemote) {
				return true;
			}

			IBlockState current = world.getBlockState(pos);
			IBlockState chosen = current.withProperty(FACING, side);
			if (current != chosen && !world.setBlockState(pos, chosen, 2)) {
				return false;
			}
			((TileEntityCrate)tile).confirmFront();
			if (current == chosen) {
				// Choosing south only changes the tile, so there is no block update to carry the flag.
				world.notifyBlockUpdate(pos, current, chosen, 2);
			}
			state = chosen;
		}

		return super.onBlockActivated(world, pos, state, player, hand, held, side, hitX, hitY, hitZ);
	}
}
