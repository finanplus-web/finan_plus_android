# Apoiar o Finan+

O Finan+ é gratuito, sem anúncios e sem coleta de dados. Quem quiser apoiar o desenvolvimento pode doar por Pix, de qualquer valor:

- **No app:** *Ajustes › Aplicativo › Apoiar o Finan+* (logo abaixo de Atualizações, com o ícone de mão com coração), com **Copiar Pix copia e cola** e **Copiar chave Pix**.
- **Chave Pix (aleatória):** `a8b51a52-a28e-4bba-91e7-c97255589217`

Doar é opcional e não libera nada: o app é o mesmo para todo mundo.

## Como funciona (para quem mantém o código)

- `core/Donation.kt` monta o Pix copia e cola (BR Code estático do Banco Central) no próprio app, sem internet. O código vai **sem valor** (sem o campo 54), para quem doa escolher no banco.
- A chave é **aleatória** de propósito: fica pública no app e no GitHub sem expor CPF ou telefone.
- O nome ("Finan Plus") e a cidade ("Brasil") no código são só de exibição; o banco mostra o titular real da conta antes de confirmar.
- O item fica visível na lista de Ajustes, mas não há lembrete, pop-up nem aviso no Início pedindo doação, e isso deve continuar assim.
- Teste: `DonationTest` confere que o código é um Pix válido (CRC), sem valor, com a chave certa, e igual ao da versão web.
