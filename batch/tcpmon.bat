

Rem
Rem tcpmon.bat : $Revision$
Rem 

set axis=d:\java\s1studio\eversuite_dev\WEB-INF\lib
set eversuite=d:\java\s1studio\eversuite_dev\WEB-INF\lib

java -classpath %axis%\axis.jar;%axis%\commons-logging.jar;%axis%\commons-discovery.jar;%axis%\jaxrpc.jar;%axis%\saaj.jar;%axis%\wsdl4j.jar;%eversuite%\xerces.jar org.apache.axis.utils.tcpmon 



