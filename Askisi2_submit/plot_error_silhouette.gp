## gnuplot script: diagrammata sfalma-vs-M kai silhouette-vs-M
## apo to arxeio summary.txt (sthles: M  best_error  silhouette)

set terminal pngcairo size 800,600 font ",11"

set output "results/error_vs_M.png"
set title "Sfalma omadopoihshs synartisei tou M"
set xlabel "Arithmos omadwn M"
set ylabel "Sfalma omadopoihshs (athroisma tetrag. apostasewn)"
set grid
set key off
plot "summary.txt" using 1:2 with linespoints pt 7 ps 1.2 lw 2 lc rgb "blue"

set output "results/silhouette_vs_M.png"
set title "Kritirio silhouette synartisei tou M"
set xlabel "Arithmos omadwn M"
set ylabel "Meso silhouette"
set grid
set key off
plot "summary.txt" using 1:3 with linespoints pt 7 ps 1.2 lw 2 lc rgb "dark-green"
