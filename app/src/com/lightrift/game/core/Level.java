package com.lightrift.game.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * دادهٔ یک مرحله. مراحل به صورت نقشهٔ متنی تعریف میشوند تا اضافه کردن
 * مرحلهٔ جدید بدون تغییر موتور بازی ممکن باشد.
 *
 *legend:
 *   .  سلول خالی
 *   #  دیوار (مانع نور)
 *   S  منبع نور (جهت در Levels تعیین میشود)
 *   /  آینه با زاویهٔ "/"
 *   \  آینه با زاویهٔ "\"
 *   m  آینهٔ متحرک با زاویهٔ "/"
 *   n  آینهٔ متحرک با زاویهٔ "\"
 *   P  شکافندهٔ نور با زاویهٔ "/"
 *   p  شکافندهٔ نور با زاویهٔ "\"
 *   C  کریستال هدف
 *   G  دروازهٔ بسته (با لمس باز میشود و نور از آن عبور میکند)
 *   g  دروازهٔ باز
 *   1/2/3  فیلتر رنگی (پرتو عبورکرده به رنگ مربوط تغییر میکند)
 *   X/Y/Z  کریستال هدف با رنگ ۱/۲/۳ (C کریستال بدون الزام رنگ)
 */
public final class Level {
    public static final int KIND_MIRROR = 1;
    public static final int KIND_SPLITTER = 2;
    public static final int KIND_CRYSTAL = 3;
    public static final int KIND_GATE = 4;
    public static final int KIND_FILTER = 5;

    public static final class Source {
        public final int c, r, dir;
        public Source(int c, int r, int dir) { this.c = c; this.r = r; this.dir = dir; }
    }

    public static final class Piece {
        public final int id;
        public final int kind;
        public final int homeC;
        public final int homeR;
        public boolean slash;
        public boolean movable;
        public int[][] allowed;
        public final int color;

        public Piece(int id, int kind, int c, int r, boolean slash, int color) {
            this.id = id;
            this.kind = kind;
            this.homeC = c;
            this.homeR = r;
            this.slash = slash;
            this.color = color;
        }

        public Piece(int id, int kind, int c, int r, boolean slash) {
            this(id, kind, c, r, slash, 0);
        }
    }

    public final String title;
    public final String subtitle;
    public final String hint;
    public final int number;
    public final int cols;
    public final int rows;
    public final int par;

    // مشخصات قابلگسترش مرحله (برای نقشه، دشواری و تست راهحل)
    public final int chapter;
    public final int difficulty;
    public final float mapX;
    public final float mapY;
    public final int verifiedMinMoves;
    public final String verifiedSolution;
    public final String tutorial;

    public final int sourceC;
    public final int sourceR;
    public final int sourceDir;
    public final List<Source> sources;
    public final boolean[][] walls;
    public final List<Piece> pieces;
    public final List<Piece> mirrors = new ArrayList<Piece>();
    public final List<Piece> splitters = new ArrayList<Piece>();
    public final List<Piece> crystals = new ArrayList<Piece>();
    public final List<Piece> gates = new ArrayList<Piece>();
    public final List<Piece> filters = new ArrayList<Piece>();

    private Level(Builder b) {
        this.title = b.title;
        this.subtitle = b.subtitle;
        this.hint = b.hint;
        this.number = b.number;
        this.par = b.par;
        this.chapter = b.chapter;
        this.difficulty = b.difficulty > 0 ? b.difficulty : b.number;
        this.mapX = b.mapX;
        this.mapY = b.mapY;
        this.verifiedMinMoves = b.verifiedMinMoves;
        this.verifiedSolution = b.verifiedSolution;
        this.tutorial = b.tutorial;
        this.cols = b.cols;
        this.rows = b.rows;
        this.sourceC = b.sourceC;
        this.sourceR = b.sourceR;
        this.sourceDir = b.sourceDir;
        this.sources = new ArrayList<Source>(b.extraSources);
        this.sources.add(0, new Source(b.sourceC, b.sourceR, b.sourceDir));
        this.walls = b.walls;
        this.pieces = b.pieces;
        for (Piece p : pieces) {
            if (p.kind == KIND_MIRROR) mirrors.add(p);
            else if (p.kind == KIND_SPLITTER) splitters.add(p);
            else if (p.kind == KIND_GATE) gates.add(p);
            else if (p.kind == KIND_FILTER) filters.add(p);
            else crystals.add(p);
        }
    }

    public int mirrorIndex(Piece p) { return mirrors.indexOf(p); }
    public int pieceCount() { return pieces.size(); }

    public static Builder builder(String title, String subtitle, String hint, int number,
                                  int sourceDir, int par, String... map) {
        return new Builder(title, subtitle, hint, number, sourceDir, par, map);
    }

