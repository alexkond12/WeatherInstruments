package io.github.alexkond12.weatherinstruments.client.screen;

import io.github.alexkond12.weatherinstruments.config.WIClientConfig;
import io.github.alexkond12.weatherinstruments.text.LangKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/**
 * In-game editor of the client options ({@code weatherinstruments-client.json}), built from vanilla
 * widgets only. Opened from the mod list: Mod Menu on Fabric, the "Config" button on NeoForge and Forge.
 * "Done" (or Esc) applies and saves the options, then returns to the mod list.
 */
public class ClientConfigScreen extends Screen {
    private static final int WIDTH = 210;

    private final @Nullable Screen parent;
    private final WIClientConfig edited = WIClientConfig.copy();
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

    public ClientConfigScreen(@Nullable Screen parent) {
        super(Component.translatable(LangKeys.CONFIG_TITLE));
        this.parent = parent;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);
        LinearLayout column = layout.addToContents(LinearLayout.vertical().spacing(6));

        CycleButton<Boolean> animations = CycleButton.onOffBuilder(edited.animations)
                .create(0, 0, WIDTH, 20, Component.translatable(LangKeys.CONFIG_ANIMATIONS), (button, value) -> edited.animations = value);
        animations.setTooltip(Tooltip.create(Component.translatable(LangKeys.CONFIG_ANIMATIONS_TOOLTIP)));
        column.addChild(animations);

        column.addChild(new Slider(edited.animationDistance, 8, 128, 8,
                value -> Component.translatable(LangKeys.CONFIG_ANIMATION_DISTANCE, (int) value),
                value -> edited.animationDistance = (int) value,
                Component.translatable(LangKeys.CONFIG_ANIMATION_DISTANCE_TOOLTIP)));

        column.addChild(new Slider(edited.stormGlass.particleMultiplier, 0.0, 2.0, 0.1,
                value -> Component.translatable(LangKeys.CONFIG_PARTICLES, Math.round(value * 100) + "%"),
                value -> edited.stormGlass.particleMultiplier = (float) value,
                Component.translatable(LangKeys.CONFIG_PARTICLES_TOOLTIP)));

        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(WIDTH).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        WIClientConfig.apply(edited);
        show(minecraft, parent);
    }

    /**
     * Opens a screen: {@code Minecraft#setScreen} in 26.1, {@code Gui#setScreen} since 26.2. The game
     * is not obfuscated, so the method can be found by name.
     */
    static void show(Minecraft minecraft, @Nullable Screen screen) {
        try {
            try {
                Minecraft.class.getMethod("setScreen", Screen.class).invoke(minecraft, screen);
            } catch (NoSuchMethodException e) {
                Object gui = Minecraft.class.getField("gui").get(minecraft);
                gui.getClass().getMethod("setScreen", Screen.class).invoke(gui, screen);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot open a screen", e);
        }
    }

    /** A slider over {@code min..max} in steps of {@code step}. */
    private static final class Slider extends AbstractSliderButton {
        private final double min, max, step;
        private final DoubleFunction<Component> label;
        private final DoubleConsumer apply;

        Slider(double initial, double min, double max, double step, DoubleFunction<Component> label,
               DoubleConsumer apply, Component tooltip) {
            super(0, 0, WIDTH, 20, Component.empty(), (initial - min) / (max - min));
            this.min = min;
            this.max = max;
            this.step = step;
            this.label = label;
            this.apply = apply;
            setTooltip(Tooltip.create(tooltip));
            updateMessage();
        }

        private double current() {
            double raw = min + value * (max - min);
            return Math.max(min, Math.min(max, Math.round(raw / step) * step));
        }

        @Override
        protected void updateMessage() {
            setMessage(label.apply(current()));
        }

        @Override
        protected void applyValue() {
            apply.accept(current());
        }
    }
}
