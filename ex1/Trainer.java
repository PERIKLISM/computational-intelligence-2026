/** Εκπαίδευση με gradient descent και mini-batches. Μέλος Β. */
public class Trainer {

    /** Συνολικό σφάλμα εκπαίδευσης: E = άθροισμα των 1/2 * (t - o)^2 σε όλα τα παραδείγματα. */
    public static double totalError(Mlp net, float[][] X, float[][] T) {
        int d = X[0].length;
        int K = T[0].length;
        float[] o = new float[K];
        double E = 0;
        for (int n = 0; n < X.length; n++) {
            net.forwardPass(X[n], d, o, K);
            for (int k = 0; k < K; k++) {
                double e = T[n][k] - o[k];
                E += 0.5 * e * e;
            }
        }
        return E;
    }

    /** Εκπαίδευση. Επιστρέφει τον αριθμό των εποχών. */
    public static int train(Mlp net, float[][] X, float[][] T, int L, float eta, float eps, int minEpochs) {
        int N = X.length;
        int d = X[0].length;
        int K = T[0].length;
        int maxEpochs = 20000;

        double Eprev = totalError(net, X, T);
        int epoxi = 0;

        while (true) {
            epoxi = epoxi + 1;

            int start = 0;
            while (start < N) {
                for (int n = start; n < start + L; n++) {
                    net.backprop(X[n], d, T[n], K);
                }
                net.updateWeights(eta, L);
                start = start + L;
            }

            double E = totalError(net, X, T);
            System.out.println("Εποχή " + epoxi + "  σφάλμα = " + E);

            double diafora = Math.abs(Eprev - E);
            if (epoxi >= minEpochs && diafora < eps) {
                break;
            }
            if (epoxi >= maxEpochs) {
                System.out.println("Έφτασε το όριο των " + maxEpochs + " εποχών.");
                break;
            }
            Eprev = E;
        }
        return epoxi;
    }
}
