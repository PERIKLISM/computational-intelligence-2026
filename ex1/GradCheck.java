/**
 * Έλεγχος του backprop με αριθμητικές παραγώγους. ΥΠΕΥΘΥΝΟΣ: Μέλος Β.
 * Εκτέλεση: java GradCheck
 *
 * Πλάνο:
 *  1) Μικρό δίκτυο (π.χ. d = 2, κρυμμένα {4, 3}, K = 4) με τυχαίο x και τυχαίο t. Δοκιμή και για TANH και για RELU.
 *  2) Μηδενισμός gw, gb. net.backprop(x, d, t, K)  ->  αναλυτικές παράγωγοι στα gw, gb.
 *  3) Για κάθε βάρος (ή δείγμα βαρών και πολώσεων): θέτουμε w+eps και w-eps, υπολογίζουμε το En με net.forwardPass,
 *     και παίρνουμε  num = (E(w+eps) - E(w-eps)) / (2*eps).  Το En = 1/2 * sum_i (t_i - o_i)^2 υπολογίζεται εδώ,
 *     δεν εξαρτάται από τον Trainer.
 *  4) Σύγκριση: |analytic - num| / max(|analytic| + |num|, 1e-8). Τα δίκτυα είναι float, οπότε δοκιμάστε
 *     eps περίπου 1e-3 ... 1e-2 και ανοχή περίπου 1e-2.
 *  5) Εκτύπωση του μέγιστου σχετικού σφάλματος. Μετά τον έλεγχο μηδενίστε ξανά τα gw, gb.
 */
public class GradCheck {

    static final float EPS = 1e-2f;         // πόσο "κουνάμε" κάθε βάρος
    static final double TOLERANCE = 1e-2;   // μέγιστο αποδεκτό σχετικό σφάλμα (float ακρίβεια)

    public static void main(String[] args) {
        double maxTanh = check(Mlp.TANH);
        double maxRelu = check(Mlp.RELU);
        System.out.println();
        System.out.println("TANH: μέγιστο σχετικό σφάλμα = " + maxTanh + (maxTanh < TOLERANCE ? "  -> OK" : "  -> ΛΑΘΟΣ"));
        System.out.println("RELU: μέγιστο σχετικό σφάλμα = " + maxRelu + (maxRelu < TOLERANCE ? "  -> OK" : "  -> ΛΑΘΟΣ"));
    }

    /** Ελέγχει όλα τα βάρη και τις πολώσεις ενός μικρού δικτύου. Επιστρέφει το μέγιστο σχετικό σφάλμα. */
    static double check(int act) {
        int d = 2;
        int K = 4;
        Mlp net = new Mlp(d, new int[] { 4, 3 }, K, act);
        net.initWeights(42);

        // Τυχαίο παράδειγμα: είσοδος x και στόχος t (1-από-4, εδώ κατηγορία 3)
        java.util.Random rnd = new java.util.Random(7);
        float[] x = { 2 * rnd.nextFloat() - 1, 2 * rnd.nextFloat() - 1 };
        float[] t = { 0f, 0f, 1f, 0f };

        // 1) Αναλυτικές παράγωγοι από το backprop (τα gw, gb ξεκινούν από 0)
        net.backprop(x, d, t, K);

        double maxRel = 0;
        System.out.println("---- Έλεγχος για " + (act == Mlp.TANH ? "TANH" : "RELU") + " ----");

        for (int h = 1; h <= net.H + 1; h++) {
            for (int i = 0; i < net.n[h]; i++) {

                // 2) Κάθε βάρος w[h][i][j]
                for (int j = 0; j < net.n[h - 1]; j++) {
                    float original = net.w[h][i][j];

                    net.w[h][i][j] = original + EPS;
                    double ePlus = error(net, x, t);
                    net.w[h][i][j] = original - EPS;
                    double eMinus = error(net, x, t);
                    net.w[h][i][j] = original;          // επαναφορά!

                    double numeric = (ePlus - eMinus) / (2 * EPS);
                    double analytic = net.gw[h][i][j];
                    double rel = relativeError(analytic, numeric);
                    if (rel > maxRel) maxRel = rel;
                    System.out.println("w[" + h + "][" + i + "][" + j + "]  backprop = " + analytic
                            + "  αριθμητική = " + numeric + "  σχετ. σφάλμα = " + rel);
                }

                // 3) Η πόλωση b[h][i]
                float original = net.b[h][i];
                net.b[h][i] = original + EPS;
                double ePlus = error(net, x, t);
                net.b[h][i] = original - EPS;
                double eMinus = error(net, x, t);
                net.b[h][i] = original;                 // επαναφορά!

                double numeric = (ePlus - eMinus) / (2 * EPS);
                double analytic = net.gb[h][i];
                double rel = relativeError(analytic, numeric);
                if (rel > maxRel) maxRel = rel;
                System.out.println("b[" + h + "][" + i + "]     backprop = " + analytic
                        + "  αριθμητική = " + numeric + "  σχετ. σφάλμα = " + rel);
            }
        }

        // Καθαρισμός των παραγώγων για να μη μείνουν "βρώμικες"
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

    /** Σφάλμα ενός παραδείγματος: En = 1/2 * sum_k (t_k - o_k)^2 */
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

    /** |a - b| / (|a| + |b|), με προστασία όταν και τα δύο είναι σχεδόν 0. */
    static double relativeError(double a, double b) {
        double diff = Math.abs(a - b);
        double size = Math.abs(a) + Math.abs(b);
        if (size < 1e-4) {
            return diff;    // πολύ μικρές παράγωγοι: κοιτάμε την απόλυτη διαφορά
        }
        return diff / size;
    }
}
