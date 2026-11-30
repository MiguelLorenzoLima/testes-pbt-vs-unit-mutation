# Relatório de execução – experimento PIT (PBT × testes unitários)

Data da execução: 2026-11-27. Executado por agente (Claude Code) na máquina do usuário, conforme
o plano de execução usado durante o experimento. O plano não acompanha este repositório. Este
relatório documenta a execução e registra limitações; a interpretação dos resultados está no artigo.

## 1. Versões efetivamente usadas

| Item | Versão |
|---|---|
| SO | Windows 11 Pro 10.0.26200 (build 26200.9974), amd64; locale pt_BR, codificação Cp1252 |
| Shell | Git Bash (Git for Windows 2.55.0.windows.4) |
| JDK | OpenJDK 17.0.21.1 (Eclipse Temurin 17.0.21.1+2) |
| Maven | Apache Maven 3.9.11 |
| Python | 3.12.10 (chamado como `python`; ver alteração A1) |
| PIT (`pitest-maven` / `pitest`) | 1.17.4 |
| `pitest-junit5-plugin` (Commons Lang) | 1.2.1 (o valor original de `ajustar_pom.py`, sem troca) |
| QuickTheories | 0.26 |
| `maven-bundle-plugin` (Commons Collections) | 5.1.9 (o original 4.1.0 foi substituído; ver alteração A2) |
| Mutadores | `DEFAULTS` |
| Sementes / exemplos | sementes 1–10 × 1.000 exemplos; semente 1 × 10 e × 100 exemplos (sem alteração) |

## 2. Commits dos projetos

| Projeto | Tag | Commit |
|---|---|---|
| Commons Lang | `rel/commons-lang-3.14.0` | `c8774fa74adbbbcd4e5f915ab6bc3aa10d877419` |
| Commons Collections | `commons-commons-collections-4.4` | `cab58b3a8093a2f6b84f12783a3fb358747310f7` |

Os dois começam com os prefixos esperados (`c8774fa`, `cab58b3`).

## 3. Alterações feitas no pacote, nos `pom.xml` e no ambiente

### A1. Atalho `python3` → `python` (ambiente, fora do pacote; coleta original)
- **Motivo:** no Windows só existe `python`, e `python3` aciona o alias da Microsoft Store e falha.
  A versão de `preparar.sh` usada naquela coleta chamava `python3`.
- **O que foi feito:** um script `python3` (`exec python "$@"`) num diretório temporário da sessão,
  posto à frente no `PATH`. **Nenhum arquivo do pacote foi alterado por isso.**

### A2. Versão do `maven-bundle-plugin` no Commons Collections (script usado na coleta original)
- **Problema:** no piloto 5.1, o build do Commons Collections falhou antes dos testes com
  `Failed to execute goal org.apache.felix:maven-bundle-plugin:4.1.0:manifest (bundle-manifest) ... ConcurrentModificationException`.
  O plugin 4.1.0 vem do `commons-parent` 48 (propriedade `commons.felix.version`) e é incompatível com o JDK 17.
- **Correção:** a propriedade foi sobrescrita na linha de comando com `-Dcommons.felix.version=5.1.9`,
  acrescentada à variável `SKIP` de `executar.sh`. O mesmo flag foi usado no comando do piloto 5.1 do
  Commons Collections. **Nenhum `pom.xml` foi alterado por isso.** No Commons Lang (parent 64) o flag não
  afeta a execução do PIT.
- Diff de `executar.sh`:
  ```diff
  -  -Djapicmp.skip=true -Danimal.sniffer.skip=true -Dmaven.javadoc.skip=true -Dcyclonedx.skip=true -Dmoditect.skip=true"
  +  -Djapicmp.skip=true -Danimal.sniffer.skip=true -Dmaven.javadoc.skip=true -Dcyclonedx.skip=true -Dmoditect.skip=true -Dcommons.felix.version=5.1.9"
  ```

### A3. `PYTHONIOENCODING=utf-8` ao rodar `analisar.py` (ambiente)
- **Problema:** o `analisar.py` gravou `resumo.md` e os CSVs, mas falhou no `print` final com
  `UnicodeEncodeError: 'charmap' codec can't encode character '\u222a'` (o caractere `∪`), porque o console
  do Windows usa cp1252.
- **Correção:** o script foi rodado de novo com `PYTHONIOENCODING=utf-8 python3 analisar.py`. **O script
  não foi alterado.** Os arquivos de saída da segunda execução substituíram os da primeira.
  O analisador mantido neste repositório agora configura UTF-8 diretamente, evitando depender dessa
  variável no console.

