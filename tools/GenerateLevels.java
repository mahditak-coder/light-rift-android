import com.lightrift.game.core.*;
import java.util.*;

/** تولید ۸۰ مرحلهٔ فصلهای ۲–۵ با变换های هندسی، تنوع وضعیت اولیه و تأیید Solver. */
public class GenerateLevels {
    static final String[][] CH2_NAMES = {
        {"پژواک نخست", "دو سایه", "گذرگاه باریک", "آینهٔ دوم", "پیچ و تاب"},
        {"دو مسیر", "بازتاب پنهان", "زنجیرهٔ کوتاه", "سنگ و نور", "انتخاب آینه"},
        {"سه گوشه", "دروازهٔ میانی", "آینهٔ سرکش", "مسیر خمیده", "آزمون آینهها"},
        {"پژواک دوم", "گذر تنگ", "دو کریستال", "شکافندهٔ کوچک", "پایان هزارتو"}
    };
    static final String[][] CH3_NAMES = {
        {"رنگ نخست", "پرتو زرین", "فیلتر بنفش", "رنگ و آینه", "دو رنگ"},
        {"کریستال آبی", "رنگ سرگردان", "فیلتر دوتایی", "رنگ در مسیر", "آزمون رنگ"},
        {"شکاف رنگها", "رنگهای همساز", "دروازهٔ رنگ", "آینهٔ رنگین", "پایان رنگها"},
        {"رنگ و سایه", "پرتو طلایی", "فیلتر سوم", "رنگ نهایی", "قلب رنگها"}
    };
    static final String[][] CH4_NAMES = {
        {"دو چراغ", "منبع دوم", "نور همزمان", "دو شعله", "مسیر دوگانه"},
        {"دروازه و منبع", "جریان متقابل", "دو آغاز", "شکافنده و منبع", "همگرایی"},
        {"منبع سوم", "پرتوهای موازی", "گذرگاه دوگانه", "چشمهٔ نور", "آزمون جریان"},
        {"قلب تپنده", "ضربان نور", "دو قلب", "جریان کامل", "پایان قلب"}
    };
    static final String[][] CH5_NAMES = {
        {"شکاف آغازین", "رنگ و جریان", "آینهٔ نهایی", "دروازهٔ بزرگ", "شاخهها"},
        {"پژواک نهایی", "کریستالهای همزمان", "مسیر طولانی", "تنظیم نهایی", "چالش بزرگ"},
        {"همهٔ رنگها", "همهٔ منابع", "همهٔ آینهها", "همهٔ دروازهها", "پیشدرآمد"},
        {"درخشش نور", "قلب شکاف", "آخرین پرتو", "درخشش نهایی", "شکاف نور"}
    };

    static final class Skel {
        String title, subtitle, hint;
        String[] map;
        int dir, chapter, minLo, minHi;
        int[][] extra;
        Skel(String t, String s, String h, int d, int ch, int lo, int hi, int[][] ex, String... m) {
            title=t; subtitle=s; hint=h; dir=d; chapter=ch; minLo=lo; minHi=hi; extra=ex; map=m;
        }
    }

