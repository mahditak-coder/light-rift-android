package com.lightrift.game.core;

/** وضعیت یک مرحله در حین بازی: زاویهٔ آینهها، تعداد حرکت و نتیجهٔ ردیابی. */
public final class Session {
    public final Level level;
    public final boolean[] slash;
    public final int[] mirrorC;
    public final int[] mirrorR;
    public final float[] visualAngle;
    public final float[] glow;

    public int moves = 0;
    public int hintsUsed = 0;
    public BeamTracer.Trace trace;
    public boolean won = false;
    public long winTime = -1;

    public Session(Level level) {
        this.level = level;
        int n = level.pieces.size();
        int m = level.mirrors.size();
        this.slash = new boolean[n];
        this.visualAngle = new float[n];
        this.glow = new float[n];
        this.mirrorC = new int[m];
        this.mirrorR = new int[m];
        for (int i = 0; i < n; i++) {
            slash[i] = level.pieces.get(i).slash;
            visualAngle[i] = slash[i] ? 0f : 1f; // 0="/" , 1="\"
            glow[i] = 0f;
        }
        for (int i = 0; i < m; i++) {
            Level.Piece p = level.mirrors.get(i);
            mirrorC[i] = p.homeC;
            mirrorR[i] = p.homeR;
        }
        recalc();
    }

    public void recalc() {
        trace = BeamTracer.trace(level, slash, mirrorC, mirrorR);
        won = trace.won();
        if (won && winTime < 0) winTime = System.currentTimeMillis();
        if (!won) winTime = -1;
    }

    /** چرخش آینه یا شکافنده. true یعنی وضعیت تغییر کرد. */
    public boolean rotate(int pieceId) {
        if (pieceId < 0 || pieceId >= slash.length) return false;
        Level.Piece p = level.pieces.get(pieceId);
        if (p.kind == Level.KIND_CRYSTAL || p.kind == Level.KIND_FILTER) return false;
        slash[pieceId] = !slash[pieceId];
        moves++;
        recalc();
        return true;
    }

    /** جابهجایی آینهٔ متحرک بدون شمارش حرکت (برای کشیدن لحظهای). */
    public boolean previewMove(int mirrorIdx, int c, int r) {
        if (mirrorIdx < 0 || mirrorIdx >= mirrorC.length) return false;
        Level.Piece p = level.mirrors.get(mirrorIdx);
        if (!p.movable || p.allowed == null) return false;
        boolean allowed = false;
        for (int[] cell : p.allowed) if (cell[0] == c && cell[1] == r) { allowed = true; break; }
        if (!allowed) return false;
        if (occupiedByOther(mirrorIdx, c, r)) return false;
        if (mirrorC[mirrorIdx] == c && mirrorR[mirrorIdx] == r) return false;
        mirrorC[mirrorIdx] = c;
        mirrorR[mirrorIdx] = r;
        recalc();
        return true;
    }

    /** تکمیل یک جابهجایی: یک حرکت حساب میشود. */
    public void commitMove() { moves++; recalc(); }

    private boolean occupiedByOther(int mirrorIdx, int c, int r) {
        if (level.walls[c][r]) return true;
        if (level.sourceC == c && level.sourceR == r) return true;
        for (Level.Piece p : level.pieces) {
            if (p.kind == Level.KIND_CRYSTAL || p.kind == Level.KIND_SPLITTER
                    || p.kind == Level.KIND_GATE || p.kind == Level.KIND_FILTER) {
                if (p.homeC == c && p.homeR == r) return true;
            }
        }
        for (int i = 0; i < mirrorC.length; i++) {
            if (i != mirrorIdx && mirrorC[i] == c && mirrorR[i] == r) return true;
        }
        return false;
    }

    public int stars() {
        if (!won) return 0;
        if (moves <= level.par) return 3;
        if (moves <= level.par * 2) return 2;
        return 1;
    }

    public void useHint() { hintsUsed++; }

    public void reset() {
        for (int i = 0; i < level.pieces.size(); i++) {
            Level.Piece p = level.pieces.get(i);
            slash[i] = p.slash;
            visualAngle[i] = slash[i] ? 0f : 1f;
        }
        for (int i = 0; i < mirrorC.length; i++) {
            mirrorC[i] = level.mirrors.get(i).homeC;
            mirrorR[i] = level.mirrors.get(i).homeR;
        }
        moves = 0;
        hintsUsed = 0;
        won = false;
        winTime = -1;
        recalc();
    }

    public int pieceIdAt(int c, int r) {
        for (Level.Piece p : level.pieces) {
            if (p.kind == Level.KIND_CRYSTAL || p.kind == Level.KIND_SPLITTER
                    || p.kind == Level.KIND_GATE || p.kind == Level.KIND_FILTER) {
                if (p.homeC == c && p.homeR == r) return p.id;
            }
        }
        for (int i = 0; i < mirrorC.length; i++) {
            if (mirrorC[i] == c && mirrorR[i] == r) return level.mirrors.get(i).id;
        }
        return -1;
    }

    public int mirrorIndexForPiece(int pieceId) {
        for (int i = 0; i < mirrorC.length; i++) {
            if (level.mirrors.get(i).id == pieceId) return i;
        }
        return -1;
    }
}
