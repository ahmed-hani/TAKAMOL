@echo off

Rem
Rem clsImpExp.bat
Rem 

call env.bat

echo %LOCAL_CP%

%JRE_BIN%\java -classpath %LOCAL_CP% dPortal.batch.DB.clsImpExp %*
