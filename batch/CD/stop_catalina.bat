@echo off

rem
rem stop_catalina.bat : $Revision$
rem

call catalina_env.bat

tomcat-4.0.6\bin\catalina stop 
