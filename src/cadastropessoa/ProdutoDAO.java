package cadastropessoa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class ProdutoDAO {

    // Grava um novo produto no banco e coloca o id gerado no objeto
    public boolean inserir(Produto p) {
        String sql = "INSERT INTO produto(nome, preco, estoque, fornecedor_id) "
                   + "VALUES(?,?,?,?)";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNome());
            ps.setDouble(2, p.getPreco());
            ps.setInt(3, p.getEstoque());
            ps.setInt(4, p.getFornecedor().getId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
            return true;
        } catch (SQLException | NullPointerException ex) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao inserir produto: " + ex.getMessage());
            return false;
        }
    }
}
