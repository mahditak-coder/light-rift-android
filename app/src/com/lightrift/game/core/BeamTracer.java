package com.lightrift.game.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * موتور ردیابی واقعی پرتو نور: پرتو گام به گام در شبکه حرکت میکند،
 * با آینه بازتاب مییابد، توسط شکافنده تقسیم میشود و توسط دیوار/کریستال متوقف میشود.
 * حلقههای بازتابی با مجموعهٔ بازدیدشده و سقف گام متوقف میشوند.
 */
public final class BeamTracer {
    public static final int MAX_STEPS = 512;

    /** یک پارهٔ خط نوری به مختصات شبکه (مرکز سلولها عدد صحیح است). */
    public static final class Segment {
        public final float x1, y1, x2, y2;
        public final int depth;
        public final int color;
        public Segment(float x1, float y1, float x2, float y2, int depth, int color) {
            this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
            this.depth = depth; this.color = color;
        }
        public Segment(float x1, float y1, float x2, float y2, int depth) {
            this(x1, y1, x2, y2, depth, 0);
        }
        public float length() {
            float dx = x2 - x1, dy = y2 - y1;
            return (float) Math.sqrt(dx * dx + dy * dy);
        }
    }

    public static final class Trace {
        public final List<Segment> segments;
        public final boolean[] crystalActive;
        public final int activeCount;
        public final int steps;
        public Trace(List<Segment> segments, boolean[] active, int steps) {
            this.segments = segments;
            this.crystalActive = active;
            int n = 0;
            for (boolean b : active) if (b) n++;
            this.activeCount = n;
            this.steps = steps;
        }
        public boolean won() { return activeCount == crystalActive.length && crystalActive.length > 0; }
    }

    private static final class Beam {
        final int c, r, dir, depth, color;
        final Set<Integer> visited;
        Beam(int c, int r, int dir, int depth, int color, Set<Integer> visited) {
            this.c = c; this.r = r; this.dir = dir; this.depth = depth;
            this.color = color; this.visited = visited;
        }
    }

    private static int key(int c, int r, int dir, int color) {
        return ((((c * 131 + r) * 4 + dir) * 4 + color)) & 0x7fffffff;
    }

    /**
     * @param slashPosition وضعیت زاویهٔ هر قطعهٔ آینه/شکافنده به ترتیب level.pieces
     * @param mirrorC      مختصات ستون فعلی هر آینه (برای آینههای متحرک)
     * @param mirrorR      مختصات ردیف فعلی هر آینه
     */
    public static Trace trace(Level level, boolean[] slashPosition, int[] mirrorC, int[] mirrorR) {
        List<Segment> segments = new ArrayList<Segment>();
        boolean[] active = new boolean[level.crystals.size()];
        ArrayDeque<Beam> queue = new ArrayDeque<Beam>();
        for (Level.Source src : level.sources) {
            Set<Integer> initial = new HashSet<Integer>();
            initial.add(key(src.c, src.r, src.dir, 0));
            queue.add(new Beam(src.c, src.r, src.dir, 0, 0, initial));
        }

        int steps = 0;
        while (!queue.isEmpty() && steps < MAX_STEPS) {
            Beam b = queue.poll();
            int dc = Direction.DX[b.dir], dr = Direction.DY[b.dir];
            int c = b.c, r = b.r;
            while (steps < MAX_STEPS) {
                steps++;
                int nc = c + dc, nr = r + dr;
                if (nc < 0 || nr < 0 || nc >= level.cols || nr >= level.rows) {
                    // خروج از تخته: نور تا لبه ادامه مییابد و محو میشود
                    float ex = c + dc * 0.5f, ey = r + dr * 0.5f;
                    if (nc != c || nr != r) segments.add(new Segment(c, r, ex, ey, b.depth, b.color));
                    break;
                }
                segments.add(new Segment(c, r, nc, nr, b.depth, b.color));
                c = nc; r = nr;

                if (level.walls[c][r]) break;

                PieceHit hit = pieceAt(level, c, r, slashPosition, mirrorC, mirrorR);
                if (hit == null) continue;

                if (hit.piece.kind == Level.KIND_CRYSTAL) {
                    int ci = level.crystals.indexOf(hit.piece);
                    // رنگ ۰ یعنی کریستال هر رنگی را میپذیرد؛ پرتو سفید هم هر کریستالی را فعال میکند
                    if (ci >= 0 && (hit.piece.color == 0 || b.color == 0 || hit.piece.color == b.color))
                        active[ci] = true;
                    break;
                }
                if (hit.piece.kind == Level.KIND_GATE) {
                    if (!slashPosition[hit.piece.id]) break;
                    continue;
                }
                if (hit.piece.kind == Level.KIND_FILTER) {
                    int nextColor = hit.piece.color;
                    int fk = key(c, r, b.dir, nextColor);
                    if (!b.visited.contains(fk)) {
                        Set<Integer> v = new HashSet<Integer>(b.visited);
                        v.add(fk);
                        queue.add(new Beam(c, r, b.dir, b.depth + 1, nextColor, v));
                    }
                    break;
                }
                boolean slash = slashPosition[hit.piece.id];
                int reflected = Direction.reflect(b.dir, slash);
                if (hit.piece.kind == Level.KIND_SPLITTER) {
                    int straightKey = key(c, r, b.dir, b.color);
                    if (!b.visited.contains(straightKey)) {
                        Set<Integer> v = new HashSet<Integer>(b.visited);
                        v.add(straightKey);
                        queue.add(new Beam(c, r, b.dir, b.depth + 1, b.color, v));
                    }
                }
                int reflKey = key(c, r, reflected, b.color);
                if (!b.visited.contains(reflKey)) {
                    Set<Integer> v = new HashSet<Integer>(b.visited);
                    v.add(reflKey);
                    queue.add(new Beam(c, r, reflected, b.depth + 1, b.color, v));
                }
                break;
            }
        }
        return new Trace(segments, active, steps);
    }

    private static final class PieceHit {
        final Level.Piece piece;
        PieceHit(Level.Piece p) { this.piece = p; }
    }

    private static PieceHit pieceAt(Level level, int c, int r, boolean[] slash,
                                    int[] mirrorC, int[] mirrorR) {
        for (Level.Piece p : level.pieces) {
            if (p.kind == Level.KIND_CRYSTAL) {
                if (p.homeC == c && p.homeR == r) return new PieceHit(p);
            } else if (p.kind == Level.KIND_SPLITTER || p.kind == Level.KIND_GATE
                    || p.kind == Level.KIND_FILTER) {
                if (p.homeC == c && p.homeR == r) return new PieceHit(p);
            } else {
                int idx = level.mirrorIndex(p);
                if (mirrorC[idx] == c && mirrorR[idx] == r) return new PieceHit(p);
            }
        }
        return null;
    }

    private BeamTracer() {}
}
