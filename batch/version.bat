@echo off

rem
rem version.bat
rem
rem $Revision$
rem

set eversuite_home=D:\Java\sources_es\modules\es
set tomcat_home=d:\progra~1\tomcat-4.1.18


set initial_dir=%CD%

set CLASSPATH=

Rem Les library EverSuite

Rem cd %eversuite_home%\WEB-INF\lib
Rem for %%i in (*.jar) do call %eversuite_home%\batch\add_lib.bat %%i

Rem Les library de Tomcat pour les servlet entre autre

Rem cd %tomcat_home%\common\lib
REm for %%i in (*.jar) do call %eversuite_home%\batch\add_lib.bat %%i

set CLASSPATH=%CLASSPATH%;%tomcat_home%\common\lib\servlet.jar
set CLASSPATH=%CLASSPATH%;%eversuite_home%\WEB-INF\lib\log4j-1.2.8.jar
set CLASSPATH=%CLASSPATH%;%eversuite_home%\WEB-INF\lib\jdom.jar
set CLASSPATH=%CLASSPATH%;%eversuite_home%\WEB-INF\lib\freemarker2.jar


java -cp %CLASSPATH%;%eversuite_home%\WEB-INF\classes es.cls.core.tools.clsCheckingVersion path=%eversuite_home%\WEB-INF\classes\es

cd %initial_dir%