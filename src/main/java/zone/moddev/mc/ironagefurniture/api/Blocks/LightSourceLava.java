package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import com.google.common.collect.Lists;

import zone.moddev.mc.ironagefurniture.api.CreativeModeBreakTracker;
import zone.moddev.mc.ironagefurniture.api.entity.EntityReleasedLavaLamp;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLightAppearance;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.BlockObjectHolder;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.lighting.FallingLampBlock;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** A falling lava vial can shatter into fire; a release marked as Creative lands intact instead. */
public class LightSourceLava extends FallingLampBlock {

	private final LightDefinition lightDefinition;

	private static final Map<World, Set<BlockPos>> WATER_LANDINGS = new WeakHashMap<>();

	public LightSourceLava(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, hardness);
		this.lightDefinition = this.createLightDefinition();
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	@Override
	protected void onStartFalling(EntityFallingBlock fallingEntity) {
		fallingEntity.shouldDropItem = false;

		if (!fallingEntity.world.isRemote) {
			BlockPos waterLanding = findWaterLanding(fallingEntity.world, new BlockPos(fallingEntity));
			if (waterLanding != null) {
				rememberWaterLanding(fallingEntity.world, waterLanding);
			}
		}
	}

	@Override
	public void onEndFalling(World worldIn, BlockPos pos) {
		if (!worldIn.isRemote) {
			Boolean preserveRelease = EntityReleasedLavaLamp.preserveCurrentLanding(worldIn, pos);
			boolean ordinaryCreativeBreak = preserveRelease == null
				&& CreativeModeBreakTracker.shouldSuppressFallingLavaBreak(worldIn, pos);
			if (shouldPreserveLanding(preserveRelease, ordinaryCreativeBreak)) {
				consumeWaterLanding(worldIn, pos);
				return;
			}

			if (consumeWaterLanding(worldIn, pos)) {
				breakIntoObsidianChunk(worldIn, pos, null, EnumFacing.NORTH);
			} else {
				breakIntoFire(worldIn, pos, null);
			}
		}
	}

	static boolean shouldPreserveLanding(Boolean releasedCreativeMode, boolean ordinaryCreativeBreak) {
		return releasedCreativeMode != null ? releasedCreativeMode.booleanValue() : ordinaryCreativeBreak;
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand) {
		BlockPos below = pos.down();
		if (worldIn.getBlockState(below).getBlock() == Blocks.ICE) {
			worldIn.setBlockState(below, Blocks.WATER.getDefaultState(), 3);
			worldIn.notifyNeighborsOfStateChange(below, Blocks.WATER);
		}
		super.updateTick(worldIn, pos, state, rand);
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side,
			float hitX, float hitY, float hitZ, int meta,
			EntityLivingBase placer, ItemStack stack) {
		if (world.getBlockState(pos).getMaterial() == Material.WATER) {
			if (!world.isRemote) {
				playWaterBreakSounds(world, pos, null);
			}

			return BlockObjectHolder.obsidian_chunk.getDefaultState()
				.withProperty(BlockHBase.FACING, placer.getHorizontalFacing());
		}

		return super.getStateForPlacement(world, pos, side, hitX, hitY, hitZ, meta, placer, stack);
	}

