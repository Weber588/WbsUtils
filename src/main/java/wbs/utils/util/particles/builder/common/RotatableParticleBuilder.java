package wbs.utils.util.particles.builder.common;

import org.bukkit.util.Vector;
import wbs.utils.util.WbsMath;
import wbs.utils.util.particles.builder.WbsParticleBuilder;
import wbs.utils.util.providers.NumProvider;
import wbs.utils.util.providers.VectorProvider;

import java.util.List;

public interface RotatableParticleBuilder<C extends RotatableParticleBuilder<C>> extends WbsParticleBuilder {
    NumProvider rotation();
    C rotation(NumProvider rotation);

    default C rotation(double rotation) {
        return rotation(new NumProvider(rotation));
    }

    VectorProvider about();
    C about(VectorProvider about);

    default C about(Vector vector) {
        return about(new VectorProvider(vector));
    }

    default List<Vector> rotate(List<Vector> points) {
        return WbsMath.rotateVectors(points, about().val(), rotation().val());
    }
}
