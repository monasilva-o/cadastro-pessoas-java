package cadastropessoa;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Tela principal do sistema, com o menu para as telas de cadastro.
 */
public class TelaPrincipal extends javax.swing.JFrame {
    
    //banco de dados
    private List<Pessoa> listaPessoa = new ArrayList<>();
    
    /**
     * Cria a tela principal.
     */
    public TelaPrincipal() {
        initComponents();
        adicionarMenuProduto();
        atualizarBaseDados();
        
        /*
        if(Conexao.getConexao() != null){
            PessoaDAO pessoaDAO = new PessoaDAO();
            listaPessoa = pessoaDAO.listar();
        }*/
            //System.out.println("Conectou!");
        
    }

    /**
     * Este método é chamado pelo construtor para inicializar a tela.
     * ATENÇÃO: não modifique este código. O conteúdo deste método é
     * sempre regenerado pelo editor visual do NetBeans.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Código gerado">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenuItem5 = new javax.swing.JMenuItem();
        jDesktopPane1 = new javax.swing.JDesktopPane();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jSeparator1 = new javax.swing.JPopupMenu.Separator();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();

        jMenuItem5.setText("jMenuItem5");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Cadastro de Pessoas");

        jDesktopPane1.setPreferredSize(new java.awt.Dimension(600, 600));

        javax.swing.GroupLayout jDesktopPane1Layout = new javax.swing.GroupLayout(jDesktopPane1);
        jDesktopPane1.setLayout(jDesktopPane1Layout);
        jDesktopPane1Layout.setHorizontalGroup(
            jDesktopPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 600, Short.MAX_VALUE)
        );
        jDesktopPane1Layout.setVerticalGroup(
            jDesktopPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 600, Short.MAX_VALUE)
        );

        jMenu1.setText("Arquivo");

        jMenuItem1.setText("Pessoa física");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem1);

        jMenuItem4.setText("Pessoa jurídica");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem4);

        jMenuItem2.setText("Endereços");
        jMenu1.add(jMenuItem2);
        jMenu1.add(jSeparator1);

        jMenuItem3.setText("Sair");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem3);

        jMenuBar1.add(jMenu1);

        jMenu3.setText("Listar");

        jMenuItem6.setText("Listar pessoa");
        jMenuItem6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem6ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem6);

        jMenuBar1.add(jMenu3);

        jMenu2.setText("Sair");
        jMenu2.setToolTipText("Opção de sair da aplicação");
        jMenu2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu2ActionPerformed(evt);
            }
        });
        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jDesktopPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jDesktopPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
       
        TelaCadPessoaFisica telaCadPessoa = new TelaCadPessoaFisica(this);
        jDesktopPane1.add(telaCadPessoa);
        telaCadPessoa.setVisible(true);
        atualizarBaseDados();
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
      
        System.exit(0);
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenu2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu2ActionPerformed
       
        System.exit(0);
    }//GEN-LAST:event_jMenu2ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
       
        TelaCadPessoaJuridica telaCadPessoa = new TelaCadPessoaJuridica(this);
        jDesktopPane1.add(telaCadPessoa);
        telaCadPessoa.setVisible(true);
        atualizarBaseDados();
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem6ActionPerformed
        atualizarBaseDados();
        List<Pessoa> lstPessoa = getListaPessoa();
        String texto = "";
        for(Pessoa p : lstPessoa){
            //+= ==> texto = texto + concatenar            
            texto += p.toString() + "\n --------- \n";
        }
        JOptionPane.showMessageDialog(null, texto);        
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    /**
     * @param args argumentos da linha de comando
     */
    public static void main(String args[]) {
        //define o visual Nimbus; se não estiver disponível, mantém o padrão
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(TelaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TelaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TelaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TelaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TelaPrincipal().setVisible(true);
            }
        });
    }

    // Declaração de variáveis - não modificar//GEN-BEGIN:variables
    private javax.swing.JDesktopPane jDesktopPane1;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JPopupMenu.Separator jSeparator1;
    // Fim da declaração de variáveis//GEN-END:variables

    //adiciona o item "Produto" no menu Arquivo
    private void adicionarMenuProduto() {
        javax.swing.JMenuItem itemProduto = new javax.swing.JMenuItem("Produto");
        itemProduto.addActionListener(evt -> {
            TelaCadProduto telaCadProduto = new TelaCadProduto(this);
            jDesktopPane1.add(telaCadProduto);
            telaCadProduto.setVisible(true);
        });
        jMenu1.insert(itemProduto, 2);
    }

    public List<Pessoa> getListaPessoa() {
        return listaPessoa;
    }

    public void setListaPessoa(List<Pessoa> listaPessoa) {
        this.listaPessoa = listaPessoa;
    }
    
    public void adicionarPessoaLista(Pessoa pessoa){
        //adicionar na lista
        //this.listaPessoa.add(pessoa);
        if(Conexao.getConexao() != null){
            PessoaDAO pessoaDAO = new PessoaDAO();            
            pessoaDAO.inserir(pessoa);
        }
        atualizarBaseDados();
    }

    public void atualizarPessoaLista(Pessoa pessoa, int posicao) {
        //atualizar o objeto na posição X dentro do array
        //this.listaPessoa.set(posicao, pessoa);
        if(Conexao.getConexao() != null){
            PessoaDAO pessoaDAO = new PessoaDAO();            
            pessoaDAO.atualizar(pessoa);
        }
        atualizarBaseDados();
    }

    public boolean removerPessoaLista(int posicao) {
        //remover o objeto na posição X dentro do array
        //this.listaPessoa.remove(posicao);
        boolean excluiu = false;
        if(Conexao.getConexao() != null){
            PessoaDAO pessoaDAO = new PessoaDAO();
            Pessoa pessoa = getListaPessoa().get(posicao);
            excluiu = pessoaDAO.excluir(pessoa);
        }
        atualizarBaseDados();
        return excluiu;
    }
    
    public void atualizarBaseDados(){
        listaPessoa = new ArrayList<>(); //zero a lista e atualizo no banco de dados
        if(Conexao.getConexao() != null){
            PessoaDAO pessoaDAO = new PessoaDAO();            
            listaPessoa = pessoaDAO.listar();
        }
    }
    
}
