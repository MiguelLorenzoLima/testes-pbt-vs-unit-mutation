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
