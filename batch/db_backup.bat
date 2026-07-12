@echo off

rem
rem db_backup.bat
rem $Revision$
rem

set LOCAL_BACKUP_DIR=d:\backup
set REMOTE_BACKUP_DIR=\\ravel\DBEcs

rem
rem --- ORACLE ---
rem

rem
rem Sauvegarde base standard ORACLE
rem
exp dportal/dportal@v8 compress=y file=%LOCAL_BACKUP_DIR%\eversuite.dmp

rem
rem Sauvegarde base test ORACLE
rem
exp dportal_test/dportal_test@v8 compress=y file=%LOCAL_BACKUP_DIR%\eversuite_test.dmp

rem
rem Sauvegarde base v3.0 Oracle
rem
exp es_3_0/es_3_0@v8 compress=y file=%LOCAL_BACKUP_DIR%\eversuite_3_0.dmp


rem
rem --- HSQLDB ---
rem

rem
rem Sauvegarde base standard HSQLDB
rem
cd d:\progra~1\hsqldb\dPortal
call checkpoint.bat
copy /y dPortal.script %LOCAL_BACKUP_DIR%\eversuite.script

rem
rem Sauvegarde base test HSQLDB
rem
cd d:\progra~1\hsqldb\dPortal_test
call checkpoint.bat
copy /y dPortal.script %LOCAL_BACKUP_DIR%\eversuite_test.script

rem
rem Sauvegarde base v3.0 HSQLDB
rem
cd d:\progra~1\hsqldb\es_3_0
call checkpoint.bat
copy /y dPortal.script %LOCAL_BACKUP_DIR%\eversuite_3_0.script

rem
rem --- SQLServer ---
rem

rem
rem Sauvegarde base standard SQLServer
rem
isql -Udportal -Pdportal -Q"backup database dportal to DISK='%LOCAL_BACKUP_DIR%\eversuite.dat' with init"

rem
rem Sauvegarde base test SQLServer
rem
isql -Udportal_test -Pdportal_test -Q"backup database dportal_test to DISK='%LOCAL_BACKUP_DIR%\eversuite_test.dat' with init"

rem
rem Sauvegarde base v3.0 SQLServer
rem
isql -Ues_3_0 -Pes_3_0 -Q"backup database es_3_0 to DISK='%LOCAL_BACKUP_DIR%\eversuite_3_0.dat' with init"

rem
rem --- ---
rem

rem
rem Recopier des fichiers sur RAVEL
rem
xcopy /s /y %LOCAL_BACKUP_DIR% %REMOTE_BACKUP_DIR%