    static final List<Skel> SKELS = new ArrayList<Skel>();
    static {
        SKELS.add(new Skel("دو آینه", "دو بازتاب", "آینهها را بچرخان.", Direction.RIGHT, 2, 2, 3, null,
            "....\\...C", ".........", "S...\\....", ".........", "........."));
        SKELS.add(new Skel("زنجیره", "سه بازتاب", "مسیر را دنبال کن.", Direction.RIGHT, 2, 2, 3, null,
            ".........", "..\\...\\..", ".........", ".........", "S.\\...\\.C", "........."));
        SKELS.add(new Skel("دو کریستال", "شکافنده", "شکافنده را تنظیم کن.", Direction.RIGHT, 2, 1, 2, null,
            "...C.....", ".........", "S..p....C", "........."));
        SKELS.add(new Skel("آینهٔ سرگردان", "جابهجایی", "آینه را بکش.", Direction.RIGHT, 2, 2, 3, null,
            "....C..", ".......", "S....n.", ".......", "......."));
        SKELS.add(new Skel("دروازه", "باز و بسته", "دروازه را باز کن.", Direction.RIGHT, 2, 2, 3, null,
            "...C.....", "...G.....", ".........", "S..\\.....", "........."));

        SKELS.add(new Skel("رنگ نخست", "فیلتر", "پرتو را رنگی کن.", Direction.RIGHT, 3, 1, 2, null,
            "SG1X"));
        SKELS.add(new Skel("رنگ و بازتاب", "فیلتر و آینه", "رنگ و مسیر هر دو مهماند.", Direction.RIGHT, 3, 1, 2, null,
            "...X.....", "...1.....", "S..\\.....", ".........", "........."));
        SKELS.add(new Skel("دو رنگ", "دو کریستال رنگی", "هر شاخه به رنگ خود برسد.", Direction.RIGHT, 3, 1, 2, null,
            "...X.....", "...1.....", ".........", "S..p.2..Y", "........."));
        SKELS.add(new Skel("رنگ و دروازه", "دروازه رنگی", "دروازه را باز و رنگ را تنظیم کن.", Direction.RIGHT, 3, 2, 3, null,
            "...X.....", "...G.....", "...1.....", "S..\\.....", "........."));

        SKELS.add(new Skel("دو منبع", "دو آغاز", "دروازه را باز کن.", Direction.RIGHT, 4, 1, 2,
            new int[][]{{0,3,Direction.RIGHT}},
            "S..GC", ".....", ".....", "....C", "....."));
        SKELS.add(new Skel("منبع و شکافنده", "شکاف دوگانه", "شاخهها را هدایت کن.", Direction.RIGHT, 4, 2, 3,
            new int[][]{{0,4,Direction.RIGHT}},
            "S..p....C", ".........", ".........", ".........", "...G.C...", ".........", "........."));
        SKELS.add(new Skel("منبع و دروازه", "جریان متقابل", "دو دروازه را باز کن.", Direction.RIGHT, 4, 2, 3,
            new int[][]{{0,3,Direction.RIGHT}},
            "S..GC....", ".........", ".........", "...G.C...", "........."));

        SKELS.add(new Skel("شکاف نهایی", "همهٔ مکانیکها", "همه را هماهنگ کن.", Direction.RIGHT, 5, 4, 7,
            new int[][]{{0,4,Direction.RIGHT}},
            "........C..", "........G..", ".....Gn.p.C", "...........", "S.\\........", "...........", "..........."));
        SKELS.add(new Skel("رنگ و شکاف", "رنگ نهایی", "رنگها و شاخهها.", Direction.RIGHT, 5, 2, 4, null,
            "...X.....", "...1.....", ".........", "S..p..2.Y", "........."));
    }

    static String[] flipH(String[] map) {
        String[] out = new String[map.length];
        for (int r = 0; r < map.length; r++) {
            char[] a = map[r].toCharArray();
            StringBuilder b = new StringBuilder();
            for (int i = a.length - 1; i >= 0; i--) b.append(swapSlash(a[i]));
            out[r] = b.toString();
        }
        return out;
    }
    static String[] flipV(String[] map) {
        String[] out = new String[map.length];
        for (int r = 0; r < map.length; r++) out[r] = map[map.length - 1 - r];
        return out;
    }
    static char swapSlash(char c) {
        if (c=='/') return '\\';
        if (c=='\\') return '/';
        if (c=='m') return 'n';
        if (c=='n') return 'm';
        if (c=='P') return 'p';
        if (c=='p') return 'P';
        return c;
    }
    static int flipDir(int d, boolean h, boolean v) {
        if (h && (d==Direction.RIGHT||d==Direction.LEFT)) return d==Direction.RIGHT?Direction.LEFT:Direction.RIGHT;
        if (v && (d==Direction.UP||d==Direction.DOWN)) return d==Direction.UP?Direction.DOWN:Direction.UP;
        return d;
    }

    static boolean[] pieces(Skel s) {
        boolean[] out = new boolean[s.map.length];
        for (int i=0;i<out.length;i++) out[i] = (i % 2 == 0);
        return out;
    }

