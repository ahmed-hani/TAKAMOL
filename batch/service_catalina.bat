
Rem
Rem service_catalina.bat
Rem
Rem version : $Revision$
Rem


SET CATALINA_HOME=c:\Progra~1\tomcat
SET JDK_HOME=c:\Progra~1\JavaSoft\sdk

JavaService.exe -install catalina %JDK_HOME%\jre\bin\hotspot\jvm.dll -Xmx256M -Djava.class.path=%CATALINA_HOME%\bin\bootstrap.jar;%CATALINA_HOME%\common\lib\servlet.jar;%JDK_HOME%\lib\tools.jar -Dcatalina.home=%CATALINA_HOME% -start org.apache.catalina.startup.Bootstrap -params start -stop org.apache.catalina.startup.Bootstrap -params stop -out %CATALINA_HOME%\logs\eversuite.log -err %CATALINA_HOME%\logs\eversuite.log  


rem -current:    The current working directory for the service. Relative paths will be relative to this directory.
rem exemple : JavaService.exe -install catalina %JDK_HOME%\....... - current D:\