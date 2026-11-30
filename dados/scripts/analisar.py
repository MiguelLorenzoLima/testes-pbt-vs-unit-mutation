"""Análise dos relatórios do PIT gerados por executar.sh.

Lê resultados/<Classe>/<trat>_s<semente>_t<exemplos>.xml e produz, em resultados/:
  - resumo.md                          tabelas prontas para as seções de resultados do artigo
  - tabela_classes.csv                 Mutation Score por classe e tratamento
  - tabela_operadores.csv              detecção por família de operador
  - sobreviventes_para_classificar.csv mutantes não mortos por A ou por B, para a análise qualitativa
Somente biblioteca padrão do Python 3.8+.
"""
import csv
import glob
import itertools
import math
import os
import re
import statistics
import sys
import xml.etree.ElementTree as ET

RAIZ = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
RES = os.path.join(RAIZ, "resultados")
STATUS = ["KILLED", "SURVIVED", "NO_COVERAGE", "TIMED_OUT", "MEMORY_ERROR", "RUN_ERROR", "NON_VIABLE"]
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


def familia(mutador):
    nome = mutador.lower()
    for chave, rotulo in FAMILIAS.items():
        if chave in nome:
            return rotulo
    return "Outros"


def ler(caminho):
    """Devolve {chave_do_mutante: (status, familia, descricao_legivel)}."""
    mutantes = {}
    for m in ET.parse(caminho).getroot().iter("mutation"):
        g = lambda tag: (m.findtext(tag) or "").strip()
        idx = ",".join(i.text for i in m.iter("index"))
        chave = (g("mutatedClass"), g("mutatedMethod"), g("methodDescription"),
                 g("lineNumber"), g("mutator"), idx, g("description"))
        legivel = f'{g("mutatedClass").rsplit(".", 1)[-1]}.{g("mutatedMethod")}:{g("lineNumber")} – {g("description")}'
        mutantes[chave] = (m.get("status"), familia(g("mutator")), legivel)
    return mutantes


def morto(status, criterio):
    if criterio == "principal":
        return status == "KILLED"
    return status in ("KILLED", "TIMED_OUT", "MEMORY_ERROR", "RUN_ERROR")


def escore(mut, criterio="principal"):
    if not mut:
        return float("nan")
    return 100.0 * sum(morto(s, criterio) for s, _, _ in mut.values()) / len(mut)


def mcnemar_exato(b, c):
    """Teste exato de McNemar (binomial bilateral) sobre os pares discordantes b e c."""
    n = b + c
    if n == 0:
        return 1.0
    k = min(b, c)
    p = sum(math.comb(n, i) for i in range(0, k + 1)) / 2 ** n
    return min(1.0, 2 * p)


def wilcoxon_exato(difs):
    """Wilcoxon pareado exato (bilateral), por enumeração dos sinais; zeros descartados."""
    d = [x for x in difs if abs(x) > 1e-12]
    n = len(d)
    if n == 0:
        return float("nan"), 1.0, float("nan")
    ordem = sorted(range(n), key=lambda i: abs(d[i]))
    postos = [0.0] * n
    i = 0
    while i < n:  # postos médios para empates
        j = i
        while j + 1 < n and abs(abs(d[ordem[j + 1]]) - abs(d[ordem[i]])) < 1e-12:
            j += 1
        for k in range(i, j + 1):
            postos[ordem[k]] = (i + j) / 2 + 1
        i = j + 1
    w_mais = sum(p for p, x in zip(postos, d) if x > 0)
    total = sum(postos)
    obs = abs(w_mais - total / 2)
    extremos = 0
    for sinais in itertools.product((0, 1), repeat=n):
        w = sum(p for p, s in zip(postos, sinais) if s)
        extremos += abs(w - total / 2) >= obs - 1e-12
    r_bisserial = (2 * w_mais - total) / total  # correlação rank-biserial pareada
    return w_mais, extremos / 2 ** n, r_bisserial


