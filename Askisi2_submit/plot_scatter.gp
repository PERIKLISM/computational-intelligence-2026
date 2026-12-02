## gnuplot script: scatter plot ton paradeigmatwn (+) kai twn kentrwn (*)
## gia thn kalyterh lysh enos sygkekrimenou M.
## Xrhsh: gnuplot -e "Mval=9" plot_scatter.gp

set terminal pngcairo size 800,800 font ",11"
outfile = sprintf("results/scatter_M%d.png", Mval)
set output outfile

set title sprintf("k-means: kalyterh lysh gia M = %d", Mval)
set xlabel "x1"
set ylabel "x2"
set xrange [-1.05:1.05]
set yrange [-1.05:1.05]
set key outside
set size square

assignfile = sprintf("assign_M%d.txt", Mval)
centersfile = sprintf("centers_M%d.txt", Mval)

plot assignfile using 1:2:3 with points pt 1 ps 0.6 lc variable title "paradeigmata", \
     centersfile using 1:2 with points pt 3 ps 2.5 lc rgb "black" title "kentra omadwn"
