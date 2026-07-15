
@echo off

set ORACLE_HOME=D:\Oracle\Ora81
set CLASSPATH=%CLASSPATH%;%ORACLE_HOME%\rdbms\jlib\xsu12.jar
set CLASSPATH=%CLASSPATH%;D:\Java\Produits\lib\JDBCTH~1.ZIP
set CLASSPATH=%CLASSPATH%;%ORACLE_HOME%\lib\xmlparserv2.jar

Rem Export XML
java -classpath %CLASSPATH% OracleXML getXML -conn "jdbc:oracle:thin:@dfr:1521:V8" -encoding "UTF-8" -user "dportal/dportal" "select * from csParams" 
Rem Import XML
Rem java -classpath %CLASSPATH% OracleXML putXML -conn "jdbc:oracle:thin:@dfr:1521:V8" -user "dportal/dportal" -filename "out.xml" "csParams"

