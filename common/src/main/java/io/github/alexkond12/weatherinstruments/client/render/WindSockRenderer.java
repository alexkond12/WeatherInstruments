package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.entity.WindSockBlockEntity;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the wind sock sleeve (SPEC.md 5.7): a ring and four striped segments, each hanging from the
 * previous one, turned around (8, 14, 8) to point downwind. The sleeve reaches about 11 pixels past
 * the block, so it is rendered even when its block is just off screen (like the beacon beam).
 */
public class WindSockRenderer implements BlockEntityRenderer<WindSockBlockEntity, WindSockRenderer.State> {
    private static final float PIVOT_X = 8.0F, PIVOT_Y = 14.0F, PIVOT_Z = 8.0F;
    private static final float[] SIZES = {3.0F, 2.6F, 2.2F, 1.8F};
    private static final float LENGTH = 2.5F;
    private static final float FIRST_OFFSET = 0.9F;

    private final PixelBox.Material iron;
    private final PixelBox.Material orange;
    private final PixelBox.Material white;

    public static final class State extends BlockEntityRenderState {
        float yaw;
        final float[] rotZ = new float[WindSockBlockEntity.SEGMENTS];
        final float[] rotY = new float[WindSockBlockEntity.SEGMENTS];
    }

    public WindSockRenderer(BlockEntityRendererProvider.Context context) {
        TextureAtlasSprite marks = context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, WeatherInstruments.id("block/marks")));
        TextureAtlasSprite ironSprite = context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/iron_block")));
        this.iron = PixelBox.Material.byPosition(ironSprite, PIVOT_X, 2.0F, PIVOT_Z);
        this.orange = Marks.CLOTH_ORANGE.material(marks);
        this.white = Marks.CLOTH_WHITE.material(marks);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public void extractRenderState(WindSockBlockEntity sock, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(sock, state, breakProgress);
        WIClientConfig config = WIClientConfig.get();
        boolean animate = config.animations && Vec3.atCenterOf(sock.getBlockPos()).distanceTo(cameraPosition) <= config.animationDistance;
        state.yaw = sock.animate(sock.getLevel(), partialTicks, System.nanoTime(), animate);
        for (int i = 0; i < WindSockBlockEntity.SEGMENTS; i++) {
            state.rotZ[i] = sock.segmentRotZ(i);
            state.rotY[i] = sock.segmentRotY(i);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;
        poseStack.pushPose();
        poseStack.translate(PIVOT_X / 16.0F, PIVOT_Y / 16.0F, PIVOT_Z / 16.0F);
        // rotateAround exists in every supported version (mulPose/rotate do not).
        poseStack.rotateAround(Axis.YP.rotation(state.yaw), 0.0F, 0.0F, 0.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) ->
                PixelBox.draw(pose, buffer, iron, light, 0.4F, -1.6F, -1.6F, 0.9F, 1.6F, 1.6F)); // ring
        for (int i = 0; i < WindSockBlockEntity.SEGMENTS; i++) {
            // Each segment hangs from the start of the previous one.
            poseStack.translate((i == 0 ? FIRST_OFFSET : LENGTH) / 16.0F, 0.0F, 0.0F);
            // Same order as the concept board (Euler XYZ): the Z tilt applies first, then the Y swing.
            poseStack.rotateAround(Axis.YP.rotation(state.rotY[i]), 0.0F, 0.0F, 0.0F);
            poseStack.rotateAround(Axis.ZP.rotation(state.rotZ[i]), 0.0F, 0.0F, 0.0F);
            float half = SIZES[i] / 2.0F;
            PixelBox.Material stripe = i % 2 == 0 ? orange : white;
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) ->
                    PixelBox.draw(pose, buffer, stripe, light, 0.0F, -half, -half, LENGTH, half, half));
        }
        poseStack.popPose();
    }
}
