package android.media;
public class AudioTrack {
 public AudioTrack(int stream, int rate, int channel, int encoding, int size, int mode) {}
 public int write(byte[] b, int off, int len) { return len; }
 public void play() {}
 public void pause() {}
 public void stop() {}
 public void release() {}
 public int setLoopPoints(int start, int end, int count) { return 0; }
 public int getState() { return 1; }
}
