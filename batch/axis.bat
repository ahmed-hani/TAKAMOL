
Rem
Rem axis.bat : $Revision$
Rem

set eversuite=d:\java\s1studio\eversuite_dev\WEB-INF\lib
set axis=%eversuite%


java -classpath %axis%\axis.jar;%axis%\commons-logging.jar;%axis%\commons-discovery.jar;%axis%\jaxrpc.jar;%axis%\saaj.jar;%axis%\wsdl4j.jar;%eversuite%\xerces.jar org.apache.axis.wsdl.WSDL2Java http://jmf/cold/WSMaxCold.WSDL