### A4. `pom.xml` dos projetos
Os `pom.xml` têm **somente** as inserções feitas por `ajustar_pom.py`, sem nenhuma edição manual:
dependência QuickTheories 0.26 (escopo test), propriedades `pbt.seed=0`/`pbt.tries=1000` e o plugin
`pitest-maven` 1.17.4. No Commons Lang há também a dependência `pitest-junit5-plugin` 1.2.1. Os arquivos
finais vão no `.zip`.
Resultado de `git diff --stat`: commons-lang `pom.xml | 31 +`, commons-collections `pom.xml | 24 +`,
ambos só com inserções.

### Verificação das regras 1–3
- `git status` nos dois clones: o único arquivo modificado é `pom.xml`, e o único diretório novo é
  `src/test/java/.../pbt/` (suíte B). **Nada mudou em `src/main` nem na suíte A.**
- `diff -r` entre a suíte B do pacote e a copiada para os projetos: **idênticas**. Nenhuma propriedade
  foi alterada nem enfraquecida.

## 4. Problemas encontrados e como foram resolvidos

### P1. Build do Commons Collections com JDK 17: resolvido pela alteração A2.

### P2. A IDE recompilava os projetos durante o PIT: primeiro piloto descartado
- **Sintoma:** no primeiro `./executar.sh MutableInt`:
  - a execução `B_s2_t1000` registrou `No test classes identified to scan`, com 0 testes e 0 mortos;
  - A e B semente 1 geraram 35 mutantes, e as outras execuções geraram 36. O mutante extra era
    `MutableInt.equals:179 – BooleanFalseReturnValsMutator`.
- **Causa:** o language server Java do VS Code (extensão `redhat.java` 1.58.0, processo jdt.ls) importou
  os projetos Maven de `projetos/` e recompilava automaticamente para `target/classes` e
  `target/test-classes` com o compilador do Eclipse (ECJ). Os `.class` tinham horários de gravação no meio
  da coleta. O ECJ gera bytecode diferente do `javac` (de onde vem o mutante extra), e a recompilação
  apagou `test-classes` no momento da semente 2.
- **Resolução:**
  1. O usuário desativou a extensão Java.
  2. Os resultados do primeiro piloto foram **descartados**.
  3. `mvn clean` nos dois projetos e o piloto foi repetido: as 14 execuções deram 35 mutantes, todas
     executaram testes e todas usaram classes compiladas pelo `javac` do Maven.
  4. A pasta de resultados desse segundo piloto também foi tirada de `resultados/` antes da coleta
     completa, porque `executar.sh` reescreve `tempos.csv` a cada chamada.
- **Controle durante a coleta completa:**
  - registrei o MD5 de todos os 2.092 `.class` (classes e testes dos dois projetos) antes e depois da
    coleta, com **0 diferenças**;
  - um monitor verificou a cada 3 s se algum `.class` era regravado, e nenhum foi.
  - Observação: o jdt.ls voltou a ser iniciado às 09:47:46, depois que a extensão foi reativada, mas não
    alterou nenhum arquivo de classe durante a coleta.

### P3. Avisos `Minion exited abnormally due to TIMED_OUT`
256 ocorrências no log da coleta, a maioria na Fraction. São mutantes que causam laço infinito ou
lentidão. O PIT os registra como `TIMED_OUT`, comportamento esperado; não houve intervenção.

### Observação sobre `analisar.py` (registrada, não corrigida)
A tabela "Efeito do número de exemplos" usa valores já arredondados para 2 casas (`round(x, 2)` em
`tabela_classes.csv`) e depois os formata com 1 casa. Isso gera arredondamento duplo:
- Fraction semente 1: 60,15 % aparece como **60,1** nessa tabela e como **60,2** (máximo) na tabela 1.
- Range: 80,85 % aparece como **80,8** e como **80,9**.

Os valores exatos estão em `tabela_classes.csv` (`MS_B_t1000`, `MS_B_max`). O script não foi modificado.

## 5. Conferências finais (seção 6 do plano)
- As 4 pastas em `resultados/` têm 14 XMLs cada: `A_s0_t0`, `B_s1..10_t1000`, `B_s1_t10`, `B_s1_t100` e
  `C_s1_t1000`. Também há `html_A`, `html_B` e `html_C`.
- Número de mutantes, igual em todas as execuções de cada classe: Fraction 266, Range 94, MutableInt 35,
  CircularFifoQueue 81.
- Todas as execuções examinaram testes: 1 classe de teste em A e B, 2 em C.
- `analisar.py` **não emitiu avisos** de universos de mutantes diferentes.
- O log da coleta não tem `BUILD FAILURE`, `[ERROR]` nem `No test classes identified`.

