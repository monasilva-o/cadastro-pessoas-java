package cadastropessoa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class ProdutoDAO {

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

    public List<Produto> listar() {
        String sql = "SELECT p.id, p.nome, p.preco, p.estoque, "
                   + "       f.id AS forn_id, f.nome AS forn_nome, "
                   + "       f.endereco, f.email, pj.cnpj, pj.nome_fantasia "
                   + "FROM produto p "
                   + " LEFT JOIN pessoa f ON p.fornecedor_id = f.id "
                   + " LEFT JOIN pessoa_juridica pj ON f.id = pj.pessoa_id "
                   + "ORDER BY p.id";
        List<Produto> lista = new ArrayList<>();
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PessoaJuridica fornecedor = null;
                if (rs.getString("cnpj") != null) {
                    fornecedor = new PessoaJuridica(
                            rs.getString("forn_nome"),
                            rs.getString("endereco"),
                            rs.getString("email"),
                            rs.getString("cnpj"),
                            rs.getString("nome_fantasia"));
                    fornecedor.setId(rs.getInt("forn_id"));
                }
                Produto produto = new Produto(
                        rs.getString("nome"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque"),
                        fornecedor);
                produto.setId(rs.getInt("id"));
                lista.add(produto);
            }
        } catch (SQLException | NullPointerException ex) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao buscar lista de produtos: " + ex.getMessage());
        }
        return lista;
    }

    public boolean atualizar(Produto p) {
        String sql = "UPDATE produto SET nome = ?, preco = ?, estoque = ?, "
                   + "fornecedor_id = ? WHERE id = ?";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setDouble(2, p.getPreco());
            ps.setInt(3, p.getEstoque());
            ps.setInt(4, p.getFornecedor().getId());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
            return true;
        } catch (SQLException | NullPointerException ex) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao atualizar produto: " + ex.getMessage());
            return false;
        }
    }

    public boolean excluir(Produto p) {
        String sql = "DELETE FROM produto WHERE id = ?";
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
            return true;
        } catch (SQLException | NullPointerException ex) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao excluir produto: " + ex.getMessage());
            return false;
        }
    }
}
