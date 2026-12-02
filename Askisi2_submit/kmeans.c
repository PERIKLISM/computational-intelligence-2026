/*
 * Askhsh 2: Omadopoihsh me ton algorithmo k-means
 * Mathima: Ypologistiki Noimosyni, ak. etos 2026-27
 *
 * Melh omadas: TZIALLAS EVANGELOS IOANNIS 5492
                BOYRLIS PERIKLIS 5523
                PISTIKOPOULOS VASILEIOS 5336
 *
 * Compile (Linux lab machines):
 *   gcc -O2 -Wall -DM=9 -o kmeans kmeans.c -lm
 * (recompile with -DM=3, -DM=5, -DM=7, -DM=11, -DM=13 for the other values)
 *
 * Run:
 *   ./kmeans clustering_1100.txt
 *
 * Gia kathe ektelesh (gia sygkekrimeno M).to programma:
 *   1) Fortwnei to dataset apo to arxeio pou dinetai sto argv[1]
 *      (default: clustering_1100.txt).
 *   2) Ektelei RUNS=50 anexartita trexsimata tou k-means, kathe fora me
 *      diaforetika, tyxaia epilegmena arxika kentra (epilegmena anamesa
 *      sta idia ta paradeigmata).
 *   3) Typwnei to sfalma omadopoihshs kathe trexsimatos.
 *   4) Kratai th lysh (kentra + etiketes) me to mikrotero sfalma kai thn
 *      typwnei.
 *   5) Ypologizei to kritirio silhouette gia thn kalyterh lysh.
 *   6) Apothikevei ta apotelesmata se arxeia gia na ginoun ta zhtoumena
 *      diagrammata (scatter plot, sfalma-vs-M, silhouette-vs-M).
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <math.h>
#include <time.h>
#include <unistd.h>

#define DIM 2          /* diastash twn paradeigmatwn (2D gia auto to dataset) */
#define RUNS 50        /* plithos tyxaiwn ektelesewn gia kathe M */
#define MAX_ITERS 500  /* anwtato orio epanalipsewn tou k-means */

#ifndef M
#define M 9            /* default plithos omadwn an den dothei sto compile */
#endif

/* ---------- fortwsh dedomenwn ---------- */

static double *load_data(const char *filename, int *outN)
{
    FILE *fp = fopen(filename, "r");
    if (!fp) {
        fprintf(stderr, "Sfalma: den brethike to arxeio '%s'\n", filename);
        exit(1);
    }

    int capacity = 2048;
    double *buf = malloc((size_t)capacity * DIM * sizeof(double));
    int n = 0;
    double v0, v1;

    while (fscanf(fp, "%lf %lf", &v0, &v1) == 2) {
        if (n >= capacity) {
            capacity *= 2;
            buf = realloc(buf, (size_t)capacity * DIM * sizeof(double));
        }
        buf[n * DIM + 0] = v0;
        buf[n * DIM + 1] = v1;
        n++;
    }
    fclose(fp);

    if (n == 0) {
        fprintf(stderr, "Sfalma: to arxeio '%s' den periexei dedomena.\n", filename);
        exit(1);
    }

    *outN = n;
    return buf;
}

/* ---------- boithitikes synartiseis apostashs ---------- */

static double sq_dist(const double *a, const double *b)
{
    double s = 0.0;
    for (int d = 0; d < DIM; d++) {
        double diff = a[d] - b[d];
        s += diff * diff;
    }
    return s;
}

/* ---------- arxikopoihsh kentrwn: tyxaia M diaforetika paradeigmata ---------- */

static void init_random_centers(const double *X, int N, double *centers)
{
    int chosen[M];
    int count = 0;

    while (count < M) {
        int idx = rand() % N;
        int dup = 0;
        for (int i = 0; i < count; i++) {
            if (chosen[i] == idx) { dup = 1; break; }
        }
        if (!dup) {
            chosen[count] = idx;
            for (int d = 0; d < DIM; d++)
                centers[count * DIM + d] = X[idx * DIM + d];
            count++;
        }
    }
}

/*
 * Mia plhrhs ektelesh tou k-means (mexri sygklisi twn etiketwn h MAX_ITERS).
 * centers[]: M*DIM, arxikopoihmeno apo ton kalounta: enhmerwnetai epi topou.
 * labels[]: N, enhmerwnetai epi topou.
 * Epistrefei to telikо sfalma omadopoihshs (athroisma tetragwnikwn
 * eukleideiwn apostasewn kathe paradeigmatos apo to kentro ths omadas tou).
 */
static double run_kmeans(const double *X, int N, double *centers, int *labels)
{
    double sums[M][DIM];
    int counts[M];

    for (int i = 0; i < N; i++) labels[i] = -1;

    int changed = 1;
    int iter = 0;

    while (changed && iter < MAX_ITERS) {
        changed = 0;

        /* vhma anathesis: kathe paradeigma sthn kontinoteri omada */
        for (int i = 0; i < N; i++) {
            int best_k = 0;
            double best_d = sq_dist(&X[i * DIM], &centers[0]);
            for (int k = 1; k < M; k++) {
                double d = sq_dist(&X[i * DIM], &centers[k * DIM]);
                if (d < best_d) { best_d = d; best_k = k; }
            }
            if (labels[i] != best_k) {
                labels[i] = best_k;
                changed = 1;
            }
        }

        /* vhma enhmerwshs: neo kentro = meshos oros twn melwn ths omadas */
        for (int k = 0; k < M; k++) {
            counts[k] = 0;
            for (int d = 0; d < DIM; d++) sums[k][d] = 0.0;
        }
        for (int i = 0; i < N; i++) {
            int k = labels[i];
            counts[k]++;
            for (int d = 0; d < DIM; d++) sums[k][d] += X[i * DIM + d];
        }
        for (int k = 0; k < M; k++) {
            if (counts[k] > 0) {
                for (int d = 0; d < DIM; d++)
                    centers[k * DIM + d] = sums[k][d] / counts[k];
            }
            /* an mia omada menei adeia, to kentro ths paramenei ws exei */
        }

        iter++;
    }

    double error = 0.0;
    for (int i = 0; i < N; i++)
        error += sq_dist(&X[i * DIM], &centers[labels[i] * DIM]);

    return error;
}

