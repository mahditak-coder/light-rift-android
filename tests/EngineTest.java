import com.lightrift.game.core.*;
import java.util.*;

/** تست headless موتور بازی: بدون وابستگی به اندروید. */
public class EngineTest {
    static int pass = 0, fail = 0;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS  " + name); }
        else { fail++; System.out.println("FAIL  " + name); }
    }

    static final class Opt {
        final boolean slash; final int c, r, cost;
        Opt(boolean slash, int c, int r, int cost) { this.slash = slash; this.c = c; this.r = r; this.cost = cost; }
    }

    /** جستجوی کامل: حداقل تعداد حرکت لازم برای برد. */
    static int minMoves(Level level) {
        int m = level.mirrors.size();
        List<List<Opt>> options = new ArrayList<List<Opt>>();
        for (int i = 0; i < m; i++) {
            Level.Piece p = level.mirrors.get(i);
            List<Opt> list = new ArrayList<Opt>();
            list.add(new Opt(p.slash, p.homeC, p.homeR, 0));
            list.add(new Opt(!p.slash, p.homeC, p.homeR, 1));
            if (p.movable && p.allowed != null) {
                for (int[] cell : p.allowed) {
                    if (cell[0] == p.homeC && cell[1] == p.homeR) continue;
                    list.add(new Opt(p.slash, cell[0], cell[1], 1));
                    list.add(new Opt(!p.slash, cell[0], cell[1], 2));
                }
            }
            options.add(list);
        }
        List<Level.Piece> optPieces = new ArrayList<Level.Piece>(level.mirrors);
        List<Level.Piece> splits = new ArrayList<Level.Piece>(level.splitters);
        splits.addAll(level.gates);
        for (Level.Piece p : splits) {
            optPieces.add(p);
            List<Opt> list = new ArrayList<Opt>();
            list.add(new Opt(p.slash, p.homeC, p.homeR, 0));
            list.add(new Opt(!p.slash, p.homeC, p.homeR, 1));
            options.add(list);
        }

        int total = 1;
        for (List<Opt> l : options) total *= l.size();
        int best = Integer.MAX_VALUE;
        for (int mask = 0; mask < total; mask++) {
            int x = mask, cost = 0;
            boolean[] slash = new boolean[level.pieces.size()];
            int[] mc = new int[m], mr = new int[m];
            for (int i = 0; i < options.size(); i++) {
                Opt o = options.get(i).get(x % options.get(i).size());
                x /= options.get(i).size();
                cost += o.cost;
                slash[optPieces.get(i).id] = o.slash;
                if (i < m) { mc[i] = o.c; mr[i] = o.r; }
            }
            if (checkConfig(level, slash, mc, mr)) best = Math.min(best, cost);
        }
        return best;
    }

    static boolean checkConfig(Level level, boolean[] slash, int[] mc, int[] mr) {
        return BeamTracer.trace(level, slash, mc, mr).won();
    }

    public static void main(String[] args) {
        // --- بازتاب ---
        check("آینه '/' : راست -> بالا", Direction.reflect(Direction.RIGHT, true) == Direction.UP);
        check("آینه '/' : بالا -> راست", Direction.reflect(Direction.UP, true) == Direction.RIGHT);
        check("آینه '\\' : راست -> پایین", Direction.reflect(Direction.RIGHT, false) == Direction.DOWN);
        check("آینه '\\' : پایین -> راست", Direction.reflect(Direction.DOWN, false) == Direction.RIGHT);

        // --- مسیر ساده ---
        Level simple = Level.builder("t", "t", "t", 0, Direction.RIGHT, 1,
                "SC....").build();
        Session s = new Session(simple);
        check("پرتو مستقیم به کریستال", s.won && s.trace.activeCount == 1);
        check("تعداد پارهها = 1", s.trace.segments.size() == 1);

        // --- دیوار نور را متوقف میکند ---
        Level walled = Level.builder("t", "t", "t", 0, Direction.RIGHT, 1,
                "S#C.C.").build();
        Session sw = new Session(walled);
        check("دیوار مانع نور است", !sw.won && sw.trace.activeCount == 0);

        // --- دروازهٔ نور ---
        Level gated = Level.builder("t", "t", "t", 0, Direction.RIGHT, 1,
                "SGC...").build();
        Session sg = new Session(gated);
        check("دروازهٔ بسته نور را متوقف میکند", !sg.won && sg.trace.activeCount == 0);
        sg.rotate(gated.gates.get(0).id);
        check("دروازهٔ باز نور را عبور میدهد", sg.won && sg.trace.activeCount == 1);

        // --- فیلتر رنگی و کریستال رنگی ---
        Level colored = Level.builder("t", "t", "t", 0, Direction.RIGHT, 0,
                "S1X").build();
        Session sc = new Session(colored);
        check("فیلتر رنگ ۱ کریستال متناسب را فعال میکند", sc.won && sc.trace.activeCount == 1);
        Level colored2 = Level.builder("t", "t", "t", 0, Direction.RIGHT, 0,
                "S1Y").build();
        Session sc2 = new Session(colored2);
        check("رنگ ناسازگار کریستال را فعال نمیکند", !sc2.won && sc2.trace.activeCount == 0);

        // --- منابع متعدد ---
        Level multi = Level.builder("t", "t", "t", 0, Direction.RIGHT, 0,
                "S...C", ".....", ".....", "....C", ".....").source(0, 3, Direction.RIGHT).build();
        Session sm = new Session(multi);
        check("دو منبع نور هر دو کریستال را فعال میکنند", sm.trace.activeCount == 2);

        // --- حلقهٔ بازتابی بیپایان ---
        Level loop = Level.builder("t", "t", "t", 0, Direction.DOWN, 1,
                "../..\\",
                "..S...",
                "......",
                "..\\../",
                "......").build();
        Session sl = new Session(loop);
        check("حلقهٔ بازتابی متوقف میشود", sl.trace.steps < BeamTracer.MAX_STEPS);

        // --- پنج مرحله ---
        for (int i = 0; i < Levels.count(); i++) {
            Level lv = Levels.get(i);
            int min = minMoves(lv);
            check("مرحلهٔ " + (i + 1) + " (" + lv.title + ") قابل حل است", min < Integer.MAX_VALUE);
            check("مرحلهٔ " + (i + 1) + " پار مناسبی دارد (min=" + min + ", par=" + lv.par + ")",
                    min <= lv.par && min >= 1);
            check("مرحلهٔ " + (i + 1) + " حداقل حرکت تأییدشدهٔ داده هماهنگ است",
                    lv.verifiedMinMoves == min && lv.verifiedSolution.length() > 0);
            Session fresh = new Session(lv);
            check("مرحلهٔ " + (i + 1) + " از حالت اولیه برد ندارد", !fresh.won);
            fresh.reset();
            check("ریست مرحلهٔ " + (i + 1) + " حرکتها را صفر میکند", fresh.moves == 0 && !fresh.won);
        }

        System.out.println("\nRESULTS: PASS=" + pass + " FAIL=" + fail);
        if (fail > 0) System.exit(1);
    }
}
