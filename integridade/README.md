# Integridade dos relatórios

- `md5-antes.txt`: MD5 dos 163 arquivos de `resultados/` como vieram em `entrega_resultados.zip`
  (MD5 do zip: `cc06197ef89687e968633a7417d5007b`), antes da reorganização. O conteúdo extraído no
  repositório foi comparado com o zip original e é idêntico.
- `md5-depois.txt`: MD5 dos mesmos arquivos nos caminhos atuais (`relatorios-pit/` e `dados/analise-original/`).
  Para conferir, rode na raiz: `md5sum -c integridade/md5-depois.txt`.
- `mapeamento.csv`: caminho original → caminho no repositório, com o MD5 e a conferência (`sim` em todos os 163).

Os arquivos foram só movidos, e as pastas, renomeadas. Nenhum relatório do PIT teve o conteúdo alterado.
O `.gitattributes` desliga a conversão de fim de linha nessas pastas para que as somas continuem válidas
depois de um checkout no Windows.

O ZIP original não está incluído no repositório. Assim, as somas em `md5-depois.txt` podem ser
conferidas contra os arquivos publicados; a comparação com o ZIP é o registro da reorganização
original, não uma verificação reproduzível sem aquele arquivo.

O relatório da execução (`docs/RELATORIO_EXECUCAO.md`, P2) cita também o MD5 dos 2.092 `.class` dos dois
projetos, tirado antes e depois da coleta (0 diferenças). Essas listas não vieram no material entregue
e, por isso, não estão aqui.
