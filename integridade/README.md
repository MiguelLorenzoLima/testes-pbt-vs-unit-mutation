# Integridade dos relatórios

- `md5-antes.txt`: MD5 dos 163 arquivos de `resultados/` como vieram em `entrega_resultados.zip`
  (MD5 do zip: `cc06197ef89687e968633a7417d5007b`), antes da reorganização. Na comparação inicial,
  o conteúdo extraído foi idêntico ao ZIP; duas páginas HTML foram removidas posteriormente, como
  documentado em `mapeamento.csv`.
- `md5-depois.txt`: MD5 dos 161 arquivos preservados nos caminhos atuais (`relatorios-pit/` e
  `dados/analise-original/`). Para conferir, rode na raiz: `md5sum -c integridade/md5-depois.txt`.
- `mapeamento.csv`: caminho original → caminho no repositório, com MD5 e situação. Há 161 arquivos
  preservados (`sim`) e duas páginas HTML obsoletas removidas intencionalmente.

Os arquivos preservados foram só movidos, e as pastas, renomeadas. As duas páginas HTML removidas
eram uma página `MutableInt` excedente e seu índice local em `Fraction/A`; os XMLs não foram alterados.
O `.gitattributes` desliga a conversão de fim de linha nessas pastas para que as somas continuem válidas
depois de um checkout no Windows.

O ZIP original não está incluído no repositório. Assim, as somas em `md5-depois.txt` podem ser
conferidas contra os arquivos publicados; a comparação com o ZIP é o registro da reorganização
original, não uma verificação reproduzível sem aquele arquivo.

O relatório da execução (`docs/RELATORIO_EXECUCAO.md`, P2) cita também o MD5 dos 2.092 `.class` dos dois
projetos, tirado antes e depois da coleta (0 diferenças). Essas listas não vieram no material entregue
e, por isso, não estão aqui.
