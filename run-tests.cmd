@echo off
cd /d C:\Users\malen\IdeaProjects\tests
call "C:\Program Files\apache-maven-3.9.16\apache-maven\src\bin\mvn.cmd" clean test -DsuiteXmlFile=src/test/resources/testng-web.xml
pause
