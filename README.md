# Cadastro de Pessoas, Produtos e Vendas

Projeto em Java (NetBeans, Swing, MySQL, JDBC), pacote `cadastropessoa`.

Este README documenta o trabalho da equipe: o banco de dados, as classes de modelo, os DAOs, as telas de produto e venda e o tratamento do erro de chave estrangeira ao excluir pessoa. 

## 1. Divisão de responsabilidades

| Integrante | Responsabilidade | Principais arquivos |

| Cauã Silveira Martins | Script SQL no `banco_dados.sql` | `banco_dados.sql` |
| Monalisa Silva de Oliveira | Classes de modelo `Produto`, `Venda` e `ItemVenda` + menu da `TelaPrincipal` | `Produto.java`, `Venda.java`, `ItemVenda.java`, `TelaPrincipal.java` |
| Eduardo Augusto Ferreira | `ProdutoDAO` (inserir, listar, atualizar, excluir) | `ProdutoDAO.java` |
| Lívia Alcântara Reis | Tela de Cadastro de Produtos (inclui as validações P5) | `TelaCadProduto.java` |
| Felipe Ferreira Garrossino | `VendaDAO` com a transação e a baixa de estoque | `VendaDAO.java` |
| Gabriel Ribeiro Coelho Borges | Tela de Vendas (combos, `JTable`, total, regra de estoque na tela) | `TelaVendas.java` |
| Isabelle Cristina Oliveira Melo | Tratar o erro de chave estrangeira ao excluir pessoa (telas de pessoa), `README.md` e teste final com uma venda completa | `PessoaDAO.java`, `TelaCadPessoaFisica.java`, `TelaCadPessoaJuridica.java`, `README.md` |

## 2. Visão geral do que cada parte entrega

### 2.1 Banco de dados (Cauã)

O `banco_dados.sql` cria o banco `cadastro_pessoa` com as tabelas `pessoa`, `pessoa_fisica`, `pessoa_juridica`, `produto`, `venda` e `item_venda`, e 3 pessoas de exemplo. É a base de todas as outras tarefas.

### 2.2 Modelo e menu (Monalisa)

- Classes de modelo `Produto`, `Venda` e `ItemVenda`, que representam as tabelas `produto`, `venda` e `item_venda`.
- Menu da `TelaPrincipal` com acesso às novas telas (cadastro de produtos e vendas).

### 2.3 `ProdutoDAO` (Eduardo)

Acesso ao banco para a tabela `produto`, com quatro operações: **inserir**, **listar**, **atualizar** e **excluir**. É usado pela tela de produtos e pela tela de vendas (para carregar os produtos nos combos).

### 2.4 Tela de Cadastro de Produtos (Lívia)

Tela para cadastrar, listar, alterar e excluir produtos usando o `ProdutoDAO`. Inclui as validações P5 dos campos do produto antes de gravar.

### 2.5 `VendaDAO` (Felipe)

Grava a venda e seus itens dentro de **uma única transação**, e faz a **baixa de estoque** dos produtos vendidos. Se alguma etapa falhar, a transação é desfeita e nada fica gravado pela metade (nem venda sem itens, nem estoque baixado sem venda).

### 2.6 Tela de Vendas (Gabriel)

Tela para registrar uma venda: combos para escolher cliente e produto, `JTable` com os itens, cálculo do total e a regra de estoque aplicada na própria tela (não deixa vender mais do que existe em estoque). A gravação em si é feita pelo `VendaDAO`.

## 3. Tratamento do erro de chave estrangeira ao excluir pessoa (Isabelle)

### 3.1 O problema

Uma pessoa pode estar ligada a outras tabelas:

| Tipo de pessoa | Ligação | Chave estrangeira |
|---|---|---|
| Pessoa Física (cliente) | `venda.cliente_id` | referencia `pessoa_fisica(pessoa_id)` |
| Pessoa Jurídica (fornecedor) | `produto.fornecedor_id` | referencia `pessoa_juridica(pessoa_id)` |

Essas chaves **não** têm `ON DELETE CASCADE` de propósito. Se o usuário tentar excluir uma pessoa que tem vendas (ou produtos), o MySQL recusa e lança uma `SQLException` com o **código de erro 1451**.

Antes da correção, o usuário via o texto técnico do MySQL e a tela ainda podia mostrar "Pessoa excluída com sucesso!".

### 3.2 A solução

Foram alterados 4 arquivos.

