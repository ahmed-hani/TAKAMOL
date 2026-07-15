@echo off

Rem
Rem clsSQLExport.bat
Rem 

call env.bat

%JRE_BIN%\java -classpath %LOCAL_CP% dPortal.batch.DB.clsExportJDBC %*



