#!/usr/bin/env bash
# Executa o PIT para cada classe e tratamento e guarda os relatórios XML em ./resultados.
#   A = testes unitários existentes do projeto
#   B = suíte PBT (QuickTheories), 10 sementes × 1.000 exemplos + doses de 10 e 100 exemplos (semente 1)
#   C = A ∪ B (semente 1, 1.000 exemplos)
# Uso: bash config/executar.sh            (tudo)
#      bash config/executar.sh Fraction   (uma classe)
set -euo pipefail
CONFIG="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$CONFIG/.." && pwd)"
PROJETOS="$RAIZ/projetos"
RES="$RAIZ/resultados"; mkdir -p "$RES"
SKIP="-Drat.skip=true -Djacoco.skip=true -Dcheckstyle.skip=true -Dspotbugs.skip=true -Dpmd.skip=true \
-Djapicmp.skip=true -Danimal.sniffer.skip=true -Dmaven.javadoc.skip=true -Dcyclonedx.skip=true -Dmoditect.skip=true -Dcommons.felix.version=5.1.9"
SEMENTES="1 2 3 4 5 6 7 8 9 10"

# classe | projeto | classes-alvo | suíte A | suíte B
CLASSES=(
"Fraction|commons-lang|org.apache.commons.lang3.math.Fraction|org.apache.commons.lang3.math.FractionTest|org.apache.commons.lang3.pbt.FractionPropertiesTest"
"Range|commons-lang|org.apache.commons.lang3.Range,org.apache.commons.lang3.Range\$*|org.apache.commons.lang3.RangeTest|org.apache.commons.lang3.pbt.RangePropertiesTest"
"MutableInt|commons-lang|org.apache.commons.lang3.mutable.MutableInt|org.apache.commons.lang3.mutable.MutableIntTest|org.apache.commons.lang3.pbt.MutableIntPropertiesTest"
"CircularFifoQueue|commons-collections|org.apache.commons.collections4.queue.CircularFifoQueue,org.apache.commons.collections4.queue.CircularFifoQueue\$*|org.apache.commons.collections4.queue.CircularFifoQueueTest|org.apache.commons.collections4.pbt.CircularFifoQueuePropertiesTest"
)

if [ ! -f "$RES/tempos.csv" ]; then
  echo "classe,tratamento,semente,exemplos,segundos" > "$RES/tempos.csv"
fi
for proj in commons-lang commons-collections; do
  (cd "$PROJETOS/$proj" && mvn -q $SKIP -DskipTests test-compile)
done

rodar() { # nome proj alvo testes trat semente exemplos
  local dir="$PROJETOS/$2" saida="$RES/$1/$5_s$6_t$7.xml"
  mkdir -p "$RES/$1"
  [ -f "$saida" ] && { echo "já existe: $saida"; return; }
  echo ">> $1 $5 semente=$6 exemplos=$7"
  local ini=$(date +%s)
  (cd "$dir" && mvn -q $SKIP org.pitest:pitest-maven:mutationCoverage \
      -DtargetClasses="$3" -DtargetTests="$4" -Dpbt.seed="$6" -Dpbt.tries="$7")
  echo "$1,$5,$6,$7,$(( $(date +%s) - ini ))" >> "$RES/tempos.csv"
  cp "$dir/target/pit-reports/mutations.xml" "$saida"
  if [ "$5" != "A" ] && [ "$6" = "1" ] && [ "$7" = "1000" ]; then
    local html="$RES/$1/html_$5"
    mkdir -p "$html"
    cp -r "$dir/target/pit-reports/." "$html/"
  fi
}

for linha in "${CLASSES[@]}"; do
  IFS='|' read -r nome proj alvo sA sB <<< "$linha"
  [ $# -gt 0 ] && [ "$1" != "$nome" ] && continue
  rodar "$nome" "$proj" "$alvo" "$sA" A 0 0
  html_a="$RES/$nome/html_A"
  mkdir -p "$html_a"
  cp -r "$PROJETOS/$proj/target/pit-reports/." "$html_a/"
  for s in $SEMENTES; do rodar "$nome" "$proj" "$alvo" "$sB" B "$s" 1000; done
  for t in 10 100; do rodar "$nome" "$proj" "$alvo" "$sB" B 1 "$t"; done
  rodar "$nome" "$proj" "$alvo" "$sA,$sB" C 1 1000
done
echo "Concluído. Próximo passo: python dados/scripts/analisar.py"