/*
 * Kritirio silhouette gia mia lysh tou k-means (labels, M omades).
 * Gia kathe paradeigma i:
 *   a(i) = mesh apostash apo ta ypoloipa melh ths idias omadas
 *   b(i) = elaxisth, anamesa stis alles omades, mesh apostash apo ta melh tis
 *   s(i) = (b(i)-a(i)) / max(a(i),b(i))   (0 an h omada tou i exei 1 melos)
 * Epistrefei ton meso oro twn s(i) se ola ta paradeigmata (O(N^2)).
 */
static double silhouette(const double *X, int N, const int *labels)
{
    double total = 0.0;

    for (int i = 0; i < N; i++) {
        int ci = labels[i];
        double sum_same = 0.0;
        int cnt_same = 0;
        double sum_other[M];
        int cnt_other[M];
        for (int k = 0; k < M; k++) { sum_other[k] = 0.0; cnt_other[k] = 0; }

        for (int j = 0; j < N; j++) {
            if (j == i) continue;
            double d = sqrt(sq_dist(&X[i * DIM], &X[j * DIM]));
            if (labels[j] == ci) {
                sum_same += d;
                cnt_same++;
            } else {
                sum_other[labels[j]] += d;
                cnt_other[labels[j]]++;
            }
        }

        double a = (cnt_same > 0) ? (sum_same / cnt_same) : 0.0;

        double b = -1.0;
        for (int k = 0; k < M; k++) {
            if (k == ci || cnt_other[k] == 0) continue;
            double avg = sum_other[k] / cnt_other[k];
            if (b < 0.0 || avg < b) b = avg;
        }
        if (b < 0.0) b = 0.0; /* den yparxoun alles omades me melh (de8a) */

        double s;
        if (cnt_same == 0) {
            s = 0.0;
        } else {
            double denom = (a > b) ? a : b;
            s = (denom > 0.0) ? (b - a) / denom : 0.0;
        }

        total += s;
    }

    return total / N;
}

/* ---------- egrafh apotelesmatwn se arxeia gia ta plots ---------- */

static void write_centers(const char *path, const double *centers)
{
    FILE *fp = fopen(path, "w");
    for (int k = 0; k < M; k++) {
        for (int d = 0; d < DIM; d++)
            fprintf(fp, "%.6f ", centers[k * DIM + d]);
        fprintf(fp, "\n");
    }
    fclose(fp);
}

static void write_assignment(const char *path, const double *X, int N, const int *labels)
{
    FILE *fp = fopen(path, "w");
    for (int i = 0; i < N; i++) {
        for (int d = 0; d < DIM; d++)
            fprintf(fp, "%.6f ", X[i * DIM + d]);
        fprintf(fp, "%d\n", labels[i]);
    }
    fclose(fp);
}

static void append_summary(const char *path, double best_error, double sil)
{
    FILE *fp = fopen(path, "a");
    fprintf(fp, "%d %.6f %.6f\n", M, best_error, sil);
    fclose(fp);
}

/* ---------- main ---------- */

int main(int argc, char *argv[])
{
    const char *filename = (argc > 1) ? argv[1] : "clustering_1100.txt";

    int N;
    double *X = load_data(filename, &N);

    srand((unsigned int)time(NULL) ^ (unsigned int)getpid());

    printf("===== k-means, M = %d, N = %d, RUNS = %d =====\n", M, N, RUNS);

    double best_error = -1.0;
    double *best_centers = malloc((size_t)M * DIM * sizeof(double));
    int *best_labels = malloc((size_t)N * sizeof(int));

    double *centers = malloc((size_t)M * DIM * sizeof(double));
    int *labels = malloc((size_t)N * sizeof(int));

    for (int run = 0; run < RUNS; run++) {
        init_random_centers(X, N, centers);
        double error = run_kmeans(X, N, centers, labels);

        printf("Run %2d: sfalma omadopoihshs = %.6f\n", run + 1, error);

        if (best_error < 0.0 || error < best_error) {
            best_error = error;
            memcpy(best_centers, centers, (size_t)M * DIM * sizeof(double));
            memcpy(best_labels, labels, (size_t)N * sizeof(int));
        }
    }

    printf("\nKalyterh lysh (M=%d): sfalma omadopoihshs = %.6f\n", M, best_error);

    double sil = silhouette(X, N, best_labels);
    printf("Kritirio silhouette gia thn kalyterh lysh (M=%d): %.6f\n", M, sil);

    char path[256];
    snprintf(path, sizeof(path), "centers_M%d.txt", M);
    write_centers(path, best_centers);

    snprintf(path, sizeof(path), "assign_M%d.txt", M);
    write_assignment(path, X, N, best_labels);

    append_summary("summary.txt", best_error, sil);

    free(X);
    free(centers);
    free(labels);
    free(best_centers);
    free(best_labels);

    return 0;
}
