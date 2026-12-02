#!/bin/bash
# Askhsh 2 - k-means: metaglwttish, ektelesh gia M=3,5,7,9,11,13 kai paragwgh
# twn zhtoumenwn diagrammatwn me gnuplot.
#
# Xrhsh:
#   ./run_all.sh [arxeio_dedomenwn]
# (default arxeio_dedomenwn: ../clustering_1100.txt)

set -e
DATA="${1:-../clustering_1100.txt}"

rm -f summary.txt centers_M*.txt assign_M*.txt run_M*.log kmeans_M*

for M in 3 5 7 9 11 13; do
    echo "=== Metaglwttish gia M=$M ==="
    gcc -O2 -Wall -DM=$M -o kmeans_M$M kmeans.c -lm

    echo "=== Ektelesh gia M=$M (50 trexsimata) ==="
    ./kmeans_M$M "$DATA" | tee run_M$M.log
    echo
done

echo "=== Dhmiourgia diagrammatwn me gnuplot ==="
mkdir -p results
for M in 3 5 7 9 11 13; do
    gnuplot -e "Mval=$M" plot_scatter.gp
done
gnuplot plot_error_silhouette.gp

echo "=== Telos. Apotelesmata sto summary.txt, eikones sto results/ ==="
cat summary.txt
