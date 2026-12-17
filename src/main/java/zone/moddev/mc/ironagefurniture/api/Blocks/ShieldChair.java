package zone.moddev.mc.ironagefurniture.api.Blocks;

import java.util.ArrayList;
import java.util.List;

import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.ironagefurniture.api.ShieldChairItemData;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityShieldChair;
import zone.moddev.mc.skysfurniturecore.api.geometry.FurnitureBounds;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition.BackAlignment;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Chair frame with a removable vanilla shield as its backrest.
 * The tile stores the fitted shield stack, including its damage, banner pattern, enchantments and name.
 */
public class ShieldChair extends ChairBlock {

	private static final AxisAlignedBB SEAT_BASE = FurnitureBounds.builder()
		.widthPixels(12.8).depthPixels(12.8).heightPixels(8).build();
	private static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(SeatFrameDefinition.builder()
			.seatWidthPixels(14)
			.seatTopHeightPixels(8)
			.centreZPixels(9)
			.backHeightAboveSeatPixels(16)
			.backThicknessPixels(3)
			.backAlignment(BackAlignment.INSIDE)
			.armHeightAboveSeatPixels(5)
			.armWidthPixels(2)
			.armFrontOverhangPixels(2)
			.riderInsetPixels(3.2)
			.modelFacesSouth()
			.build())
		.entityFactory(Seat::new)
		.build();

	private static final AxisAlignedBB LEFT_POST = FurnitureBounds.builder()
		.widthPixels(2).depthPixels(3).heightPixels(16).bottomPixels(8)
		.centreXPixels(2).centreZPixels(14.5).build();
	private static final AxisAlignedBB RIGHT_POST = FurnitureBounds.builder()
		.widthPixels(2).depthPixels(3).heightPixels(16).bottomPixels(8)
		.centreXPixels(14).centreZPixels(14.5).build();

	public ShieldChair(Material material, String name, float resistance, float hardness) {
		super(material, resistance, hardness);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return DESIGN;
	}

	@Override
	public boolean hasTileEntity(IBlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new TileEntityShieldChair();
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state,
			EntityLivingBase placer, ItemStack chairItem) {
		super.onBlockPlacedBy(world, pos, state, placer, chairItem);
		if (!world.isRemote) {
			TileEntityShieldChair tile = tile(world, pos);
			if (tile != null) tile.setShield(ShieldChairItemData.getShield(chairItem));
		}
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
			EntityPlayer player, EnumHand hand, ItemStack held, EnumFacing side,
			float hitX, float hitY, float hitZ) {
		TileEntityShieldChair tile = tile(world, pos);
		if (tile == null) return false;

		if (player.isSneaking() && hand == EnumHand.MAIN_HAND && held == null && tile.hasShield()) {
			if (!world.isRemote) {
				ItemStack returned = tile.getShield();
				tile.setShield(null);
				if (!player.inventory.addItemStackToInventory(returned)) spawnAsEntity(world, pos, returned);
			}
			return true;
		}

		if (held != null && held.getItem() == Items.SHIELD && !tile.hasShield()) {
			if (!world.isRemote) {
				ItemStack attached = held.copy();
				attached.stackSize = 1;
				tile.setShield(attached);
				if (!player.capabilities.isCreativeMode) {
					held.stackSize--;
					if (held.stackSize == 0) player.setHeldItem(hand, null);
				}
			}
			return true;
		}

		if (player.isSneaking()) return false;
		return super.onBlockActivated(world, pos, state, player, hand, held, side, hitX, hitY, hitZ);
	}

	@Override
	public List<ItemStack> getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		List<ItemStack> drops = new ArrayList<>();
		drops.add(ShieldChairItemData.createChair(this, null));
		TileEntityShieldChair tile = tile(world, pos);
		// Saves from before removable shields have no tile; those chairs contain a plain shield.
		ItemStack shield = tile == null ? new ItemStack(Items.SHIELD) : tile.getShield();
		if (shield != null) drops.add(shield);
		return drops;
	}

	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos,
			EntityPlayer player, boolean willHarvest) {
		if (!willHarvest || world.isRemote || player.capabilities.isCreativeMode)
			return super.removedByPlayer(state, world, pos, player, willHarvest);
		// Forge harvests after this call. Retain the tile until getDrops has copied the shield.
		onBlockHarvested(world, pos, state, player);
		return true;
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, BlockPos pos,
			IBlockState state, TileEntity tile, ItemStack tool) {
		try {
			super.harvestBlock(world, player, pos, state, tile, tool);
		} finally {
			if (world.getBlockState(pos).getBlock() == this) world.setBlockToAir(pos);
		}
	}

	@Override
	public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
		TileEntityShieldChair tile = tile(world, pos);
		return ShieldChairItemData.createChair(this,
				tile == null ? new ItemStack(Items.SHIELD) : tile.getShield());
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target,
			World world, BlockPos pos, EntityPlayer player) {
		return getItem(world, pos, state);
	}

	@Override
	public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos,
			AxisAlignedBB entityBox, List<AxisAlignedBB> boxes, Entity entity) {
		TileEntityShieldChair tile = tile(world, pos);
		if (tile == null || tile.hasShield()) {
			super.addCollisionBoxToList(state, world, pos, entityBox, boxes, entity);
			return;
		}
		if (!(entity instanceof Seat)) {
			addCollisionBoxToList(pos, entityBox, boxes, SEAT_BASE);
			EnumFacing facing = state.getValue(FACING);
			addCollisionBoxToList(pos, entityBox, boxes, rotatePost(LEFT_POST, facing));
			addCollisionBoxToList(pos, entityBox, boxes, rotatePost(RIGHT_POST, facing));
		}
	}

	private static AxisAlignedBB rotatePost(AxisAlignedBB box, EnumFacing facing) {
		return FurnitureBounds.rotate(box, facing);
	}

	private static TileEntityShieldChair tile(IBlockAccess world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		return tile instanceof TileEntityShieldChair ? (TileEntityShieldChair)tile : null;
	}
}
