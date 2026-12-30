# Exportações no visual do app (1.25.0)

O relatório em PDF, o comprovante e a imagem das despesas compartilhadas seguem o [Saldo gigante](SALDO-GIGANTE.md). Os cálculos são os mesmos de antes.

| Arquivo | Fundo do topo | Número principal |
|---|---|---|
| Relatório em PDF | O do Início (azul, lilás e rosa) | Saldo do período |
| Comprovante em PDF | Verde, como a tela de compartilhadas | Falta receber, ou o total quando está quitada |
| Imagem para enviar | Verde | Falta receber, ou o total quando está quitada |

## Regras

- As cores são sempre as do tema Claro, para o arquivo sair igual em qualquer tema.
- Só a primeira página tem fundo colorido. As outras são brancas, para gastar menos tinta.
- Valor nunca é cortado: se não couber, a letra diminui. Nome e descrição longos levam "…".
- Um painel que não cabe continua na página seguinte e repete o título das colunas.
- A situação sempre tem texto além da cor.

## Relatório

1. Saldo do período, receitas e despesas com a comparação, a receber, a pagar, média por dia e número de lançamentos. Com **Acumular saldo entre os meses** ligado, entram o saldo anterior e o acumulado.
2. Para onde foi: ícone, barra, porcentagem, média por mês e limite de cada categoria, em uma lista só. O gráfico de rosca e a tabela repetiam os mesmos valores e saíram.
3. Mês a mês, com gráfico quando há mais de um mês, e a tabela.
4. De onde veio, maiores despesas, contas e metas.
5. Lançamentos separados por mês, se a opção estiver ligada, e como ler o relatório.

## No código

- `export/Desenho.kt`: cores (`Cor`), traços (`Ink`) e folhas A4 com quebra de página (`PdfPen`).
- `export/Icones.kt`: ícones em traçado, para não borrar no PDF, e o ícone do app.
- `export/PdfReport.kt`, `export/SharedPdf.kt` e `export/SharedImage.kt`: cada arquivo.

`ExportacoesTest` fotografa todas as folhas, também com valores enormes, nomes longos, muita gente e nenhum dado.
