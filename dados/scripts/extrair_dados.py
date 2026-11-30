"""Extrai os dados consolidados de dados/ a partir dos mutations.xml do PIT em relatorios-pit/.

Uso (na raiz do repositório):  python dados/scripts/extrair_dados.py

Lê relatorios-pit/<Classe>/<pasta>/<trat>_s<semente>_t<exemplos>.xml (os 14 relatórios de cada classe)
e grava em dados/:
  - mutation-score.csv          uma linha por execução
  - mutantes-por-operador.csv   mutador (e família) × tratamento, A e B semente 1 (1.000 exemplos)
  - mutantes-exclusivos.csv     mutantes mortos só por A ou só por B semente 1
  - verificacoes.md             universo de mutantes, totais e pontos de conferência
Métrica principal: só KILLED conta como morto. Sensibilidade: KILLED + TIMED_OUT.
As causas dos mutantes exclusivos seguem as categorias da Tabela 3 do artigo e são validadas por contagem.
Somente biblioteca padrão do Python 3.8+. Os relatórios do PIT são apenas lidos.
"""
import csv
import glob
import os
import re
import statistics
import sys
import xml.etree.ElementTree as ET
from collections import Counter

RAIZ = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
RELATORIOS = os.path.join(RAIZ, "relatorios-pit")
DADOS = os.path.join(RAIZ, "dados")
CLASSES = ["Fraction", "Range", "MutableInt", "CircularFifoQueue"]
ESPERADAS = [("A", 0, 0)] + [("B", s, 1000) for s in range(1, 11)] + [("B", 1, 10), ("B", 1, 100), ("C", 1, 1000)]
# Mesmo agrupamento de analisar.py (usado nas tabelas do artigo): comparação por substring do nome do mutador
FAMILIAS = {
    "conditionalsboundary": "Fronteira de condição",
    "negateconditionals": "Negação de condição",
    "removeconditional": "Remoção de condicional",
    "math": "Aritmético",
    "increments": "Incremento",
    "invertnegs": "Inversão de sinal",
    "returns": "Valor de retorno",
    "voidmethodcall": "Remoção de chamada",
}
CAUSAS_TABELA_3 = {
    "Valores extremos fora do domínio gerado": 22,
    "Asserção exata que a propriedade não faz": 15,
    "Entradas inválidas, nulas ou uso indevido não gerados": 11,
    "Detectados por B apenas como TIMED_OUT": 7,
    "Métodos não exercitados por B": 4,
    "Valores de retorno não verificados por A": 6,
    "Combinações não enumeradas por A": 5,
    "Estado e índices do buffer circular": 4,
    "Caminhos não cobertos ou com tempo esgotado em A": 2,
}


def familia(mutador):
    nome = mutador.lower()
    for chave, rotulo in FAMILIAS.items():
        if chave in nome:
            return rotulo
    return "Outros"


