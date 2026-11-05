package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexkond12.weatherinstruments.block.entity.WeatherVaneBlockEntity;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the weather vane arrow (SPEC.md 5.3); base, pole and compass cross are a static JSON model.
 * The arrow turns around (8, 15.5, 8); at angle 0 its head points east (+X).
 */
public class WeatherVaneRenderer implements BlockEntityRenderer<WeatherVaneBlockEntity, WeatherVaneRenderer.State> {
    private static final float PIVOT_X = 8.0F, PIVOT_Y = 15.5F, PIVOT_Z = 8.0F;

    private final PixelBox.Material copper;

    public static final class State extends BlockEntityRenderState {
        float angle;
    }

    public WeatherVaneRenderer(BlockEntityRendererProvider.Context context) {
        var sprite = context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/copper_block")));
        // UVs follow the block coordinates of the parts (pivot + local position), like a JSON element.
        this.copper = PixelBox.Material.byPosition(sprite, PIVOT_X, PIVOT_Y - 8.0F, PIVOT_Z);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(WeatherVaneBlockEntity vane, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(vane, state, breakProgress);
        WIClientConfig config = WIClientConfig.get();
        boolean animate = config.animations && Vec3.atCenterOf(vane.getBlockPos()).distanceTo(cameraPosition) <= config.animationDistance;
        state.angle = vane.animateArrow(vane.getLevel(), partialTicks, System.nanoTime(), animate);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(PIVOT_X / 16.0F, PIVOT_Y / 16.0F, PIVOT_Z / 16.0F);
        // rotateAround exists in every supported version (mulPose/rotate do not).
        poseStack.rotateAround(Axis.YP.rotation(state.angle), 0.0F, 0.0F, 0.0F);
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) -> {
            // Hub sitting on the pole (top at 15 px), so the arrow does not hover above it.
            PixelBox.draw(pose, buffer, copper, light, -0.75F, -0.75F, -0.75F, 0.75F, 0.5F, 0.75F);
            PixelBox.draw(pose, buffer, copper, light, -6.0F, -0.25F, -0.25F, 5.0F, 0.25F, 0.25F);  // shaft
            PixelBox.draw(pose, buffer, copper, light, 5.0F, -0.5F, -1.5F, 6.0F, 0.5F, 1.5F);      // head
            PixelBox.draw(pose, buffer, copper, light, 6.0F, -0.5F, -1.0F, 7.0F, 0.5F, 1.0F);
            PixelBox.draw(pose, buffer, copper, light, 7.0F, -0.5F, -0.5F, 8.0F, 0.5F, 0.5F);
            PixelBox.draw(pose, buffer, copper, light, -6.5F, -1.8F, -0.15F, -3.0F, 1.8F, 0.15F);  // tail fin
        });
        poseStack.popPose();
    }
}
