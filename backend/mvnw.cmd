@echo off
if defined MAVEN_HOME ("%MAVEN_HOME%\bin\mvn.cmd" %*) else (mvn.cmd %*)
