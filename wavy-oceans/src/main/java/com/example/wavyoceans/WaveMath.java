package com.example.wavyoceans;

/** Shared wave function so server physics and client particles agree. */
public final class WaveMath {
    private WaveMath() {}

    /** Overall strength knob. 1.0 = wavy, 2.0 = chaos. */
    public static final double STRENGTH = 1.5;

    /** Direction the swells travel (normalised-ish). */
    public static final double DIR_X = 0.8;
    public static final double DIR_Z = 0.4;

    /** Returns roughly -1..1: the swell height at a position and game time. */
    public static double swell(double x, double z, double time) {
        double big   = Math.sin(x * 0.10 * DIR_X * 2 + z * 0.10 * DIR_Z * 2 - time * 0.08);
        double mid   = Math.sin(x * 0.23 - z * 0.17 - time * 0.13) * 0.5;
        double small = Math.sin(x * 0.51 + z * 0.43 - time * 0.21) * 0.25;
        return (big + mid + small) / 1.75;
    }
}
