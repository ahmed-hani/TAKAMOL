@echo off

rem
rem checkpoint.bat
rem $Revision$
rem

@java -classpath %CLASSPATH%;..\WEB-INF\lib\hsqldb-2.3.0.jar org.hsqldb.util.ScriptTool -database //localhost -url jdbc:hsqldb:hsql: -port 9001 -script checkpoint.sql