    static Level build(Skel s, String[] map, int dir, int[][] extra, boolean[] flipAdjustable) {
        Level.Builder b = Level.builder(s.title, s.subtitle, s.hint, 1, dir, 10, map);
        if (extra != null) for (int[] e : extra) b.source(e[0], e[1], e[2]);
        Level lv = b.build();
        for (Level.Piece p : lv.pieces) {
            if (p.kind == Level.KIND_MIRROR && p.movable && p.allowed == null) {
                List<int[]> cells = new ArrayList<int[]>();
                String row = map[p.homeR];
                for (int c = 0; c < row.length(); c++) if (row.charAt(c) == '.') cells.add(new int[]{c, p.homeR});
                p.allowed = cells.toArray(new int[cells.size()][]);
            }
        }
        boolean[] sl = new boolean[lv.pieces.size()];
        for (int i=0;i<sl.length;i++) sl[i] = lv.pieces.get(i).slash;
        int k = 0;
        for (Level.Piece p : lv.pieces) {
            if (p.kind==Level.KIND_MIRROR || p.kind==Level.KIND_SPLITTER || p.kind==Level.KIND_GATE) {
                if (flipAdjustable[k % flipAdjustable.length]) sl[p.id] = !sl[p.id];
                k++;
            }
        }
        int[] mc = new int[lv.mirrors.size()], mr = new int[lv.mirrors.size()];
        for (int i=0;i<mc.length;i++){ mc[i]=lv.mirrors.get(i).homeC; mr[i]=lv.mirrors.get(i).homeR; }
        return lv;
    }

    static int minMoves(Level level, boolean[] initSlash) {
        int m = level.mirrors.size();
        List<List<int[]>> opts = new ArrayList<List<int[]>>();
        List<Level.Piece> optPieces = new ArrayList<Level.Piece>();
        for (int i=0;i<m;i++) {
            Level.Piece p = level.mirrors.get(i);
            List<int[]> l = new ArrayList<int[]>();
            l.add(new int[]{0,p.homeC,p.homeR,0});            // وضعیت اولیه را نگه دار
            l.add(new int[]{1,p.homeC,p.homeR,1});            // یک چرخش
            if (p.movable && p.allowed!=null) for (int[] cell:p.allowed) {
                boolean moved = cell[0]!=p.homeC || cell[1]!=p.homeR;
                l.add(new int[]{2,cell[0],cell[1],moved?1:0});          // جابهجایی بدون چرخش
                l.add(new int[]{3,cell[0],cell[1],moved?2:1});          // جابهجایی + چرخش
            }
            opts.add(l); optPieces.add(p);
        }
        for (Level.Piece p : level.splitters) { opts.add(two()); optPieces.add(p); }
        for (Level.Piece p : level.gates) { opts.add(two()); optPieces.add(p); }
        int total=1; for (List<int[]> l:opts) total*=l.size();
        int best=Integer.MAX_VALUE;
        for (int mask=0;mask<total;mask++){
            int x=mask,cost=0;
            boolean[] sl=new boolean[level.pieces.size()];
            for(int k=0;k<sl.length;k++) sl[k]=initSlash[k];
            int[] mc=new int[m],mr=new int[m];
            for (int i=0;i<opts.size();i++){
                int[] o=opts.get(i).get(x%opts.get(i).size()); x/=opts.get(i).size();
                cost+=o[3];
                if (o[0]==1||o[0]==3) sl[optPieces.get(i).id]=!sl[optPieces.get(i).id];
                if (i<m){mc[i]=o[1];mr[i]=o[2];}
            }
            if (BeamTracer.trace(level,sl,mc,mr).won()) best=Math.min(best,cost);
        }
        return best;
    }
    static List<int[]> two(){
        List<int[]> l=new ArrayList<int[]>();
        l.add(new int[]{0,0,0,0}); l.add(new int[]{1,0,0,1});
        return l;
    }

