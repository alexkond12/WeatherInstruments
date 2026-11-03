package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.entity.StormGlassBlockEntity;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the inside of the storm glass (SPEC.md 5.2): the cloudy liquid and the crystals (settled
 * ones, floating specks, branching ferns). Base, glass, lid and knob are a static JSON model.
 *
 * <p>Geometry is submitted per part: the collector calls the drawing code later, with the pose that
 * was current when the part was submitted.</p>
 */
public class StormGlassRenderer implements BlockEntityRenderer<StormGlassBlockEntity, StormGlassRenderer.State> {
    /** Light blue liquid #E4F3F7; the alpha comes from the animation. */
    private static final int LIQUID_RGB = 0xE4F3F7;
    private static final float BOTTOM = 2.05F, LID = 13.9F;

    private final PixelBox.Material crystal;
    private final PixelBox.Material liquid;

    public static final class State extends BlockEntityRenderState {
        StormGlassAnimation animation;
    }

    public StormGlassRenderer(BlockEntityRendererProvider.Context context) {
        var crystals = context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, WeatherInstruments.id("block/crystal")));
        this.crystal = PixelBox.Material.byPosition(crystals);
        // One white texel, tinted with the liquid colour.
        this.liquid = PixelBox.Material.region(crystals, 0, 0, 1, 1);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(StormGlassBlockEntity glass, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(glass, state, breakProgress);
        WIClientConfig config = WIClientConfig.get();
        boolean animate = config.animations && Vec3.atCenterOf(glass.getBlockPos()).distanceTo(cameraPosition) <= config.animationDistance;
        StormGlassAnimation animation = glass.animation();
        animation.update(glass.shown(), System.nanoTime(), animate, config.stormGlass.particleMultiplier);
        state.animation = animation;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        StormGlassAnimation a = state.animation;
        int light = state.lightCoords;
        RenderType solid = RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS);
        for (int i = 0; i < StormGlassAnimation.SETTLED; i++) {
            float k = a.settledScale[i];
            if (k < 0.01F) {
                continue;
            }
            float s = a.settledSize[i] / 2 * k, h = a.settledHeight[i] * k;
            poseStack.pushPose();
            at(poseStack, a.settledX[i], BOTTOM, a.settledZ[i], a.settledRot[i]);
            collector.submitCustomGeometry(poseStack, solid, (pose, buffer) -> PixelBox.draw(pose, buffer, crystal, light, -s, 0, -s, s, h, s));
            poseStack.popPose();
        }
        for (int i = 0; i < StormGlassAnimation.SPECKS; i++) {
            float k = a.speckScale[i];
            if (k < 0.01F) {
                continue;
            }
            float s = a.speckSize[i] / 2 * k;
            poseStack.pushPose();
            at(poseStack, a.speckX[i], a.speckY[i], a.speckZ[i], a.speckRot[i]);
            collector.submitCustomGeometry(poseStack, solid, (pose, buffer) -> PixelBox.draw(pose, buffer, crystal, light, -s, -s, -s, s, s, s));
            poseStack.popPose();
        }
        for (int i = 0; i < StormGlassAnimation.FERN_COUNT; i++) {
            submitFern(poseStack, collector, solid, a, i, light);
        }
        int alpha = Math.round(Math.max(0.0F, Math.min(1.0F, a.liquidOpacity)) * 255);
        int liquidColor = (alpha << 24) | LIQUID_RGB;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) ->
                PixelBox.draw(pose, buffer, liquid, light, liquidColor, 5.2F, 2.2F, 5.2F, 10.8F, 13.8F, 10.8F));
    }

    /** One branching fern: segments of 1.15 px getting thinner, side branches on every second one. */
    private void submitFern(PoseStack poseStack, SubmitNodeCollector collector, RenderType type, StormGlassAnimation a, int i, int light) {
        float growth = a.fernGrowth[i];
        if (growth < 0.01F) {
            return;
        }
        boolean up = i < StormGlassAnimation.UP_FERNS;
        poseStack.pushPose();
        at(poseStack, a.fernX[i], up ? BOTTOM : LID, a.fernZ[i], 0);
        if (!up) {
            // Hanging from the lid. rotateAround exists in every supported version (mulPose/rotate do not).
            poseStack.rotateAround(Axis.XP.rotation((float) Math.PI), 0, 0, 0);
        }
        poseStack.rotateAround(Axis.YP.rotation(a.fernRot[i]), 0, 0, 0);
        float widthScale = Math.min(1.0F, 0.3F + growth);
        int segments = a.fernSegments[i];
        collector.submitCustomGeometry(poseStack, type, (pose, buffer) -> {
            for (int k = 0; k < segments; k++) {
                float w = (0.62F - 0.07F * k) / 2 * widthScale;
                float y0 = k * StormGlassAnimation.SEGMENT * growth, y1 = (k + 1) * StormGlassAnimation.SEGMENT * growth;
                PixelBox.draw(pose, buffer, crystal, light, -w, y0, -w, w, y1, w);
                if (k % 2 == 1) {
                    float branch = (1.0F - 0.08F * k) * widthScale;
                    float yb0 = (k * StormGlassAnimation.SEGMENT + 0.45F) * growth, yb1 = yb0 + 0.3F * growth;
                    float half = 0.15F * widthScale;
                    PixelBox.draw(pose, buffer, crystal, light, w, yb0, -half, w + branch, yb1, half);
                    PixelBox.draw(pose, buffer, crystal, light, -w - branch, yb0, -half, -w, yb1, half);
                }
            }
        });
        poseStack.popPose();
    }

    /** Moves to a point given in block pixels and turns around Y. */
    private static void at(PoseStack poseStack, float x, float y, float z, float yRot) {
        poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        if (yRot != 0) {
            poseStack.rotateAround(Axis.YP.rotation(yRot), 0, 0, 0);
        }
    }
}