def causa_exclusivo(mutante, morto_por, status_a, status_b):
    classe = mutante["classe"].rsplit(".", 1)[-1]
    metodo = mutante["metodo"]
    linha = mutante["linha"]

    if morto_por == "A":
        if status_b == "TIMED_OUT":
            return "Detectados por B apenas como TIMED_OUT"
        if classe == "Range" and metodo in {"between", "is"}:
            return "Métodos não exercitados por B"
        if metodo in {"toProperString", "reduce", "hashCode"}:
            return "Asserção exata que a propriedade não faz"
        if (
            (classe == "Fraction" and (
                (metodo == "getFraction" and linha in {214, 217, 220, 266})
                or (metodo == "getReducedFraction" and linha == 300)
            ))
            or (classe == "Range" and metodo in {"isEndedBy", "isStartedBy"})
            or (classe.startswith("CircularFifoQueue") and metodo in {"next", "remove"})
        ):
            return "Entradas inválidas, nulas ou uso indevido não gerados"
        if classe == "Fraction" and (
            metodo in {"addAndCheck", "mulAndCheck", "mulPosAndCheck", "subAndCheck",
                       "addSub", "invert", "negate", "pow"}
            or (metodo == "getFraction" and linha in {189, 229})
            or (metodo == "getReducedFraction" and linha in {307, 308, 309, 312})
        ):
            return "Valores extremos fora do domínio gerado"
    else:
        if (
            (classe == "MutableInt" and metodo in {"decrementAndGet", "getAndAdd"})
            or (classe == "Range" and metodo == "isNaturalOrdering")
            or (classe.startswith("CircularFifoQueue") and metodo in {"isFull", "maxSize"})
        ):
            return "Valores de retorno não verificados por A"
        if (
            (classe == "Range" and metodo in {"equals", "intersectionWith"})
            or (classe.startswith("CircularFifoQueue") and metodo == "add")
        ):
            return "Combinações não enumeradas por A"
        if classe.startswith("CircularFifoQueue") and metodo in {"size", "get"}:
            return "Estado e índices do buffer circular"
        if (
            classe == "Fraction"
            and ((metodo == "getFraction" and status_a == "NO_COVERAGE")
                 or (metodo == "greatestCommonDivisor" and status_a == "TIMED_OUT"))
        ):
            return "Caminhos não cobertos ou com tempo esgotado em A"
    raise ValueError(
        f"Mutante exclusivo sem causa mapeada: {classe}.{metodo}:{linha} "
        f"(morto por {morto_por}; A={status_a}; B={status_b})"
    )


def ler(caminho):
    """Devolve {chave_completa: dict} de um mutations.xml."""
    mutantes = {}
    for m in ET.parse(caminho).getroot().iter("mutation"):
        g = lambda tag: (m.findtext(tag) or "").strip()
        idx = ",".join(i.text for i in m.iter("index"))
        chave = (g("mutatedClass"), g("mutatedMethod"), g("methodDescription"),
                 g("lineNumber"), g("mutator"), idx, g("description"))
        if chave in mutantes:
            raise SystemExit(f"chave de mutante repetida em {caminho}: {chave}")
        mutantes[chave] = {
            "classe": g("mutatedClass"), "metodo": g("mutatedMethod"), "linha": int(g("lineNumber")),
            "mutador": g("mutator").replace("org.pitest.mutationtest.engine.gregor.mutators.", ""),
            "descricao": g("description"), "status": m.get("status"),
        }
    return mutantes


def carregar():
    dados, ausentes = {}, []
    for classe in CLASSES:
        runs = {}
        for arq in glob.glob(os.path.join(RELATORIOS, classe, "*", "*.xml")):
            r = re.match(r"([ABC])_s(\d+)_t(\d+)\.xml$", os.path.basename(arq))
            if r:
                runs[(r.group(1), int(r.group(2)), int(r.group(3)))] = ler(arq)
        ausentes += [(classe, k) for k in ESPERADAS if k not in runs]
        dados[classe] = runs
    return dados, ausentes


def mortos(mut, sens=False):
    aceitos = ("KILLED", "TIMED_OUT") if sens else ("KILLED",)
    return {k for k, v in mut.items() if v["status"] in aceitos}


def pct(n, d):
    return round(100.0 * n / d, 2) if d else ""


