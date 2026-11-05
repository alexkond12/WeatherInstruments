package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.BarometerBlock;
import io.github.alexkond12.weatherinstruments.block.BarometerLogic;
import io.github.alexkond12.weatherinstruments.block.entity.BarometerBlockEntity;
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
 * Draws the barometer needle (SPEC.md 5.1); the rest of the barometer is a static JSON model.
 * Coordinates are those of the concept board: the model faces south (+Z) with its back on z = 0,
 * and the pose is turned to the block's facing first.
 */
public class BarometerRenderer implements BlockEntityRenderer<BarometerBlockEntity, BarometerRenderer.State> {
    /** Rotation point of the needle, in pixels. */
    private static final float PIVOT_X = 8.0F, PIVOT_Y = 8.0F, PIVOT_Z = 2.45F;
    private static final float TREMBLE_DEGREES = 1.5F;
    private static final float TREMBLE_HZ = 6.0F;

    private final PixelBox.Material dark;
    private final PixelBox.Material red;

    public static final class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        float needleDegrees;
    }

    public BarometerRenderer(BlockEntityRendererProvider.Context context) {
        var marks = context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, WeatherInstruments.id("block/marks")));
        this.dark = Marks.DARK.material(marks);
        this.red = Marks.RED.material(marks);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BarometerBlockEntity barometer, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(barometer, state, breakProgress);
        state.facing = barometer.getBlockState().hasProperty(BarometerBlock.FACING)
                ? barometer.getBlockState().getValue(BarometerBlock.FACING) : Direction.NORTH;

        WIClientConfig config = WIClientConfig.get();
        double distance = Vec3.atCenterOf(barometer.getBlockPos()).distanceTo(cameraPosition);
        boolean animate = config.animations && distance <= config.animationDistance;
        BarometerLogic.Reading reading = barometer.reading();
        long now = System.nanoTime();
        float angle = barometer.animateNeedle(BarometerLogic.needleAngle(reading), now, animate);
        if (animate && BarometerLogic.trembles(reading)) {
            angle += TREMBLE_DEGREES * (float) Math.sin(now / 1.0e9 * TREMBLE_HZ * Math.PI * 2);
        }
        state.needleDegrees = angle;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        Rendering.faceSouthModelTo(poseStack, state.facing);
        poseStack.translate(PIVOT_X / 16.0F, PIVOT_Y / 16.0F, PIVOT_Z / 16.0F);
        // rotateAround exists in every supported version (mulPose/rotate do not).
        poseStack.rotateAround(Axis.ZP.rotationDegrees(state.needleDegrees), 0.0F, 0.0F, 0.0F);
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) -> {
            // The dark part stops where the red tip starts: overlapping, their sides would share a
            // plane and flicker (the concept lets them overlap from 2 to 3).
            PixelBox.draw(pose, buffer, dark, light, -0.5F, -1.5F, 0.0F, 0.5F, 2.0F, 0.5F);
            PixelBox.draw(pose, buffer, red, light, -0.5F, 2.0F, 0.05F, 0.5F, 4.0F, 0.55F);
        });
        poseStack.popPose();
    }
}
