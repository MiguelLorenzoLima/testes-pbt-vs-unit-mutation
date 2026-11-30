#!/usr/bin/env bash
# Prepara os projetos no commit fixado, instala as suítes PBT e configura o PIT.
# Execute a partir de qualquer diretório; projetos temporários ficam na raiz do repositório.
set -euo pipefail
CONFIG="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$CONFIG/.." && pwd)"
PROJETOS="$RAIZ/projetos"
mkdir -p "$PROJETOS"
cd "$PROJETOS"

clonar() { # repo tag diretorio
  [ -d "$3" ] || git clone -q "https://github.com/$1" "$3"
  git -C "$3" checkout -q "$2"
  echo "$3 -> $(git -C "$3" rev-parse HEAD)"
}
clonar apache/commons-lang rel/commons-lang-3.14.0 commons-lang
clonar apache/commons-collections commons-commons-collections-4.4 commons-collections

LANG_PBT="$PROJETOS/commons-lang/src/test/java/org/apache/commons/lang3/pbt"
COLLECTIONS_PBT="$PROJETOS/commons-collections/src/test/java/org/apache/commons/collections4/pbt"
mkdir -p "$LANG_PBT" "$COLLECTIONS_PBT"
cp -f "$RAIZ/suites-pbt/lang/"*.java "$LANG_PBT/"
cp -f "$RAIZ/suites-pbt/collections/"*.java "$COLLECTIONS_PBT/"

cp -f "$CONFIG/commons-lang/pom.xml" "$PROJETOS/commons-lang/pom.xml"
cp -f "$CONFIG/commons-collections/pom.xml" "$PROJETOS/commons-collections/pom.xml"
echo "Projetos prontos. Próximo passo: bash config/executar.sh"
