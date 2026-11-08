package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexkond12.weatherinstruments.block.entity.AnemometerBlockEntity;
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
 * Draws the anemometer rotor (SPEC.md 5.4): hub and three arms with cups at 0, 120 and 240 degrees,
 * turning around (8, 13.2, 8). Base and mast are a static JSON model.
 */
public class AnemometerRenderer implements BlockEntityRenderer<AnemometerBlockEntity, AnemometerRenderer.State> {
    private static final float PIVOT_X = 8.0F, PIVOT_Y = 13.2F, PIVOT_Z = 8.0F;
    private static final float ARM_STEP = (float) (Math.PI * 2 / 3);

    /** Per copper stage. */
    private final PixelBox.Material[] copper;
    private final PixelBox.Material iron;

    public static final class State extends BlockEntityRenderState {
        float angle;
        int stage;
    }

    public AnemometerRenderer(BlockEntityRendererProvider.Context context) {
        // UVs follow the part coordinates shifted into the texture (the cups reach below the pivot).
        this.copper = Rendering.copperMaterials(context, PIVOT_X, 1.0F, PIVOT_Z);
        this.iron = PixelBox.Material.byPosition(sprite(context, "block/iron_block"), PIVOT_X, 1.0F, PIVOT_Z);
    }

    private static net.minecraft.client.renderer.texture.TextureAtlasSprite sprite(BlockEntityRendererProvider.Context context, String path) {
        return context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace(path)));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AnemometerBlockEntity anemometer, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(anemometer, state, breakProgress);
        WIClientConfig config = WIClientConfig.get();
        boolean animate = config.animations
                && Vec3.atCenterOf(anemometer.getBlockPos()).distanceTo(cameraPosition) <= config.animationDistance;
        state.stage = Rendering.copperStage(anemometer);
        state.angle = anemometer.animateRotor(anemometer.getLevel(), partialTicks, System.nanoTime(), animate);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(PIVOT_X / 16.0F, PIVOT_Y / 16.0F, PIVOT_Z / 16.0F);
        int light = state.lightCoords;
        PixelBox.Material copper = this.copper[state.stage];
        for (int arm = 0; arm < 3; arm++) {
            poseStack.pushPose();
            // rotateAround exists in every supported version (mulPose/rotate do not).
            poseStack.rotateAround(Axis.YP.rotation(state.angle + arm * ARM_STEP), 0.0F, 0.0F, 0.0F);
            boolean withHub = arm == 0;
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) -> {
                if (withHub) {
                    // The hub sits on the mast, which ends at its bottom face (12.6 px).
                    PixelBox.draw(pose, buffer, copper, light, -1.0F, -0.6F, -1.0F, 1.0F, 1.4F, 1.0F);
                }
                // The spoke ends at the cup instead of going into it: inside, its side shared a plane
                // with the cup side (z = -0.2) and the two flickered.
                PixelBox.draw(pose, buffer, iron, light, 0.8F, 0.5F, -0.2F, 4.6F, 0.9F, 0.2F);    // spoke
                PixelBox.draw(pose, buffer, copper, light, 4.6F, -0.4F, -0.2F, 7.0F, 1.8F, 2.2F); // cup
            });
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
