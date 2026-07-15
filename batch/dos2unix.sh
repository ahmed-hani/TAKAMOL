#!/bin/sh

#
# dos2unix
#

sed -e 's/.$//' $1  

#
# unix2dos
#
# sed -e 's/$/\r/' myunix.txt > mydos.txt
#


