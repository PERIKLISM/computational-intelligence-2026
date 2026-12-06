import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Εκτέλεση των 20 εκπαιδεύσεων της εκφώνησης και πίνακας αποτελεσμάτων. ΥΠΕΥΘΥΝΟΣ: Μέλος Α.
 *
 * Για ενεργοποίηση κρυμμένων TANH και RELU:
 *   ΠΤ1: H1 = 16, 32, 64, 128      ΠΤ2: H1xH2 = 8x8, 16x16, 32x32      ΠΤ3: H1xH2xH3 = 8x8x8, 16x16x16, 32x32x32
 *   (2 x 10 = 20 εκπαιδεύσεις, με L = 100). ETA (tanh) / ETA_RELU (relu), EPS, MIN_EPOCHS όπως στα ΠΤ.
 *
 * Εκτέλεση (από τον φάκελο ex1):
 *   java -Djava.awt.headless=true Experiments              όλες οι 20
 *   java -Djava.awt.headless=true Experiments tanh pt1     μόνο ένα κομμάτι (για μοίρασμα σε υπολογιστές)
 *   Ορίσματα: tanh | relu | all   και   pt1 | pt2 | pt3 | all
 *
 * Αποτελέσματα στον φάκελο results/:
 *   results.txt              μία γραμμή πίνακα ανά εκπαίδευση (προστίθεται στο τέλος του αρχείου)
 *   log_<όνομα>.txt          το σφάλμα ανά εποχή κάθε εκπαίδευσης (η έξοδος του Trainer)
 *   pred_<όνομα>.txt         οι προβλέψεις στο σύνολο ελέγχου (Data.writePredictions)
 *   best_predictions.txt     οι προβλέψεις του καλύτερου δικτύου αυτής της εκτέλεσης
 *   best_plot.png            το plot (+ σωστά, - λάθος) του καλύτερου δικτύου
 * Κάθε εκπαίδευση έχει σταθερό seed (SEED + αύξων αριθμός), ώστε να βγαίνει ίδια σε κάθε υπολογιστή.
 */
public class Experiments {

    static final String DATA_FILE = "../data/classification_8000.txt";
    static final String OUT_DIR = "results";
    static final long SEED = 2026;

    /** Μία από τις 20 εκπαιδεύσεις. */
    static class Config {
        final int index;      // 0..19, για το seed
        final int act;        // Mlp.TANH ή Mlp.RELU
        final String pt;      // "pt1", "pt2", "pt3"
        final int[] hidden;   // μεγέθη κρυμμένων επιπέδων

        Config(int index, int act, String pt, int[] hidden) {
            this.index = index;
            this.act = act;
            this.pt = pt;
            this.hidden = hidden;
        }

        String actName() {
            return act == Mlp.TANH ? "tanh" : "relu";
        }

        String arch() {   // π.χ. "16x16"
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < hidden.length; i++) {
                if (i > 0) s.append('x');
                s.append(hidden[i]);
            }
            return s.toString();
        }

        String name() {   // π.χ. "tanh_pt2_16x16"
            return actName() + "_" + pt + "_" + arch();
        }
    }

    /** Οι 20 εκπαιδεύσεις της εκφώνησης. */
    static List<Config> allConfigs() {
        int[][] pt1 = { { 16 }, { 32 }, { 64 }, { 128 } };
        int[][] pt2 = { { 8, 8 }, { 16, 16 }, { 32, 32 } };
        int[][] pt3 = { { 8, 8, 8 }, { 16, 16, 16 }, { 32, 32, 32 } };
        List<Config> list = new ArrayList<>();
        int idx = 0;
        for (int act : new int[] { Mlp.TANH, Mlp.RELU }) {
            for (int[] h : pt1) list.add(new Config(idx++, act, "pt1", h));
            for (int[] h : pt2) list.add(new Config(idx++, act, "pt2", h));
            for (int[] h : pt3) list.add(new Config(idx++, act, "pt3", h));
        }
        return list;
    }

    public static void main(String[] args) {
        String actFilter = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "all";
        String ptFilter = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "all";

        List<Config> todo = new ArrayList<>();
        for (Config c : allConfigs()) {
            if (!actFilter.equals("all") && !actFilter.equals(c.actName())) continue;
            if (!ptFilter.equals("all") && !ptFilter.equals(c.pt)) continue;
            todo.add(c);
        }
        if (todo.isEmpty()) {
            System.out.println("Καμία εκπαίδευση. Ορίσματα: [tanh|relu|all] [pt1|pt2|pt3|all]");
            return;
        }

        new File(OUT_DIR).mkdirs();
        Data.load(DATA_FILE);

        String header = String.format(Locale.ROOT, "%-5s %-4s %-9s %7s %12s %9s %8s",
                "act", "pt", "arch", "epochs", "E_train", "acc_test", "time_s");
        System.out.println("Εκπαιδεύσεις: " + todo.size() + ", L = " + PT1.L + ", eta = " + PT1.ETA + " (relu: " + PT1.ETA_RELU + ")"
                + ", eps = " + PT1.EPS + ", min epochs = " + PT1.MIN_EPOCHS);
        System.out.println(header);
        appendResult("# " + header);

        PrintStream console = System.out;
        double bestAcc = -1;
        String bestName = null;

        for (Config c : todo) {
            Mlp net = new Mlp(Data.D, c.hidden, Data.K, c.act);
            net.initWeights(SEED + c.index);

            // Το Trainer τυπώνει το σφάλμα σε κάθε εποχή: το στέλνουμε σε αρχείο log, όχι στην οθόνη.
            long t0 = System.currentTimeMillis();
            int epochs;
            try (PrintStream log = new PrintStream(new FileOutputStream(OUT_DIR + "/log_" + c.name() + ".txt"), true, "UTF-8")) {
                System.setOut(log);
                float eta = (c.act == Mlp.RELU) ? PT1.ETA_RELU : PT1.ETA;
                epochs = Trainer.train(net, Data.trainX, Data.trainT, PT1.L, eta, PT1.EPS, PT1.MIN_EPOCHS);
            } catch (FileNotFoundException | java.io.UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            } finally {
                System.setOut(console);
            }
            double secs = (System.currentTimeMillis() - t0) / 1000.0;

            double E = Trainer.totalError(net, Data.trainX, Data.trainT);
            double acc = Data.accuracy(net);
            Data.writePredictions(net, OUT_DIR + "/pred_" + c.name() + ".txt");

            String row = String.format(Locale.ROOT, "%-5s %-4s %-9s %7d %12.4f %8.2f%% %8.1f",
                    c.actName(), c.pt, c.arch(), epochs, E, acc, secs);
            System.out.println(row);
            appendResult(row);

            if (acc > bestAcc) {
                bestAcc = acc;
                bestName = c.name();
            }
        }

        // Το καλύτερο δίκτυο αυτής της εκτέλεσης: αντίγραφο των προβλέψεων και plot.
        try {
            Files.copy(new File(OUT_DIR + "/pred_" + bestName + ".txt").toPath(),
                    new File(OUT_DIR + "/best_predictions.txt").toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Plot.predictions(OUT_DIR + "/best_predictions.txt", OUT_DIR + "/best_plot.png");
        System.out.printf(Locale.ROOT, "Καλύτερο: %s με %.2f %%. Plot: %s/best_plot.png%n", bestName, bestAcc, OUT_DIR);
    }

    /** Προσθέτει μία γραμμή στο results/results.txt. */
    static void appendResult(String line) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(OUT_DIR + "/results.txt", true))) {
            pw.println(line);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
