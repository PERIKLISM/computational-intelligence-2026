/**
 * Εκπαίδευση με gradient descent και mini-batches. ΥΠΕΥΘΥΝΟΣ: Μέλος Β.
 */
public class Trainer {

    /**
     * TODO (Β): συνολικό σφάλμα εκπαίδευσης  E = sum_n 1/2 * sum_i (T[n][i] - o_i(X[n]))^2
     * (ΑΘΡΟΙΣΜΑ πάνω σε όλα τα παραδείγματα, όπως ορίζεται στο K4, όχι μέσος όρος).
     */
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

    /**
     * TODO (Β): εκπαίδευση. Επιστρέφει τον αριθμό των εποχών που έγιναν.
     *
     *   Eprev = totalError(...)
     *   για κάθε εποχή:
     *     για κάθε batch από L διαδοχικά παραδείγματα (το L διαιρεί το N, N/L = 40 batches για L = 100):
     *         για κάθε παράδειγμα του batch:  net.backprop(X[n], d, T[n], K)
     *         net.updateWeights(eta, L)
     *     E = totalError(net, X, T);  ΕΚΤΥΠΩΣΗ της εποχής και του E (υποχρεωτικό στο τέλος ΚΑΘΕ εποχής)
     *     αν (εποχή >= minEpochs) και |Eprev - E| < eps: τέλος
     *     Eprev = E
     *
     * Προαιρετικά: ανακάτεμα της σειράς των παραδειγμάτων σε κάθε εποχή, και όριο ασφαλείας στον αριθμό εποχών.
     */
    public static int train(Mlp net, float[][] X, float[][] T, int L, float eta, float eps, int minEpochs) {
        int N = X.length;       // πλήθος παραδειγμάτων (4000)
        int d = X[0].length;    // πλήθος εισόδων (2)
        int K = T[0].length;    // πλήθος κατηγοριών (4)
        int maxEpochs = 20000;  // όριο ασφαλείας, για να μην τρέχει για πάντα

        double Eprev = totalError(net, X, T);
        int epoxi = 0;

        while (true) {
            epoxi = epoxi + 1;

            // Μία εποχή = όλα τα παραδείγματα, σε ομάδες (mini-batches) των L.
            int start = 0;
            while (start < N) {
                // backprop για κάθε παράδειγμα του batch: οι παράγωγοι αθροίζονται στα gw, gb
                for (int n = start; n < start + L; n++) {
                    net.backprop(X[n], d, T[n], K);
                }
                // ένα βήμα στα βάρη με τον μέσο όρο του batch (και μηδενισμός gw, gb)
                net.updateWeights(eta, L);
                start = start + L;
            }

            // Συνολικό σφάλμα στο τέλος της εποχής (υποχρεωτική εκτύπωση)
            double E = totalError(net, X, T);
            System.out.println("Εποχή " + epoxi + "  σφάλμα = " + E);

            // Τερματισμός: τουλάχιστον minEpochs εποχές ΚΑΙ πολύ μικρή αλλαγή του σφάλματος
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
