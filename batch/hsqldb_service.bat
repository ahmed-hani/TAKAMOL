
Rem call env.bat

set JRE=D:\Progra~1\JavaSoft\SDK\JRE
set HSQLDB=d:\progra~1\hsqldb
set LOCAL_CP=%HSQLDB%\lib\hsqldb.jar

d:\progra~1\javasoft\tools\JavaService.exe -install hsqldb %JRE%\bin\hotspot\jvm.dll -Djava.class.path=%LOCAL_CP% -start org.hsqldb.Server -params dPortal -database dPortal -port 9001 -silent false -trace true -stop org.hsqldb.util.ShutdownServer -params dPortal -database dPortal -port 9001 -out %HSQLDB%\hsqldb_service.log -err %HSQLDB%\hsqldb_service.err -current %HSQLDB%\dPortal

