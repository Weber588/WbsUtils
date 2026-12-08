package wbs.utils.util.particles.builder;

import org.bukkit.Particle;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NullMarked
public interface BuildableParticleBuilder extends WbsParticleBuilder {
    ArrayList<Vector> points();
    Map<Vector, Map<Particle, Object>> pointData();
    List<Vector> generatePoints();

    /**
     * Generate the particle set based on current settings.
     * Call this before the first time it is run, or call
     * buildAndRun each time to run based on current settings.
     * @return The same object.
     */
    default BuildableParticleBuilder build() {
        points().clear();
        refreshProviders();
        pointData().clear();
        points().addAll(generatePoints());
        return this;
    }

    @Override
    default Object getData(@NotNull Vector point, @NotNull Particle particle) {
        Map<Particle, Object> particleData = pointData().get(point);
        if (particleData == null) {
            particleData = new HashMap<>();
        }
        Object foundData = particleData.get(particle);
        if (foundData != null) {
            return foundData;
        }

        foundData = WbsParticleBuilder.super.getData(point, particle);

        particleData.put(particle, foundData);
        pointData().put(point, particleData);

        return foundData;
    }

    @Contract("_ -> new")
    default ArrayList<Vector> filterChances(List<Vector> points) {
        double chance = chance();
        if (!(chance < 1)) {
            return new ArrayList<>(points);
        }

        ArrayList<Vector> filtered = new ArrayList<>();

        for (Vector point : points) {
            if (random().nextDouble() > chance) {
                filtered.add(point);
            }
        }

        return filtered;
    }
}
