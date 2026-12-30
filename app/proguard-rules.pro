# Regras padrão bastam para o código do app: ele não usa reflexão.

# Widgets (WIDGETS.md): o Glance guarda no aparelho o nome da classe de cada widget e a usa para achar os que já
# estão na tela inicial. Com nomes trocados a cada versão, eles parariam de atualizar.
-keep class com.finanplus.widget.*Widget { <init>(); }
-keep class com.finanplus.widget.*Receiver { <init>(); }

# PdfBox-Android (ler fatura em PDF): o decodificador JPEG 2000 é opcional e não vem junto;
# sem esta linha o R8 para o build por causa da classe ausente. Faturas com essas imagens continuam
# com o texto legível (só a imagem não é decodificada).
-dontwarn com.gemalto.jp2.**
