package io.github.alexkond12.weatherinstruments.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Draws axis-aligned boxes given in block pixels (0..16), like the elements of a JSON block model
 * (SPEC.md 7.4). Every animated part is built from these boxes with rotations in the {@link PoseStack},
 * so animated and static parts use the same textures.
 *
 * <p>Texture coordinates either follow the box coordinates (like a JSON element without explicit UV)
 * or map every face onto one fixed region of the sprite (for the colour swatches of {@code marks.png}).</p>
 */
public final class PixelBox {
    private static final float PX = 1.0F / 16.0F;
    private static final int WHITE = 0xFFFFFFFF;

    /**
     * A sprite plus, optionally, a fixed texel region {@code [u0,v0]..[u1,v1]} (pixels of the 16x16 texture).
     * Without a region the UVs follow the box coordinates, shifted by {@code [ox,oy,oz]}: parts drawn
     * relative to a rotation point pass that point, so their UVs follow their block coordinates.
     */
    public record Material(TextureAtlasSprite sprite, boolean fixedRegion, float u0, float v0, float u1, float v1,
                           float ox, float oy, float oz) {
        public static Material byPosition(TextureAtlasSprite sprite) {
            return byPosition(sprite, 0, 0, 0);
        }

        public static Material byPosition(TextureAtlasSprite sprite, float ox, float oy, float oz) {
            return new Material(sprite, false, 0, 0, 0, 0, ox, oy, oz);
        }

        public static Material region(TextureAtlasSprite sprite, float u0, float v0, float u1, float v1) {
            return new Material(sprite, true, u0, v0, u1, v1, 0, 0, 0);
        }
    }

    private PixelBox() {
    }

    /** Draws the box {@code [x0,y0,z0]..[x1,y1,z1]} (pixels, relative to the current pose). */
    public static void draw(PoseStack.Pose pose, VertexConsumer buffer, Material material, int light,
                            float x0, float y0, float z0, float x1, float y1, float z1) {
        draw(pose, buffer, material, light, WHITE, x0, y0, z0, x1, y1, z1);
    }

    /** Like {@link #draw(PoseStack.Pose, VertexConsumer, Material, int, float, float, float, float, float, float)}, tinted ARGB. */
    public static void draw(PoseStack.Pose pose, VertexConsumer buffer, Material material, int light, int color,
                            float x0, float y0, float z0, float x1, float y1, float z1) {
        float ax = x0 * PX, ay = y0 * PX, az = z0 * PX, bx = x1 * PX, by = y1 * PX, bz = z1 * PX;
        // Texture coordinates use the shifted box.
        x0 += material.ox(); x1 += material.ox();
        y0 += material.oy(); y1 += material.oy();
        z0 += material.oz(); z1 += material.oz();
        // Each face: four corners counter-clockwise seen from outside, with UV following JSON model defaults.
        // North (-Z)
        face(pose, buffer, material, light, color, 0, 0, -1,
                bx, by, az, 16 - x1, 16 - y1,
                bx, ay, az, 16 - x1, 16 - y0,
                ax, ay, az, 16 - x0, 16 - y0,
                ax, by, az, 16 - x0, 16 - y1);
        // South (+Z)
        face(pose, buffer, material, light, color, 0, 0, 1,
                ax, by, bz, x0, 16 - y1,
                ax, ay, bz, x0, 16 - y0,
                bx, ay, bz, x1, 16 - y0,
                bx, by, bz, x1, 16 - y1);
        // West (-X)
        face(pose, buffer, material, light, color, -1, 0, 0,
                ax, by, az, z0, 16 - y1,
                ax, ay, az, z0, 16 - y0,
                ax, ay, bz, z1, 16 - y0,
                ax, by, bz, z1, 16 - y1);
        // East (+X)
        face(pose, buffer, material, light, color, 1, 0, 0,
                bx, by, bz, 16 - z1, 16 - y1,
                bx, ay, bz, 16 - z1, 16 - y0,
                bx, ay, az, 16 - z0, 16 - y0,
                bx, by, az, 16 - z0, 16 - y1);
        // Up (+Y)
        face(pose, buffer, material, light, color, 0, 1, 0,
                ax, by, az, x0, z0,
                ax, by, bz, x0, z1,
                bx, by, bz, x1, z1,
                bx, by, az, x1, z0);
        // Down (-Y)
        face(pose, buffer, material, light, color, 0, -1, 0,
                ax, ay, bz, x0, 16 - z1,
                ax, ay, az, x0, 16 - z0,
                bx, ay, az, x1, 16 - z0,
                bx, ay, bz, x1, 16 - z1);
    }

    private static void face(PoseStack.Pose pose, VertexConsumer buffer, Material m, int light, int color, float nx, float ny, float nz,
                             float x1, float y1, float z1, float u1, float v1,
                             float x2, float y2, float z2, float u2, float v2,
                             float x3, float y3, float z3, float u3, float v3,
                             float x4, float y4, float z4, float u4, float v4) {
        if (m.fixedRegion()) {
            // Map the face corners onto the fixed region (top-left, bottom-left, bottom-right, top-right).
            u1 = m.u0(); v1 = m.v0();
            u2 = m.u0(); v2 = m.v1();
            u3 = m.u1(); v3 = m.v1();
            u4 = m.u1(); v4 = m.v0();
        }
        vertex(pose, buffer, m.sprite(), light, color, nx, ny, nz, x1, y1, z1, u1, v1);
        vertex(pose, buffer, m.sprite(), light, color, nx, ny, nz, x2, y2, z2, u2, v2);
        vertex(pose, buffer, m.sprite(), light, color, nx, ny, nz, x3, y3, z3, u3, v3);
        vertex(pose, buffer, m.sprite(), light, color, nx, ny, nz, x4, y4, z4, u4, v4);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light, int color,
                               float nx, float ny, float nz, float x, float y, float z, float u, float v) {
        buffer.addVertex(pose, x, y, z)
                .setColor(color)
                .setUv(sprite.getU(clamp16(u) / 16.0F), sprite.getV(clamp16(v) / 16.0F))
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    private static float clamp16(float v) {
        return v < 0 ? 0 : Math.min(v, 16);
    }
}
