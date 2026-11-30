package cadastropessoa;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class TelaVendas extends JInternalFrame {

    private final JComboBox<String> cmbCliente = new JComboBox<>();
    private final JComboBox<String> cmbProduto = new JComboBox<>();
    private final JTextField txtQuantidade = new JTextField("1", 6);
    private final JTextField txtValorUnitario = new JTextField(8);
    private final JLabel lblTotal = new JLabel("Total: R$ 0,00");

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[] { "Produto", "Quantidade", "Valor unitário", "Subtotal" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    private final List<PessoaFisica> clientes = new ArrayList<>();
    private List<Produto> produtos = new ArrayList<>();
    private final List<ItemVenda> itens = new ArrayList<>();

    public TelaVendas() {
        super("Vendas", true, true, true, true);
        montarTela();
        carregarClientes();
        carregarProdutos();
        pack();
    }

    private void montarTela() {
        setLayout(new BorderLayout(5, 5));

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Cliente (Pessoa Física):"));
        form.add(cmbCliente);
        form.add(new JLabel("Produto:"));
        form.add(cmbProduto);
        form.add(new JLabel("Quantidade:"));
        form.add(txtQuantidade);
        form.add(new JLabel("Valor unitário:"));
        form.add(txtValorUnitario);

        JButton btnAdicionar = new JButton("Adicionar item");
        JButton btnRemover = new JButton("Remover item");
        JButton btnFinalizar = new JButton("Finalizar venda");

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(lblTotal);
        botoes.add(btnAdicionar);
        botoes.add(btnRemover);
        botoes.add(btnFinalizar);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        cmbProduto.addActionListener(e -> preencherValorUnitario());
        btnAdicionar.addActionListener(e -> adicionarItem());
        btnRemover.addActionListener(e -> removerItem());
        btnFinalizar.addActionListener(e -> finalizarVenda());
    }

    // Carrega o combo apenas com Pessoas Físicas
    private void carregarClientes() {
        List<Pessoa> todas = new PessoaDAO().listar();
        cmbCliente.removeAllItems();
        clientes.clear();
        for (Pessoa p : todas) {
            if (p instanceof PessoaFisica) {
                clientes.add((PessoaFisica) p);
                cmbCliente.addItem(p.getNome());
            }
        }
    }

    private void carregarProdutos() {
        produtos = new ProdutoDAO().listar();
        cmbProduto.removeAllItems();
        for (Produto p : produtos) {
            cmbProduto.addItem(p.getNome());
        }
        preencherValorUnitario();
    }

    private void preencherValorUnitario() {
        int indice = cmbProduto.getSelectedIndex();
        if (indice >= 0 && indice < produtos.size()) {
            txtValorUnitario.setText(
                    String.format("%.2f", produtos.get(indice).getPreco()).replace(".", ","));
        } else {
            txtValorUnitario.setText("");
        }
    }

    private void adicionarItem() {
        int indice = cmbProduto.getSelectedIndex();
        if (indice < 0) {
            mostrarAviso("Selecione um produto.");
            return;
        }

        int quantidade;
        double valorUnitario;
        try {
            quantidade = Integer.parseInt(txtQuantidade.getText().trim());
            valorUnitario = Double.parseDouble(txtValorUnitario.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            mostrarAviso("Informe valores numéricos válidos para quantidade e valor unitário.");
            return;
        }
        if (quantidade <= 0) {
            mostrarAviso("A quantidade deve ser maior que zero.");
            return;
        }
        if (valorUnitario <= 0) {
            mostrarAviso("O valor unitário deve ser maior que zero.");
            return;
        }

        Produto produto = produtos.get(indice);
        int jaNaVenda = quantidadeJaAdicionada(produto);
        if (jaNaVenda + quantidade > produto.getEstoque()) {
            mostrarAviso("Estoque insuficiente para " + produto.getNome()
                    + ". Disponível: " + produto.getEstoque()
                    + ", já adicionado nesta venda: " + jaNaVenda + ".");
            return;
        }

        itens.add(new ItemVenda(produto, quantidade, valorUnitario));
        modelo.addRow(new Object[] {
                produto.getNome(),
                quantidade,
                formatarValor(valorUnitario),
                formatarValor(quantidade * valorUnitario)
        });
        atualizarTotal();
        txtQuantidade.setText("1");
    }

    // Soma o que já está na tabela para o mesmo produto
    private int quantidadeJaAdicionada(Produto produto) {
        int soma = 0;
        for (ItemVenda item : itens) {
            if (item.getProduto().getId().equals(produto.getId())) {
                soma += item.getQuantidade();
            }
        }
        return soma;
    }

    private void removerItem() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            mostrarAviso("Selecione um item na tabela para remover.");
            return;
        }
        itens.remove(linha);
        modelo.removeRow(linha);
        atualizarTotal();
    }

    private void atualizarTotal() {
        double total = 0;
        for (ItemVenda item : itens) {
            total += item.getQuantidade() * item.getValorUnitario();
        }
        lblTotal.setText("Total: " + formatarValor(total));
    }

    private void finalizarVenda() {
        int indiceCliente = cmbCliente.getSelectedIndex();
        if (indiceCliente < 0) {
            mostrarAviso("Selecione o cliente.");
            return;
        }
        if (itens.isEmpty()) {
            mostrarAviso("Adicione pelo menos um item à venda.");
            return;
        }

        Venda venda = new Venda();
        venda.setCliente(clientes.get(indiceCliente));
        venda.setItens(new ArrayList<>(itens));

        try {
            new VendaDAO().gravarVenda(venda);
            JOptionPane.showMessageDialog(this, "Venda finalizada com sucesso!");
            limparVenda();
        } catch (SQLException e) {
            mostrarErro("Venda não gravada: " + e.getMessage());
        }
        carregarProdutos();
    }

    private void limparVenda() {
        itens.clear();
        modelo.setRowCount(0);
        txtQuantidade.setText("1");
        atualizarTotal();
    }

    private String formatarValor(double valor) {
        return "R$ " + String.format("%.2f", valor).replace(".", ",");
    }

    private void mostrarAviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}