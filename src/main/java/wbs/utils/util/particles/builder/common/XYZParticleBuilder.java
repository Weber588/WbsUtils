package wbs.utils.util.particles.builder.common;

import org.bukkit.util.Vector;
import wbs.utils.util.particles.builder.WbsParticleBuilder;
import wbs.utils.util.providers.NumProvider;
import wbs.utils.util.providers.VectorProvider;

public interface XYZParticleBuilder<C extends XYZParticleBuilder<C>> extends WbsParticleBuilder {

    NumProvider x();
    C x(NumProvider x);

    NumProvider y();
    C y(NumProvider y);

    NumProvider z();
    C z(NumProvider z);

    default C xyz(NumProvider xyz) {
        x(xyz);
        y(xyz);
        return z(xyz);
    }
    default C xyz(Vector xyz) {
        x(xyz.getX());
        y(xyz.getY());
        return z(xyz.getZ());
    }

    default C x(double x) {
        return x(new NumProvider(x));
    }
    default C y(double y) {
        return y(new NumProvider(y));
    }
    default C z(double z) {
        return z(new NumProvider(z));
    }
}
