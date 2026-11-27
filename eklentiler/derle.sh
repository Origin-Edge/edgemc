#!/bin/bash
# EdgeMC eklentilerini derler. Kullanım: ./derle.sh <paket_dizini> [eklenti ...]
# Paper eklentileri: <paket>/smp altındaki Paper kütüphaneleri + bütün eklenti jar'larına karşı derlenir.
# Velocity eklentileri (EdgeVelocity): <paket>/velocity/velocity.jar'a karşı.
set -u
KOK=$(cd "$(dirname "$0")" && pwd)
PAKET=${1:?paket dizini}; shift
CIKTI="$KOK/_cikti"; mkdir -p "$CIKTI"
PAPER_CP=$(find "$PAKET/smp/libraries" "$PAKET/smp/versions" -name '*.jar' 2>/dev/null | tr '\n' ':')
EKLENTI_CP=$(ls "$PAKET"/{smp,lobby,kitpvp}/plugins/*.jar 2>/dev/null | grep -v '/Edge' | tr '\n' ':')
VELO_CP="$PAKET/velocity/velocity.jar:$(ls "$PAKET"/velocity/plugins/*.jar 2>/dev/null | grep -v '/Edge' | tr '\n' ':')"
LISTE=${*:-$(ls -d "$KOK"/Edge*/ | xargs -n1 basename)}
ok=0; hata=0
for n in $LISTE; do
  d="$KOK/$n"; [ -d "$d/src/main/java" ] || continue
  t=$(mktemp -d)
  if grep -rqs 'com.velocitypowered' "$d/src/main/java"; then CP="$VELO_CP"; else CP="$PAPER_CP$EKLENTI_CP"; fi
  if javac -nowarn -encoding UTF-8 --release 21 -proc:none -cp "$CP" -d "$t" $(find "$d/src/main/java" -name '*.java') 2>"$t.log"; then
    cp -r "$d/src/main/resources/." "$t/" 2>/dev/null
    (cd "$t" && jar cf "$CIKTI/$n.jar" .) && ok=$((ok+1)) && echo "✓ $n"
  else
    hata=$((hata+1)); echo "✗ $n ($(grep -c 'error:' "$t.log") hata)"; grep -m5 'error:' "$t.log" | sed 's#.*/src/main/java/#   #'
  fi
  rm -rf "$t" "$t.log"
done
echo "derlenen: $ok, hatalı: $hata → $CIKTI"
