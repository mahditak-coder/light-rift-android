package com.lightrift.game.core;

/** چهار جهت اصلی و قواعد بازتاب آینه. */
public final class Direction {
    public static final int RIGHT = 0;
    public static final int DOWN = 1;
    public static final int LEFT = 2;
    public static final int UP = 3;

    public static final int[] DX = { 1, 0, -1, 0 };
    public static final int[] DY = { 0, 1, 0, -1 };

    private static final int[] SLASH = { UP, LEFT, DOWN, RIGHT };   //  /
    private static final int[] BACKSLASH = { DOWN, RIGHT, UP, LEFT }; //  \

    private Direction() {}

    /** بازتاب پرتو relative به آینه. slash=true یعنی آینه "/". */
    public static int reflect(int dir, boolean slash) {
        return (slash ? SLASH : BACKSLASH)[dir];
    }
}
