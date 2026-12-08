package wbs.utils.util.particles.builder.impl;

import org.bukkit.Particle;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import wbs.utils.util.particles.builder.ScopedBuildableParticleBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@NullMarked
public abstract class BuildableParticleBuilderImpl<C extends BuildableParticleBuilderImpl<C>> extends WbsParticleBuilderImpl<C> implements ScopedBuildableParticleBuilder<C> {
    private final ArrayList<Vector> points = new ArrayList<>();
    private final Map<Vector, Map<Particle, Object>> pointData = new HashMap<>();

    @Override
    public ArrayList<Vector> points() {
        return this.points;
    }

    @Override
    public Map<Vector, Map<Particle, Object>> pointData() {
        return this.pointData;
    }

    @Override
    public C getThis() {
        return super.getThis();
    }
}
