@echo off
cd /d C:\Users\malen\IdeaProjects\Test
call mvn clean test -DsuiteXmlFile=src/test/resources/testng-web.xml
