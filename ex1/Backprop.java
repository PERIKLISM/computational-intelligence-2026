/**
 * Αλγόριθμος backpropagation (σημειώσεις Λύκα, K4). ΥΠΕΥΘΥΝΟΣ: Μέλος Β.
 *
 * compute(net, x, d, t, K) για ένα παράδειγμα (x, t), με σφάλμα En = 1/2 * sum_i (t_i - o_i)^2:
 *   1) net.forwardPass(x, d, tmp, K)  ώστε να γεμίσουν οι πίνακες net.y
 *   2) Έξοδος (h = H+1):   delta[h][i] = gPrime(h, y[h][i]) * (y[h][i] - t[i])
 *                          (για λογιστική: y(1-y)(y-t))
 *   3) Κρυμμένα, h = H ... 1 (προς τα πίσω):
 *                          delta[h][i] = gPrime(h, y[h][i]) * sum_j w[h+1][j][i] * delta[h+1][j]
 *   4) Παράγωγοι, για κάθε h = 1..H+1:
 *                          gw[h][i][j] += delta[h][i] * y[h-1][j]
 *                          gb[h][i]    += delta[h][i]
 * ΠΡΟΣΟΧΗ: "+=" και όχι "=": οι παράγωγοι αθροίζονται για όλα τα παραδείγματα του mini-batch.
 * Τους πίνακες gw, gb τους μηδενίζει το Mlp.updateWeights (Μέλος Β).
 */
public class Backprop {

    static void compute(Mlp net, float[] x, int d, float[] t, int K) {
        int H = net.H;          // αριθμός κρυμμένων επιπέδων
        int out = H + 1;        // το επίπεδο εξόδου

        // ---- Βήμα 1: forward pass ----
        // Γεμίζει τους πίνακες net.y (τις εξόδους όλων των νευρώνων).
        float[] o = new float[K];
        net.forwardPass(x, d, o, K);

        // ---- Βήμα 2: δ των νευρώνων εξόδου ----
        // δ = g'(y) * (y - t)
        for (int i = 0; i < net.n[out]; i++) {
            float yi = net.y[out][i];
            float error = yi - t[i];
            float paragogos = net.gPrime(out, yi);
            net.delta[out][i] = paragogos * error;
        }

        // ---- Βήμα 3: δ των κρυφών νευρώνων, από το τελευταίο κρυφό προς το πρώτο ----
        // δ = g'(y) * (άθροισμα των δ του επόμενου επιπέδου, πολλαπλασιασμένων με το βάρος που τους συνδέει)
        for (int h = H; h >= 1; h--) {
            for (int i = 0; i < net.n[h]; i++) {
                float sum = 0f;
                for (int j = 0; j < net.n[h + 1]; j++) {
                    // w[h+1][j][i] = βάρος ΑΠΟ τον νευρώνα i (επίπεδο h) ΠΡΟΣ τον νευρώνα j (επίπεδο h+1)
                    float weight = net.w[h + 1][j][i];
                    float deltaEpomenou = net.delta[h + 1][j];
                    sum = sum + weight * deltaEpomenou;
                }
                float paragogos = net.gPrime(h, net.y[h][i]);
                net.delta[h][i] = paragogos * sum;
            }
        }

        // ---- Βήμα 4: παράγωγοι βαρών και πολώσεων ----
        // dE/dw[h][i][j] = δ[h][i] * y[h-1][j]     και     dE/db[h][i] = δ[h][i]
        // ΠΡΟΣΟΧΗ: "+=" γιατί αθροίζουμε τις παραγώγους όλων των παραδειγμάτων του mini-batch.
        for (int h = 1; h <= out; h++) {
            for (int i = 0; i < net.n[h]; i++) {
                float deltaI = net.delta[h][i];
                for (int j = 0; j < net.n[h - 1]; j++) {
                    float input = net.y[h - 1][j];
                    net.gw[h][i][j] = net.gw[h][i][j] + deltaI * input;
                }
                net.gb[h][i] = net.gb[h][i] + deltaI;
            }
        }
    }
}
