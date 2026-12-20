package zone.moddev.mc.ironagefurniture.client.renderer;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import zone.moddev.mc.ironagefurniture.api.entity.Entities;
import zone.moddev.mc.ironagefurniture.api.entity.Seat;
import zone.moddev.mc.ironagefurniture.api.entity.ThrownLavaLamp;
import zone.moddev.mc.ironagefurniture.api.entity.FallingShieldChair;
import zone.moddev.mc.ironagefurniture.api.entity.ReleasedLavaLamp;
import zone.moddev.mc.ironagefurniture.api.tile.CandleSconceBlockEntity;
import zone.moddev.mc.ironagefurniture.api.tile.MetalSconceBlockEntity;
import zone.moddev.mc.ironagefurniture.api.tile.ShieldChairBlockEntity;
import zone.moddev.mc.ironagefurniture.init.PhaseFourLighting;
import zone.moddev.mc.ironagefurniture.init.PhaseFourBlockEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.registries.RegisterEvent;
public class ClientHandler {
    public static void onRegisterRenderers(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            helper.register(Entities.SEAT.getId(), (EntityRendererProvider<Seat>) SeatRenderer::new);
            helper.register(Entities.THROWN_LAVA_LAMP.getId(), (EntityRendererProvider<ThrownLavaLamp>) ThrownItemRenderer::new);
            helper.register(Entities.FALLING_SHIELD_CHAIR.getId(), (EntityRendererProvider<FallingShieldChair>) FallingShieldChairRenderer::new);
            helper.register(Entities.RELEASED_LAVA_LAMP.getId(), (EntityRendererProvider<ReleasedLavaLamp>) ReleasedLavaLampRenderer::new);
        });
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
            helper.register(PhaseFourLighting.CANDLE_STORAGE.getId(), (BlockEntityRendererProvider<CandleSconceBlockEntity, CandleSconceRenderer.State>) CandleSconceRenderer::new);
            helper.register(PhaseFourLighting.METAL_FRAME.getId(), (BlockEntityRendererProvider<MetalSconceBlockEntity, MetalSconceRenderer.State>) MetalSconceRenderer::new);
            helper.register(PhaseFourBlockEntities.SHIELD_CHAIR.getId(), (BlockEntityRendererProvider<ShieldChairBlockEntity, ShieldChairRenderer.State>) ShieldChairRenderer::new);
        });
    }
}
