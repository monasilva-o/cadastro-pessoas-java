# Cadastro de Pessoas: tratamento do erro de chave estrangeira ao excluir

Projeto em Java (NetBeans, Swing, MySQL, JDBC), pacote `cadastropessoa`.

Este README documenta a tarefa **"Tratar o erro de chave estrangeira ao excluir pessoa"** nas telas de pessoa.

## 1. O problema

Uma pessoa pode estar ligada a outras tabelas:

| Tipo de pessoa | Ligação | Chave estrangeira |
|---|---|---|
| Pessoa Física (cliente) | `venda.cliente_id` | referencia `pessoa_fisica(pessoa_id)` |
| Pessoa Jurídica (fornecedor) | `produto.fornecedor_id` | referencia `pessoa_juridica(pessoa_id)` |

Essas chaves **não** têm `ON DELETE CASCADE` de propósito. Se o usuário tentar excluir uma pessoa que tem vendas (ou produtos), o MySQL recusa e lança uma `SQLException` com o **código de erro 1451**.

Antes da correção, o usuário via o texto técnico do MySQL e a tela ainda podia mostrar "Pessoa excluída com sucesso!".

## 2. A solução

Foram alterados 4 arquivos.

### 2.1 `PessoaDAO.java`: método `excluir`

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

### 2.2 `TelaPrincipal.java`: método `removerPessoaLista`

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

### 2.3 `TelaCadPessoaFisica.java` e `TelaCadPessoaJuridica.java`: botão "Excluir Pessoa"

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

## 3. Como preparar o ambiente

1. Instale o MySQL e deixe o servidor rodando em `localhost:3306`.
2. Confira usuário e senha na classe `Conexao` (`USER` e `PASS`).
3. Rode o arquivo `banco_dados.sql` (MySQL Workbench ou terminal). Ele cria o banco `cadastro_pessoa` com as tabelas `pessoa`, `pessoa_fisica`, `pessoa_juridica`, `produto`, `venda` e `item_venda` e 3 pessoas de exemplo.
   **Atenção:** o script começa com `drop database if exists cadastro_pessoa;`, então apaga o banco anterior. Use só em ambiente de testes.
4. Adicione o driver JDBC do MySQL (Connector/J) às bibliotecas do projeto no NetBeans.
5. Execute o projeto pela classe `TelaPrincipal`.

## 4. Teste da exclusão

### 4.1 Dados de teste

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

### 4.2 Roteiro

| # | Tela | Passos | Resultado esperado |
|---|---|---|---|
| 1 | Pessoa Física | Navegue com ▶ até **Pessoa1** e clique em **Excluir Pessoa** → **Sim** | Aparece só a mensagem: "Esta pessoa não pode ser excluída porque possui vendas ou produtos vinculados." **Não** aparece "excluída com sucesso". A Pessoa1 continua no cadastro. |
| 2 | Pessoa Jurídica | Navegue com ▶ até **Pessoa2** e clique em **Excluir Pessoa** → **Sim** | A mesma mensagem amigável. A Pessoa2 continua no cadastro. |
| 3 | Pessoa Física | Navegue com ▶ até **Pessoa3** e clique em **Excluir Pessoa** → **Sim** | Aparece "Pessoa excluída com sucesso!" e os campos são limpos. A Pessoa3 sai do cadastro. |

O teste 3 é o controle: mostra que quem **não** tem vínculo continua sendo excluído normalmente.

### 4.3 Conferindo no banco

```sql
select id, nome from pessoa;
```

Esperado: ficam as pessoas 1 e 2, e a pessoa 3 desaparece. Para repetir o teste, rode o `banco_dados.sql` e o script da seção 4.1 de novo.

## 5. Arquivos do projeto envolvidos

- `PessoaDAO.java`: tratamento do erro 1451 no `excluir`.
- `TelaPrincipal.java`: `removerPessoaLista` devolve `boolean`.
- `TelaCadPessoaFisica.java` e `TelaCadPessoaJuridica.java`: telas que reagem ao resultado da exclusão.
- `banco_dados.sql`: banco completo, com as tabelas de venda e produto.
