"""Acrescenta QuickTheories (escopo de teste) e o plugin do PIT ao pom.xml do projeto-alvo.

Uso: python3 ajustar_pom.py <caminho/pom.xml> <junit4|junit5>
Nada mais no pom é alterado; a operação é idempotente.
"""
import sys

PITEST = "1.17.4"
JUNIT5_PLUGIN = "1.2.1"
QUICKTHEORIES = "0.26"


def inserir_antes(texto, marcador, trecho, ultimo_antes=None):
    """Insere `trecho` imediatamente antes da primeira ocorrência de `marcador`
    (ou da última ocorrência anterior à posição `ultimo_antes`)."""
    if ultimo_antes is None:
        pos = texto.index(marcador)
    else:
        pos = texto.rindex(marcador, 0, ultimo_antes)
    return texto[:pos] + trecho + texto[pos:]


def main():
    caminho, tipo = sys.argv[1], sys.argv[2]
    pom = open(caminho, encoding="utf-8").read()
    if "pitest-maven" in pom:
        print(caminho, "já estava ajustado")
        return

    dependencia = (
        "    <dependency>\n"
        "      <groupId>org.quicktheories</groupId>\n"
        "      <artifactId>quicktheories</artifactId>\n"
        f"      <version>{QUICKTHEORIES}</version>\n"
        "      <scope>test</scope>\n"
        "    </dependency>\n  "
    )
    # </dependencies> de nível de projeto (indentação de dois espaços; ignora dependencyManagement e perfis)
    pom = inserir_antes(pom, "\n  </dependencies>", "\n" + dependencia.rstrip(" ").rstrip("\n"))

    dep_plugin = ""
    if tipo == "junit5":
        dep_plugin = (
            "        <dependencies>\n"
            "          <dependency>\n"
            "            <groupId>org.pitest</groupId>\n"
            "            <artifactId>pitest-junit5-plugin</artifactId>\n"
            f"            <version>{JUNIT5_PLUGIN}</version>\n"
            "          </dependency>\n"
            "        </dependencies>\n"
        )
    plugin = (
        "  <plugin>\n"
        "        <groupId>org.pitest</groupId>\n"
        "        <artifactId>pitest-maven</artifactId>\n"
        f"        <version>{PITEST}</version>\n"
        + dep_plugin +
        "        <configuration>\n"
        "          <mutators><mutator>DEFAULTS</mutator></mutators>\n"
        "          <outputFormats><param>XML</param><param>CSV</param><param>HTML</param></outputFormats>\n"
        "          <timestampedReports>false</timestampedReports>\n"
        "          <threads>2</threads>\n"
        "          <timeoutConstant>8000</timeoutConstant>\n"
        "          <jvmArgs>\n"
        "            <value>-Dpbt.seed=${pbt.seed}</value>\n"
        "            <value>-Dpbt.tries=${pbt.tries}</value>\n"
        "          </jvmArgs>\n"
        "        </configuration>\n"
        "      </plugin>\n    "
    )
    # último </plugins> antes de </build>: a lista de plugins efetivos (não o pluginManagement)
    pom = inserir_antes(pom, "</plugins>", plugin, ultimo_antes=pom.index("</build>"))

    # <properties> de nível de projeto (ignora properties de desenvolvedores e perfis)
    propriedades = "\n    <pbt.seed>0</pbt.seed>\n    <pbt.tries>1000</pbt.tries>"
    pom = inserir_antes(pom, "\n  </properties>", propriedades)

    open(caminho, "w", encoding="utf-8").write(pom)
    print(caminho, "ajustado")


if __name__ == "__main__":
    main()
