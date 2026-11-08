package io.github.alexkond12.weatherinstruments.block.entity;

import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic;
import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic.Contents;
import io.github.alexkond12.weatherinstruments.block.RainGaugeLogic.Falling;
import io.github.alexkond12.weatherinstruments.config.WIConfig;
import io.github.alexkond12.weatherinstruments.world.Exposure;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Rain gauge block entity (SPEC.md 5.5). The server advances {@link RainGaugeLogic} every update
 * interval and syncs level and contents to clients when they change.
 *
 * <p>NBT keys (settable with {@code /data}): {@code level}, {@code contents} ({@code water} / {@code snow}),
 * {@code progress}.</p>
 */
public class RainGaugeBlockEntity extends InstrumentBlockEntity {
    private RainGaugeLogic.State state = RainGaugeLogic.State.EMPTY;
    private long lastUpdate = Long.MIN_VALUE;

    // Client only: the water surface moves at 0.5 levels per second.
    private float shownLevel = Float.NaN;
    private long lastFrameNanos;

    public RainGaugeBlockEntity(BlockPos pos, BlockState blockState) {
        super(WIBlockEntities.RAIN_GAUGE.get(), pos, blockState);
    }

    public int waterLevel() {
        return state.level();
    }

    public Contents contents() {
        return state.contents();
    }

    @Override
    public int signal() {
        return state.level();
    }

    @Override
    public void update(ServerLevel level) {
        long now = level.getGameTime();
        int elapsed = lastUpdate == Long.MIN_VALUE ? 0 : (int) Math.max(0, Math.min(Integer.MAX_VALUE, now - lastUpdate));
        lastUpdate = now;
        if (elapsed == 0) {
            return;
        }
        BlockPos above = worldPosition.above();
        Falling falling = switch (level.precipitationAt(above)) {
            case RAIN -> Falling.RAIN;
            case SNOW -> Falling.SNOW;
            default -> Falling.NOTHING;
        };
        boolean sunAndSky = level.isBrightOutside() && Exposure.openToSky(level, worldPosition);
        boolean waterBoils = level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, worldPosition);
        WIConfig.RainGauge c = WIConfig.get().rainGauge;
        RainGaugeLogic.Timings timings = new RainGaugeLogic.Timings(c.fillTicksRain, c.fillTicksStorm, c.fillTicksSnow,
                c.evaporateTicksDay, c.evaporateTicksNight, c.evaporateTicksUltrawarm);
        RainGaugeLogic.State next = RainGaugeLogic.step(state, falling, level.isThundering(), sunAndSky, waterBoils, elapsed, timings);
        boolean visible = next.level() != state.level() || next.contents() != state.contents();
        boolean signalChanged = next.level() != state.level();
        state = next;
        if (visible) {
            changed(level, signalChanged);
        } else {
            setChanged();
        }
    }

    /** Sets level and contents (buckets, bottles, game tests). */
    public void setWater(ServerLevel level, int amount, Contents contents) {
        int clamped = Math.max(0, Math.min(RainGaugeLogic.MAX_LEVEL, amount));
        boolean signalChanged = clamped != state.level();
        state = new RainGaugeLogic.State(clamped, clamped == 0 ? Contents.WATER : contents, 0);
        changed(level, signalChanged);
    }

    /**
     * Client: the displayed level 0..15, moving towards the real one at 0.5 levels per second. Rain and
     * evaporation change the level one step at a time; a bigger jump was made by hand (bucket, bottle)
     * and is shown at once.
     */
    public float animateLevel(long nowNanos, boolean animate) {
        float target = state.level();
        if (!animate || Float.isNaN(shownLevel) || Math.abs(target - shownLevel) > 1.5F) {
            shownLevel = target;
        } else {
            float step = 0.5F * Math.min(0.25F, (nowNanos - lastFrameNanos) / 1.0e9F);
            shownLevel += Math.max(-step, Math.min(step, target - shownLevel));
        }
        lastFrameNanos = nowNanos;
        return shownLevel;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("level", state.level());
        output.putString("contents", state.contents().id());
        output.putInt("progress", state.progress());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int amount = Math.max(0, Math.min(RainGaugeLogic.MAX_LEVEL, input.getIntOr("level", 0)));
        Contents contents = amount == 0 ? Contents.WATER : Contents.byId(input.getStringOr("contents", "water"));
        state = new RainGaugeLogic.State(amount, contents, input.getIntOr("progress", 0));
    }
}
