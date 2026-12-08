package wbs.utils.util.particles.builder.impl;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.particles.builder.common.RotatableParticleBuilder;
import wbs.utils.util.particles.builder.common.ScalableParticleBuilder;
import wbs.utils.util.particles.builder.common.XYZParticleBuilder;
import wbs.utils.util.providers.NumProvider;
import wbs.utils.util.providers.VectorProvider;

import java.util.LinkedList;
import java.util.List;

@NullMarked
public class CuboidParticleBuilder extends VelocityParticleBuilderImpl<CuboidParticleBuilder> implements XYZParticleBuilder<CuboidParticleBuilder>, RotatableParticleBuilder<CuboidParticleBuilder>, ScalableParticleBuilder<CuboidParticleBuilder> {
    private NumProvider x = new NumProvider(0);
    private NumProvider y = new NumProvider(0);
    private NumProvider z = new NumProvider(0);
    private NumProvider rotation = new NumProvider(0);
    private VectorProvider about = new VectorProvider(new Vector());
    private boolean scaleCount = false;

    @Override
    public CuboidParticleBuilder play(Particle particle, Location loc, @Nullable Player player) {
        return this;
    }

    @Override
    public List<Vector> generatePoints() {
        LinkedList<Vector> points = new LinkedList<>();
        /*
         *  Seed vertices: A+X+Y+Z, B+X-Y-Z, C-X+Y-Z, D-X-Y+Z
         *  These vertices do not connect to each other, so 4 vertices with 3 edges
         *  each is the whole cuboid
         */
        Vector start = new Vector(x.val(), y.val(), z.val());

        Vector finish = new Vector(-x.val(), y.val(), z.val());

        double scaledX, scaledY, scaledZ; // Need to go size/2 away from the origin in each direction
        scaledX = x.val() / 2;
        scaledY = y.val() / 2;
        scaledZ = z.val() / 2;

        double[] signs = {1, 1, 1};
        for (int i = 0; i < 4; i++) {
            start.setX(scaledX*signs[0]);
            start.setY(scaledY*signs[1]);
            start.setZ(scaledZ*signs[2]);

            for (int j = 0; j < 3; j++) {
                signs[j] = -signs[j];
                finish.setX(scaledX*signs[0]);
                finish.setY(scaledY*signs[1]);
                finish.setZ(scaledZ*signs[2]);

                List<Vector> edge = getScaledLine(start, finish);
                points.addAll(edge);

                signs[j] = -signs[j];
            }

            if (i % 2 == 0) {
                signs[0] = -signs[0];
                signs[1] = -signs[1];
            } else {
                signs[1] = -signs[1];
                signs[2] = -signs[2];
            }
        }

        return rotate(points);
    }

    @Override
    public NumProvider x() {
        return x;
    }

    @Override
    public CuboidParticleBuilder x(NumProvider x) {
        this.x = x;
        return this;
    }

    @Override
    public NumProvider y() {
        return y;
    }

    @Override
    public CuboidParticleBuilder y(NumProvider y) {
        this.y = y;
        return this;
    }

    @Override
    public NumProvider z() {
        return z;
    }

    @Override
    public CuboidParticleBuilder z(NumProvider z) {
        this.z = z;
        return this;
    }

    @Override
    public NumProvider rotation() {
        return rotation;
    }

    @Override
    public CuboidParticleBuilder rotation(NumProvider rotation) {
        this.rotation = rotation;

        return this;
    }

    @Override
    public VectorProvider about() {
        return about;
    }

    @Override
    public CuboidParticleBuilder about(VectorProvider about) {
        this.about = about;
        return this;
    }

    @Override
    public boolean scaleCount() {
        return scaleCount;
    }

    @Override
    public CuboidParticleBuilder scaleCount(boolean scaleCount) {
        this.scaleCount = scaleCount;
        return this;
    }

    /**
     * Configure this effect to outline the cuboid region defined by corner1, corner2
     * and return the location to play at to center on those blocks.
     * @param corner1 The first corner of the cuboid region
     * @param corner2 The second corner of the cuboid region
     * @return A location that, when used in {@link #play(Particle, Location)}, will make
     * this effect outline the cuboid region defined
     */
    public Location configureBlockOutline(Location corner1, Location corner2) {
        // Clone both to avoid changing the passed references
        corner1 = corner1.clone();
        corner2 = corner2.clone();

        if (corner1.getX() < corner2.getX()) {
            corner2.setX(corner2.getX() + 1);
        } else {
            corner1.setX(corner1.getX() + 1);
        }

        if (corner1.getY() < corner2.getY()) {
            corner2.setY(corner2.getY() + 1);
        } else {
            corner1.setY(corner1.getY() + 1);
        }

        if (corner1.getZ() < corner2.getZ()) {
            corner2.setZ(corner2.getZ() + 1);
        } else {
            corner1.setZ(corner1.getZ() + 1);
        }

        Location difference = corner2.clone().subtract(corner1);
        Vector halfDifference = difference.toVector().multiply(0.5);
        Location selectionCenter = corner1.clone().add(halfDifference);

        xyz(difference.toVector());

        return selectionCenter;
    }
}
