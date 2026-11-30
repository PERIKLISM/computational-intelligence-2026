import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

/**
 * Σχεδίαση των παραδειγμάτων ελέγχου με διαφορετικό στυλ για σωστά και λάθος ταξινομημένα. ΥΠΕΥΘΥΝΟΣ: Μέλος Α.
 *
 * Εικόνα PNG με java.awt.image.BufferedImage και javax.imageio.ImageIO (μέσα στο JDK, χωρίς εξωτερικές
 * βιβλιοθήκες). Σωστά ταξινομημένο παράδειγμα: "+" (γκρι). Λάθος ταξινομημένο: "-" (κόκκινο, πιο χοντρό).
 * Άξονες x1, x2 στο [-1, 1].
 *
 * Εκτέλεση:  java -Djava.awt.headless=true Plot best_predictions.txt best_plot.png
 */
public class Plot {

    static final int SIZE = 800;     // πλευρά της περιοχής σχεδίασης σε pixels
    static final int MARGIN = 60;    // περιθώριο για άξονες και τίτλο
    static final int SYM = 4;        // μισό μήκος του συμβόλου (+ ή -)
    static final double MIN = -1.0, MAX = 1.0;

    public static void main(String[] args) {
        String in = args.length > 0 ? args[0] : "best_predictions.txt";
        String out = args.length > 1 ? args[1] : "best_plot.png";
        predictions(in, out);
        System.out.println("Γράφτηκε η εικόνα " + out);
    }

    /** (Α): διαβάζει το αρχείο προβλέψεων του Data.writePredictions και γράφει την εικόνα pngFile. */
    public static void predictions(String predictionsFile, String pngFile) {
        // 1. Ανάγνωση: x1 x2 αληθινή προβλεπόμενη σωστό
        List<double[]> pts = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new FileReader(predictionsFile))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\s+");
                pts.add(new double[] { Double.parseDouble(p[0]), Double.parseDouble(p[1]), Integer.parseInt(p[4]) });
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Σφάλμα ανάγνωσης " + predictionsFile, e);
        }

        int W = SIZE + 2 * MARGIN;
        BufferedImage img = new BufferedImage(W, W, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, W, W);

        // 2. Πλαίσιο, βοηθητικές γραμμές και τιμές στους άξονες
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        for (int t = 0; t <= 4; t++) {
            double v = MIN + t * (MAX - MIN) / 4;
            int px = toX(v), py = toY(v);
            g.setColor(new Color(235, 235, 235));
            g.drawLine(px, MARGIN, px, MARGIN + SIZE);
            g.drawLine(MARGIN, py, MARGIN + SIZE, py);
            g.setColor(Color.DARK_GRAY);
            String s = String.format(Locale.ROOT, "%.1f", v);
            g.drawString(s, px - g.getFontMetrics().stringWidth(s) / 2, MARGIN + SIZE + 18);
            g.drawString(s, MARGIN - 8 - g.getFontMetrics().stringWidth(s), py + 5);
        }
        g.setColor(Color.BLACK);
        g.drawRect(MARGIN, MARGIN, SIZE, SIZE);
        g.drawString("x1", MARGIN + SIZE / 2 - 6, MARGIN + SIZE + 40);
        g.drawString("x2", 15, MARGIN + SIZE / 2);

        // 3. Πρώτα τα σωστά (+), μετά τα λάθος (-) ώστε τα λάθη να φαίνονται από πάνω
        int correct = 0, wrong = 0;
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(new Color(140, 140, 140));
        for (double[] p : pts) {
            if (p[2] != 1) continue;
            int x = toX(p[0]), y = toY(p[1]);
            g.drawLine(x - SYM, y, x + SYM, y);
            g.drawLine(x, y - SYM, x, y + SYM);
            correct++;
        }
        g.setStroke(new BasicStroke(2.5f));
        g.setColor(new Color(215, 25, 28));
        for (double[] p : pts) {
            if (p[2] == 1) continue;
            int x = toX(p[0]), y = toY(p[1]);
            g.drawLine(x - SYM - 1, y, x + SYM + 1, y);
            wrong++;
        }

        // 4. Τίτλος
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        double acc = 100.0 * correct / Math.max(1, correct + wrong);
        g.drawString(String.format(Locale.ROOT, "Σύνολο ελέγχου: + σωστά (%d), - λάθος (%d), επιτυχία %.2f %%",
                correct, wrong, acc), MARGIN, MARGIN - 20);
        g.dispose();

        try {
            ImageIO.write(img, "png", new File(pngFile));
        } catch (IOException e) {
            throw new UncheckedIOException("Σφάλμα εγγραφής " + pngFile, e);
        }
    }

    /** Μετατροπή συντεταγμένης x1 σε pixel. */
    static int toX(double v) {
        return MARGIN + (int) Math.round((v - MIN) / (MAX - MIN) * SIZE);
    }

    /** Μετατροπή συντεταγμένης x2 σε pixel (ο άξονας y της εικόνας είναι ανάποδα). */
    static int toY(double v) {
        return MARGIN + SIZE - (int) Math.round((v - MIN) / (MAX - MIN) * SIZE);
    }
}
