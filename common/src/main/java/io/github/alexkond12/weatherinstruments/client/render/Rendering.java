package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;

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
}
