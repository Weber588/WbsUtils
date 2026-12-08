package wbs.utils.util.particles.builder.impl;

import com.destroystokyo.paper.ParticleBuilder;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.particles.builder.common.SpeedParticleBuilder;
import wbs.utils.util.particles.builder.common.XYZParticleBuilder;
import wbs.utils.util.providers.NumProvider;

@NullMarked
public class NormalParticleBuilder extends WbsParticleBuilderImpl<NormalParticleBuilder> implements SpeedParticleBuilder<NormalParticleBuilder>, XYZParticleBuilder<NormalParticleBuilder> {
    private NumProvider speed = new NumProvider(0);
    private NumProvider x = new NumProvider(0);
    private NumProvider y = new NumProvider(0);
    private NumProvider z = new NumProvider(0);

    @Override
    public NormalParticleBuilder play(Particle particle, Location loc, @Nullable Player player) {
        int count = simulateCountChance();
        if (count <= 0) { // We're not doing count=0 velocity direction stuff -- use VelocityParticleEffect for that.
            count = 1;
        }

        ParticleBuilder paperBuilder = getPaperBuilder(particle, loc, player)
                .count(count) // Override default count, we're doing probabilistic distribution based on chance
                .offset(x.val(), y.val(), z.val())
                .extra(speed.val())
                ;

        paperBuilder.spawn();

        return this;
    }

    private int simulateCountChance() {
        int finalAmount = 0;
        for (int i = 0; i < countProvider().intVal(); i++) {
            if (tryChance()) {
                finalAmount++;
            }
        }
        return finalAmount;
    }

    @Override
    public NumProvider speed() {
        return speed;
    }

    @Override
    public NormalParticleBuilder speed(NumProvider speed) {
        this.speed = speed;
        return this;
    }

    @Override
    public NumProvider x() {
        return x;
    }

    @Override
    public NormalParticleBuilder x(NumProvider x) {
        this.x = x;
        return this;
    }

    @Override
    public NumProvider y() {
        return y;
    }

    @Override
    public NormalParticleBuilder y(NumProvider y) {
        this.y = y;
        return this;
    }

    @Override
    public NumProvider z() {
        return z;
    }

    @Override
    public NormalParticleBuilder z(NumProvider z) {
        this.z = z;
        return this;
    }
}