#### 3.2.1 `PessoaDAO.java`: método `excluir`

```java
public boolean excluir(Pessoa p){
    String sql = "DELETE FROM pessoa WHERE id = ?";
    try (Connection con = Conexao.getConexao();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, p.getId());
        ps.executeUpdate();
        return true;
    } catch (SQLException ex) {
        if (ex.getErrorCode() == 1451) {
            JOptionPane.showMessageDialog(null,
                    "Esta pessoa não pode ser excluída porque possui "
                    + "vendas ou produtos vinculados.");
        } else {
            JOptionPane.showMessageDialog(null,
                    "Erro ao deletar: " + ex.getMessage());
        }
        return false;
    } catch (NullPointerException ex) {
        // Conexao.getConexao() devolve null se não conectar
        return false;
    }
}
```

- `ex.getErrorCode() == 1451` identifica o erro de chave estrangeira e mostra uma mensagem amigável.
- Qualquer outro erro continua mostrando a mensagem original.
- O `try (...)` fecha a conexão e o `PreparedStatement` automaticamente.
- O método devolve `true` se excluiu e `false` se não excluiu.

#### 3.2.2 `TelaPrincipal.java`: método `removerPessoaLista`

O método passou de `void` para `boolean` e devolve o resultado do `PessoaDAO.excluir`, para a tela saber se a exclusão aconteceu.

```java
public boolean removerPessoaLista(int posicao) {
    boolean excluiu = false;
    if(Conexao.getConexao() != null){
        PessoaDAO pessoaDAO = new PessoaDAO();
        Pessoa pessoa = getListaPessoa().get(posicao);
        excluiu = pessoaDAO.excluir(pessoa);
    }
    atualizarBaseDados();
    return excluiu;
}
```

> Este método fica na mesma classe em que a Monalisa adicionou o menu. Ao juntar as alterações, mantenha as duas.

#### 3.2.3 `TelaCadPessoaFisica.java` e `TelaCadPessoaJuridica.java`: botão "Excluir Pessoa"

```java
boolean excluiu = telaPrincipal.removerPessoaLista(posicao);
if (!excluiu) {
    return; // o DAO já mostrou o motivo; a tela continua como estava
}
posicao = -1;
limparTela();
JOptionPane.showMessageDialog(this, "Pessoa excluída com sucesso!");
```

Se o banco recusar, a tela só para. A mensagem de sucesso aparece apenas quando a pessoa foi realmente excluída.

## 4. Como preparar o ambiente

1. Instale o MySQL e deixe o servidor rodando em `localhost:3306`.
2. Confira usuário e senha na classe `Conexao` (`USER` e `PASS`).
3. Rode o arquivo `banco_dados.sql` (MySQL Workbench ou terminal). Ele cria o banco `cadastro_pessoa` com as tabelas `pessoa`, `pessoa_fisica`, `pessoa_juridica`, `produto`, `venda` e `item_venda` e 3 pessoas de exemplo.
   **Atenção:** o script começa com `create database cadastro_pessoa;`. Se o banco já existir, o MySQL dá erro. Nesse caso, apague o banco antes (`drop database cadastro_pessoa;`) ou rode só o trecho das tabelas novas. Use só em ambiente de testes.
4. Adicione o driver JDBC do MySQL (Connector/J) às bibliotecas do projeto no NetBeans.
5. Execute o projeto pela classe `CadastroPessoa`. Ela cria a base de dados automaticamente, a partir do `banco_dados.sql`, caso ela ainda não exista, e depois abre a tela principal.

## 5. Testes

### 5.1 Dados de teste da exclusão de pessoa

Depois de rodar o `banco_dados.sql`, as pessoas são:

| id | Nome | Tipo |
|---|---|---|
| 1 | Pessoa1 | Física |
| 2 | Pessoa2 | Jurídica |
| 3 | Pessoa3 | Física |

Rode este script no MySQL para criar um produto (fornecido pela Pessoa2) e uma venda (para a Pessoa1):

```sql
use cadastro_pessoa;

-- Produto fornecido pela Pessoa2 (jurídica, id 2)
insert produto(nome, preco, estoque, fornecedor_id)
 values('Produto Teste', 10.00, 5, 2);
set @produto_id = LAST_INSERT_ID();

-- Venda para a Pessoa1 (física, id 1), com um item
insert venda(cliente_id)
 values(1);
insert item_venda(venda_id, produto_id, quantidade, valor_unitario)
 values(LAST_INSERT_ID(), @produto_id, 1, 10.00);
```

