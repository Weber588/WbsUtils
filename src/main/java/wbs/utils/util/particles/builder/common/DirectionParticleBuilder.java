package wbs.utils.util.particles.builder.common;

import com.destroystokyo.paper.ParticleBuilder;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.WbsMath;
import wbs.utils.util.particles.builder.WbsParticleBuilder;
import wbs.utils.util.providers.NumProvider;
import wbs.utils.util.providers.VectorProvider;

import java.util.ArrayList;
import java.util.List;

public interface DirectionParticleBuilder<C extends DirectionParticleBuilder<C>> extends WbsParticleBuilder {
    VectorProvider direction();
    C direction(VectorProvider direction);

    default C direction(Vector direction) {
        return direction(new VectorProvider(direction));
    }

    boolean relative();
    C relative(boolean relative);

    NumProvider variation();
    C variation(NumProvider variation);

    default double randomVariation() {
        double returnVal = Math.random() * 2 - 1;
        returnVal = returnVal * variation().val();
        return returnVal;
    }

    default C variation(double variation) {
        return variation(new NumProvider(variation));
    }

    @Override
    default WbsParticleBuilder play(Particle particle, Location loc, @Nullable Player player) {
        ParticleBuilder paperBuilder = getPaperBuilder(particle, loc, player);
        return this;
    }

    default void configurePaperBuilder(ParticleBuilder paperBuilder, Vector offset) {

        double x = randomVariation();
        double y = randomVariation();
        double z = randomVariation();

        Vector direction = direction().val();

        if (relative()) {
            direction = offset.clone()
                    .add(direction);
        }

        paperBuilder.offset(
                direction.getX() + x,
                direction.getY() + y,
                direction.getZ() + z
        );
    }

    default void f(Particle particle, Location loc, @Nullable Player player, List<Vector> points) {
        Vector direction = direction().val();

        ArrayList<Location> locations = WbsMath.offsetPoints(loc, points);

        List<Vector> localDirections = new ArrayList<>();
        if (relative()) {
            for (Location offsetLoc : locations) {
                Vector relativeDirection = offsetLoc.clone()
                        .subtract(loc)
                        .toVector().add(direction);

                localDirections.add(relativeDirection);
            }
        } else {
            for (int i = 0; i < locations.size(); i++) {
                localDirections.add(direction);
            }
        }

        for (int i = 0; i < points.size(); i++) {
            Location locPoint = locations.get(i);
            Vector localDirection = localDirections.get(i);
            Vector point = points.get(i);

            ParticleBuilder paperBuilder = getPaperBuilder(particle, locPoint, player);

            double x = randomVariation();
            double y = randomVariation();
            double z = randomVariation();

            paperBuilder.offset(
                    localDirection.getX() + x,
                    localDirection.getY() + y,
                    localDirection.getZ() + z
            );

//
//            Object data = getData(point, particle);
//            if (player == null) {
//                playParticle(world, particle, locPoint, localDirection, data);
//            } else {
//                playParticle(particle, player, locPoint, localDirection, data);
//            }
        }

        for (Vector point : points) {
            Location pointLoc = loc.clone().add(point);
            ParticleBuilder paperBuilder = getPaperBuilder(particle, pointLoc, player);

    //        paperBuilder.offset()

        }


    }
}
