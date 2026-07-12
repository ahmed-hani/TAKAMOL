@echo off

set CLASSPATH=

Rem pour que le parcourt par ShowDir commence au bon endroits
cd ..\webapps\dPortal

Rem Java
set JAVA_HOME=d:\progra~1\javasoft\jre

Rem Tomcat
set TOMCAT_HOME=d:\progra~1\tomcat

Rem Expresso
Rem set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\webapps\expresso\web-inf\lib\xerces.jar
Rem set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\webapps\expresso\WEB-INF\classes\com\jcorporate

Rem dPortal
set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\webapps\dPortal\conf
set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\webapps\dPortal\web-inf\lib\oracle.jar
set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\webapps\dPortal\web-inf\lib\hsqldb.jar
set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\lib\log4j.jar
set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\lib\log4j-core.jar
set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\lib\JDBCLog.jar
set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\webapps\dPortal

Rem JIVE
set CLASSPATH=%CLASSPATH%;%TOMCAT_HOME%\lib\hsqldb.jar

rem $Id$
rem Startup batch file for tomcat servner.

rem This batch file written and tested under Windows NT
rem Improvements to this file are welcome

if not "%TOMCAT_HOME%" == "" goto start

SET TOMCAT_HOME=.
if exist "%TOMCAT_HOME%\bin\tomcat.bat" goto start

SET TOMCAT_HOME=..
if exist "%TOMCAT_HOME%\bin\tomcat.bat" goto start

SET TOMCAT_HOME=
echo Unable to determine the value of TOMCAT_HOME.
goto eof

:start
call "%TOMCAT_HOME%\bin\tomcat" start %1 %2 %3 %4 %5 %6 %7 %8 %9

:eof