def br(x, casas=1):
    return f"{x:.{casas}f}".replace(".", ",")


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")  # console do Windows usa cp1252
    dados, ausentes = carregar()
    linhas, ops, exclusivos, notas = [], {}, [], []

    for classe in CLASSES:
        for (trat, semente, ex), mut in sorted(dados[classe].items()):
            st = Counter(v["status"] for v in mut.values())
            k, kt = len(mortos(mut)), len(mortos(mut, True))
            linhas.append({
                "classe": classe, "tratamento": trat, "semente": semente if trat != "A" else "",
                "exemplos": ex if trat != "A" else "", "total": len(mut),
                "killed": st["KILLED"], "survived": st["SURVIVED"], "no_coverage": st["NO_COVERAGE"],
                "timed_out": st["TIMED_OUT"],
                "outros_status": len(mut) - st["KILLED"] - st["SURVIVED"] - st["NO_COVERAGE"] - st["TIMED_OUT"],
                "ms_killed": pct(k, len(mut)), "ms_killed_timeout": pct(kt, len(mut)),
            })

    # operadores e exclusivos: A × B semente 1 (1.000 exemplos)
    for classe in CLASSES:
        a, b = dados[classe].get(("A", 0, 0)), dados[classe].get(("B", 1, 1000))
        if not a or not b:
            continue
        ma, mb = mortos(a), mortos(b)
        for chave, v in a.items():
            reg = ops.setdefault((familia(v["mutador"]), v["mutador"]), [0, 0, 0])
            reg[0] += 1
            reg[1] += chave in ma
            reg[2] += chave in mb
        for chave in sorted((ma ^ mb) & set(b), key=lambda c: (int(c[3]), c)):
            v = a[chave]
            exclusivos.append({
                "classe": classe, "classe_mutada": v["classe"].rsplit(".", 1)[-1], "metodo": v["metodo"],
                "linha": v["linha"], "operador": v["mutador"], "descricao": v["descricao"],
                "morto_por": "A" if chave in ma else "B", "status_A": v["status"],
                "status_B_s1": b[chave]["status"],
                "causa": causa_exclusivo(
                    v, "A" if chave in ma else "B", v["status"], b[chave]["status"]
                ),
            })

    causas_encontradas = Counter(row["causa"] for row in exclusivos)
    if causas_encontradas != Counter(CAUSAS_TABELA_3):
        raise SystemExit(
            f"Contagens de causas não conferem com a Tabela 3: {causas_encontradas}"
        )

    def gravar(nome, regs, campos):
        with open(os.path.join(DADOS, nome), "w", encoding="utf-8", newline="") as f:
            w = csv.DictWriter(f, fieldnames=campos, lineterminator="\n")
            w.writeheader()
            w.writerows(regs)

    gravar("mutation-score.csv", linhas, list(linhas[0]))
    gravar("mutantes-por-operador.csv", [
        {"familia": fam, "mutador": mt, "mutantes": r[0], "killed_A": r[1], "ms_A": pct(r[1], r[0]),
         "killed_B_s1": r[2], "ms_B_s1": pct(r[2], r[0])}
        for (fam, mt), r in sorted(ops.items())],
        ["familia", "mutador", "mutantes", "killed_A", "ms_A", "killed_B_s1", "ms_B_s1"])
    gravar("mutantes-exclusivos.csv", exclusivos, list(exclusivos[0]) if exclusivos else ["classe"])

    # ---------- verificações ----------
    notas.append("# Verificações automáticas (gerado por dados/scripts/extrair_dados.py)\n")
    notas.append("## Execuções ausentes\n")
    notas.append("Nenhuma: as 14 execuções de cada classe estão presentes.\n" if not ausentes else
                 "\n".join(f"- {c}: {k}" for c, k in ausentes) + "\n")

    notas.append("## Universo de mutantes nas 14 execuções\n")
    notas.append("| Classe | Execuções | Mutantes | Conjunto idêntico (chave completa¹) | Multiconjunto idêntico (classe+método+linha+mutador) |")
    notas.append("|---|---|---|---|---|")
    for classe in CLASSES:
        runs = dados[classe]
        ref = runs.get(("A", 0, 0)) or next(iter(runs.values()))
        iguais = all(set(m) == set(ref) for m in runs.values())
        curta = lambda m: Counter((c[0], c[1], c[3], c[4]) for c in m)
        iguais_curta = all(curta(m) == curta(ref) for m in runs.values())
        tamanhos = sorted({len(m) for m in runs.values()})
        notas.append(f"| {classe} | {len(runs)} | {'/'.join(map(str, tamanhos))} | {'sim' if iguais else 'NÃO'} | "
                     f"{'sim' if iguais_curta else 'NÃO'} |")
    notas.append("\n¹ classe, método, descritor do método, linha, mutador, índices de bytecode e descrição. "
                 "A chave curta pedida (classe+método+linha+mutador) não é única: vários mutantes podem "
                 "ter a mesma linha e o mesmo mutador, por isso ela é comparada como multiconjunto.\n")

    notas.append("## Totais (só KILLED)\n")
    notas.append("| Classe | M | A | B s1 | B mediana [mín–máx] | C | Só A | Só B | Ambas | Nenhuma (A,B s1) | Não mortos em C |")
    notas.append("|---|---|---|---|---|---|---|---|---|---|---|")
    tot, difs_c = Counter(), []
    for classe in CLASSES:
        runs = dados[classe]
        a, b, c = runs[("A", 0, 0)], runs[("B", 1, 1000)], runs[("C", 1, 1000)]
        ma, mb, mc = mortos(a), mortos(b), mortos(c)
        msb = [100.0 * len(mortos(runs[("B", s, 1000)])) / len(a) for s in range(1, 11)]
        n = len(a)
        nenhuma = n - len(ma | mb)
        for chave, val in (("M", n), ("A", len(ma)), ("B", len(mb)), ("C", len(mc)), ("soA", len(ma - mb)),
                           ("soB", len(mb - ma)), ("ambas", len(ma & mb)), ("nenhuma", nenhuma),
                           ("naoC", n - len(mc)), ("A_sens", len(mortos(a, True))), ("B_sens", len(mortos(b, True)))):
            tot[chave] += val
        notas.append(f"| {classe} | {n} | {len(ma)} ({br(100 * len(ma) / n)}%) | {len(mb)} ({br(100 * len(mb) / n)}%) | "
                     f"{br(statistics.median(msb))}% [{br(min(msb))}–{br(max(msb))}] | {len(mc)} ({br(100 * len(mc) / n)}%) | "
                     f"{len(ma - mb)} | {len(mb - ma)} | {len(ma & mb)} | {nenhuma} | {n - len(mc)} |")
        # C deveria conter A ∪ B s1; listar diferenças
        faltam = sorted((ma | mb) - mc, key=lambda k: int(k[3]))
        extras = sorted(mc - (ma | mb), key=lambda k: int(k[3]))
        for rot, conj in (("morto por A ou B s1, mas não por C", faltam), ("morto por C, mas não por A nem B s1", extras)):
            for k in conj:
                difs_c.append(f"- {classe}.{a[k]['metodo']}:{a[k]['linha']} – {a[k]['mutador']} ({a[k]['descricao']}): "
                              f"{rot}. Status: A = {a[k]['status']}, B s1 = {b[k]['status']}, C = {c[k]['status']}")
    T = tot["M"]
    notas.append(f"| **Total** | {T} | {tot['A']} ({br(100 * tot['A'] / T)}%) | {tot['B']} ({br(100 * tot['B'] / T)}%) | – | "
                 f"{tot['C']} ({br(100 * tot['C'] / T)}%) | {tot['soA']} | {tot['soB']} | {tot['ambas']} | {tot['nenhuma']} | {tot['naoC']} |")
    notas.append(f"\nSensibilidade (KILLED + TIMED_OUT), total: A {br(100 * tot['A_sens'] / T)}% | B s1 {br(100 * tot['B_sens'] / T)}%\n")
    notas.append("## C × (A ∪ B semente 1)\n")
    notas.append("\n".join(difs_c) + "\n" if difs_c else "Em todas as classes, os mortos de C são exatamente A ∪ B s1.\n")
    notas.append("## Causas dos mutantes exclusivos (Tabela 3 do artigo)\n")
    notas.append("| Causa | Mutantes |")
    notas.append("|---|---:|")
    for causa, quantidade in CAUSAS_TABELA_3.items():
        notas.append(f"| {causa} | {causas_encontradas[causa]} |")
    with open(os.path.join(DADOS, "verificacoes.md"), "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(notas))
    print("\n".join(notas))


if __name__ == "__main__":
    main()
