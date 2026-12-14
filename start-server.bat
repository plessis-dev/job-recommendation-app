@echo off
setlocal
echo ======================================================================
echo   Launching Job Recommendation App (GL Bajaj AIML Department)
echo ======================================================================

set "JAVA_EXE=C:\Program Files\Java\jdk-26\bin\java.exe"
set "JAVAC_EXE=C:\Program Files\Java\jdk-26\bin\javac.exe"

if not exist "%JAVA_EXE%" (
    set "JAVA_EXE=java"
    set "JAVAC_EXE=javac"
)

echo Compiling Java REST Server and AI Recommendation Engine...
cd /d "%~dp0"
"%JAVAC_EXE%" -d backend backend\JobRecommendationServer.java
if errorlevel 1 (
    echo Error during compilation!
    pause
    exit /b 1
)

echo Starting HTTP Server at http://localhost:8080 ...
start "" http://localhost:8080
"%JAVA_EXE%" -cp backend com.glbajaj.jobrecommendation.JobRecommendationServer 8080
pause
