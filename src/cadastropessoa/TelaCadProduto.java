package cadastropessoa;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Tela de cadastro de produtos. Cada produto tem um fornecedor, que precisa
 * ser uma Pessoa Jurídica já cadastrada.
 */
public class TelaCadProduto extends JInternalFrame {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final int POSICAO_NOVO = -1;

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final PessoaDAO pessoaDAO = new PessoaDAO();

    private List<Produto> listaProduto = new ArrayList<>();
    private final List<PessoaJuridica> listaFornecedor = new ArrayList<>();
    private int posicao = POSICAO_NOVO;

    private final JTextField txtNome = new JTextField(22);
    private final JTextField txtPreco = new JTextField(22);
    private final JTextField txtEstoque = new JTextField(22);
    private final JComboBox<String> cmbFornecedor = new JComboBox<>();
    private final JLabel lblPosicao = new JLabel(" ");

    // Recebe a TelaPrincipal para manter o mesmo padrão das telas de pessoa.
    public TelaCadProduto(TelaPrincipal principal) {
        super("Produtos", false, true);
        montarTela();
        carregarFornecedores();
        carregarProdutos();
        if (listaProduto.isEmpty()) {
            limpar();
        } else {
            mostrarProduto(0);
        }
    }

    // ---------------------------------------------------------------- tela

    private void montarTela() {
        JPanel campos = new JPanel(new GridBagLayout());
        adicionarLinha(campos, 0, "Nome:", txtNome);
        adicionarLinha(campos, 1, "Preço (R$):", txtPreco);
        adicionarLinha(campos, 2, "Estoque:", txtEstoque);
        adicionarLinha(campos, 3, "Fornecedor:", cmbFornecedor);

        JButton btnAnterior = new JButton("◀");
        btnAnterior.setToolTipText("Navegar para o produto anterior");
        btnAnterior.addActionListener(evt -> navegar(-1));

        JButton btnProximo = new JButton("▶");
        btnProximo.setToolTipText("Navegar para o próximo produto");
        btnProximo.addActionListener(evt -> navegar(1));

        JButton btnNovo = new JButton("Novo");
        btnNovo.addActionListener(evt -> limpar());

        JButton btnGravar = new JButton("Gravar");
        btnGravar.addActionListener(evt -> gravar());

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(evt -> excluir());

        JButton btnListar = new JButton("Listar");
        btnListar.addActionListener(evt -> listar());

        JPanel navegacao = new JPanel(new FlowLayout(FlowLayout.CENTER));
        navegacao.add(btnAnterior);
        navegacao.add(lblPosicao);
        navegacao.add(btnProximo);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        acoes.add(btnNovo);
        acoes.add(btnGravar);
        acoes.add(btnExcluir);
        acoes.add(btnListar);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(navegacao, BorderLayout.NORTH);
        rodape.add(acoes, BorderLayout.SOUTH);

        JPanel conteudo = new JPanel(new BorderLayout(0, 8));
        conteudo.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        conteudo.add(campos, BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);

        setContentPane(conteudo);
        pack();
    }

    private void adicionarLinha(JPanel painel, int linha, String rotulo, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        painel.add(new JLabel(rotulo), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        painel.add(campo, c);
    }

    // --------------------------------------------------------------- dados

    private void carregarFornecedores() {
        listaFornecedor.clear();
        cmbFornecedor.removeAllItems();
        for (Pessoa p : pessoaDAO.listar()) {
            if (p instanceof PessoaJuridica) {
                PessoaJuridica pj = (PessoaJuridica) p;
                listaFornecedor.add(pj);
                cmbFornecedor.addItem(descricaoFornecedor(pj));
            }
        }
        if (listaFornecedor.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Não há Pessoa Jurídica cadastrada.\n"
                    + "Cadastre um fornecedor antes de cadastrar produtos.");
        }
        cmbFornecedor.setSelectedIndex(-1);
    }

    private void carregarProdutos() {
        listaProduto = produtoDAO.listar();
    }

    private String descricaoFornecedor(PessoaJuridica pj) {
        String fantasia = pj.getNomeFantasia();
        if (fantasia == null || fantasia.trim().isEmpty()) {
            return pj.getNome();
        }
        return pj.getNome() + " (" + fantasia + ")";
    }

    private int indiceDoProduto(int id) {
        for (int i = 0; i < listaProduto.size(); i++) {
            if (listaProduto.get(i).getId() == id) {
                return i;
            }
        }
        return POSICAO_NOVO;
    }

