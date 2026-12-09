@echo off
REM Jalankan FoodRescue (butuh JDK 17+ dan Maven)
cd /d "%~dp0"
mvn clean javafx:run
pause
