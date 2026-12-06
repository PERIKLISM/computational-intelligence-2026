/*
 * ΠΤ3 - MLP με τρία κρυμμένα επίπεδα (Άσκηση 1, Υπολογιστική Νοημοσύνη 2026-27)
 * Ομάδα: Περικλής Μπούρλης (5523), Βαγγέλης Τζιάλλας (5492), Πιστι (5336)
 * ΥΠΕΥΘΥΝΟΣ: Μέλος Α. Ο πυρήνας του δικτύου είναι στα Mlp.java, Backprop.java, Data.java, Trainer.java.
 *
 * Μεταγλώττιση: javac -encoding UTF-8 --release 11 *.java
 * Εκτέλεση:     java PT3
 */
public class PT3 {

    // ---- Μονάδα 1: σταθερές (το αντίστοιχο των define της εκφώνησης) ----
    static final int D = 2;                     // αριθμός εισόδων
    static final int K = 4;                     // αριθμός κατηγοριών
    static final int H1 = 16;               // 8x8x8, 16x16x16, 32x32x32
    static final int H2 = 16;
    static final int H3 = 16;
    static final int HIDDEN_ACT = Mlp.TANH;     // Mlp.TANH ή Mlp.RELU
    static final int L = 100;                   // μέγεθος mini-batch (διαιρέτης του N = 4000)
    static final int MIN_EPOCHS = 2000;
    static final float ETA = 1.0f;              // ρυθμός μάθησης (ρύθμιση Μέλους Β)
    static final float ETA_RELU = 0.1f;         // ρυθμός μάθησης όταν τα κρυμμένα είναι ReLU (ρύθμιση Μέλους Β)
    static final float EPS = 1e-3f;             // κατώφλι τερματισμού (ρύθμιση Μέλους Β)
    static final String DATA_FILE = "../data/classification_8000.txt";

    public static void main(String[] args) {
        int[] hidden = { H1, H2, H3 };
        Data.load(DATA_FILE);

        Mlp net = new Mlp(D, hidden, K, HIDDEN_ACT);
        long seed = System.nanoTime();
        net.initWeights(seed);
        float eta = (HIDDEN_ACT == Mlp.RELU) ? ETA_RELU : ETA;

        System.out.println("ΠΤ3: " + D + "-" + H1 + "-" + H2 + "-" + H3 + "-" + K + ", κρυμμένα "
                + (HIDDEN_ACT == Mlp.TANH ? "tanh" : "relu")
                + ", L = " + L + ", eta = " + eta + ", eps = " + EPS + ", seed = " + seed);
        int epochs = Trainer.train(net, Data.trainX, Data.trainT, L, eta, EPS, MIN_EPOCHS);

        System.out.println("Εποχές: " + epochs);
        System.out.printf("Ποσοστό επιτυχίας στο σύνολο ελέγχου: %.2f %%%n", Data.accuracy(net));
    }
}
