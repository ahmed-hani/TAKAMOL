#!/bin/sh

export JAVA_HOME=/usr/java/latest
nohup $JAVA_HOME/bin/java -Xmx128M -Xms64M -classpath ./hsqldb-2.3.0.jar org.hsqldb.server.Server dPortal -database dPortal -port 9001 &
# -silent false -trace true 

echo $! > hsqldb_runserver.pid
