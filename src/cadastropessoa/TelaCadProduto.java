package cadastropessoa;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class TelaCadProduto extends JInternalFrame {

    private final TelaPrincipal telaPrincipal;
    // fornecedores na mesma ordem dos itens do combo
    private final List<PessoaJuridica> fornecedores = new ArrayList<>();

    private JTextField txtNome;
    private JTextField txtPreco;
    private JTextField txtEstoque;
    private JComboBox<String> cmbFornecedor;
    private JButton btnGravar;

    public TelaCadProduto(TelaPrincipal telaPrincipal) {
        this.telaPrincipal = telaPrincipal;
        montarTela();
        carregarFornecedores();
    }

    private void montarTela() {
        setTitle("Cadastro de Produtos");
        setClosable(true);
        setLayout(new GridBagLayout());

        txtNome = new JTextField(20);
        txtPreco = new JTextField(20);
        txtEstoque = new JTextField(20);
        cmbFornecedor = new JComboBox<>();
        btnGravar = new JButton("Gravar");
        btnGravar.addActionListener(evt -> gravar());

        adicionarLinha(0, "Nome:", txtNome);
        adicionarLinha(1, "Preço:", txtPreco);
        adicionarLinha(2, "Estoque:", txtEstoque);
        adicionarLinha(3, "Fornecedor:", cmbFornecedor);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 8, 8, 8);
        add(btnGravar, gbc);

        pack();
    }

    private void adicionarLinha(int linha, String rotulo, java.awt.Component campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = linha;
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        add(new JLabel(rotulo), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        add(campo, gbc);
    }

    // Carrega no combo somente as Pessoas Jurídicas do banco
    private void carregarFornecedores() {
        telaPrincipal.atualizarBaseDados();
        fornecedores.clear();
        cmbFornecedor.removeAllItems();
        for (Pessoa p : telaPrincipal.getListaPessoa()) {
            if (p instanceof PessoaJuridica) {
                fornecedores.add((PessoaJuridica) p);
                cmbFornecedor.addItem(p.getNome());
            }
        }
    }

    private void gravar() {
        if (txtNome.getText().trim().isEmpty()
                || txtPreco.getText().trim().isEmpty()
                || txtEstoque.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }
        if (cmbFornecedor.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this,
                    "Cadastre uma Pessoa Jurídica para ser o fornecedor.");
            return;
        }

        double preco;
        int estoque;
        try {
            preco = Double.parseDouble(txtPreco.getText().trim().replace(",", "."));
            estoque = Integer.parseInt(txtEstoque.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Preço e estoque precisam ser números válidos.");
            return;
        }

        PessoaJuridica fornecedor = fornecedores.get(cmbFornecedor.getSelectedIndex());
        Produto produto = new Produto(txtNome.getText().trim(), preco, estoque, fornecedor);

        if (new ProdutoDAO().inserir(produto)) {
            JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso!");
            limparTela();
        }
    }

    private void limparTela() {
        txtNome.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        txtNome.requestFocusInWindow();
    }
}
