package wbs.utils.util.particles.builder.impl;

import wbs.utils.util.particles.builder.common.RotatableParticleBuilder;
import wbs.utils.util.providers.NumProvider;

public interface CircleParticleBuilder<C extends CircleParticleBuilder<C>> extends RotatableParticleBuilder<C> {
    NumProvider radius();
    C radius(NumProvider radius);

    default C radius(double radius) {
        return radius(new NumProvider(radius));
    }
}
