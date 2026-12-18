#!/bin/bash
# Lance l'API Java puis l'application Angular. Ctrl+C arrête les deux.
cd "$(dirname "$0")" || exit 1
exec > >(tee lancement.log) 2>&1

stop() { echo "ERREUR : $1"; exit 1; }

# Java 21 ou plus : JDK du système, de Homebrew, sinon celui fourni avec IntelliJ
JH=""
for j in "$(/usr/libexec/java_home -v 21+ 2>/dev/null)" /opt/homebrew/opt/openjdk*/libexec/openjdk.jdk/Contents/Home \
         "$HOME"/Library/Java/JavaVirtualMachines/*/Contents/Home \
         /Applications/IntelliJ*.app/Contents/jbr/Contents/Home "$HOME"/Applications/IntelliJ*.app/Contents/jbr/Contents/Home; do
  [ -x "$j/bin/javac" ] || continue
  v=$("$j/bin/javac" -version 2>&1 | sed -n 's/^javac \([0-9]*\).*/\1/p')
  [ "${v:-0}" -ge 21 ] && JH="$j" && break
done
[ -n "$JH" ] || stop "Java 21 (ou plus récent) est introuvable."
export JAVA_HOME="$JH" PATH="$JH/bin:$PATH"
echo "Java : $JH"

# Maven : celui du système, sinon celui fourni avec IntelliJ
MVN=$(command -v mvn)
if [ -z "$MVN" ]; then
  for m in /Applications/IntelliJ*.app/Contents/plugins/maven/lib/maven3/bin/mvn "$HOME"/Applications/IntelliJ*.app/Contents/plugins/maven/lib/maven3/bin/mvn; do
    [ -f "$m" ] && MVN="$m" && break
  done
fi
[ -n "$MVN" ] || stop "Maven est introuvable."
echo "Maven : $MVN"

command -v node >/dev/null || stop "Node est introuvable."
echo "Node $(node -v)"

lsof -nP -iTCP:8080 -sTCP:LISTEN >/dev/null && stop "Le port 8080 est déjà utilisé."

echo "--- Démarrage de l'API Java"
(cd backend && exec bash "$MVN" -B spring-boot:run) &
API=$!
trap 'pkill -P $API 2>/dev/null; kill $API 2>/dev/null' EXIT

for i in $(seq 1 180); do
  curl -sf http://localhost:8080/api/machines >/dev/null && break
  kill -0 $API 2>/dev/null || stop "L'API Java s'est arrêtée."
  sleep 2
done
curl -sf http://localhost:8080/api/machines >/dev/null || stop "L'API ne répond pas."
echo "--- API prête"

cd frontend || exit 1
npm install || stop "npm install a échoué."
echo "--- Démarrage de l'application : http://localhost:4200"
npm start -- --open
