package com.heaper.rope;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.UUID;

public class Rope {
    public static final int POINTS = 28;
    public static final double LENGTH = 10.0;
    public static final double RADIUS = 0.12;
    private static final double SEGMENT = LENGTH / (POINTS - 1);
    private static final double GRAVITY = 0.02;
    private static final double DAMPING = 0.94;
    private static final double GROUND_FRICTION = 0.6;
    private static final int ITERATIONS = 40;
    private static final double EPS = 0.001;
    private static final double TAUT_MARGIN = 0.2;

    private static int nextId = 0;

    public final int id = nextId++;
    public final UUID a;
    public final UUID b;

    private final Vec3[] pos = new Vec3[POINTS];
    private final Vec3[] prev = new Vec3[POINTS];
    private final Vec3[] before = new Vec3[POINTS];
    private final boolean[] grounded = new boolean[POINTS];

    private final int[] corners = new int[POINTS];
    private int cornerCount = 0;
    private double tautLength = 0;

    public Rope(UUID a, UUID b, Vec3 from, Vec3 to) {
        this.a = a;
        this.b = b;
        reset(from, to);
    }

    public void reset(Vec3 from, Vec3 to) {
        for (int i = 0; i < POINTS; i++) {
            pos[i] = from.lerp(to, (double) i / (POINTS - 1));
            prev[i] = pos[i];
        }
        cornerCount = 0;
        tautLength = from.distanceTo(to);
    }

    public void step(Level level, Vec3 from, Vec3 to, List<? extends Entity> obstacles) {
        for (int i = 1; i < POINTS - 1; i++) {
            Vec3 start = pos[i];
            Vec3 velocity = pos[i].subtract(prev[i]).scale(DAMPING);
            prev[i] = pos[i];
            pos[i] = pos[i].add(velocity).add(0, -GRAVITY, 0);
            grounded[i] = collide(level, i, start);
        }

        for (int i = 1; i < POINTS - 1; i++) {
            for (Entity e : obstacles) {
                pos[i] = pushOut(pos[i], e.getBoundingBox().inflate(RADIUS));
            }
        }

        for (int it = 0; it < ITERATIONS; it++) {
            pos[0] = from;
            pos[POINTS - 1] = to;
            System.arraycopy(pos, 0, before, 0, POINTS);

            boolean forward = (it % 2) == 0;
            for (int k = 0; k < POINTS - 1; k++) {
                int i = forward ? k : (POINTS - 2 - k);
                Vec3 d = pos[i + 1].subtract(pos[i]);
                double len = d.length();
                if (len <= SEGMENT) {
                    continue;
                }
                Vec3 correction = d.scale((len - SEGMENT) / len * 0.5);
                boolean pinnedLeft = i == 0;
                boolean pinnedRight = i + 1 == POINTS - 1;
                if (pinnedLeft && !pinnedRight) {
                    pos[i + 1] = pos[i + 1].subtract(correction.scale(2));
                } else if (pinnedRight && !pinnedLeft) {
                    pos[i] = pos[i].add(correction.scale(2));
                } else if (!pinnedLeft) {
                    pos[i] = pos[i].add(correction);
                    pos[i + 1] = pos[i + 1].subtract(correction);
                }
            }

            for (int i = 1; i < POINTS - 1; i++) {
                grounded[i] |= collide(level, i, before[i]);
            }
        }

        for (int i = 1; i < POINTS - 1; i++) {
            if (grounded[i]) {
                Vec3 v = pos[i].subtract(prev[i]);
                prev[i] = pos[i].subtract(v.x * (1 - GROUND_FRICTION), v.y, v.z * (1 - GROUND_FRICTION));
            }
        }

        computeTautPath(level);
    }

    // TODO(rope): some caveats i need to fix later
    //
    // 1. A caught rope climbs to the top edge of the block.
    //    Not sure if it's worth fixing this, could add a friction simulation,
    //    but that could cause the rope to get stuck when climbing blocks as a
    //    side effect.
    // 2. The visible rope doesnt slide around corners
    //    Even tough the pull is correct it could be fixed other then that it's
    //    mostly visually impairing.
    // 3. Feel: TetherClient TOLERANCE / CORRECT could be tuned and add a creak
    //    sound when the rope stretches.
    private void computeTautPath(Level level) {
        cornerCount = 0;
        tautLength = 0;
        int current = 0;
        while (current < POINTS - 1) {
            int next = current + 1;
            while (next < POINTS - 1 && visible(level, pos[current], pos[next + 1])) {
                next++;
            }
            if (next < POINTS - 1) {
                corners[cornerCount++] = next;
            }
            tautLength += pos[current].distanceTo(pos[next]);
            current = next;
        }
    }

