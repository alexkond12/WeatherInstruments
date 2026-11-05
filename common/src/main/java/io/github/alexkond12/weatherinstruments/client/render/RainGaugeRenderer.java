package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexkond12.weatherinstruments.WeatherInstruments;
import io.github.alexkond12.weatherinstruments.block.RainGaugeBlock;
import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic;
import io.github.alexkond12.weatherinstruments.block.entity.RainGaugeBlockEntity;
import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Draws what is inside the rain gauge (SPEC.md 5.5): water (vanilla animated water, tinted with the
 * biome's water colour) or snow, and the red and white float on the surface. The glass, frame and
 * funnel are a static JSON model. Concept coordinates (scale on the south side).
 */
public class RainGaugeRenderer implements BlockEntityRenderer<RainGaugeBlockEntity, RainGaugeRenderer.State> {
    private static final float BOTTOM = 2.5F;
    private static final float HEIGHT = 9.3F;
    /** Highest point of the float (just under the funnel, the glass ends at 12) and its height, in pixels. */
    private static final float FLOAT_TOP = 11.9F, FLOAT_HEIGHT = 1.4F;
    /** Water is drawn see-through like vanilla water; alpha of the tint. */
    private static final int WATER_ALPHA = 0xCC;
    /** Vanilla default water colour, for levels that cannot tint (should not happen on the client). */
    private static final int DEFAULT_WATER = 0x3F76E4;

    private final PixelBox.Material water;
    private final PixelBox.Material snow;
    private final PixelBox.Material red;
    private final PixelBox.Material white;

    public static final class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        float level;
        boolean snow;
        int waterColor;
        float bob;
        float spin;
    }

    public RainGaugeRenderer(BlockEntityRendererProvider.Context context) {
        this.water = PixelBox.Material.byPosition(vanilla(context, "block/water_still"));
        this.snow = PixelBox.Material.byPosition(vanilla(context, "block/snow"));
        TextureAtlasSprite marks = context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, WeatherInstruments.id("block/marks")));
        this.red = Marks.RED.material(marks);
        this.white = Marks.WHITE.material(marks);
    }

    private static TextureAtlasSprite vanilla(BlockEntityRendererProvider.Context context, String path) {
        return context.sprites().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace(path)));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RainGaugeBlockEntity gauge, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(gauge, state, breakProgress);
        state.facing = gauge.getBlockState().hasProperty(RainGaugeBlock.FACING)
                ? gauge.getBlockState().getValue(RainGaugeBlock.FACING) : Direction.NORTH;
        WIClientConfig config = WIClientConfig.get();
        boolean animate = config.animations && Vec3.atCenterOf(gauge.getBlockPos()).distanceTo(cameraPosition) <= config.animationDistance;
        long now = System.nanoTime();
        state.level = gauge.animateLevel(now, animate) / RainGaugeLogic.MAX_LEVEL;
        state.snow = gauge.contents() == RainGaugeLogic.Contents.SNOW;
        int biomeWater = gauge.getLevel() instanceof BlockAndTintGetter tint
                ? BiomeColors.getAverageWaterColor(tint, gauge.getBlockPos()) : DEFAULT_WATER;
        state.waterColor = (WATER_ALPHA << 24) | (biomeWater & 0xFFFFFF);
        double seconds = now / 1.0e9;
        boolean floating = animate && !state.snow && gauge.waterLevel() > 0;
        state.bob = floating ? 0.15F * (float) Math.sin(seconds * 2.2) : 0.0F;
        state.spin = animate ? (float) (seconds * 0.3 % (Math.PI * 2)) : 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int light = state.lightCoords;
        float surface = BOTTOM + HEIGHT * state.level;
        poseStack.pushPose();
        Rendering.faceSouthModelTo(poseStack, state.facing);
        if (state.level > 0.0F) {
            if (state.snow) {
                collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) ->
                        PixelBox.draw(pose, buffer, snow, light, 5.8F, BOTTOM, 5.8F, 10.2F, surface, 10.2F));
            } else {
                collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) ->
                        PixelBox.draw(pose, buffer, water, light, state.waterColor, 5.8F, BOTTOM, 5.8F, 10.2F, surface, 10.2F));
            }
        }
        // The float only floats on water: an empty gauge or one with snow has none (the author's choice).
        if (state.level <= 0.0F || state.snow) {
            poseStack.popPose();
            return;
        }
        // It sits half in the water. Near the top it rests against the funnel: the glass ends at
        // 12 px, the float is 1.4 px tall.
        float floatY = Math.min(surface - 0.5F + state.bob, FLOAT_TOP - FLOAT_HEIGHT);
        poseStack.translate(8.0F / 16.0F, floatY / 16.0F, 8.0F / 16.0F);
        // rotateAround exists in every supported version (mulPose/rotate do not).
        poseStack.rotateAround(Axis.YP.rotation(state.spin), 0.0F, 0.0F, 0.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) -> {
            PixelBox.draw(pose, buffer, red, light, -0.6F, 0.0F, -0.6F, 0.6F, 0.8F, 0.6F);
            PixelBox.draw(pose, buffer, white, light, -0.6F, 0.8F, -0.6F, 0.6F, 1.4F, 0.6F);
        });
        poseStack.popPose();
    }
}
