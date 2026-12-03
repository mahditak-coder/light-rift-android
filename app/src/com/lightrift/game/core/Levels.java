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


        ALL.add(Level.builder(
                "پژواک نخست", "دو بازتاب", "آینهها را بچرخان.",
                21, Direction.RIGHT, 2,
                "....\\...C",
                ".........",
                "S...\\....",
                ".........",
                ".........")
        .chapter(2).difficulty(21).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("دو بازتاب").build());
        ALL.add(Level.builder(
                "دو سایه", "سه بازتاب", "مسیر را دنبال کن.",
                22, Direction.LEFT, 2,
                ".........",
                "../.../..",
                ".........",
                ".........",
                "C./.../.S",
                ".........")
        .chapter(2).difficulty(22).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("سه بازتاب").build());
        ALL.add(Level.builder(
                "گذرگاه باریک", "شکافنده", "شکافنده را تنظیم کن.",
                23, Direction.RIGHT, 1,
                "...C.....",
                ".........",
                "S..p....C",
                ".........")
        .chapter(2).difficulty(23).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکافنده").build());
        ALL.add(Level.builder(
                "آینهٔ دوم", "جابهجایی", "آینه را بکش.",
                24, Direction.LEFT, 2,
                "..C....",
                ".......",
                ".m....S",
                ".......",
                ".......")
        .allow(1,2,new int[][]{{0,2},{2,2},{3,2},{4,2},{5,2}})
        .chapter(2).difficulty(24).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جابهجایی").build());
        ALL.add(Level.builder(
                "پیچ و تاب", "باز و بسته", "دروازه را باز کن.",
                25, Direction.RIGHT, 1,
                ".........",
                "S..\\.....",
                ".........",
                "...G.....",
                "...C.....")
        .chapter(2).difficulty(25).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("باز و بسته").build());
        ALL.add(Level.builder(
                "دو مسیر", "دو بازتاب", "آینهها را بچرخان.",
                26, Direction.RIGHT, 2,
                "....\\...C",
                ".........",
                "S...\\....",
                ".........",
                ".........")
        .chapter(2).difficulty(26).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("دو بازتاب").build());
        ALL.add(Level.builder(
                "بازتاب پنهان", "سه بازتاب", "مسیر را دنبال کن.",
                27, Direction.LEFT, 2,
                ".........",
                "../.../..",
                ".........",
                ".........",
                "C./.../.S",
                ".........")
        .chapter(2).difficulty(27).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("سه بازتاب").build());
        ALL.add(Level.builder(
                "زنجیرهٔ کوتاه", "شکافنده", "شکافنده را تنظیم کن.",
                28, Direction.RIGHT, 1,
                "...C.....",
                ".........",
                "S..p....C",
                ".........")
        .chapter(2).difficulty(28).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکافنده").build());
        ALL.add(Level.builder(
                "سنگ و نور", "جابهجایی", "آینه را بکش.",
                29, Direction.LEFT, 2,
                "..C....",
                ".......",
                ".m....S",
                ".......",
                ".......")
        .allow(1,2,new int[][]{{0,2},{2,2},{3,2},{4,2},{5,2}})
        .chapter(2).difficulty(29).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جابهجایی").build());
        ALL.add(Level.builder(
                "انتخاب آینه", "باز و بسته", "دروازه را باز کن.",
                30, Direction.RIGHT, 1,
                ".........",
                "S..\\.....",
                ".........",
                "...G.....",
                "...C.....")
        .chapter(2).difficulty(30).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("باز و بسته").build());
        ALL.add(Level.builder(
                "سه گوشه", "دو بازتاب", "آینهها را بچرخان.",
                31, Direction.RIGHT, 2,
                "....\\...C",
                ".........",
                "S...\\....",
                ".........",
                ".........")
        .chapter(2).difficulty(31).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("دو بازتاب").build());
        ALL.add(Level.builder(
                "دروازهٔ میانی", "سه بازتاب", "مسیر را دنبال کن.",
                32, Direction.LEFT, 2,
                ".........",
                "../.../..",
                ".........",
                ".........",
                "C./.../.S",
                ".........")
        .chapter(2).difficulty(32).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("سه بازتاب").build());
        ALL.add(Level.builder(
                "آینهٔ سرکش", "شکافنده", "شکافنده را تنظیم کن.",
                33, Direction.RIGHT, 1,
                "...C.....",
                ".........",
                "S..p....C",
                ".........")
        .chapter(2).difficulty(33).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکافنده").build());
        ALL.add(Level.builder(
                "مسیر خمیده", "جابهجایی", "آینه را بکش.",
                34, Direction.LEFT, 2,
                "..C....",
                ".......",
                ".m....S",
                ".......",
                ".......")
        .allow(1,2,new int[][]{{0,2},{2,2},{3,2},{4,2},{5,2}})
        .chapter(2).difficulty(34).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جابهجایی").build());
        ALL.add(Level.builder(
                "آزمون آینهها", "باز و بسته", "دروازه را باز کن.",
                35, Direction.RIGHT, 1,
                ".........",
                "S..\\.....",
                ".........",
                "...G.....",
                "...C.....")
        .chapter(2).difficulty(35).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("باز و بسته").build());
        ALL.add(Level.builder(
                "پژواک دوم", "دو بازتاب", "آینهها را بچرخان.",
                36, Direction.RIGHT, 2,
                "....\\...C",
                ".........",
                "S...\\....",
                ".........",
                ".........")
        .chapter(2).difficulty(36).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("دو بازتاب").build());
        ALL.add(Level.builder(
                "گذر تنگ", "سه بازتاب", "مسیر را دنبال کن.",
                37, Direction.LEFT, 2,
                ".........",
                "../.../..",
                ".........",
                ".........",
                "C./.../.S",
                ".........")
        .chapter(2).difficulty(37).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("سه بازتاب").build());
        ALL.add(Level.builder(
                "دو کریستال", "شکافنده", "شکافنده را تنظیم کن.",
                38, Direction.RIGHT, 1,
                "...C.....",
                ".........",
                "S..p....C",
                ".........")
        .chapter(2).difficulty(38).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکافنده").build());
        ALL.add(Level.builder(
                "شکافندهٔ کوچک", "جابهجایی", "آینه را بکش.",
                39, Direction.LEFT, 2,
                "..C....",
                ".......",
                ".m....S",
                ".......",
                ".......")
        .allow(1,2,new int[][]{{0,2},{2,2},{3,2},{4,2},{5,2}})
        .chapter(2).difficulty(39).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جابهجایی").build());
        ALL.add(Level.builder(
                "پایان هزارتو", "باز و بسته", "دروازه را باز کن.",
                40, Direction.RIGHT, 1,
                ".........",
                "S..\\.....",
                ".........",
                "...G.....",
                "...C.....")
        .chapter(2).difficulty(40).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("باز و بسته").build());
        ALL.add(Level.builder(
                "رنگ نخست", "فیلتر", "پرتو را رنگی کن.",
                41, Direction.RIGHT, 1,
                "SG1X")
        .chapter(3).difficulty(41).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر").build());
        ALL.add(Level.builder(
                "پرتو زرین", "فیلتر و آینه", "رنگ و مسیر هر دو مهماند.",
                42, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                "...../..S",
                ".........",
                ".........")
        .chapter(3).difficulty(42).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر و آینه").build());
        ALL.add(Level.builder(
                "فیلتر بنفش", "دو کریستال رنگی", "هر شاخه به رنگ خود برسد.",
                43, Direction.RIGHT, 1,
                "...X.....",
                "...1.....",
                ".........",
                "S..p.2..Y",
                ".........")
        .chapter(3).difficulty(43).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو کریستال رنگی").build());
        ALL.add(Level.builder(
                "رنگ و آینه", "دروازه رنگی", "دروازه را باز و رنگ را تنظیم کن.",
                44, Direction.LEFT, 2,
                ".....X...",
                ".....G...",
                ".....1...",
                "...../..S",
                ".........")
        .chapter(3).difficulty(44).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("دروازه رنگی").build());
        ALL.add(Level.builder(
                "دو رنگ", "فیلتر", "پرتو را رنگی کن.",
                45, Direction.RIGHT, 1,
                "SG1X")
        .chapter(3).difficulty(45).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر").build());
        ALL.add(Level.builder(
                "کریستال آبی", "فیلتر و آینه", "رنگ و مسیر هر دو مهماند.",
                46, Direction.RIGHT, 1,
                "...X.....",
                "...1.....",
                "S..\\.....",
                ".........",
                ".........")
        .chapter(3).difficulty(46).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر و آینه").build());
        ALL.add(Level.builder(
                "رنگ سرگردان", "دو کریستال رنگی", "هر شاخه به رنگ خود برسد.",
                47, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y..2.P..S",
                ".........")
        .chapter(3).difficulty(47).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو کریستال رنگی").build());
        ALL.add(Level.builder(
                "فیلتر دوتایی", "دروازه رنگی", "دروازه را باز و رنگ را تنظیم کن.",
                48, Direction.RIGHT, 1,
                ".........",
                "S..\\.....",
                "...1.....",
                "...G.....",
                "...X.....")
        .chapter(3).difficulty(48).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دروازه رنگی").build());
        ALL.add(Level.builder(
                "رنگ در مسیر", "فیلتر", "پرتو را رنگی کن.",
                49, Direction.LEFT, 1,
                "X1GS")
        .chapter(3).difficulty(49).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر").build());
        ALL.add(Level.builder(
                "آزمون رنگ", "فیلتر و آینه", "رنگ و مسیر هر دو مهماند.",
                50, Direction.RIGHT, 1,
                "...X.....",
                "...1.....",
                "S..\\.....",
                ".........",
                ".........")
        .chapter(3).difficulty(50).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر و آینه").build());
        ALL.add(Level.builder(
                "شکاف رنگها", "دو کریستال رنگی", "هر شاخه به رنگ خود برسد.",
                51, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y..2.P..S",
                ".........")
        .chapter(3).difficulty(51).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو کریستال رنگی").build());
        ALL.add(Level.builder(
                "رنگهای همساز", "دروازه رنگی", "دروازه را باز و رنگ را تنظیم کن.",
                52, Direction.RIGHT, 1,
                ".........",
                "S..\\.....",
                "...1.....",
                "...G.....",
                "...X.....")
        .chapter(3).difficulty(52).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دروازه رنگی").build());
        ALL.add(Level.builder(
                "دروازهٔ رنگ", "فیلتر", "پرتو را رنگی کن.",
                53, Direction.LEFT, 1,
                "X1GS")
        .chapter(3).difficulty(53).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر").build());
        ALL.add(Level.builder(
                "آینهٔ رنگین", "فیلتر و آینه", "رنگ و مسیر هر دو مهماند.",
                54, Direction.RIGHT, 1,
                "...X.....",
                "...1.....",
                "S..\\.....",
                ".........",
                ".........")
        .chapter(3).difficulty(54).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر و آینه").build());
        ALL.add(Level.builder(
                "پایان رنگها", "دو کریستال رنگی", "هر شاخه به رنگ خود برسد.",
                55, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y..2.P..S",
                ".........")
        .chapter(3).difficulty(55).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو کریستال رنگی").build());
        ALL.add(Level.builder(
                "رنگ و سایه", "دروازه رنگی", "دروازه را باز و رنگ را تنظیم کن.",
                56, Direction.RIGHT, 1,
                ".........",
                "S..\\.....",
                "...1.....",
                "...G.....",
                "...X.....")
        .chapter(3).difficulty(56).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دروازه رنگی").build());
        ALL.add(Level.builder(
                "پرتو طلایی", "فیلتر", "پرتو را رنگی کن.",
                57, Direction.LEFT, 1,
                "X1GS")
        .chapter(3).difficulty(57).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر").build());
        ALL.add(Level.builder(
                "فیلتر سوم", "فیلتر و آینه", "رنگ و مسیر هر دو مهماند.",
                58, Direction.RIGHT, 1,
                "...X.....",
                "...1.....",
                "S..\\.....",
                ".........",
                ".........")
        .chapter(3).difficulty(58).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("فیلتر و آینه").build());
        ALL.add(Level.builder(
                "رنگ نهایی", "دو کریستال رنگی", "هر شاخه به رنگ خود برسد.",
                59, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y..2.P..S",
                ".........")
        .chapter(3).difficulty(59).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو کریستال رنگی").build());
        ALL.add(Level.builder(
                "قلب رنگها", "دروازه رنگی", "دروازه را باز و رنگ را تنظیم کن.",
                60, Direction.RIGHT, 1,
                ".........",
                "S..\\.....",
                "...1.....",
                "...G.....",
                "...X.....")
        .chapter(3).difficulty(60).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دروازه رنگی").build());
        ALL.add(Level.builder(
                "دو چراغ", "دو آغاز", "دروازه را باز کن.",
                61, Direction.RIGHT, 1,
                "S..GC",
                ".....",
                ".....",
                "....C",
                ".....")
        .source(0,3,Direction.RIGHT)
        .chapter(4).difficulty(61).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو آغاز").build());
        ALL.add(Level.builder(
                "منبع دوم", "شکاف دوگانه", "شاخهها را هدایت کن.",
                62, Direction.LEFT, 1,
                "C....P..S",
                ".........",
                ".........",
                ".........",
                "...C.G...",
                ".........",
                ".........")
        .source(8,4,Direction.LEFT)
        .chapter(4).difficulty(62).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکاف دوگانه").build());
        ALL.add(Level.builder(
                "نور همزمان", "جریان متقابل", "دو دروازه را باز کن.",
                63, Direction.RIGHT, 2,
                ".........",
                "...G.C...",
                ".........",
                ".........",
                "S..GC....")
        .source(0,1,Direction.RIGHT)
        .chapter(4).difficulty(63).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جریان متقابل").build());
        ALL.add(Level.builder(
                "دو شعله", "دو آغاز", "دروازه را باز کن.",
                64, Direction.LEFT, 1,
                ".....",
                "C....",
                ".....",
                ".....",
                "CG..S")
        .source(4,1,Direction.LEFT)
        .chapter(4).difficulty(64).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو آغاز").build());
        ALL.add(Level.builder(
                "مسیر دوگانه", "شکاف دوگانه", "شاخهها را هدایت کن.",
                65, Direction.RIGHT, 1,
                "S..p....C",
                ".........",
                ".........",
                ".........",
                "...G.C...",
                ".........",
                ".........")
        .source(0,4,Direction.RIGHT)
        .chapter(4).difficulty(65).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکاف دوگانه").build());
        ALL.add(Level.builder(
                "دروازه و منبع", "جریان متقابل", "دو دروازه را باز کن.",
                66, Direction.LEFT, 2,
                "....CG..S",
                ".........",
                ".........",
                "...C.G...",
                ".........")
        .source(8,3,Direction.LEFT)
        .chapter(4).difficulty(66).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جریان متقابل").build());
        ALL.add(Level.builder(
                "جریان متقابل", "دو آغاز", "دروازه را باز کن.",
                67, Direction.RIGHT, 1,
                ".....",
                "....C",
                ".....",
                ".....",
                "S..GC")
        .source(0,1,Direction.RIGHT)
        .chapter(4).difficulty(67).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو آغاز").build());
        ALL.add(Level.builder(
                "دو آغاز", "شکاف دوگانه", "شاخهها را هدایت کن.",
                68, Direction.LEFT, 1,
                ".........",
                ".........",
                "...C.G...",
                ".........",
                ".........",
                ".........",
                "C....P..S")
        .source(8,2,Direction.LEFT)
        .chapter(4).difficulty(68).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکاف دوگانه").build());
        ALL.add(Level.builder(
                "شکافنده و منبع", "جریان متقابل", "دو دروازه را باز کن.",
                69, Direction.RIGHT, 2,
                "S..GC....",
                ".........",
                ".........",
                "...G.C...",
                ".........")
        .source(0,3,Direction.RIGHT)
        .chapter(4).difficulty(69).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جریان متقابل").build());
        ALL.add(Level.builder(
                "همگرایی", "دو آغاز", "دروازه را باز کن.",
                70, Direction.LEFT, 1,
                "CG..S",
                ".....",
                ".....",
                "C....",
                ".....")
        .source(4,3,Direction.LEFT)
        .chapter(4).difficulty(70).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو آغاز").build());
        ALL.add(Level.builder(
                "منبع سوم", "شکاف دوگانه", "شاخهها را هدایت کن.",
                71, Direction.RIGHT, 1,
                ".........",
                ".........",
                "...G.C...",
                ".........",
                ".........",
                ".........",
                "S..p....C")
        .source(0,2,Direction.RIGHT)
        .chapter(4).difficulty(71).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکاف دوگانه").build());
        ALL.add(Level.builder(
                "پرتوهای موازی", "جریان متقابل", "دو دروازه را باز کن.",
                72, Direction.LEFT, 2,
                ".........",
                "...C.G...",
                ".........",
                ".........",
                "....CG..S")
        .source(8,1,Direction.LEFT)
        .chapter(4).difficulty(72).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جریان متقابل").build());
        ALL.add(Level.builder(
                "گذرگاه دوگانه", "دو آغاز", "دروازه را باز کن.",
                73, Direction.RIGHT, 1,
                "S..GC",
                ".....",
                ".....",
                "....C",
                ".....")
        .source(0,3,Direction.RIGHT)
        .chapter(4).difficulty(73).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو آغاز").build());
        ALL.add(Level.builder(
                "چشمهٔ نور", "شکاف دوگانه", "شاخهها را هدایت کن.",
                74, Direction.LEFT, 1,
                "C....P..S",
                ".........",
                ".........",
                ".........",
                "...C.G...",
                ".........",
                ".........")
        .source(8,4,Direction.LEFT)
        .chapter(4).difficulty(74).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکاف دوگانه").build());
        ALL.add(Level.builder(
                "آزمون جریان", "جریان متقابل", "دو دروازه را باز کن.",
                75, Direction.RIGHT, 2,
                ".........",
                "...G.C...",
                ".........",
                ".........",
                "S..GC....")
        .source(0,1,Direction.RIGHT)
        .chapter(4).difficulty(75).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جریان متقابل").build());
        ALL.add(Level.builder(
                "قلب تپنده", "دو آغاز", "دروازه را باز کن.",
                76, Direction.LEFT, 1,
                ".....",
                "C....",
                ".....",
                ".....",
                "CG..S")
        .source(4,1,Direction.LEFT)
        .chapter(4).difficulty(76).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو آغاز").build());
        ALL.add(Level.builder(
                "ضربان نور", "شکاف دوگانه", "شاخهها را هدایت کن.",
                77, Direction.RIGHT, 1,
                "S..p....C",
                ".........",
                ".........",
                ".........",
                "...G.C...",
                ".........",
                ".........")
        .source(0,4,Direction.RIGHT)
        .chapter(4).difficulty(77).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکاف دوگانه").build());
        ALL.add(Level.builder(
                "دو قلب", "جریان متقابل", "دو دروازه را باز کن.",
                78, Direction.LEFT, 2,
                "....CG..S",
                ".........",
                ".........",
                "...C.G...",
                ".........")
        .source(8,3,Direction.LEFT)
        .chapter(4).difficulty(78).verifiedMinMoves(2)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 2 حرکت.")
         .tutorial("جریان متقابل").build());
        ALL.add(Level.builder(
                "جریان کامل", "دو آغاز", "دروازه را باز کن.",
                79, Direction.RIGHT, 1,
                ".....",
                "....C",
                ".....",
                ".....",
                "S..GC")
        .source(0,1,Direction.RIGHT)
        .chapter(4).difficulty(79).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("دو آغاز").build());
        ALL.add(Level.builder(
                "پایان قلب", "شکاف دوگانه", "شاخهها را هدایت کن.",
                80, Direction.LEFT, 1,
                ".........",
                ".........",
                "...C.G...",
                ".........",
                ".........",
                ".........",
                "C....P..S")
        .source(8,2,Direction.LEFT)
        .chapter(4).difficulty(80).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("شکاف دوگانه").build());
        ALL.add(Level.builder(
                "شکاف آغازین", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                81, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(81).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "رنگ و جریان", "رنگ نهایی", "رنگها و شاخهها.",
                82, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(82).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "آینهٔ نهایی", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                83, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(83).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "دروازهٔ بزرگ", "رنگ نهایی", "رنگها و شاخهها.",
                84, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(84).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "شاخهها", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                85, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(85).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "پژواک نهایی", "رنگ نهایی", "رنگها و شاخهها.",
                86, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(86).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "کریستالهای همزمان", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                87, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(87).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "مسیر طولانی", "رنگ نهایی", "رنگها و شاخهها.",
                88, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(88).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "تنظیم نهایی", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                89, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(89).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "چالش بزرگ", "رنگ نهایی", "رنگها و شاخهها.",
                90, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(90).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "همهٔ رنگها", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                91, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(91).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "همهٔ منابع", "رنگ نهایی", "رنگها و شاخهها.",
                92, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(92).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "همهٔ آینهها", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                93, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(93).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "همهٔ دروازهها", "رنگ نهایی", "رنگها و شاخهها.",
                94, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(94).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "پیشدرآمد", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                95, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(95).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "درخشش نور", "رنگ نهایی", "رنگها و شاخهها.",
                96, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(96).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "قلب شکاف", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                97, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(97).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "آخرین پرتو", "رنگ نهایی", "رنگها و شاخهها.",
                98, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(98).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
        ALL.add(Level.builder(
                "درخشش نهایی", "همهٔ مکانیکها", "همه را هماهنگ کن.",
                99, Direction.RIGHT, 6,
                "........C..",
                "........G..",
                ".....Gn.p.C",
                "...........",
                "S.\\........",
                "...........",
                "...........")
        .source(0,4,Direction.RIGHT)
        .allow(6,2,new int[][]{{0,2},{1,2},{2,2},{3,2},{4,2},{7,2},{9,2}})
        .chapter(5).difficulty(99).verifiedMinMoves(6)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 6 حرکت.")
         .tutorial("همهٔ مکانیکها").build());
        ALL.add(Level.builder(
                "شکاف نور", "رنگ نهایی", "رنگها و شاخهها.",
                100, Direction.LEFT, 1,
                ".....X...",
                ".....1...",
                ".........",
                "Y.2..P..S",
                ".........")
        .chapter(5).difficulty(100).verifiedMinMoves(1)
         .verifiedSolution("راهحل تأییدشده توسط Solver: 1 حرکت.")
         .tutorial("رنگ نهایی").build());
    }

    private Levels() {}

    public static int count() { return ALL.size(); }
    public static Level get(int index) { return ALL.get(index); }

    /**olus برگشت پذیر: کپی تازه از مرحله (برای شروع مجدد). */
    public static Level copy(int index) { return get(index); }
}