    public static final class Builder {
        final String title, subtitle, hint;
        final int number, sourceDir, par;
        final int cols, rows;
        final boolean[][] walls;
        final List<Piece> pieces = new ArrayList<Piece>();
        int sourceC = -1, sourceR = -1;
        int nextId = 0;
        final List<Source> extraSources = new ArrayList<Source>();
        int chapter = 1, difficulty = -1, verifiedMinMoves = -1;
        float mapX = -1f, mapY = -1f;
        String verifiedSolution = "", tutorial = "";

        Builder(String title, String subtitle, String hint, int number,
                int sourceDir, int par, String... map) {
            this.title = title;
            this.subtitle = subtitle;
            this.hint = hint;
            this.number = number;
            this.sourceDir = sourceDir;
            this.par = par;
            this.rows = map.length;
            this.cols = map[0].length();
            this.walls = new boolean[cols][rows];
            for (int r = 0; r < rows; r++) {
                String row = map[r];
                if (row.length() != cols) throw new IllegalArgumentException("سطر نامعتبر در مرحله " + number + ": " + r);
                for (int c = 0; c < cols; c++) {
                    char ch = row.charAt(c);
                    switch (ch) {
                        case '.': break;
                        case '#': walls[c][r] = true; break;
                        case 'S': sourceC = c; sourceR = r; break;
                        case '/': pieces.add(new Piece(nextId++, KIND_MIRROR, c, r, true)); break;
                        case '\\': pieces.add(new Piece(nextId++, KIND_MIRROR, c, r, false)); break;
                        case 'm': pieces.add(new Piece(nextId++, KIND_MIRROR, c, r, true));
                                  pieces.get(pieces.size()-1).movable = true; break;
                        case 'n': pieces.add(new Piece(nextId++, KIND_MIRROR, c, r, false));
                                  pieces.get(pieces.size()-1).movable = true; break;
                        case 'P': pieces.add(new Piece(nextId++, KIND_SPLITTER, c, r, true)); break;
                        case 'p': pieces.add(new Piece(nextId++, KIND_SPLITTER, c, r, false)); break;
                        case 'C': pieces.add(new Piece(nextId++, KIND_CRYSTAL, c, r, false, 0)); break;
                        case 'X': pieces.add(new Piece(nextId++, KIND_CRYSTAL, c, r, false, 1)); break;
                        case 'Y': pieces.add(new Piece(nextId++, KIND_CRYSTAL, c, r, false, 2)); break;
                        case 'Z': pieces.add(new Piece(nextId++, KIND_CRYSTAL, c, r, false, 3)); break;
                        case '1': pieces.add(new Piece(nextId++, KIND_FILTER, c, r, false, 1)); break;
                        case '2': pieces.add(new Piece(nextId++, KIND_FILTER, c, r, false, 2)); break;
                        case '3': pieces.add(new Piece(nextId++, KIND_FILTER, c, r, false, 3)); break;
                        case 'G': pieces.add(new Piece(nextId++, KIND_GATE, c, r, false)); break;
                        case 'g': pieces.add(new Piece(nextId++, KIND_GATE, c, r, true)); break;
                        default: throw new IllegalArgumentException("نویسهٔ ناشناخته '" + ch + "'");
                    }
                }
            }
            if (sourceC < 0) throw new IllegalArgumentException("منبع نور وجود ندارد");
        }

        /** منبع نور اضافه (برای مراحل چندمنبعی). */
        public Builder source(int c, int r, int dir) {
            extraSources.add(new Source(c, r, dir));
            return this;
        }

        public Builder chapter(int v) { this.chapter = v; return this; }
        public Builder difficulty(int v) { this.difficulty = v; return this; }
        public Builder mapPosition(float x, float y) { this.mapX = x; this.mapY = y; return this; }
        public Builder verifiedMinMoves(int v) { this.verifiedMinMoves = v; return this; }
        public Builder verifiedSolution(String v) { this.verifiedSolution = v; return this; }
        public Builder tutorial(String v) { this.tutorial = v; return this; }

        /** سلولهای مجاز برای آینهٔ متحرک واقع در (c,r). */
        public Builder allow(int c, int r, int[][] cells) {
            Piece found = null;
            for (Piece p : pieces) {
                if (p.kind == KIND_MIRROR && p.movable && p.homeC == c && p.homeR == r) { found = p; break; }
            }
            if (found == null) throw new IllegalArgumentException("آینهٔ متحرکی در (" + c + "," + r + ") نیست");
            found.allowed = cells;
            return this;
        }

        public Level build() { return new Level(this); }
    }

    @Override public String toString() {
        return "Level " + number + ": " + title + " (" + cols + "x" + rows + ")";
    }
}
