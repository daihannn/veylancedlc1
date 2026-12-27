package dev.veylance.bridge;

/** Correct sustained prediction drift and owner teleports, not normal RTT-sized displacement. */
public final class MotionReconciler {
    private long divergedAt;
    private double sourceX,sourceY,sourceZ;
    private boolean initialized;
    public void reset() { initialized=false;divergedAt=0; }
    public boolean shouldCorrect(long now,double x,double y,double z,double targetX,double targetY,double targetZ,int latencyMillis) {
        double moved=initialized?squared(targetX-sourceX,targetY-sourceY,targetZ-sourceZ):0;
        sourceX=targetX;sourceY=targetY;sourceZ=targetZ;initialized=true;
        double error=squared(x-targetX,y-targetY,z-targetZ);
        if(!Double.isFinite(error) || !Double.isFinite(moved)) { divergedAt=0;return false; }
        if(moved>64 || error>4096) { divergedAt=0;return true; }
        double tolerance=1.5+Math.min(2.5,Math.max(0,latencyMillis)/1000.0*8);
        if(error<=tolerance*tolerance) { divergedAt=0;return false; }
        if(divergedAt==0) { divergedAt=now;return false; }
        if(now-divergedAt<600_000_000L)return false;
        divergedAt=0;return true;
    }
    private static double squared(double x,double y,double z) { return x*x+y*y+z*z; }
}
