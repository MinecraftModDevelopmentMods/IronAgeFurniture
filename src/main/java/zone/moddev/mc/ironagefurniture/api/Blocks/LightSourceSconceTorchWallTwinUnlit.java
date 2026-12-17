package zone.moddev.mc.ironagefurniture.api.Blocks;

import static zone.moddev.mc.ironagefurniture.api.lighting.IafLighting.block;

import zone.moddev.mc.ironagefurniture.api.lighting.IafLightAppearance;
import zone.moddev.mc.ironagefurniture.api.lighting.IafLighting;
import zone.moddev.mc.ironagefurniture.api.lighting.LightVariant;
import zone.moddev.mc.ironagefurniture.Ironagefurniture;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightAppearance;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition;
import zone.moddev.mc.skysfurniturecore.api.lighting.LightDefinition.Link;
import zone.moddev.mc.skysfurniturecore.api.lighting.WallGroupedLightMountBlock;

import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;

/**
 * Wall-mounted holder for two extinguished torches.
 * Ignition selects the lit twin-torch block; it does not insert another torch.
 */
public class LightSourceSconceTorchWallTwinUnlit extends WallGroupedLightMountBlock {

	private final LightDefinition lightDefinition;

	public LightSourceSconceTorchWallTwinUnlit(Material materialIn, String name, float resistance, float hardness) {
		super(materialIn, name, resistance, Math.max(4.0F, hardness));
		this.setSoundType(SoundType.METAL);
		this.setHarvestLevel("pickaxe", 1);
		this.lightDefinition = this.createLightDefinition();
		this.setLightLevel(this.lightDefinition.getBrightness() / 15F);
		this.setCreativeTab(Ironagefurniture.ironagefurnitureTab);
	}

	private LightDefinition createLightDefinition() {
		return LightDefinition.builder().geometry(LightSourceSconceTorchWallTwin.GEOMETRY)
			.effectKey(new ResourceLocation("ironagefurniture", "sconce_wall_torch_twin_unlit"))
			.brightness(0)
			.contentCount(2)
			.capacity(2)
			.link(Link.ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.HOLDER_ITEM, () -> block(LightVariant.SCONCE_FLOOR_EMPTY))
			.link(Link.EMPTY, () -> block(LightVariant.SCONCE_WALL_EMPTY))
			.link(Link.CONTENT, () -> Blocks.TORCH)
			.link(Link.WALL, () -> block(LightVariant.SCONCE_WALL_TORCH_TWIN_UNLIT))
			.link(Link.LIT, () -> block(LightVariant.SCONCE_WALL_TORCH_TWIN))
			.link(Link.UNLIT, () -> block(LightVariant.SCONCE_WALL_TORCH_TWIN_UNLIT))
			.link(Link.EXTRA, () -> block(LightVariant.SCONCE_WALL_TORCH_TWIN_UNLIT))
			.holderItems(IafLighting::isHolder)
			.sourceItems(IafLighting::isLightSource)
			.useItem(stack -> IafLighting.isFlameIgniter(stack)
				|| LightDefinition.matches(stack, Blocks.REDSTONE_TORCH), Link.LIT)
			.useTool(stack -> stack.getItem() == Items.FLINT_AND_STEEL, Link.LIT, 1)
			.poweredTransition(Link.LIT, 2)
			.useItem(stack -> stack.getItem() == Items.WATER_BUCKET, Link.UNLIT)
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
