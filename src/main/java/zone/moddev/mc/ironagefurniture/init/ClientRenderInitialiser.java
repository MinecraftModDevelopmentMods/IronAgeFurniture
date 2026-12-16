package zone.moddev.mc.ironagefurniture.init;

import zone.moddev.mc.ironagefurniture.api.Blocks.GlassVaseBlock;
import zone.moddev.mc.ironagefurniture.api.entity.EntityReleasedLavaLamp;
import zone.moddev.mc.ironagefurniture.api.entity.EntityThrownLavaLamp;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityShieldChair;
import zone.moddev.mc.ironagefurniture.api.tile.TileEntityVanillaFoodDisplay;
import zone.moddev.mc.ironagefurniture.BlockObjectHolder;
import zone.moddev.mc.ironagefurniture.client.render.FurnitureSurfaceDisplayRenderer;
import zone.moddev.mc.ironagefurniture.client.render.IafLightEffects;
import zone.moddev.mc.ironagefurniture.client.render.TileEntityShieldChairRenderer;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.client.render.GlassVaseRenderer;
import zone.moddev.mc.skysfurniturecore.client.render.SurfaceFurnitureRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderFallingBlock;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.item.Item;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Registers entity, tile-entity and surface renderers during client setup. */
@SideOnly(Side.CLIENT)
public final class ClientRenderInitialiser {

	private ClientRenderInitialiser() {
		throw new IllegalAccessError("This class cannot be instantiated");
	}

	public static void registerShieldChairRenderer() {
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShieldChair.class,
			new TileEntityShieldChairRenderer());
	}

	public static void registerSurfaceFurnitureRenderers() {
		IafLightEffects.register();
		GlassVaseRenderer.register(Ironagefurniture.ItemRegistry.get("ornament_glass_vase"), GlassVaseBlock.DESIGN);
		FurnitureSurfaceDisplayRenderer.register(
			new ModelResourceLocation("skysfurniturecore:shelving_media/furniture/tallow", "inventory"));
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityVanillaFoodDisplay.class,
			new SurfaceFurnitureRenderer<TileEntityVanillaFoodDisplay>(0.0D));
	}

	public static void registerEntityRenderers() {
		if (BlockObjectHolder.light_metal_ironage_block_floor_lava_clear == null) {
			return;
		}
		RenderingRegistry.registerEntityRenderingHandler(EntityReleasedLavaLamp.class,
			new IRenderFactory<EntityReleasedLavaLamp>() {
				@Override
				public Render<? super EntityReleasedLavaLamp> createRenderFor(RenderManager manager) {
					return new RenderFallingBlock(manager);
				}
			});

		RenderingRegistry.registerEntityRenderingHandler(EntityThrownLavaLamp.class,
				new IRenderFactory<EntityThrownLavaLamp>() {
					@Override
					public Render<? super EntityThrownLavaLamp> createRenderFor(RenderManager manager) {
						return new RenderSnowball<>(manager,
								Item.getItemFromBlock(
										BlockObjectHolder.light_metal_ironage_block_floor_lava_clear),
								Minecraft.getMinecraft().getRenderItem());
					}
				});
	}
}