Resultado: a Pessoa1 tem **venda**, a Pessoa2 é **fornecedora de produto** e a Pessoa3 **não tem vínculo nenhum**.

### 5.2 Roteiro: exclusão de pessoa

| # | Tela | Passos | Resultado esperado |
|---|---|---|---|
| 1 | Pessoa Física | Navegue com ▶ até **Pessoa1** e clique em **Excluir Pessoa** → **Sim** | Aparece só a mensagem: "Esta pessoa não pode ser excluída porque possui vendas ou produtos vinculados." **Não** aparece "excluída com sucesso". A Pessoa1 continua no cadastro. |
| 2 | Pessoa Jurídica | Navegue com ▶ até **Pessoa2** e clique em **Excluir Pessoa** → **Sim** | A mesma mensagem amigável. A Pessoa2 continua no cadastro. |
| 3 | Pessoa Física | Navegue com ▶ até **Pessoa3** e clique em **Excluir Pessoa** → **Sim** | Aparece "Pessoa excluída com sucesso!" e os campos são limpos. A Pessoa3 sai do cadastro. |

O teste 3 é o controle: mostra que quem **não** tem vínculo continua sendo excluído normalmente.

Conferindo no banco:

```sql
select id, nome from pessoa;
```

Esperado: ficam as pessoas 1 e 2, e a pessoa 3 desaparece. Para repetir o teste, rode o `banco_dados.sql` e o script da seção 5.1 de novo.

### 5.3 Roteiro: teste final com uma venda completa

Este teste passa por todas as partes do projeto. Rode o `banco_dados.sql` de novo antes de começar (sem o script da seção 5.1, para partir de um banco limpo).

| # | Parte testada | Passos | Resultado esperado |
|---|---|---|---|
| 1 | Menu (Monalisa) | Abra a `TelaPrincipal` e use o menu para chegar às telas de produto e venda | As telas abrem sem erro. |
| 2 | Cadastro de produtos (Lívia, Eduardo) | Cadastre um produto com fornecedor (pessoa jurídica) e estoque, por exemplo 5 unidades | O produto é gravado e aparece na listagem. Dados inválidos são barrados pelas validações. |
| 3 | Tela de vendas (Gabriel) | Escolha o cliente (pessoa física) e o produto nos combos, informe a quantidade e adicione o item | O item aparece na tabela e o total é calculado. |
| 4 | Regra de estoque (Gabriel) | Tente adicionar uma quantidade maior que o estoque | A tela impede e avisa. |
| 5 | Gravação da venda (Felipe) | Finalize a venda | A venda e o item são gravados e o estoque do produto diminui na quantidade vendida. |
| 6 | Exclusão com vínculo (Isabelle) | Tente excluir o cliente da venda e o fornecedor do produto | Aparece a mensagem amigável do erro 1451 e as pessoas continuam no cadastro. |
| 7 | Exclusão sem vínculo (Isabelle) | Exclua uma pessoa sem venda nem produto | A exclusão acontece normalmente. |

Conferindo no banco:

```sql
select id, nome, estoque from produto;
select id, cliente_id from venda;
select venda_id, produto_id, quantidade, valor_unitario from item_venda;
```

Esperado: o estoque do produto é o valor inicial menos a quantidade vendida, e existe uma linha em `venda` com os itens correspondentes em `item_venda`.

## 6. Arquivos do projeto envolvidos

- `banco_dados.sql`: banco completo, com as tabelas de venda e produto (Cauã).
- `Produto.java`, `Venda.java`, `ItemVenda.java`: classes de modelo (Monalisa).
- `TelaPrincipal.java`: menu para as novas telas (Monalisa) e `removerPessoaLista` devolvendo `boolean` (Isabelle).
- `ProdutoDAO.java`: inserir, listar, atualizar e excluir produto (Eduardo).
- Tela de Cadastro de Produtos: com as validações P5 (Lívia).
- `VendaDAO.java`: transação da venda e baixa de estoque (Felipe).
- Tela de Vendas: combos, `JTable`, total e regra de estoque (Gabriel).
- `PessoaDAO.java`: tratamento do erro 1451 no `excluir` (Isabelle).
- `TelaCadPessoaFisica.java` e `TelaCadPessoaJuridica.java`: telas que reagem ao resultado da exclusão (Isabelle).
- `README.md`: documentação e roteiros de teste (Isabelle).