def carregar():
    dados = {}
    for pasta in sorted(glob.glob(os.path.join(RES, "*", ""))):
        classe = os.path.basename(os.path.dirname(pasta))
        for arq in glob.glob(os.path.join(pasta, "*.xml")):
            m = re.match(r"([ABC])_s(\d+)_t(\d+)\.xml$", os.path.basename(arq))
            if m:
                dados.setdefault(classe, {})[(m.group(1), int(m.group(2)), int(m.group(3)))] = ler(arq)
    return dados


def fmt(x):
    return "–" if x != x else f"{x:.1f}".replace(".", ",")


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    dados = carregar()
    if not dados:
        raise SystemExit("Nenhum relatório em resultados/. Rode bash config/executar.sh antes.")
    linhas_md, tab_classes, tab_ops, sobreviventes, difs = [], [], {}, [], []

    linhas_md.append("## Tabela – Mutation Score por classe (critério principal: KILLED)\n")
    linhas_md.append("| Classe | M | MS A (%) | MS B mediana (%) [mín–máx, 10 sementes] | MS C = A∪B (%) | Δ B−A (p.p.) | Só A | Só B | Ambas | Nenhuma | McNemar p |")
    linhas_md.append("|---|---|---|---|---|---|---|---|---|---|---|")
    for classe, runs in dados.items():
        a = runs.get(("A", 0, 0))
        bs = {k[1]: v for k, v in runs.items() if k[0] == "B" and k[2] == 1000}
        c = runs.get(("C", 1, 1000))
        if not a or not bs:
            print(f"[aviso] {classe}: faltam relatórios de A ou B; classe ignorada")
            continue
        b1 = bs.get(1) or next(iter(bs.values()))
        if set(a) != set(b1):
            print(f"[aviso] {classe}: universos de mutantes diferentes entre A e B "
                  f"({len(a)} × {len(b1)}). Verifique versões e configuração antes de interpretar.")
        comuns = set(a) & set(b1)
        ms_a = escore(a)
        ms_b = [escore(v) for v in bs.values()]
        med_b = statistics.median(ms_b)
        ms_c = escore(c) if c else float("nan")
        so_a = sum(morto(a[k][0], "principal") and not morto(b1[k][0], "principal") for k in comuns)
        so_b = sum(morto(b1[k][0], "principal") and not morto(a[k][0], "principal") for k in comuns)
        ambas = sum(morto(a[k][0], "principal") and morto(b1[k][0], "principal") for k in comuns)
        nenhuma = len(comuns) - so_a - so_b - ambas
        p = mcnemar_exato(so_a, so_b)
        difs.append(med_b - ms_a)
        cont_a = {s: sum(v[0] == s for v in a.values()) for s in STATUS}
        cont_b = {s: sum(v[0] == s for v in b1.values()) for s in STATUS}
        tab_classes.append({
            "classe": classe, "M": len(a),
            **{f"A_{s}": cont_a[s] for s in STATUS}, **{f"B1_{s}": cont_b[s] for s in STATUS},
            "MS_A": round(ms_a, 2), "MS_B_mediana": round(med_b, 2), "MS_B_min": round(min(ms_b), 2),
            "MS_B_max": round(max(ms_b), 2), "MS_C": round(ms_c, 2),
            "MS_A_sens": round(escore(a, "sens"), 2), "MS_B1_sens": round(escore(b1, "sens"), 2),
            "so_A": so_a, "so_B": so_b, "ambas": ambas, "nenhuma": nenhuma, "mcnemar_p": round(p, 4),
            **{f"MS_B_t{t}": escore(runs[("B", 1, t)]) for t in (10, 100, 1000) if ("B", 1, t) in runs},
        })
        linhas_md.append(f"| {classe} | {len(a)} | {fmt(ms_a)} | {fmt(med_b)} [{fmt(min(ms_b))}–{fmt(max(ms_b))}] | "
                         f"{fmt(ms_c)} | {fmt(med_b - ms_a)} | {so_a} | {so_b} | {ambas} | {nenhuma} | {p:.4f} |")
        for k in comuns:
            fam = a[k][1]
            reg = tab_ops.setdefault(fam, {"M": 0, "A": 0, "B": 0})
            reg["M"] += 1
            reg["A"] += morto(a[k][0], "principal")
            reg["B"] += morto(b1[k][0], "principal")
            if not (morto(a[k][0], "principal") and morto(b1[k][0], "principal")):
                sobreviventes.append({"classe": classe, "mutante": a[k][2], "familia": fam,
                                      "status_A": a[k][0], "status_B_s1": b1[k][0],
                                      "categoria (preencher)": "", "revisor 1": "", "revisor 2": ""})

    linhas_md.append("\n## Tabela – Detecção por família de operador (A × B, semente 1)\n")
    linhas_md.append("| Família | M | Mortos A | MS A (%) | Mortos B | MS B (%) |")
    linhas_md.append("|---|---|---|---|---|---|")
    for fam, r in sorted(tab_ops.items()):
        linhas_md.append(f"| {fam} | {r['M']} | {r['A']} | {fmt(100 * r['A'] / r['M'])} | {r['B']} | {fmt(100 * r['B'] / r['M'])} |")

    linhas_md.append("\n## Tabela – Efeito do número de exemplos na suíte B (semente 1)\n")
    linhas_md.append("| Classe | 10 exemplos | 100 exemplos | 1.000 exemplos |")
    linhas_md.append("|---|---|---|---|")
    for t in tab_classes:
        linhas_md.append(f"| {t['classe']} | {fmt(t.get('MS_B_t10', float('nan')))} | "
                         f"{fmt(t.get('MS_B_t100', float('nan')))} | {fmt(t.get('MS_B_t1000', float('nan')))} |")

    w, p_w, rb = wilcoxon_exato(difs)
    linhas_md.append("\n## Síntese entre classes\n")
    linhas_md.append(f"- Classes analisadas: {len(difs)}; mediana de Δ (B−A): {fmt(statistics.median(difs)) if difs else '–'} p.p.")
    linhas_md.append(f"- Wilcoxon pareado exato: W+ = {w}, p = {p_w:.4f}; correlação rank-biserial = {fmt(rb) if rb == rb else '–'}")
    if len(difs) < 6:
        linhas_md.append("- Atenção: com menos de 6 classes, o menor p bilateral possível é ≥ 0,0625; "
                         "a síntese entre classes é descritiva. A inferência principal é o McNemar por classe.")
    tempos = os.path.join(RES, "tempos.csv")
    if os.path.exists(tempos):
        linhas_md.append("\n## Tempo de execução do PIT (s)\n")
        with open(tempos, encoding="utf-8") as f:
            reg = list(csv.DictReader(f))
        for classe in dados:
            ta = [int(r["segundos"]) for r in reg if r["classe"] == classe and r["tratamento"] == "A"]
            tb = [int(r["segundos"]) for r in reg if r["classe"] == classe and r["tratamento"] == "B" and r["exemplos"] == "1000"]
            if ta and tb:
                linhas_md.append(f"- {classe}: A = {ta[0]} s; B (mediana, 1.000 exemplos) = {statistics.median(tb)} s")

    with open(os.path.join(RES, "resumo.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(linhas_md) + "\n")
    if tab_classes:
        campos = sorted({k for t in tab_classes for k in t}, key=lambda k: (k != "classe", k))
        with open(os.path.join(RES, "tabela_classes.csv"), "w", newline="", encoding="utf-8") as f:
            w_csv = csv.DictWriter(f, fieldnames=campos)
            w_csv.writeheader()
            w_csv.writerows(tab_classes)
    with open(os.path.join(RES, "tabela_operadores.csv"), "w", newline="", encoding="utf-8") as f:
        w_csv = csv.writer(f)
        w_csv.writerow(["familia", "M", "mortos_A", "mortos_B"])
        for fam, r in sorted(tab_ops.items()):
            w_csv.writerow([fam, r["M"], r["A"], r["B"]])
    if sobreviventes:
        with open(os.path.join(RES, "sobreviventes_para_classificar.csv"), "w", newline="", encoding="utf-8") as f:
            w_csv = csv.DictWriter(f, fieldnames=list(sobreviventes[0]))
            w_csv.writeheader()
            w_csv.writerows(sobreviventes)
    print("\n".join(linhas_md))
    print("\nArquivos gravados em resultados/")


if __name__ == "__main__":
    main()
