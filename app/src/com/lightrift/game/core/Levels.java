package com.lightrift.game.core;

import java.util.ArrayList;
import java.util.List;

/** پنج مرحلهٔ اولیهٔ «شکاف نور». قالب داده‌ای قابل گسترش است. */
public final class Levels {
    private static final List<Level> ALL = new ArrayList<Level>();

    static {
        ALL.add(Level.builder(
                "نخستین پرتو", "آینه را بچرخان تا نور بالا برود",
                "آینه را لمس کن تا بچرخد. پرتو را به کریستال برسان.",
                1, Direction.RIGHT, 1,
                ".......",
                "...C...",
                ".#...#.",
                "S..\\...",
                "......."
        ).chapter(1).difficulty(1).verifiedMinMoves(1)
         .verifiedSolution("آینهٔ (3,3) را به '/' بچرخان تا نور بالا رود.")
         .tutorial("لمس آینه").build());

        ALL.add(Level.builder(
                "دو آینه", "دو چرخش، یک مسیر تازه",
                "هر دو آینه را طوری بچرخان که نور به کریستال برسد.",
                2, Direction.RIGHT, 2,
                ".........",
                "S...../..",
                "..#......",
                "..#......",
                "..#......",
                "....../.C",
                "........."
        ).chapter(1).difficulty(2).verifiedMinMoves(2)
         .verifiedSolution("هر دو آینهٔ (6,1) و (6,5) را به '\\' بچرخان.")
         .tutorial("دو چرخش").build());

        ALL.add(Level.builder(
                "گذر از سنگها", "مسیر باریک میان دیوارها",
                "سه آینه را تنظیم کن تا نور از میان موانع بگذرد.",
                3, Direction.RIGHT, 3,
                ".........",
                "..\\.../..",
                "....##...",
                "....##...",
                "S.\\..#.#.",
                "......C..",
                "........."
        ).chapter(1).difficulty(3).verifiedMinMoves(3)
         .verifiedSolution("آینهها: (2,4)='/'، (2,1)='/'، (6,1)='\\'.")
         .tutorial("مسیر باریک").build());

        ALL.add(Level.builder(
                "سه کریستال", "یک پرتو، سه هدف",
                "شکافندهها پرتو را تقسیم میکنند. هر دو را بچرخان.",
                4, Direction.RIGHT, 2,
                "...C.....",
                "...p...C.",
                ".........",
                "S..p....C",
                ".........",
                "..#...#..",
                "........."
        ).chapter(1).difficulty(3).verifiedMinMoves(2)
         .verifiedSolution("هر دو شکافندهٔ (3,3) و (3,1) را به '/' بچرخان.")
         .tutorial("تقسیم پرتو").build());

        ALL.add(Level.builder(
                "شکاف نور", "همهٔ آموختهها در یک معما",
                "آینهٔ متحرک را به ردیف بالا بکش و سپس آن را بچرخان.",
                5, Direction.RIGHT, 5,
                "...........",
                "..\\.....m..",
                "........#..",
                "S.\\###.#...",
                "......p..C.",
                "...........",
                "......C...."
        ).allow(8, 1, new int[][] { {4,1}, {5,1}, {6,1}, {7,1}, {8,1} })
         .chapter(1).difficulty(5).verifiedMinMoves(4)
         .verifiedSolution("(2,3)='/'، (2,1)='/'، آینهٔ متحرک به (6,1) و '\\'، شکافنده '\\'.")
         .tutorial("ترکیب مکانیکها").build());

        // ── بخش دوم: مشاهده، پیشبینی و انتخاب مسیر (۶–۱۰) ──
        ALL.add(Level.builder(
                "آینهٔ سرگردان", "آینه را به جای درست بکش",
                "آینهٔ متحرک را به ردیف کریستال بکش و آن را بچرخان.",
                6, Direction.RIGHT, 2,
                "....C..",
                ".......",
                "S....n.",
                ".......",
                "......."
        ).allow(5, 2, new int[][] { {3,2}, {4,2}, {5,2} })
         .chapter(2).difficulty(4).verifiedMinMoves(2)
         .verifiedSolution("آینه به (4,2) کشیده شود و به '/' چرخانده شود.")
         .tutorial("جابهجایی آینه").build());

        ALL.add(Level.builder(
                "دو انتخاب", "تنها یک بازتاب درست است",
                "هر آینه را طوری بچرخان که پرتو به کریستال برسد.",
                7, Direction.RIGHT, 2,
                "....\\...C",
                ".........",
                "S...\\....",
                ".........",
                "....#...."
        ).chapter(2).difficulty(5).verifiedMinMoves(2)
         .verifiedSolution("هر دو آینهٔ (4,2) و (4,0) به '/' چرخانده شوند.")
         .tutorial("پیشبینی بازتاب").build());

        ALL.add(Level.builder(
                "زنجیرهٔ بازتاب", "چهار چرخش، یک مسیر",
                "چهار آینه را پشت سر هم تنظیم کن.",
                8, Direction.RIGHT, 2,
                ".........",
                "..\\...\\..",
                ".........",
                ".........",
                "S.\\...\\.C",
                "........."
        ).chapter(2).difficulty(7).verifiedMinMoves(2)
         .verifiedSolution("تنها (2,4) و (2,1) به '/' چرخانده میشوند؛ دو آینهٔ سمت راست از قبل درستاند.")
         .tutorial("زنجیره").build());

        ALL.add(Level.builder(
                "دو کریستال", "یک پرتو، دو هدف",
                "شکافنده را بچرخان تا پرتو هم راست و هم بالا برود.",
                9, Direction.RIGHT, 1,
                "...C.....",
                ".........",
                ".........",
                "S..p....C",
                "........."
        ).chapter(2).difficulty(6).verifiedMinMoves(1)
         .verifiedSolution("شکافندهٔ (3,3) به '/' چرخانده شود.")
         .tutorial("تقسیم پرتو").build());

        ALL.add(Level.builder(
                "آزمون نخست", "آموختهها در هم تنیدهاند",
                "آینه و شکافنده را تنظیم کن تا هر دو کریستال روشن شوند.",
                10, Direction.RIGHT, 2,
                "..C......",
                ".........",
                "..p....C.",
                ".........",
                "S.\\......",
                "........."
        ).chapter(2).difficulty(8).verifiedMinMoves(2)
         .verifiedSolution("آینهٔ (2,4) و شکافندهٔ (2,2) هر دو به '/' چرخانده شوند.")
         .tutorial("ترکیب آغازین").build());

        // ── بخش سوم: برنامهریزی چندمرحلهای (۱۱–۱۵) ──
        ALL.add(Level.builder(
                "منشعب", "سه هدف، یک منبع",
                "پرتو را از دو شکافنده عبور بده تا سه کریستال فعال شوند.",
                11, Direction.RIGHT, 3,
                "..C........",
                "..p.....C..",
                "...........",
                "..p.......C",
                "S.\\........",
                "...........",
                "..........."
        ).chapter(3).difficulty(10).verifiedMinMoves(3)
         .verifiedSolution("آینهٔ (2,4) و هر دو شکافنده به '/' چرخانده شوند.")
         .tutorial("شاخهها").build());

        ALL.add(Level.builder(
                "دو دروازه", "دروازهها را باز کن",
                "دروازههای بسته نور را متوقف میکنند؛ با لمس آنها را باز کن.",
                12, Direction.RIGHT, 3,
                "...C.....",
                "...G.....",
                ".........",
                "S..p..G.C",
                ".........",
                ".........",
                "........."
        ).chapter(3).difficulty(11).verifiedMinMoves(3)
         .verifiedSolution("شکافندهٔ (3,3) به '/' و هر دو دروازه باز شوند.")
         .tutorial("دروازه نور").build());

        ALL.add(Level.builder(
                "دروازهٔ نور", "اول مسیر، سپس عبور",
                "آینه را بچرخان و دروازه را باز کن تا نور به کریستال برسد.",
                13, Direction.RIGHT, 2,
                "...C.....",
                "...G.....",
                ".........",
                "S..\\.....",
                ".........",
                ".........",
                "........."
        ).chapter(3).difficulty(9).verifiedMinMoves(2)
         .verifiedSolution("آینهٔ (3,3) به '/' چرخانده و دروازهٔ (3,1) باز شود.")
         .tutorial("دروازه").build());

        ALL.add(Level.builder(
                "مسیر فیلترشده", "هم مسیر، هم دروازه",
                "آینه و شکافنده را تنظیم کن و دروازه را باز بگذار.",
                14, Direction.RIGHT, 3,
                "..C......",
                ".........",
                "..p...G.C",
                ".........",
                "S.\\......",
                ".........",
                "........."
        ).chapter(3).difficulty(12).verifiedMinMoves(3)
         .verifiedSolution("آینهٔ (2,4) و شکافندهٔ (2,2) به '/' و دروازهٔ (6,2) باز.")
         .tutorial("ترکیب دروازه").build());

        ALL.add(Level.builder(
                "آزمون دوم", "پنج قطعه، یک تصمیم",
                "آینهٔ متحرک، دروازه و شکافنده را هماهنگ کن.",
                15, Direction.RIGHT, 5,
                "........C..",
                "...........",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "..........."
        ).allow(6, 2, new int[][] { {2,2}, {3,2}, {4,2}, {5,2}, {6,2} })
         .chapter(3).difficulty(14).verifiedMinMoves(5)
         .verifiedSolution("آینهٔ (2,4)='/'، متحرک به (2,2) و '/'، دروازه باز، شکافنده='/'.")
         .tutorial("برنامهریزی").build());

        // ── بخش چهارم: تسلط و چالش پیشرفته (۱۶–۱۹) ──
        ALL.add(Level.builder(
                "دو مسیر، یک تصمیم", "یک تغییر، دو شاخه",
                "دو شکافنده و یک دروازه باید همزمان درست باشند.",
                16, Direction.RIGHT, 3,
                "...C.......",
                "...p...G..C",
                "...........",
                "S..p......C",
                "...........",
                "...........",
                "..........."
        ).chapter(4).difficulty(15).verifiedMinMoves(3)
         .verifiedSolution("دو شکافنده به '/' و دروازهٔ (7,1) باز.")
         .tutorial("وابستگی شاخهها").build());

        ALL.add(Level.builder(
                "آزمون شبکه", "چهار قطعه در دو شاخه",
                "هر شاخهٔ نور باید به کریستال خود برسد.",
                17, Direction.RIGHT, 4,
                "..\\...C..",
                ".........",
                "..p.../..",
                ".........",
                "S.\\...C..",
                ".........",
                "........."
        ).chapter(4).difficulty(16).verifiedMinMoves(4)
         .verifiedSolution("(2,4)='/'، (2,2)='/'، (6,2)='\\'، (2,0)='/'.")
         .tutorial("دو شاخه").build());

        ALL.add(Level.builder(
                "شبکهٔ نور", "سه کریستال و دو شکافنده",
                "تمام شاخهها و دروازه را هماهنگ کن.",
                18, Direction.RIGHT, 4,
                "..C...C....",
                "...........",
                "..p...p.G.C",
                "...........",
                "S.\\........",
                "...........",
                "..........."
        ).chapter(4).difficulty(17).verifiedMinMoves(4)
         .verifiedSolution("آینه و دو شکافنده به '/' و دروازهٔ (8,2) باز.")
         .tutorial("شبکه").build());

        ALL.add(Level.builder(
                "پیشدرآمد پایانی", "آخرین آزمون پیش از قلب شکاف",
                "آینهٔ متحرک، دو دروازه و شکافنده را با هم تنظیم کن.",
                19, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "..........."
        ).allow(6, 2, new int[][] { {2,2}, {3,2}, {4,2}, {5,2}, {6,2} })
         .chapter(4).difficulty(19).verifiedMinMoves(6)
         .verifiedSolution("آینه='/'، متحرک به (2,2) و '/'، دو دروازه باز، شکافنده='/'.")
         .tutorial("تسلط").build());

        // ── بخش پنجم: پایان فصل اول ──
        ALL.add(Level.builder(
                "قلب شکاف نور", "پایان فصل اول",
                "همهٔ مهارتهای خود را در بزرگترین معما به کار بگیر.",
                20, Direction.RIGHT, 7,
                ".........C...",
                ".........p.GC",
                ".....G..np..C",
                ".............",
                "S.\\..........",
                ".............",
                ".............",
                ".............",
                "............."
        ).allow(8, 2, new int[][] { {2,2}, {3,2}, {4,2}, {5,2}, {6,2}, {7,2}, {8,2} })
         .chapter(5).difficulty(20).verifiedMinMoves(7)
         .verifiedSolution("آینه='/'، متحرک به (2,2) و '/'، دو دروازه باز، دو شکافنده='/'.")
         .tutorial("پایان فصل").build());
    }

    private Levels() {}

    public static int count() { return ALL.size(); }
    public static Level get(int index) { return ALL.get(index); }

    /**olus برگشت پذیر: کپی تازه از مرحله (برای شروع مجدد). */
    public static Level copy(int index) { return get(index); }
}