    private static boolean visible(Level level, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    private boolean collide(Level level, int i, Vec3 from) {
        boolean onTop = false;
        for (int pass = 0; pass < 3; pass++) {
            Vec3 p = pos[i];
            boolean moved = false;
            BlockPos min = BlockPos.containing(p.x - RADIUS, p.y - RADIUS, p.z - RADIUS);
            BlockPos max = BlockPos.containing(p.x + RADIUS, p.y + RADIUS, p.z + RADIUS);

            for (BlockPos bp : BlockPos.betweenClosed(min, max)) {
                VoxelShape shape = level.getBlockState(bp).getCollisionShape(level, bp);
                if (shape.isEmpty()) {
                    continue;
                }
                for (AABB local : shape.toAabbs()) {
                    AABB box = local.move(bp).inflate(RADIUS);
                    if (!box.contains(p)) {
                        continue;
                    }
                    double[] pen = {p.x - box.minX, box.maxX - p.x, p.y - box.minY, box.maxY - p.y, p.z - box.minZ, box.maxZ - p.z};
                    boolean[] entered = {from.x <= box.minX, from.x >= box.maxX, from.y <= box.minY,
                            from.y >= box.maxY, from.z <= box.minZ, from.z >= box.maxZ};

                    int face = -1;
                    for (int f = 0; f < 6; f++) {
                        if (entered[f] && (face < 0 || pen[f] < pen[face])) {
                            face = f;
                        }
                    }
                    if ( face < 0) {
                        face = 0;
                        for (int f = 1; f < 6; f++) {
                            if (pen[f] < pen[face]) {
                                face = f;
                            }
                        }
                    }

                    p = switch (face) {
                        case 0 -> new Vec3(box.minX - EPS, p.y, p.z);
                        case 1 -> new Vec3(box.maxX + EPS, p.y, p.z);
                        case 2 -> new Vec3(p.x, box.minY - EPS, p.z);
                        case 3 -> new Vec3(p.x, box.maxY + EPS, p.z);
                        case 4 -> new Vec3(p.x, p.y, box.minZ - EPS);
                        default -> new Vec3(p.x, p.y, box.maxZ + EPS);
                    };
                    if (face == 3) {
                        onTop = true;
                    }
                    moved = true;
                }
            }
            pos[i] = p;
            if (!moved) {
                break;
            }
        }
        return onTop;
    }

    public double stretch() {
        return Math.max(0, tautLength - LENGTH);
    }

    public boolean taut() {
        return tautLength > LENGTH - TAUT_MARGIN;
    }

    private Vec3 end(boolean endA) {
        return endA ? pos[0] : pos[POINTS - 1];
    }

    public Vec3 pivot(boolean endA) {
        if (cornerCount == 0) {
            return end(!endA);
        }
        return pos[endA ? corners[0] : corners[cornerCount - 1]];
    }

    public double allowed(boolean endA) {
        double beyondPivot = tautLength - end(endA).distanceTo(pivot(endA));
        return Math.max(0.5, LENGTH - beyondPivot);
    }

    public Vec3 pullDirection(boolean endA) {
        Vec3 d = pivot(endA).subtract(end(endA));
        return d.lengthSqr() < 1e-8 ? Vec3.ZERO : d.normalize();
    }

    public Vec3 point(int i) {
        return pos[i];
    }

    public List<Vec3> points() {
        return List.of(pos.clone());
    }

    public AABB bounds() {
        AABB box = new AABB(pos[0], pos[0]);
        for (Vec3 p : pos) {
            box = box.minmax(new AABB(p, p));
        }
        return box;
    }

    private static Vec3 pushOut(Vec3 p, AABB box) {
        if (!box.contains(p)) {
            return p;
        }
        Vec3 c = box.getCenter();
        double penX = box.getXsize() / 2 - Math.abs(p.x - c.x);
        double penZ = box.getZsize() / 2 - Math.abs(p.z - c.z);
        if (penX < penZ) {
            return new Vec3(p.x >= c.x ? box.maxX : box.minX, p.y, p.z);
        }
        return new Vec3(p.x, p.y, p.z >= c.z ? box.maxZ : box.minZ);
    }
}
