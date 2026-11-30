# Property-Based Testing versus testes unitários tradicionais

Este repositório acompanha um estudo empírico sobre como testes baseados em propriedades (PBT) e testes unitários tradicionais detectam mutações em quatro classes Java: `Fraction`, `Range`, `MutableInt` e `CircularFifoQueue`.

## O que foi comparado

Cada classe foi avaliada em três tratamentos:

- **A:** testes unitários existentes no projeto Apache Commons.
- **B:** testes PBT escritos com QuickTheories.
- **C:** combinação dos testes A e B.

As suítes foram comparadas sobre o mesmo universo de **476 mutantes**, distribuídos entre as classes. O estudo obteve Mutation Score agregado de **79,0% para A**, **70,2% para B** (semente 1) e **82,4% para C**. Os resultados indicam que o PBT complementa os testes existentes; não os substitui em todos os casos. Em particular, propriedades com sequências de operações foram úteis para objetos com estado.

## Como consultar os arquivos

- [`suites-pbt/`](suites-pbt/): código das suítes PBT analisadas.
- [`relatorios-pit/`](relatorios-pit/): relatórios brutos do PIT, organizados por classe e tratamento. `A`, `B` e `C` identificam os tratamentos; os nomes de `B` também indicam semente e número de exemplos.
- [`dados/mutation-score.csv`](dados/mutation-score.csv): escores por classe e execução.
- [`dados/mutantes-por-operador.csv`](dados/mutantes-por-operador.csv): resultados por família e mutador, usando as categorias da Tabela 2 do artigo.
- [`dados/mutantes-exclusivos.csv`](dados/mutantes-exclusivos.csv): mutantes detectados exclusivamente por A ou B, classificados nas causas da Tabela 3 do artigo.
- [`dados/verificacoes.md`](dados/verificacoes.md): verificações dos dados consolidados.

Os relatórios PIT apresentam o resultado de cada mutante:

- `KILLED`: algum teste detectou a mutação.
- `SURVIVED`: os testes passaram mesmo com a mutação.
- `NO_COVERAGE`: a linha alterada não foi executada.
- `TIMED_OUT`: a execução excedeu o tempo limite. Não conta como mutante morto no escore principal do estudo.

O Mutation Score principal é a proporção de mutantes `KILLED` entre todos os mutantes gerados. Um escore maior indica que a suíte detectou mais mutações neste experimento, mas não prova, por si só, que o código esteja livre de defeitos.

Para reproduzir a coleta ou regenerar os dados consolidados, consulte [`docs/REPRODUCAO.md`](docs/REPRODUCAO.md). O histórico, as versões e as limitações da coleta estão em [`docs/RELATORIO_EXECUCAO.md`](docs/RELATORIO_EXECUCAO.md).

`dados/analise-original/` preserva as saídas originais da coleta. Elas não foram alteradas; para consultar as tabelas consolidadas atualizadas, use os CSVs acima.

## Nota de transparência

Um agente Claude Code executou a coleta automatizada sob supervisão do usuário. Ferramentas de IA também apoiaram a organização do repositório e a revisão do texto; os autores revisaram o conteúdo.
