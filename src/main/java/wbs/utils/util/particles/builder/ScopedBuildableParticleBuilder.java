package wbs.utils.util.particles.builder;

import org.jspecify.annotations.NullMarked;

@NullMarked
@SuppressWarnings("unchecked")
public interface ScopedBuildableParticleBuilder<C extends ScopedBuildableParticleBuilder<C>> extends ScopedParticleBuilder<C>, BuildableParticleBuilder {
    @Override
    default C build() {
        return (C) BuildableParticleBuilder.super.build();
    }
}
