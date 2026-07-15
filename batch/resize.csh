#!/bin/csh

#
# A lancer a partir de la racine d'ES  avec la commande ./batch/resize.csh
#

source batch/env.csh

# -Xrunhprof:cpu=times
echo Processing...
echo $LOCAL_CP
$JRE_BIN/java -Xmx256M -classpath $LOCAL_CP es.cls.image.resize 