    private int indiceDoFornecedor(PessoaJuridica fornecedor) {
        if (fornecedor == null) {
            return -1;
        }
        for (int i = 0; i < listaFornecedor.size(); i++) {
            if (listaFornecedor.get(i).getId().equals(fornecedor.getId())) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------ exibição

    private void mostrarProduto(int indice) {
        posicao = indice;
        Produto p = listaProduto.get(indice);
        txtNome.setText(p.getNome());
        txtPreco.setText(String.format(PT_BR, "%.2f", p.getPreco()));
        txtEstoque.setText(String.valueOf(p.getEstoque()));
        cmbFornecedor.setSelectedIndex(indiceDoFornecedor(p.getFornecedor()));
        lblPosicao.setText("Produto " + (indice + 1) + " de " + listaProduto.size());
    }

    private void limpar() {
        posicao = POSICAO_NOVO;
        txtNome.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        cmbFornecedor.setSelectedIndex(-1);
        lblPosicao.setText("Novo produto");
        txtNome.requestFocus();
    }

    private void navegar(int passo) {
        if (listaProduto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum produto cadastrado.");
            return;
        }
        int destino;
        if (posicao == POSICAO_NOVO) {
            destino = passo > 0 ? 0 : listaProduto.size() - 1;
        } else {
            destino = posicao + passo;
        }
        if (destino < 0) {
            JOptionPane.showMessageDialog(this, "Este é o primeiro produto.");
            return;
        }
        if (destino >= listaProduto.size()) {
            JOptionPane.showMessageDialog(this, "Este é o último produto.");
            return;
        }
        mostrarProduto(destino);
    }

    private void listar() {
        carregarProdutos();
        if (listaProduto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum produto cadastrado.");
            return;
        }
        StringBuilder texto = new StringBuilder();
        for (Produto p : listaProduto) {
            String fornecedor = p.getFornecedor() == null
                    ? "(sem fornecedor)" : descricaoFornecedor(p.getFornecedor());
            texto.append(String.format(PT_BR,
                    "Cód. %d | %s | R$ %.2f | Estoque: %d | Fornecedor: %s%n",
                    p.getId(), p.getNome(), p.getPreco(), p.getEstoque(), fornecedor));
        }
        JTextArea area = new JTextArea(texto.toString(), 15, 60);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Lista de produtos", JOptionPane.PLAIN_MESSAGE);
    }

    // ------------------------------------------------------------- gravar

    private void gravar() {
        Produto produto = lerFormulario();
        if (produto == null) {
            return;
        }
        boolean ok = posicao == POSICAO_NOVO
                ? produtoDAO.inserir(produto)
                : produtoDAO.atualizar(produto);
        if (!ok) {
            return; // o DAO já mostrou a mensagem de erro
        }
        carregarProdutos();
        int indice = indiceDoProduto(produto.getId());
        if (indice == POSICAO_NOVO) {
            limpar();
        } else {
            mostrarProduto(indice);
        }
        JOptionPane.showMessageDialog(this, "Produto gravado com sucesso.");
    }

    /** Valida os campos e devolve o produto, ou null (já avisando o usuário). */
    private Produto lerFormulario() {
        String nome = txtNome.getText().trim();
        if (nome.isEmpty()) {
            return avisar("Informe o nome do produto.", txtNome);
        }
        if (nome.length() > 100) {
            return avisar("O nome pode ter no máximo 100 caracteres.", txtNome);
        }

        String textoPreco = txtPreco.getText().trim().replace(",", ".");
        if (textoPreco.isEmpty()) {
            return avisar("Informe o preço.", txtPreco);
        }
        double preco;
        try {
            preco = Double.parseDouble(textoPreco);
        } catch (NumberFormatException ex) {
            return avisar("Preço inválido. Digite apenas números, por exemplo 19,90.", txtPreco);
        }
        if (Double.isNaN(preco) || Double.isInfinite(preco) || preco <= 0) {
            return avisar("O preço deve ser maior que zero.", txtPreco);
        }
        if (preco > 99999999.99) {
            return avisar("O preço é alto demais (máximo 99.999.999,99).", txtPreco);
        }
        preco = Math.round(preco * 100) / 100.0;

        String textoEstoque = txtEstoque.getText().trim();
        if (textoEstoque.isEmpty()) {
            return avisar("Informe o estoque.", txtEstoque);
        }
        int estoque;
        try {
            estoque = Integer.parseInt(textoEstoque);
        } catch (NumberFormatException ex) {
            return avisar("O estoque deve ser um número inteiro.", txtEstoque);
        }
        if (estoque < 0) {
            return avisar("O estoque não pode ser negativo.", txtEstoque);
        }

        int indiceFornecedor = cmbFornecedor.getSelectedIndex();
        if (indiceFornecedor < 0) {
            return avisar("Escolha o fornecedor do produto.", cmbFornecedor);
        }

        Produto produto = new Produto(nome, preco, estoque, listaFornecedor.get(indiceFornecedor));
        if (posicao != POSICAO_NOVO) {
            produto.setId(listaProduto.get(posicao).getId());
        }
        return produto;
    }

    private Produto avisar(String mensagem, JComponent campo) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
        campo.requestFocus();
        return null;
    }

    // ------------------------------------------------------------ excluir

    private void excluir() {
        if (posicao == POSICAO_NOVO) {
            JOptionPane.showMessageDialog(this,
                    "Navegue até um produto (ou use Listar) para poder excluí-lo.");
            return;
        }
        Produto produto = listaProduto.get(posicao);
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o produto \"" + produto.getNome() + "\"?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        if (!produtoDAO.excluir(produto)) {
            return; // o DAO já mostrou o motivo (ex.: produto já vendido)
        }
        carregarProdutos();
        if (listaProduto.isEmpty()) {
            limpar();
        } else {
            mostrarProduto(Math.min(posicao, listaProduto.size() - 1));
        }
        JOptionPane.showMessageDialog(this, "Produto excluído com sucesso.");
    }
}