	@Override
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand) {
		BlockPos blockpos = pos.up();

		if (worldIn.isAirBlock(blockpos) && !worldIn.getBlockState(blockpos).isFullBlock()) {
			if (rand.nextInt(25) == 0) {
				double x = pos.getX() + 0.5D;
				double y = pos.getY() + 0.25D;
				double z = pos.getZ() + 0.5D;

				worldIn.spawnParticle(EnumParticleTypes.LAVA, x, y, z, 0.0D, 0.0D, 0.0D, new int[0]);
				worldIn.playSound(x, y, z, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS,
					0.2F + rand.nextFloat() * 0.2F, 0.9F + rand.nextFloat() * 0.15F, false);
			}

			if (rand.nextInt(200) == 0) {
				worldIn.playSound(pos.getX(), pos.getY(), pos.getZ(),
					SoundEvents.BLOCK_LAVA_AMBIENT, SoundCategory.BLOCKS,
					0.2F + rand.nextFloat() * 0.2F, 0.9F + rand.nextFloat() * 0.15F, false);
			}
		}

		super.randomDisplayTick(stateIn, worldIn, pos, rand);
	}

	@Override
	public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
		return true;
	}

	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean willHarvest) {
		if (player != null && player.capabilities.isCreativeMode) {
			world.setBlockToAir(pos);
			return true;
		}

		boolean silkTouch = player != null && hasSilkTouch(player.getHeldItemMainhand());

		if (!silkTouch) {
			if (!world.isRemote) {
				breakIntoFire(world, pos, player);
			} else {
				world.setBlockToAir(pos);
			}

			return true;
		}

		return super.removedByPlayer(state, world, pos, player, willHarvest);
	}

	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state,
			TileEntity te, ItemStack stack) {
		super.harvestBlock(worldIn, player, pos, state, te, stack);
	}

	@Override
	public List<ItemStack> getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		return Lists.newArrayList();
	}

	private boolean hasSilkTouch(ItemStack stack) {
		return stack != null && EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0;
	}

	protected void breakIntoFire(World worldIn, BlockPos pos, EntityPlayer player) {
		worldIn.playSound(player, pos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 1.0F, 1.0F);
		worldIn.setBlockState(pos, Blocks.FIRE.getDefaultState(), 3);
	}

	protected void breakIntoObsidianChunk(World worldIn, BlockPos pos, EntityPlayer player, EnumFacing facing) {
		playWaterBreakSounds(worldIn, pos, player);
		worldIn.setBlockState(pos, BlockObjectHolder.obsidian_chunk.getDefaultState()
			.withProperty(BlockHBase.FACING, facing), 3);
	}

	private void playWaterBreakSounds(World worldIn, BlockPos pos, EntityPlayer player) {
		worldIn.playSound(player, pos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 1.0F, 1.0F);
		worldIn.playSound(player, pos, SoundEvents.BLOCK_LAVA_EXTINGUISH, SoundCategory.BLOCKS,
			0.5F, 2.6F + (worldIn.rand.nextFloat() - worldIn.rand.nextFloat()) * 0.8F);
	}

	private BlockPos findWaterLanding(World world, BlockPos start) {
		BlockPos cursor = start.down();
		BlockPos lastFallThrough = start;
		boolean touchedWater = false;

		while (cursor.getY() > 0
				&& (world.isAirBlock(cursor) || BlockFalling.canFallThrough(world.getBlockState(cursor)))) {
			if (world.getBlockState(cursor).getMaterial() == Material.WATER) {
				touchedWater = true;
			}

			lastFallThrough = cursor;
			cursor = cursor.down();
		}

		return touchedWater ? lastFallThrough : null;
	}

	private static void rememberWaterLanding(World world, BlockPos pos) {
		Set<BlockPos> landings = WATER_LANDINGS.get(world);
		if (landings == null) {
			landings = new HashSet<>();
			WATER_LANDINGS.put(world, landings);
		}

		landings.add(pos.toImmutable());
	}

	private static boolean consumeWaterLanding(World world, BlockPos pos) {
		Set<BlockPos> landings = WATER_LANDINGS.get(world);
		return landings != null && landings.remove(pos);
	}

	protected Block LavaLampBlock() {
		return BlockObjectHolder.light_metal_ironage_block_floor_lava_clear;
	}

	private LightDefinition createLightDefinition() {
		return LightDefinition.builder().geometry(LightSourceGlowdust.GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "block_floor_lava"))
			.brightness(15)
			.link(Link.ITEM, () -> block(LightVariant.BLOCK_FLOOR_LAVA))
			.build();
	}

	@Override
	protected LightDefinition getLightDefinition() {
		return this.lightDefinition;
	}

	@Override
	protected LightAppearance getLightAppearance() {
		return IafLightAppearance.INSTANCE;
	}
}
