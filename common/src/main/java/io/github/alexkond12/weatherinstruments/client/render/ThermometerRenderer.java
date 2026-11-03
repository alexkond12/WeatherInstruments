package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.WallInstrumentBlock;
import io.github.alexkond12.weatherinstruments.block.entity.ThermometerBlockEntity;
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
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the red column of the thermometer (SPEC.md 5.6); the rest is a static JSON model.
 * Concept coordinates: facing south, back on z = 0.
 */
public class ThermometerRenderer implements BlockEntityRenderer<ThermometerBlockEntity, ThermometerRenderer.State> {
    private static final float BOTTOM = 4.0F;
    private static final float RANGE = 9.3F;

    private final PixelBox.Material red;

    public static final class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        float temperature;
    }

    public ThermometerRenderer(BlockEntityRendererProvider.Context context) {
        this.red = Marks.RED.material(context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, WeatherInstruments.id("block/marks"))));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ThermometerBlockEntity thermometer, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(thermometer, state, breakProgress);
        state.facing = thermometer.getBlockState().hasProperty(WallInstrumentBlock.FACING)
                ? thermometer.getBlockState().getValue(WallInstrumentBlock.FACING) : Direction.NORTH;
        WIClientConfig config = WIClientConfig.get();
        boolean animate = config.animations
                && Vec3.atCenterOf(thermometer.getBlockPos()).distanceTo(cameraPosition) <= config.animationDistance;
        state.temperature = thermometer.animateColumn(thermometer.getLevel(), System.nanoTime(), animate);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        Rendering.faceSouthModelTo(poseStack, state.facing);
        int light = state.lightCoords;
        float top = BOTTOM + RANGE * Math.max(0.0F, Math.min(1.0F, state.temperature));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) ->
                PixelBox.draw(pose, buffer, red, light, 7.7F, BOTTOM, 1.15F, 8.3F, top, 1.6F));
        poseStack.popPose();
    }
}
