package wbs.utils.util.particles.builder.common;

import org.bukkit.util.Vector;
import wbs.utils.util.WbsMath;
import wbs.utils.util.particles.builder.WbsParticleBuilder;

import java.util.ArrayList;

public interface ScalableParticleBuilder<C extends ScalableParticleBuilder<C>> extends WbsParticleBuilder {
    boolean scaleCount();
    C scaleCount(boolean scaleCount);

    default int getCount(Vector rotatedStart, Vector rotatedFinish) {
        return getCount(rotatedStart.distance(rotatedFinish));
    }

    default int getCount(double scale) {
        int count;
        if (scaleCount()) {
            count = (int) (scale * countProvider().val());
        } else {
            count = countProvider().intVal();
        }
        return count;
    }

    default ArrayList<Vector> getScaledLine(Vector start, Vector finish) {
        return WbsMath.getLine(getCount(start, finish), start, finish);
    }
}
