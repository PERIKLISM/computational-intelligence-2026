/** Backpropagation για ένα παράδειγμα (x, t). Μέλος Β. */
public class Backprop {

    static void compute(Mlp net, float[] x, int d, float[] t, int K) {
        int H = net.H;
        int out = H + 1;

        // 1) forward pass
        float[] o = new float[K];
        net.forwardPass(x, d, o, K);

        // 2) δ εξόδου
        for (int i = 0; i < net.n[out]; i++) {
            float yi = net.y[out][i];
            float error = yi - t[i];
            float paragogos = net.gPrime(out, yi);
            net.delta[out][i] = paragogos * error;
        }

        // 3) δ κρυφών, από το τελευταίο προς το πρώτο
        for (int h = H; h >= 1; h--) {
            for (int i = 0; i < net.n[h]; i++) {
                float sum = 0f;
                for (int j = 0; j < net.n[h + 1]; j++) {
                    float weight = net.w[h + 1][j][i];
                    float deltaEpomenou = net.delta[h + 1][j];
                    sum = sum + weight * deltaEpomenou;
                }
                float paragogos = net.gPrime(h, net.y[h][i]);
                net.delta[h][i] = paragogos * sum;
            }
        }

        // 4) παράγωγοι (+= γιατί αθροίζονται στο mini-batch)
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
