package wbs.utils.util.particles.builder.impl;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.particles.builder.common.VelocityParticleBuilder;
import wbs.utils.util.providers.NumProvider;
import wbs.utils.util.providers.VectorProvider;

@NullMarked
public abstract class VelocityParticleBuilderImpl<C extends VelocityParticleBuilderImpl<C>> extends BuildableParticleBuilderImpl<C> implements VelocityParticleBuilder<C> {
    private NumProvider speed = new NumProvider(0);
    private NumProvider variation = new NumProvider(0);
    private boolean relative = false;
    private VectorProvider direction = new VectorProvider(new Vector());

    @Override
    public C play(Particle particle, Location loc, @Nullable Player player) {
        return getThis();
    }

    @Override
    public VectorProvider direction() {
        return direction;
    }

    @Override
    public C direction(VectorProvider direction) {
        this.direction = direction;
        return getThis();
    }

    @Override
    public boolean relative() {
        return relative;
    }

    @Override
    public C relative(boolean relative) {
        this.relative = relative;
        return getThis();
    }

    @Override
    public NumProvider variation() {
        return variation;
    }

    @Override
    public C variation(NumProvider variation) {
        this.variation = variation;
        return getThis();
    }

    @Override
    public NumProvider speed() {
        return speed;
    }

    @Override
    public C speed(NumProvider speed) {
        this.speed = speed;
        return getThis();
    }
}
