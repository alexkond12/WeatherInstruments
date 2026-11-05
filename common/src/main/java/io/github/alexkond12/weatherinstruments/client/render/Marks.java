package io.github.alexkond12.weatherinstruments.client.render;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Colour swatches of {@code textures/block/marks.png} (SPEC.md 7.1), as texel regions. The same regions
 * are used by the JSON block models (scripts/gen_models.py), so animated and static marks match.
 */
public enum Marks {
    DARK(0, 0),
    RED(4, 0),
    WHITE(8, 0),
    ORANGE(12, 0),
    COLD(0, 4),
    /** Wind sock cloth with shading and a seam (not a flat colour). */
    CLOTH_ORANGE(4, 4),
    CLOTH_WHITE(8, 4);

    private final int u;
    private final int v;

    Marks(int u, int v) {
        this.u = u;
        this.v = v;
    }

    public PixelBox.Material material(TextureAtlasSprite marks) {
        return PixelBox.Material.region(marks, u, v, u + 4, v + 4);
    }
}
