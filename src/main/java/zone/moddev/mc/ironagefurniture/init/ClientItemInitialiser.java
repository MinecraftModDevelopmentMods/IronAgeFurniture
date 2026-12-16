package zone.moddev.mc.ironagefurniture.init;

import java.util.List;

import zone.moddev.mc.skysfurniturecore.api.block.ProduceFurnitureBlock;
import zone.moddev.mc.ironagefurniture.api.Blocks.ShieldChair;
import zone.moddev.mc.ironagefurniture.api.Items.ItemBlockGlassVase;
import zone.moddev.mc.ironagefurniture.api.Items.ItemBlockMetalVariant;
import zone.moddev.mc.ironagefurniture.api.ShieldChairItemData;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockPaddedBench;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockProduceFurniture;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockUpholsteredFurniture;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Associates registered furniture items with inventory models, including metal and upholstery variants. */
@SideOnly(Side.CLIENT)
public final class ClientItemInitialiser {

	private ClientItemInitialiser() {
		throw new IllegalAccessError("This class cannot be instantiated");
	}

	public static void registerItemRenders() {
		ItemModelMesher mesher = Minecraft.getMinecraft().getRenderItem().getItemModelMesher();

		for (String name : Ironagefurniture.ItemRegistry.keySet()) {
			Item item = Ironagefurniture.ItemRegistry.get(name);

			if (item instanceof ItemBlockGlassVase) {
				continue;
			}

			if (item instanceof ItemBlockPaddedBench) {
				// A generic model here would override the colour-specific models installed by PaddedBenchModelLoader.
				continue;
			}

			if (item instanceof ItemBlockUpholsteredFurniture) {
				for (UpholsteryColour colour : UpholsteryColour.values()) {
					mesher.register(item,
						colour.getItemMetadata(), model("upholstered/" + colour.getSerializedName() + "/" + name));
				}
				continue;
			}

			if (item instanceof ItemBlockMetalVariant) {
				ItemBlockMetalVariant metal = (ItemBlockMetalVariant)item;

				for (int i = 0; i < metal.getVariantCount(); i++) {
					int meta = metal.getVariantMeta(i);
					mesher.register(item, meta, model(metal.getModelName(meta)));
				}
				continue;
			}

			if (item instanceof ItemBlockProduceFurniture) {
				mesher.register(item, produceMesh(name));
				continue;
			}

			if (isShieldChair(item)) {
				mesher.register(item, shieldMesh(name));
				continue;
			}

			mesher.register(item, 0, model(name));
		}
	}

	public static void registerVariantItemModels() {
		for (String name : Ironagefurniture.ItemRegistry.keySet()) {
			Item item = Ironagefurniture.ItemRegistry.get(name);

			if (item instanceof ItemBlockGlassVase) {
				ItemBlockGlassVase vase = (ItemBlockGlassVase)item;

				for (int meta = 0; meta < vase.getVariantCount(); meta++) {
					ModelLoader.setCustomModelResourceLocation(item, meta, model(vase.getModelName(meta)));
				}
			} else if (item instanceof ItemBlockMetalVariant) {
				ItemBlockMetalVariant metal = (ItemBlockMetalVariant)item;

				for (int i = 0; i < metal.getVariantCount(); i++) {
					int meta = metal.getVariantMeta(i);
					ModelLoader.setCustomModelResourceLocation(item, meta, model(metal.getModelName(meta)));
				}
			} else if (item instanceof ItemBlockProduceFurniture) {
				ModelLoader.setCustomStateMapper(((ItemBlockProduceFurniture)item).getBlock(),
					new StateMap.Builder().ignore(BlockHorizontal.FACING, ProduceFurnitureBlock.SECOND).build());
				ResourceLocation[] models = WoodVariantHelper.getEnabledWoodSuffixes().stream()
					.map(wood -> new ResourceLocation(Ironagefurniture.MODID, name + "_" + wood))
					.toArray(ResourceLocation[]::new);
				ModelBakery.registerItemVariants(item, models);
				ModelLoader.setCustomMeshDefinition(item, produceMesh(name));
			} else if (isShieldChair(item)) {
				ModelBakery.registerItemVariants(item,
					new ResourceLocation(Ironagefurniture.MODID, name),
					new ResourceLocation(Ironagefurniture.MODID, "shield_chair_filled/" + name));
				ModelLoader.setCustomMeshDefinition(item, shieldMesh(name));
			}
		}
	}

	private static boolean isShieldChair(Item item) {
		return item instanceof ItemBlock && ((ItemBlock)item).getBlock() instanceof ShieldChair;
	}

	private static ItemMeshDefinition produceMesh(String name) {
		List<String> woods = WoodVariantHelper.getEnabledWoodSuffixes();
		return stack -> {
			String wood = ItemBlockProduceFurniture.wood(stack);
			return model(name + "_" + (woods.contains(wood) ? wood : "oak"));
		};
	}

	private static ItemMeshDefinition shieldMesh(final String name) {
		final ModelResourceLocation frame = model(name);
		final ModelResourceLocation filled = model("shield_chair_filled/" + name);

		return new ItemMeshDefinition() {
			@Override
			public ModelResourceLocation getModelLocation(ItemStack stack) {
				return ShieldChairItemData.isEmptyFrame(stack) ? frame : filled;
			}
		};
	}

	private static ModelResourceLocation model(String name) {
		return new ModelResourceLocation(Ironagefurniture.MODID + ":" + name, "inventory");
	}
}
