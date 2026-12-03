import com.lightrift.game.core.*;

public class DebugLevel {
    public static void main(String[] a) {
        Level L = Levels.get(4);
        System.out.println(L + " pieces=" + L.pieces.size() + " mirrors=" + L.mirrors.size()
            + " crystals=" + L.crystals.size() + " splits=" + L.splitters.size());
        for (Level.Piece p : L.pieces) System.out.println("  id=" + p.id + " kind=" + p.kind
            + " at=" + p.homeC + "," + p.homeR + " slash=" + p.slash + " movable=" + p.movable);
        boolean[] sl = new boolean[L.pieces.size()];
        for (Level.Piece p : L.pieces) sl[p.id] = p.slash;
        int[] mc = new int[L.mirrors.size()], mr = new int[L.mirrors.size()];
        for (int i=0;i<mc.length;i++){ mc[i]=L.mirrors.get(i).homeC; mr[i]=L.mirrors.get(i).homeR; }
        // intended solution
        for (Level.Piece p : L.mirrors) {
            if (p.homeC==2 && p.homeR==3) sl[p.id]=true;
            if (p.homeC==2 && p.homeR==1) sl[p.id]=true;
            if (p.movable) {
                int idx=L.mirrorIndex(p); mc[idx]=6; mr[idx]=1; sl[p.id]=false;
            }
        }
        for (Level.Piece p : L.splitters) sl[p.id] = false; // '\' -> down goes right
        BeamTracer.Trace t = BeamTracer.trace(L, sl, mc, mr);
        System.out.println("active=" + t.activeCount + "/" + t.crystalActive.length + " steps=" + t.steps);
        for (BeamTracer.Segment s : t.segments)
            System.out.printf("  (%.1f,%.1f) -> (%.1f,%.1f) d=%d%n", s.x1,s.y1,s.x2,s.y2,s.depth);
        for (int c=0;c<L.cols;c++){
            for(int r=0;r<L.rows;r++){
                char ch='.';
                if(L.walls[c][r]) ch='#';
                if(L.sourceC==c&&L.sourceR==r) ch='S';
                for(Level.Piece p:L.pieces){
                    int pc=p.homeC,pr=p.homeR;
                    if(p.kind==Level.KIND_MIRROR){ int i=L.mirrorIndex(p); pc=mc[i];pr=mr[i]; }
                    if(pc==c&&pr==r){
                        if(p.kind==Level.KIND_CRYSTAL) ch='C';
                        else if(p.kind==Level.KIND_SPLITTER) ch=sl[p.id]?'P':'p';
                        else ch=sl[p.id]?'/':'\\';
                    }
                }
                System.out.print(ch);
            }
            System.out.println();
        }
    }
}