## 6. Tempo da coleta
- Início: 2026-11-27 09:46:36. Fim: 2026-11-27 10:42:24.
- **Tempo total de parede: 55 min 48 s**, incluindo o `test-compile` inicial e o overhead do Maven.
- Soma dos tempos por execução em `tempos.csv`: 3.310 s (55 min 10 s).
- Durante a coleta o computador não foi usado para tarefas pesadas. O VS Code continuou aberto.

## 7. Saída completa de `python3 analisar.py`

(executado como `PYTHONIOENCODING=utf-8 python3 analisar.py`; ver A3)

Esta é a saída bruta do analisador original da coleta. A família `Outros` agrupa mutadores que o
script original não classificou nas demais famílias; a Tabela 2 do artigo os redistribui em
“Remoção de condicional” e “Valor de retorno”. Os scripts atuais fazem esse agrupamento diretamente.
O arredondamento duplo mostrado na saída histórica também foi corrigido no analisador atual; os
arquivos originais em `dados/analise-original/` foram preservados.

```
## Tabela – Mutation Score por classe (critério principal: KILLED)

| Classe | M | MS A (%) | MS B mediana (%) [mín–máx, 10 sementes] | MS C = A∪B (%) | Δ B−A (p.p.) | Só A | Só B | Ambas | Nenhuma | McNemar p |
|---|---|---|---|---|---|---|---|---|---|---|
| CircularFifoQueue | 81 | 77,8 | 77,8 [77,8–77,8] | 86,4 | 0,0 | 7 | 7 | 56 | 11 | 1.0000 |
| Fraction | 266 | 75,2 | 59,4 [59,0–60,2] | 75,6 | -15,8 | 42 | 2 | 158 | 64 | 0.0000 |
| MutableInt | 35 | 91,4 | 100,0 [100,0–100,0] | 100,0 | 8,6 | 0 | 3 | 32 | 0 | 0.2500 |
| Range | 94 | 86,2 | 80,9 [80,9–80,9] | 91,5 | -5,3 | 10 | 5 | 71 | 8 | 0.3018 |

## Tabela – Detecção por família de operador (A × B, semente 1)

| Família | M | Mortos A | MS A (%) | Mortos B | MS B (%) |
|---|---|---|---|---|---|
| Aritmético | 100 | 81 | 81,0 | 77 | 77,0 |
| Fronteira de condição | 53 | 21 | 39,6 | 16 | 30,2 |
| Incremento | 4 | 3 | 75,0 | 3 | 75,0 |
| Inversão de sinal | 16 | 12 | 75,0 | 11 | 68,8 |
| Outros | 258 | 221 | 85,7 | 187 | 72,5 |
| Remoção de chamada | 6 | 5 | 83,3 | 5 | 83,3 |
| Valor de retorno | 39 | 33 | 84,6 | 35 | 89,7 |

## Tabela – Efeito do número de exemplos na suíte B (semente 1)

| Classe | 10 exemplos | 100 exemplos | 1.000 exemplos |
|---|---|---|---|
| CircularFifoQueue | 77,8 | 77,8 | 77,8 |
| Fraction | 58,6 | 59,0 | 60,1 |
| MutableInt | 100,0 | 100,0 | 100,0 |
| Range | 80,8 | 80,8 | 80,8 |

## Síntese entre classes

- Classes analisadas: 4; mediana de Δ (B−A): -2,7 p.p.
- Wilcoxon pareado exato: W+ = 2.0, p = 0.7500; correlação rank-biserial = -0,3
- Atenção: com menos de 6 classes, o menor p bilateral possível é ≥ 0,0625; a síntese entre classes é descritiva. A inferência principal é o McNemar por classe.

## Tempo de execução do PIT (s)

- CircularFifoQueue: A = 28 s; B (mediana, 1.000 exemplos) = 81.0 s
- Fraction: A = 122 s; B (mediana, 1.000 exemplos) = 130.0 s
- MutableInt: A = 10 s; B (mediana, 1.000 exemplos) = 16.0 s
- Range: A = 10 s; B (mediana, 1.000 exemplos) = 20.5 s

Arquivos gravados em `resultados/` no pacote usado na coleta; os relatórios incluídos neste
repositório foram reorganizados em `relatorios-pit/` e `dados/analise-original/`.
```

## 8. Conteúdo de `entrega_resultados.zip`
- `resultados/`: XMLs, `html_*`, `tempos.csv`, `resumo.md`, `tabela_classes.csv`,
  `tabela_operadores.csv`, `sobreviventes_para_classificar.csv` (159 mutantes + cabeçalho).
- `RELATORIO_EXECUCAO.md` (este arquivo).
- `projetos/commons-lang/pom.xml` e `projetos/commons-collections/pom.xml` finais.
- `logs/coleta.log`: log completo do Maven/PIT da coleta, para auditoria.
