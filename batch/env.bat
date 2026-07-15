rem
rem ENV.BAT
rem

rem
rem Tomcat library
rem
set TOMCAT_HOME=D:\ProgramFiles\tomcat-4.1.18

rem
rem DPORTAL library
rem
set DPORTAL=D:\Java\s1studio\eversuite_dev
set DPORTAL_CLASSES=%DPORTAL%\web-inf\classes
set DPORTAL_LIB=%DPORTAL%\web-inf\lib

rem Pour specifier ou se trouve le params.xml entre autre
rem on se trouve alors dans le repertoire dPortal
rem cd ..

rem
rem JRE bin & library
rem
rem Attention le JDK doit indiquer le chemin vers le JRE et non pas vers le SDK
rem
set JRE=D:\ProgramFiles\javasoft\sdk\jre
set JRE_BIN=%JRE%\bin
set JRE_LIB=%JRE%\lib

rem
rem JAI library
rem
set JAI_LIB=D:\progra~1\JavaSoft\jai\jre\lib\ext

rem
rem Setting up Local Class_Path
rem 
set LOCAL_CP=

rem
rem Attention: L'odre d'apparition des classes a son importance
rem
set LOCAL_CP=%LOCAL_CP%;%JAI_LIB%\jai_codec.jar;%JAI_LIB%\jai_core.jar;%JAI_LIB%\mlibwrapper_jai.jar
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_CLASSES%

rem Driver JDBC Oracle
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\classes12.jar

rem Driver JDBC SQLServer
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\JSQLConnect.jar

rem Driver JDBC SyBase
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\jconn2.jar

set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\jdom.jar;%TOMCAT_HOME%\common\lib\servlet.jar;%DPORTAL_LIB%\xerces.jar
set LOCAL_CP=%LOCAL_CP%;%JRE_LIB%\i18n.jar;%JRE_LIB%\jaws.jar;%JRE_LIB%\rt.jar;%JRE_LIB%\sunrsasign.jar;%JRE_LIB%\dt.jar;%JRE_LIB%\tools.jar

Rem ESSIS
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\essis.jar"

Rem Freemarker
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\freemarker2.jar"

Rem Xalan
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\xalan.jar"

Rem NanoXML
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\nanoxml.jar

Rem db.properties
Rem set LOCAL_CP=%LOCAL_CP%;%DPORTAL%\conf

Rem log4j
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\log4j.jar

Rem log4j JDBCAppender
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\JDBCLog.jar

Rem JDBC Interbase Driver
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\interclient.jar;%DPORTAL_LIB%\interclient-core.jar;%DPORTAL_LIB%\interclient-res.jar;%DPORTAL_LIB%\interclient-utils.jar

Rem JDBC HSqlDB
set LOCAL_CP=%LOCAL_CP%;%DPORTAL_LIB%\hsqldb.jar





