@echo off

rem
rem update_to_localhost.bat
rem $Revision$
rem

@java -classpath %CLASSPATH%;..\WEB-INF\lib\hsqldb-2.3.0.jar org.hsqldb.util.ScriptTool -database //localhost -url jdbc:hsqldb:hsql: -port 9001 -script update_to_localhost.sql
