# Cartly

Marketplace em Java desenvolvido para o Trabalho Final de Programação Orientada a Objetos (UTFPR).

## Integrantes

- Gabriel Schilachta dos Reis
- Gustavo dos Santos Nunes
- Gabriel Felipe Silva Borges

Linguagem: Java (testado com JDK 11 ou superior)

## Proposta

Lojas virtuais que vendem produtos físicos e digitais juntos precisam tratar regras diferentes para cada tipo. O produto físico tem peso, dimensões, frete e controle de estoque. O produto digital, como um e-book ou um software, não tem frete, mas precisa de tamanho de arquivo e link de download. Tratar os dois como se fossem iguais gera erro no preço final e no estoque.

O Cartly é voltado para pequenos e médios lojistas que vendem os dois tipos de produto e precisam organizar o catálogo, o estoque e o cálculo de preço, e também para os clientes que compram na plataforma.

## Funcionalidades

- **Cadastro e login** de clientes, com validação de dados e senha guardada como hash (SHA-256 com salt)
- Duas áreas de acesso: cliente e funcionário
- Funcionário: cadastro de produtos físicos e digitais, **edição de produtos já cadastrados** (nome, preço, peso e dimensões, ou tamanho e link) e controle de estoque (adicionar, remover e consultar quantidades)
- Funcionário também **recebe produtos dos distribuidores**: escolhe um distribuidor, vê o catálogo dele e traz unidades para o estoque da loja
- Distribuidores não têm login nem painel: apenas disponibilizam produtos
- Carrinho de compras com adição e remoção de itens e cálculo do total
- **Formas de pagamento**: Pix, cartão de crédito e boleto
- Finalização de compra com baixa no estoque e **histórico de pedidos**
- Download de produtos digitais comprados (link válido por 7 dias)
- **Persistência** dos dados em arquivos `.txt` ou `.bin`, à escolha
- Interface gráfica (Swing) e interface de terminal, usando a mesma lógica

## Regras de negócio

**Frete** (já incluído no preço final do produto físico, por unidade)
- Produto físico: R$ 10,00 fixos mais R$ 2,00 por kg
- Produto digital: sem frete

**Pagamento**
- Pix: 5% de desconto sobre o total
- Cartão de crédito: até 12 parcelas; até 3x sem juros; de 4x a 12x, juros compostos de 2% ao mês
- Boleto: sem desconto, vencimento em 3 dias

**Estoque**
- A compra só é finalizada se todos os itens tiverem estoque; se algum faltar, nada é baixado
- Produto digital também tem quantidade em estoque (representa licenças disponíveis)

**Contas**
- Qualquer pessoa pode se cadastrar como cliente
- A conta de funcionário vem dos dados de demonstração
- Distribuidores (`Distribuidor`) existem no sistema, mas não entram nele: `permiteLogin()` devolve `false`

**Produtos e distribuidores**
- Editar um produto não muda o código nem o estoque, e os pedidos antigos mantêm o preço da época da compra
- A edição é validada por inteiro: se algum dado for inválido, o produto fica como estava
- Ao receber um produto novo de um distribuidor, a loja passa a ter a sua própria cópia, então editar na loja não altera o catálogo do distribuidor
- Se o funcionário renomear um produto, o recebimento pelo catálogo é recusado (o código já existe com outro nome); nesse caso a reposição é feita em "Adicionar unidades"

## Contas de demonstração

| Perfil       | E-mail                    | Senha      |
|--------------|---------------------------|------------|
| Cliente      | ana@email.com             | senha123   |
| Funcionário  | carlos@email.com          | func123    |

Os distribuidores de demonstração são a Distribuidora Alfa e a Distribuidora Beta, que aparecem na aba "Distribuidores" do funcionário.

## Modelagem

Diagrama de classes em `DiagramaDeClasses.png`.

- `Pessoa` (abstrata): `Cliente`, `Funcionario` e `Distribuidor`, cada um com seu `getPerfil()` e seu `permiteLogin()`
- `Produto` (abstrata): `ProdutoFisico` e `ProdutoDigital`, cada um com seu `calcularPrecoFinal()`, seu `getTipo()` e seu `copiar()`
- `Vendivel` (interface): preço final e desconto. Implementada por `Produto`, `CarrinhoDeCompras` e `Pedido`
- `FormaPagamento` (abstrata): `Pix`, `CartaoCredito` e `Boleto`, cada um calculando o valor final de um `Vendivel`
- `CarrinhoDeCompras` e `Estoque` trabalham com qualquer tipo de `Produto`
- `Pedido` e `ItemPedido` guardam o histórico de compras, com o preço da época
- Exceções do domínio (todas filhas de `EcommerceException`): `ProdutoForaDeEstoqueException`, `DownloadExpiradoException` e `AutenticacaoException`
- `Repositorio` (interface): `RepositorioTxt` e `RepositorioBin`, escolhidos pelo `Armazenamento`

Pacotes: `logica` (regras de negócio), `dados` (persistência) e `gui` (interface gráfica). O `Main.java` é a interface de terminal.

## Como executar

Com o JDK instalado (não basta o JRE), na pasta do projeto:

```
mkdir out
javac -encoding UTF-8 -d out Main.java logica/*.java dados/*.java gui/*.java
```

O `mkdir out` só é necessário se a pasta ainda não existir (obrigatório no JDK 8).

Interface gráfica:

```
java -cp out gui.JanelaPrincipal
```

Interface de terminal:

```
java -cp out Main
```

Execute sempre a partir da pasta do projeto: os dados são salvos na pasta `dados_salvos/`, criada ao lado do código.

## Armazenamento dos dados

Na primeira execução o sistema cria os dados de demonstração. Depois disso, tudo é salvo automaticamente a cada ação (cadastro, compra, ajuste de estoque etc.) e carregado na execução seguinte.

O formato pode ser trocado na tela de login (interface gráfica) ou na opção 3 do menu inicial (terminal). A escolha fica registrada em `dados_salvos/formato.cfg`.

- **TXT**: arquivos de texto legíveis, com campos separados por `|`: `usuarios.txt`, `produtos.txt`, `catalogo.txt`, `pedidos.txt` e `carrinhos.txt`
- **BIN**: um único arquivo `loja.bin`, gerado por serialização de objetos Java

Se os arquivos estiverem ilegíveis, o sistema não apaga nada: move a pasta `dados_salvos/` para `dados_salvos_com_erro_<data>` e recomeça com os dados de demonstração. Para voltar ao estado inicial, basta apagar a pasta `dados_salvos/`.
