package wbs.utils.util.particles.builder;

import com.destroystokyo.paper.ParticleBuilder;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import wbs.utils.WbsUtils;
import wbs.utils.util.math.WbsPrimitives;
import wbs.utils.util.providers.NumProvider;
import wbs.utils.util.providers.Refreshable;

import java.util.Random;
import java.util.function.BiFunction;

@NullMarked
public interface WbsParticleBuilder extends Refreshable {
    Random random();
    default boolean tryChance() {
        return random().nextDouble() < chance();
    }

    /**
     * Run the effect pattern at the given location with the given particle.
     * For shapes needing two locations (such as Line), a random second location
     * will be chosen a random number of blocks away from the given
     * location.
     * @param particle The particle type to use
     * @param loc The location at which to run the effect.
     * @return The same object.
     */
    default WbsParticleBuilder play(Particle particle, Location loc) {
        return play(particle, loc, null);
    }

    /**
     * Run the effect pattern at the given location with the given particle.
     * For shapes needing two locations (such as Line), a random second location
     * will be chosen a random number of blocks away from the given
     * location.
     * @param particle The particle type to use
     * @param loc The location at which to run the effect.
     * @param player The only player who will see it
     * @return The same object.
     */
    WbsParticleBuilder play(Particle particle, Location loc, @Nullable Player player);

    default ParticleBuilder getPaperBuilder(Particle particle, Location loc, @Nullable Player player) {
        Preconditions.checkNotNull(loc.getWorld(), "Location must be in a world.");

        ParticleBuilder builder = particle.builder()
                .location(loc)
                .count(0)
                .data(getData(particle))
                .force(force())
                ;

        if (player != null) {
            builder.receivers(player);
        } else {
            if (force()) {
                builder.receivers(loc.getChunk().getPlayersSeeingChunk());
            } else {
                // 32 is the default render distance for players; mimic that server side to avoid unneeded packets
                // ...except for campfire and firework particles, which are visible within sim distance. Yay, exceptions!
                switch (particle) {
                    case CAMPFIRE_COSY_SMOKE, CAMPFIRE_SIGNAL_SMOKE, FIREWORK ->
                            builder.receivers(loc.getChunk().getPlayersSeeingChunk());
                    default ->
                            builder.receivers(32);
                }
            }
        }

        return builder;
    }

    /**
     * @param options The particle specific options - different for redstone, falling dust etc
     * @return The same object.
     */
    WbsParticleBuilder data(@Nullable Object options);

    /**
     * @return The particle specific options - different for redstone, falling dust etc
     */
    @Nullable
    Object rawData();

    WbsParticleBuilder force(boolean force);

    boolean force();

    /**
     * Set the chance of a given point spawning a particle.
     * Will not affect the NORMAL effect type
     * @param chance The chance of a given point to spawn
     * @return The same particle effect
     */
    WbsParticleBuilder chance(@Range(from = 0, to = 1) double chance);
    @Range(from = 0, to = 1)
    double chance();

    /**
     * @return The particle specific options - different for redstone, falling dust etc
     */
    @Nullable
    default Object getData(Particle particle) {
        return getData(new Vector(0, 0, 0), particle);
    }

    /**
     * @return The particle specific options - different for redstone, falling dust etc
     */
    @Nullable
    default Object getData(Vector point, Particle particle) {
        Object foundData = rawData();
        BiFunction<Vector, Particle, Object> dynamicDataProvider = dynamicDataProvider();
        if (dynamicDataProvider != null) {
            foundData = dynamicDataProvider.apply(point.clone(), particle);
        }

        return castParticleData(foundData, particle);
    }

    private static @Nullable Object castParticleData(@Nullable Object foundData, Particle particle) {
        if (foundData == null) {
            return null;
        }

        Class<?> particleDataType = particle.getDataType();
        if (!particleDataType.isAssignableFrom(foundData.getClass())) {
            if (Number.class.isAssignableFrom(particleDataType) && foundData instanceof Number numData) {
                //noinspection unchecked
                return WbsPrimitives.convertNumber(numData, (Class<? extends Number>) particleDataType);
            } else {
                WbsUtils.getInstance().getLogger().warning(
                        "A plugin attempted to use data type " + foundData.getClass()
                                + " for particle type " + particle
                                + " (requiring " + particle.getDataType() + ").");
                Thread.dumpStack();
            }
        }

        return particleDataType.cast(foundData);
    }

    /**
     * Refresh all providers for this object.
     * Subclasses may override this, but should
     * call super.refreshProviders() at the start
     * of the method
     */
    default void refreshProviders() {
        countProvider().refresh();
        Object data = rawData();
        if (data instanceof Refreshable) {
            ((Refreshable) data).refresh();
        }
    }

    /**
     * @return The dynamic data provider that accepts location and outputs the data for that point.
     */
    @Nullable
    BiFunction<Vector, Particle, Object> dynamicDataProvider();

    /**
     * Instead of setting data directly, set a data provider that accepts the location to spawn and provides
     * the data for that point wherever possible. Location will be the spawn location when spread is used.
     */
    WbsParticleBuilder dynamicDataProvider(@Nullable BiFunction<Vector, Particle, Object> dynamicDataProvider);

    /**
     * Gets the amount defined in setAmount(). Note that,
     * while in many shapes this will be the amount of particles spawn,
     * it's not always the case.
     * @return The amount
     */
    default int getCount() {
        return countProvider().intVal();
    }

    /**
     * Gets the amount provider directly.
     * @return The amount provider
     */
    NumProvider countProvider();

    /**
     * @param count The new count
     * @return The same particle effect
     */
    default WbsParticleBuilder count(int count) {
        return count(new NumProvider(count));
    }

    /**
     * @param amount The new amount provider
     * @return The same particle effect
     */
    WbsParticleBuilder count(NumProvider amount);
}
