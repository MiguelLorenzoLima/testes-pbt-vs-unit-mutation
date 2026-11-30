# Reproduzir o experimento

O repositório inclui os relatórios da coleta original em [`../relatorios-pit/`](../relatorios-pit/).
Os passos abaixo preparam os projetos Apache Commons nos commits usados e executam uma nova coleta.

## Requisitos

- Bash (Git Bash no Windows), Git e acesso à internet;
- JDK 17 e Maven 3.9 ou superior;
- Python 3.8 ou superior para gerar o resumo após a execução.

## Preparar e executar

Na raiz do repositório:

```bash
bash config/preparar.sh
bash config/executar.sh
python dados/scripts/analisar.py
```

O script de preparação clona Commons Lang 3.14.0 (`c8774fa`) e Commons Collections 4.4
(`cab58b3`) em `projetos/`, instala as suítes PBT e aplica os `pom.xml` guardados em `config/`.
Essa pasta e a pasta `resultados/` são ignoradas pelo Git.

`config/executar.sh` roda 14 configurações por classe: A uma vez, B com 10 sementes e 1.000
exemplos, B com 10 e 100 exemplos (semente 1) e C uma vez. Para executar uma classe como piloto:

```bash
bash config/executar.sh MutableInt
```

A coleta completa levou cerca de 56 minutos no ambiente registrado em
[`RELATORIO_EXECUCAO.md`](RELATORIO_EXECUCAO.md). Os relatórios XML/HTML e os tempos da nova
execução são gravados em `resultados/`; o analisador gera ali `resumo.md` e tabelas CSV.

Antes de executar o PIT, evite que uma IDE recompile os projetos durante a coleta. O relatório
de execução descreve um piloto descartado por interferência do language server Java e as
verificações usadas na coleta final.

## Dados já publicados

Para regenerar os CSVs e as verificações a partir dos relatórios incluídos no repositório, rode:

```bash
python dados/scripts/extrair_dados.py
```

Este comando lê `relatorios-pit/` e atualiza os dados em `dados/`. Ele não lê a nova coleta em
`resultados/`; para analisar uma nova execução, use `python dados/scripts/analisar.py`.
