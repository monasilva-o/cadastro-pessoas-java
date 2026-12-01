package cadastropessoa;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class TelaCadPessoaFisica extends JInternalFrame {

    private final TelaPrincipal telaPrincipal;
    // posição da pessoa exibida na lista da tela principal (-1 = nenhuma)
    private int posicao = -1;

    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtEndereco = new JTextField(20);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtCpf = new JTextField(20);

    public TelaCadPessoaFisica(TelaPrincipal telaPrincipal) {
        super("Pessoa Física", true, true, true, true);
        this.telaPrincipal = telaPrincipal;
        montarTela();
        pack();
        setVisible(true);
    }

    private void montarTela() {
        setLayout(new BorderLayout(5, 5));

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("Endereço:"));
        form.add(txtEndereco);
        form.add(new JLabel("E-mail:"));
        form.add(txtEmail);
        form.add(new JLabel("CPF:"));
        form.add(txtCpf);

        JButton btnGravar = new JButton("Gravar");
        JButton btnListar = new JButton("Listar Pessoas");
        JButton btnExcluir = new JButton("Excluir Pessoa");
        JButton btnAnterior = new JButton("◀");
        JButton btnProximo = new JButton("▶");

        JPanel linha1 = new JPanel(new FlowLayout());
        linha1.add(btnGravar);
        linha1.add(btnListar);
        linha1.add(btnExcluir);

        JPanel linha2 = new JPanel(new FlowLayout());
        linha2.add(btnAnterior);
        linha2.add(btnProximo);

        JPanel botoes = new JPanel(new GridLayout(2, 1));
        botoes.add(linha1);
        botoes.add(linha2);

        add(form, BorderLayout.NORTH);
        add(botoes, BorderLayout.SOUTH);

        btnGravar.addActionListener(e -> gravar());
        btnListar.addActionListener(e -> listarPessoas());
        btnExcluir.addActionListener(e -> excluir());
        btnAnterior.addActionListener(e -> navegar(-1));
        btnProximo.addActionListener(e -> navegar(1));
    }

    private void gravar() {
        if (!camposPreenchidos()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        PessoaFisica pessoa = new PessoaFisica(
                txtNome.getText(),
                txtEndereco.getText(),
                txtEmail.getText(),
                txtCpf.getText());

        String mensagem;
        if (posicao == -1) {
            telaPrincipal.adicionarPessoaLista(pessoa);
            mensagem = "Pessoa cadastrada com sucesso!";
        } else {
            // o UPDATE precisa do id da pessoa que está na tela
            pessoa.setId(telaPrincipal.getListaPessoa().get(posicao).getId());
            telaPrincipal.atualizarPessoaLista(pessoa, posicao);
            mensagem = "Pessoa atualizada com sucesso!";
        }

        limparTela();
        posicao = -1;
        JOptionPane.showMessageDialog(this, mensagem);
    }

    // passo = -1 (esquerda) ou 1 (direita); pula quem não é Pessoa Física
    private void navegar(int passo) {
        List<Pessoa> lista = telaPrincipal.getListaPessoa();
        int i = posicao + passo;
        while (i >= 0 && i < lista.size() && !(lista.get(i) instanceof PessoaFisica)) {
            i += passo;
        }
        if (i >= 0 && i < lista.size()) {
            posicao = i;
            PessoaFisica pf = (PessoaFisica) lista.get(i);
            txtNome.setText(pf.getNome());
            txtEndereco.setText(pf.getEndereco());
            txtEmail.setText(pf.getEmail());
            txtCpf.setText(pf.getCpf());
        } else {
            JOptionPane.showMessageDialog(this, "Não existem mais pessoas no cadastro");
            posicao = -1;
            limparTela();
        }
    }

    private void excluir() {
        List<Pessoa> lista = telaPrincipal.getListaPessoa();

        if (posicao < 0 || posicao >= lista.size()) {
            JOptionPane.showMessageDialog(this, "Não há pessoa selecionada para excluir");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir esta pessoa?",
                "Confirmação de exclusão",
                JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        // false = o banco recusou (ex.: erro de chave estrangeira).
        // O PessoaDAO já mostrou a mensagem, então a tela só para aqui.
        boolean excluiu = telaPrincipal.removerPessoaLista(posicao);
        if (!excluiu) {
            return;
        }

        posicao = -1;
        limparTela();
        JOptionPane.showMessageDialog(this, "Pessoa excluída com sucesso!");
    }

    private void limparTela() {
        txtNome.setText("");
        txtEndereco.setText("");
        txtEmail.setText("");
        txtCpf.setText("");
        txtNome.requestFocusInWindow();
    }

    private void listarPessoas() {
        String texto = "";
        for (Pessoa p : telaPrincipal.getListaPessoa()) {
            if (p instanceof PessoaFisica) {
                texto += p.toString() + "\n -------- \n";
            }
        }
        JOptionPane.showMessageDialog(this, texto);
    }

    private boolean camposPreenchidos() {
        return txtNome.getText().length() > 0
                && txtEndereco.getText().length() > 0
                && txtEmail.getText().length() > 0
                && txtCpf.getText().length() > 0;
    }
}
