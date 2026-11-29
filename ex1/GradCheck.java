/** Έλεγχος του backprop με αριθμητικές παραγώγους. Μέλος Β. Εκτέλεση: java GradCheck */
public class GradCheck {

    static final float EPS = 1e-2f;
    static final double TOLERANCE = 1e-2;

    public static void main(String[] args) {
        double maxTanh = check(Mlp.TANH);
        double maxRelu = check(Mlp.RELU);
        System.out.println();
        System.out.println("TANH: μέγιστο σχετικό σφάλμα = " + maxTanh + (maxTanh < TOLERANCE ? "  -> OK" : "  -> ΛΑΘΟΣ"));
        System.out.println("RELU: μέγιστο σχετικό σφάλμα = " + maxRelu + (maxRelu < TOLERANCE ? "  -> OK" : "  -> ΛΑΘΟΣ"));
    }

    static double check(int act) {
        int d = 2;
        int K = 4;
        Mlp net = new Mlp(d, new int[] { 4, 3 }, K, act);
        net.initWeights(42);

        java.util.Random rnd = new java.util.Random(7);
        float[] x = { 2 * rnd.nextFloat() - 1, 2 * rnd.nextFloat() - 1 };
        float[] t = { 0f, 0f, 1f, 0f };

        net.backprop(x, d, t, K);

        double maxRel = 0;
        System.out.println("---- Έλεγχος για " + (act == Mlp.TANH ? "TANH" : "RELU") + " ----");

        for (int h = 1; h <= net.H + 1; h++) {
            for (int i = 0; i < net.n[h]; i++) {

                for (int j = 0; j < net.n[h - 1]; j++) {
                    float original = net.w[h][i][j];

                    net.w[h][i][j] = original + EPS;
                    double ePlus = error(net, x, t);
                    net.w[h][i][j] = original - EPS;
                    double eMinus = error(net, x, t);
                    net.w[h][i][j] = original;

                    double numeric = (ePlus - eMinus) / (2 * EPS);
                    double analytic = net.gw[h][i][j];
                    double rel = relativeError(analytic, numeric);
                    if (rel > maxRel) maxRel = rel;
                    System.out.println("w[" + h + "][" + i + "][" + j + "]  backprop = " + analytic
                            + "  αριθμητική = " + numeric + "  σχετ. σφάλμα = " + rel);
                }

                float original = net.b[h][i];
                net.b[h][i] = original + EPS;
                double ePlus = error(net, x, t);
                net.b[h][i] = original - EPS;
                double eMinus = error(net, x, t);
                net.b[h][i] = original;

                double numeric = (ePlus - eMinus) / (2 * EPS);
                double analytic = net.gb[h][i];
                double rel = relativeError(analytic, numeric);
                if (rel > maxRel) maxRel = rel;
                System.out.println("b[" + h + "][" + i + "]     backprop = " + analytic
                        + "  αριθμητική = " + numeric + "  σχετ. σφάλμα = " + rel);
            }
        }

        for (int h = 1; h <= net.H + 1; h++) {
            for (int i = 0; i < net.n[h]; i++) {
                for (int j = 0; j < net.n[h - 1]; j++) {
                    net.gw[h][i][j] = 0f;
                }
                net.gb[h][i] = 0f;
            }
        }
        return maxRel;
    }

    /** En = 1/2 * άθροισμα (t - o)^2 */
    static double error(Mlp net, float[] x, float[] t) {
        float[] o = new float[t.length];
        net.forwardPass(x, x.length, o, t.length);
        double E = 0;
        for (int k = 0; k < t.length; k++) {
            double e = t[k] - o[k];
            E = E + 0.5 * e * e;
        }
        return E;
    }

    static double relativeError(double a, double b) {
        double diff = Math.abs(a - b);
        double size = Math.abs(a) + Math.abs(b);
        if (size < 1e-4) {
            return diff;
        }
        return diff / size;
    }
}
