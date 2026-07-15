@echo off

echo N.B:
echo - Arguments are : INSTALL or UNINSTALL or no arguments
echo - JavaService must be in your PATH to install the service

call env.bat

if "%1" == "INSTALL"    goto install
if "%1" == "UNINSTALL"  goto uninstall
goto console

:install

   JavaService.exe -install resize %JRE_BIN%\hotspot\jvm.dll -Djava.class.path=%LOCAL_CP% -Xmx256M -start dPortal.batch.resize -out %DPORTAL%\resize.log -err %DPORTAL%\resize.err -current %DPORTAL%

goto end

:uninstall
   JavaService.exe -uninstall resize

goto end

:console
Rem -Xrunhprof:cpu=times
   echo "Processing..."
   echo %LOCAL_CP%
   %JRE_BIN%\java -Xmx256M -classpath %LOCAL_CP% dPortal.batch.resize 
   rem 2> %DPORTAL%\resize.err > %DPORTAL%\resize.log
   rem  cmd /C"cd .. && batch\resize"

goto end

:end

cd batch

echo .
    




