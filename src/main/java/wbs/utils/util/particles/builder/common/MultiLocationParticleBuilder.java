package wbs.utils.util.particles.builder.common;

import org.jspecify.annotations.NullMarked;
import wbs.utils.util.particles.builder.ScopedParticleBuilder;
import wbs.utils.util.providers.VectorProvider;

import java.util.List;

@NullMarked
public interface MultiLocationParticleBuilder<C extends MultiLocationParticleBuilder<C>> extends ScopedParticleBuilder<C> {
    List<VectorProvider> locationOffsets();
    C locationOffsets(List<VectorProvider> locationOffsets);
}
