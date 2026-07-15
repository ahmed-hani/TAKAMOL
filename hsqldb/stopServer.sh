#!/bin/sh

JAVA_HOME=/usr/java/latest

# $JAVA_HOME/bin/java -classpath ./hsqldb-2.3.0.jar org.hsqldb.util.ShutdownServer -port 9999 -database dPortal 
# $JAVA_HOME/bin/java -classpath ./hsqldb-2.3.0.jar:./sqltool-2.0.1-rc3.jar org.hsqldb.cmdline.SqlTool --rcfile dPortal.rc localhost-sa --sql 'select * from csuser;' 
$JAVA_HOME/bin/java -classpath ./alias ar asa.jar:./sqltool-2.2.9.jar org.hsqldb.cmdline.SqlTool --inlineRc URL=jdbc:hsqldb:hsql://dufy:9999,USER=sa,PASSWORD= --sql 'shutdown compact;' 
# --sql 'select * from csuser;'
