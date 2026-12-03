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
    }

    private Levels() {}

    public static int count() { return ALL.size(); }
    public static Level get(int index) { return ALL.get(index); }

    /**olus برگشت پذیر: کپی تازه از مرحله (برای شروع مجدد). */
    public static Level copy(int index) { return get(index); }
}
