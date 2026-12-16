package zone.moddev.mc.ironagefurniture.client.render;

import zone.moddev.mc.ironagefurniture.api.MineralogyCompat;
import zone.moddev.mc.ironagefurniture.api.surface.FurnitureSurfaceDisplay;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightEffectPosition;
import zone.moddev.mc.skysfurniturecore.client.particle.FlameParticle;
import zone.moddev.mc.skysfurniturecore.client.particle.SurfaceEffectRegistry;
import zone.moddev.mc.skysfurniturecore.client.particle.SurfaceEffectRegistry.Context;
import zone.moddev.mc.skysfurniturecore.client.particle.SurfaceEffectRegistry.Location;

import net.minecraft.block.Block;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Particle and sound callbacks for IAF lights displayed on furniture.
 * Free-standing displays use item-local effect positions; built-in table and wall-shelf models use positions relative to the host block.
 */
@SideOnly(Side.CLIENT)
public final class FurnitureSurfaceEffects {

	private static final LightEffectPosition CANDLE_WICK = LightEffectPosition.builder().xPixels(-1.5).heightPixels(6.7).zPixels(-1.5).build();
	private static final LightEffectPosition LAVA_SURFACE = LightEffectPosition.builder().xPixels(0).heightPixels(4).zPixels(0).build();
	private static final LightEffectPosition TABLE_WICK = LightEffectPosition.builder().xPixels(0).heightPixels(15.7).zPixels(.5).build();
	private static final LightEffectPosition SHELF_WICK = LightEffectPosition.builder().xPixels(0).heightPixels(19.7).zPixels(.5).build();

	private FurnitureSurfaceEffects() {
	}

	public static void register(Item item, FurnitureSurfaceDisplay display) {
		if (display == FurnitureSurfaceDisplay.CANDLE)
			SurfaceEffectRegistry.register(item, (stack, context) -> candle(context));
		if (display == FurnitureSurfaceDisplay.LAVA_LAMP)
			SurfaceEffectRegistry.register(item, (stack, context) -> lava(context));
	}

	public static void registerRockSalt() {
		Block lamp = MineralogyCompat.getRockSaltLampBlock();
		if (lamp != null) {
			SurfaceEffectRegistry.register(Item.getItemFromBlock(lamp), (stack, context) -> {
				if (isEmbedded(context) && context.random.nextInt(3) == 0) {
					Vec3d point = context.at(embeddedPoint(context));
					context.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, point.xCoord, point.yCoord, point.zCoord, 0, 0, 0);
				}
			});
		}
	}

	private static boolean isEmbedded(Context context) {
		return context.location == Location.INSET_TABLE || context.location == Location.INSET_WALL_SHELF;
	}

	private static LightEffectPosition embeddedPoint(Context context) {
		return context.location == Location.INSET_TABLE ? TABLE_WICK : SHELF_WICK;
	}

	private static void candle(Context context) {
		Vec3d point = context.at(isEmbedded(context) ? embeddedPoint(context) : CANDLE_WICK);
		if (context.random.nextInt(3) == 0) {
			context.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, point.xCoord, point.yCoord + .04D, point.zCoord, 0, 0, 0);
		}
		FlameParticle.spawn(context.world, point.xCoord, point.yCoord, point.zCoord, .45F);
	}

	private static void lava(Context context) {
		if (isEmbedded(context))
			return;
		Vec3d point = context.at(LAVA_SURFACE);
		if (context.random.nextInt(25) == 0) {
			context.world.spawnParticle(EnumParticleTypes.LAVA, point.xCoord, point.yCoord, point.zCoord, 0, 0, 0);
			context.world.playSound(point.xCoord, point.yCoord, point.zCoord, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS, .2F + context.random.nextFloat() * .2F,
					.9F + context.random.nextFloat() * .15F, false);
		}
		if (context.random.nextInt(200) == 0) {
			context.world.playSound(point.xCoord, point.yCoord, point.zCoord, SoundEvents.BLOCK_LAVA_AMBIENT, SoundCategory.BLOCKS, .2F + context.random.nextFloat() * .2F,
					.9F + context.random.nextFloat() * .15F, false);
		}
	}
}
