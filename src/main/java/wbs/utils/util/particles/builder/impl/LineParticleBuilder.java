package wbs.utils.util.particles.builder.impl;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.particles.builder.common.MultiLocationParticleBuilder;
import wbs.utils.util.particles.builder.common.RotatableParticleBuilder;
import wbs.utils.util.particles.builder.common.ScalableParticleBuilder;
import wbs.utils.util.providers.NumProvider;
import wbs.utils.util.providers.VectorProvider;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@NullMarked
public class LineParticleBuilder extends VelocityParticleBuilderImpl<LineParticleBuilder> implements MultiLocationParticleBuilder<LineParticleBuilder>, RotatableParticleBuilder<LineParticleBuilder>, ScalableParticleBuilder<LineParticleBuilder> {
    private NumProvider rotation = new NumProvider(0);
    private VectorProvider about = new VectorProvider(new Vector());
    private boolean scaleCount = false;
    private List<VectorProvider> locationOffsets = new LinkedList<>();

    @Override
    public LineParticleBuilder play(Particle particle, Location location, @Nullable Player player) {
        return this;
    }

    @Override
    public List<Vector> generatePoints() {
        Vector start = new Vector();
        Vector finish;

        List<Vector> points = new LinkedList<>();
        for (VectorProvider vertex : locationOffsets) {
            finish = vertex.val();

            ArrayList<Vector> line = getScaledLine(start, finish);
            points.addAll(line);

            start = finish;
        }

        return rotate(points);
    }

    @Override
    public List<VectorProvider> locationOffsets() {
        return locationOffsets;
    }

    @Override
    public LineParticleBuilder locationOffsets(List<VectorProvider> locationOffsets) {
        this.locationOffsets = locationOffsets;
        return this;
    }

    @Override
    public NumProvider rotation() {
        return rotation;
    }

    @Override
    public LineParticleBuilder rotation(NumProvider rotation) {
        this.rotation = rotation;

        return this;
    }

    @Override
    public VectorProvider about() {
        return about;
    }

    @Override
    public LineParticleBuilder about(VectorProvider about) {
        this.about = about;
        return this;
    }

    @Override
    public boolean scaleCount() {
        return scaleCount;
    }

    @Override
    public LineParticleBuilder scaleCount(boolean scaleCount) {
        this.scaleCount = scaleCount;
        return this;
    }
}
