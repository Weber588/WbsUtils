package wbs.utils.util.particles.builder.impl;

import org.bukkit.Particle;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.particles.builder.ScopedParticleBuilder;
import wbs.utils.util.providers.NumProvider;

import java.util.Random;
import java.util.function.BiFunction;

@NullMarked
public abstract class WbsParticleBuilderImpl<C extends WbsParticleBuilderImpl<C>> implements ScopedParticleBuilder<C> {
    @Nullable
    private Object data;
    private NumProvider count = new NumProvider(1);
    @Range(from = 0, to = 1)
    private double chance = 1;
    @Nullable
    private BiFunction<Vector, Particle, Object> dynamicDataProvider;
    private final Random random = new Random(); // TODO: Allow seed to be set?
    private boolean force = false;

    @Override
    public C data(@Nullable Object data) {
        this.data = data;

        return getThis();
    }

    @Override
    public @Nullable Object rawData() {
        return data;
    }

    @Override
    public C chance(@Range(from = 0, to = 1) double chance) {
        this.chance = chance;
        return getThis();
    }

    @Override
    public double chance() {
        return chance;
    }

    @Override
    public C dynamicDataProvider(@Nullable BiFunction<Vector, Particle, Object> dynamicDataProvider) {
        this.dynamicDataProvider = dynamicDataProvider;

        return getThis();
    }

    @Override
    public @Nullable BiFunction<Vector, Particle, Object> dynamicDataProvider() {
        return dynamicDataProvider;
    }

    @Override
    public C count(NumProvider count) {
        this.count = count;
        return getThis();
    }

    @Override
    public NumProvider countProvider() {
        return count;
    }

    @Override
    public Random random() {
        return random;
    }

    @Override
    public void refresh() {
        refreshProviders();
    }

    @Override
    public boolean force() {
        return force;
    }

    @Override
    public C force(boolean force) {
        this.force = force;

        return getThis();
    }
}