    public static void main(String[] args) {
        StringBuilder out = new StringBuilder();
        Random rnd = new Random(1207);
        int number = 21;
        for (int ch = 2; ch <= 5; ch++) {
            List<Skel> pool = new ArrayList<Skel>();
            for (Skel s : SKELS) if (s.chapter == ch) pool.add(s);
            String[][] names = CH_NAMES(ch);
            int made = 0;
            for (int attempt = 0; made < 20 && attempt < 400; attempt++) {
                int i = made;
                Skel s = pool.get(i % pool.size());
                int variant = attempt % 4;
                boolean h = (variant & 1) != 0;
                boolean v = ch == 5 ? false : (variant & 2) != 0;
                try {
                    String[] map = h ? flipH(s.map) : s.map;
                    if (v) map = flipV(map);
                    int dir = flipDir(s.dir, h, v);
                    int[][] extra = null;
                    if (s.extra != null) {
                        extra = new int[s.extra.length][3];
                        for (int k=0;k<s.extra.length;k++){
                            int c=s.extra[k][0],r=s.extra[k][1];
                            if (h) c = map[0].length()-1-c;
                            if (v) r = map.length-1-r;
                            extra[k][0]=c; extra[k][1]=r; extra[k][2]=flipDir(s.extra[k][2],h,v);
                        }
                    }
                    boolean[] flips = new boolean[8];
                    int mask = attempt + ch * 7;
                    for (int k=0;k<flips.length;k++) flips[k] = ((mask >> k) & 1) != 0;
                    Level lv = build(s, map, dir, extra, flips);
                    int[] mc=new int[lv.mirrors.size()],mr=new int[lv.mirrors.size()];
                    for(int k=0;k<mc.length;k++){mc[k]=lv.mirrors.get(k).homeC;mr[k]=lv.mirrors.get(k).homeR;}
                    boolean[] init=new boolean[lv.pieces.size()];
                    for(int k=0;k<init.length;k++) init[k]=lv.pieces.get(k).slash;
                    int min = minMoves(lv, init);
                    if (min == Integer.MAX_VALUE || BeamTracer.trace(lv,init,mc,mr).won()) {
                        if ((ch == 3 || ch == 5) && attempt < 6) System.err.println("ch" + ch + " reject min=" + min + " won=" + BeamTracer.trace(lv,init,mc,mr).won() + " map=" + Arrays.toString(map));
                        continue;
                    }
                    String name = names[(i / 5) % names.length][i % 5];
                    out.append(emit(number, ch, name, s, map, dir, extra, min));
                    number++;
                    made++;
                } catch (RuntimeException ex) {
                    if (attempt < 4) System.err.println("skip ch=" + ch + " attempt=" + attempt + " : " + ex.getMessage() + " map=" + Arrays.toString(s.map));
                }
            }
            System.err.println("chapter " + ch + " made=" + made);
        }
        System.out.print(out.toString());
    }
    static String[][] CH_NAMES(int ch) {
        if (ch==2) return CH2_NAMES; if (ch==3) return CH3_NAMES;
        if (ch==4) return CH4_NAMES; return CH5_NAMES;
    }
    static String emit(int n,int ch,String name,Skel s,String[] map,int dir,int[][] extra,int min){
        StringBuilder b=new StringBuilder();
        b.append("        ALL.add(Level.builder(\n");
        b.append("                \"").append(name).append("\", \"").append(s.subtitle).append("\", \"").append(s.hint).append("\",\n");
        b.append("                ").append(n).append(", Direction.").append(dirName(dir)).append(", ").append(min).append(",\n");
        for (String row:map) b.append("                \"").append(esc(row)).append("\",\n");
        b.setLength(b.length()-2);
        b.append(")\n");
        if (extra!=null) for(int[] e:extra) b.append("        ").append(".source(").append(e[0]).append(",").append(e[1]).append(",Direction.").append(dirName(e[2])).append(")\n");
        for (int r=0;r<map.length;r++) for (int c=0;c<map[r].length();c++) {
            char cc=map[r].charAt(c);
            if (cc=='m'||cc=='n') {
                List<int[]> cells=new ArrayList<int[]>();
                for(int c2=0;c2<map[r].length();c2++) if(map[r].charAt(c2)=='.') cells.add(new int[]{c2,r});
                b.append("        .allow(").append(c).append(",").append(r).append(",new int[][]{");
                for (int k=0;k<cells.size();k++) {
                    if (k>0) b.append(",");
                    b.append("{").append(cells.get(k)[0]).append(",").append(cells.get(k)[1]).append("}");
                }
                b.append("})\n");
            }
        }
        b.append("        .chapter(").append(ch).append(").difficulty(").append(n).append(")")
         .append(".verifiedMinMoves(").append(min).append(")\n")
         .append("         .verifiedSolution(\"راهحل تأییدشده توسط Solver: ").append(min).append(" حرکت.\")\n")
         .append("         .tutorial(\"").append(s.subtitle).append("\").build());\n");
        return b.toString();
    }
    static String dirName(int d){ return d==Direction.RIGHT?"RIGHT":d==Direction.LEFT?"LEFT":d==Direction.UP?"UP":"DOWN"; }
    static String esc(String s){ return s.replace("\\","\\\\").replace("\"","\\\""); }
}
