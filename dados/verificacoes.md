# Verificações automáticas (gerado por dados/scripts/extrair_dados.py)

## Execuções ausentes

Nenhuma: as 14 execuções de cada classe estão presentes.

## Universo de mutantes nas 14 execuções

| Classe | Execuções | Mutantes | Conjunto idêntico (chave completa¹) | Multiconjunto idêntico (classe+método+linha+mutador) |
|---|---|---|---|---|
| Fraction | 14 | 266 | sim | sim |
| Range | 14 | 94 | sim | sim |
| MutableInt | 14 | 35 | sim | sim |
| CircularFifoQueue | 14 | 81 | sim | sim |

¹ classe, método, descritor do método, linha, mutador, índices de bytecode e descrição. A chave curta pedida (classe+método+linha+mutador) não é única: vários mutantes podem ter a mesma linha e o mesmo mutador, por isso ela é comparada como multiconjunto.

## Totais (só KILLED)

| Classe | M | A | B s1 | B mediana [mín–máx] | C | Só A | Só B | Ambas | Nenhuma (A,B s1) | Não mortos em C |
|---|---|---|---|---|---|---|---|---|---|---|
| Fraction | 266 | 200 (75,2%) | 160 (60,2%) | 59,4% [59,0–60,2] | 201 (75,6%) | 42 | 2 | 158 | 64 | 65 |
| Range | 94 | 81 (86,2%) | 76 (80,9%) | 80,9% [80,9–80,9] | 86 (91,5%) | 10 | 5 | 71 | 8 | 8 |
| MutableInt | 35 | 32 (91,4%) | 35 (100,0%) | 100,0% [100,0–100,0] | 35 (100,0%) | 0 | 3 | 32 | 0 | 0 |
| CircularFifoQueue | 81 | 63 (77,8%) | 63 (77,8%) | 77,8% [77,8–77,8] | 70 (86,4%) | 7 | 7 | 56 | 11 | 11 |
| **Total** | 476 | 376 (79,0%) | 334 (70,2%) | – | 392 (82,4%) | 59 | 17 | 317 | 83 | 84 |

Sensibilidade (KILLED + TIMED_OUT), total: A 81,9% | B s1 74,2%

## C × (A ∪ B semente 1)

- Fraction.greatestCommonDivisor:360 – MathMutator (Replaced integer division with multiplication): morto por A ou B s1, mas não por C. Status: A = TIMED_OUT, B s1 = KILLED, C = TIMED_OUT

## Causas dos mutantes exclusivos (Tabela 3 do artigo)

| Causa | Mutantes |
|---|---:|
| Valores extremos fora do domínio gerado | 22 |
| Asserção exata que a propriedade não faz | 15 |
| Entradas inválidas, nulas ou uso indevido não gerados | 11 |
| Detectados por B apenas como TIMED_OUT | 7 |
| Métodos não exercitados por B | 4 |
| Valores de retorno não verificados por A | 6 |
| Combinações não enumeradas por A | 5 |
| Estado e índices do buffer circular | 4 |
| Caminhos não cobertos ou com tempo esgotado em A | 2 |