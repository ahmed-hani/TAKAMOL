@echo off

rem
rem mkdoc.bat
rem
rem $Revision$
rem

set CLASSPATH=

cd d:\java\s1studio\eversuite_dev\WEB-INF\lib
for %%i in (*.jar) do call d:\java\s1studio\eversuite_dev\batch\add_lib.bat %%i

cd d:\progra~1\tomcat-4.0.6\common\lib
for %%i in (*.jar) do call d:\java\s1studio\eversuite_dev\batch\add_lib.bat %%i


rem javadoc -version -d d:\java\s1studio\eversuite_dev\JavaDoc -sourcepath ../src dPortal dPortal.admin dPortal.app dPortal.basket dPortal.batch dPortal.core dPortal.doc dPortal.fulltext dPortal.hfa dPortal.image dPortal.log dPortal.net dPortal.portlet dPortal.tools dPortal.topicmaps dPortal.voffice dPortal.z3950 dPortal.app.fs dPortal.app.query dPortal.app.session dPortal.app.sql dPortal.app.workflow dPortal.batch.DB dPortal.batch.webservices dPortal.webdav.collections dPortal.webdav.lib dPortal.webdav.resources dPortal.weka

Rem *** En version 1.4
rem d:\progra~1\javasoft\sdk14\bin\javadoc -d d:\java\s1studio\eversuite_dev\JavaDoc -sourcepath ..\WEB-INF\classes dPortal -subpackages
d:\progra~1\javasoft\sdk14\bin\javadoc -d d:\java\s1studio\eversuite_dev\JavaDoc -sourcepath d:\java\s1studio\eversuite_dev\WEB-INF\classes\ dPortal -subpackages dPortal


cd d:\java\s1studio\eversuite_dev\batch


pause
