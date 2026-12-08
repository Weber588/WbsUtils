package wbs.utils.util.particles.builder;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.Scoped;
import wbs.utils.util.providers.NumProvider;

import java.util.function.BiFunction;

@NullMarked
@SuppressWarnings("unchecked")
public interface ScopedParticleBuilder<C extends ScopedParticleBuilder<C>> extends WbsParticleBuilder, Scoped<C> {
    @Override
    default C play(Particle particle, Location loc) {
        return (C) WbsParticleBuilder.super.play(particle, loc);
    }

    @Override
    C play(Particle particle, Location loc, @Nullable Player player);

    @Override
    C data(@Nullable Object options);

    @Override
    C chance(@Range(from = 0, to = 1) double chance);

    @Override
    C dynamicDataProvider(@Nullable BiFunction<Vector, Particle, Object> dynamicDataProvider);

    @Override
    default C count(int count) {
        return (C) WbsParticleBuilder.super.count(count);
    }

    @Override
    C count(NumProvider amount);

    @Override
    C force(boolean force);
}
