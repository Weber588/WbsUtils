package wbs.utils.util.particles.builder.common;

import wbs.utils.util.particles.builder.WbsParticleBuilder;
import wbs.utils.util.providers.NumProvider;

public interface SpeedParticleBuilder<C extends SpeedParticleBuilder<C>> extends WbsParticleBuilder {
    NumProvider speed();

    C speed(NumProvider speed);

    default C speed(double speed) {
        return speed(new NumProvider(speed));
    }
}
