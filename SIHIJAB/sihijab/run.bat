@echo off
cd /d "%~dp0"
if not exist out mkdir out
if not exist lib mkdir lib
if not exist lib\mariadb-java-client-3.3.3.jar (
  echo Mengunduh driver MySQL/MariaDB...
  powershell -Command "try { Invoke-WebRequest https://repo1.maven.org/maven2/org/mariadb/jdbc/mariadb-java-client/3.3.3/mariadb-java-client-3.3.3.jar -OutFile lib\mariadb-java-client-3.3.3.jar } catch { Write-Host 'Gagal unduh (aplikasi tetap jalan tanpa database)' }"
)
javac -encoding UTF-8 -cp "lib\*" -d out src\main\java\sihijab\*.java
if errorlevel 1 (echo Gagal compile. Pastikan JDK 17+ terpasang. & pause & exit /b 1)
echo Pastikan MySQL di XAMPP sudah Start.
echo Membuka http://localhost:8080 ...
start http://localhost:8080
java -cp "out;lib\*" sihijab.Main
pause
