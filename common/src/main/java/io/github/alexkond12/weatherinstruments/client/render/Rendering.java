package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.alexkond12.weatherinstruments.block.InstrumentBlock;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Small helpers shared by the block entity renderers. */
final class Rendering {
    private Rendering() {
    }

    /**
     * Turns the pose so that a model built facing south (+Z), as on the concept board, faces
     * {@code facing}; rotates around the block centre.
     */
    static void faceSouthModelTo(PoseStack poseStack, Direction facing) {
        float degrees = switch (facing) {
            case EAST -> 90.0F;
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
        // rotateAround exists in every supported version (mulPose/rotate do not).
        poseStack.rotateAround(Axis.YP.rotationDegrees(degrees), 0.5F, 0.0F, 0.5F);
    }

    /** Vanilla copper block textures of the 4 copper stages (0 = unaffected .. 3 = oxidized). */
    private static final String[] COPPER_TEXTURES = {"block/copper_block", "block/exposed_copper", "block/weathered_copper", "block/oxidized_copper"};

    /** One material per copper stage, with UVs following the part coordinates shifted by {@code [ox,oy,oz]}. */
    public static PixelBox.Material[] copperMaterials(BlockEntityRendererProvider.Context context,
                                                      float ox, float oy, float oz) {
        PixelBox.Material[] materials = new PixelBox.Material[COPPER_TEXTURES.length];
        for (int i = 0; i < materials.length; i++) {
            var sprite = context.sprites().get(new SpriteId(
                    TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace(COPPER_TEXTURES[i])));
            materials[i] = PixelBox.Material.byPosition(sprite, ox, oy, oz);
        }
        return materials;
    }

    /** Copper stage of the instrument a block entity belongs to (0 for non-copper ones). */
    public static int copperStage(BlockEntity blockEntity) {
        return blockEntity.getBlockState().getBlock() instanceof InstrumentBlock instrument
                ? instrument.copperStage() : 0;
    }
}
