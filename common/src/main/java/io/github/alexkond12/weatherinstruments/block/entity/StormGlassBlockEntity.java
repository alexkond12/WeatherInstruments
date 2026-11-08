package io.github.alexkond12.weatherinstruments.block.entity;

import io.github.alexkond12.weatherinstruments.block.InstrumentBlock;
import io.github.alexkond12.weatherinstruments.client.render.StormGlassAnimation;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.redstone.Signals;
import io.github.alexkond12.weatherinstruments.weather.ForecastCalculator;
import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import io.github.alexkond12.weatherinstruments.world.WeatherReader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Storm glass block entity (SPEC.md 5.2). The server forecasts with the horizon of its copper stage and syncs
 * the weather it shows ({@code shown}) when that changes; the client animates the crystals towards it.
 *
 * <p>NBT keys: {@code shown} ({@code clear} / {@code rain} / {@code storm}), {@code signal}.</p>
 */
public class StormGlassBlockEntity extends InstrumentBlockEntity {
    private WeatherKind shown = WeatherKind.CLEAR;

    /** Client only, created on first render. */
    private StormGlassAnimation animation;

    public StormGlassBlockEntity(BlockPos pos, BlockState state) {
        super(WIBlockEntities.STORM_GLASS.get(), pos, state);
    }

    /** Copper stage of the lid: the older, the shorter the horizon. */
    public int stage() {
        return getBlockState().getBlock() instanceof InstrumentBlock instrument ? instrument.copperStage() : 0;
    }

    public WeatherKind shown() {
        return shown;
    }

    @Override
    public int signal() {
        return Signals.stormGlass(shown);
    }

    @Override
    public void update(ServerLevel level) {
        // In a dimension without weather the crystals rest as in clear weather.
        WeatherKind next = WeatherReader.hasWeather(level)
                ? ForecastCalculator.forecast(WeatherReader.read(level), WIConfig.get().stormGlassHorizon(stage())).shown()
                : WeatherKind.CLEAR;
        if (next != shown) {
            shown = next;
            changed(level, true);
        }
    }

    /** Client: the crystal animation of this glass, with a pattern seeded by the position. */
    public StormGlassAnimation animation() {
        if (animation == null) {
            animation = new StormGlassAnimation(worldPosition.asLong());
        }
        return animation;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("shown", shown.id());
        output.putInt("signal", signal());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        shown = WeatherKind.byId(input.getStringOr("shown", "clear"));
    }
}
