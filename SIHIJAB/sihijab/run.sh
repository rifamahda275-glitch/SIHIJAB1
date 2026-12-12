#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p out lib
# unduh driver MySQL/MariaDB sekali saja (butuh internet)
if ! ls lib/mariadb-java-client*.jar >/dev/null 2>&1; then
  echo "Mengunduh driver MySQL/MariaDB..."
  curl -fL -o lib/mariadb-java-client-3.3.3.jar https://repo1.maven.org/maven2/org/mariadb/jdbc/mariadb-java-client/3.3.3/mariadb-java-client-3.3.3.jar || echo "Gagal unduh (aplikasi tetap jalan tanpa database)"
fi
javac -encoding UTF-8 -cp "lib/*" -d out src/main/java/sihijab/*.java
echo "Buka http://localhost:8080  (pastikan MySQL di XAMPP sudah Start)"
java -cp "out:lib/*" sihijab.Main
