package cadastropessoa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class VendaDAO {

    // Grava a venda, os itens e dá baixa no estoque numa única transação.
    // Se qualquer item falhar, nada é gravado e a SQLException sobe para a tela.
    public void gravarVenda(Venda venda) throws SQLException {
        String sqlVenda = "INSERT INTO venda (cliente_id) VALUES (?)";
        String sqlItem = "INSERT INTO item_venda "
                + "(venda_id, produto_id, quantidade, valor_unitario) VALUES (?, ?, ?, ?)";
        String sqlEstoque = "UPDATE produto SET estoque = estoque - ? "
                + "WHERE id = ? AND estoque >= ?";

        Connection con = Conexao.getConexao();
        if (con == null) {
            throw new SQLException("Não foi possível conectar ao banco de dados.");
        }

        try {
            con.setAutoCommit(false);

            int vendaId;
            try (PreparedStatement ps = con.prepareStatement(sqlVenda,
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, venda.getCliente().getId());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    vendaId = rs.getInt(1);
                }
            }

            for (ItemVenda item : venda.getItens()) {
                try (PreparedStatement ps = con.prepareStatement(sqlItem)) {
                    ps.setInt(1, vendaId);
                    ps.setInt(2, item.getProduto().getId());
                    ps.setInt(3, item.getQuantidade());
                    ps.setDouble(4, item.getValorUnitario());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlEstoque)) {
                    ps.setInt(1, item.getQuantidade());
                    ps.setInt(2, item.getProduto().getId());
                    ps.setInt(3, item.getQuantidade());
                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        throw new SQLException("Estoque insuficiente para o produto "
                                + item.getProduto().getNome());
                    }
                }
            }

            con.commit();
        } catch (SQLException e) {
            try {
                con.rollback(); // garante que nada fique gravado em qualquer falha
            } catch (SQLException ignorada) {
                // se o rollback falhar, a conexão será fechada e o MySQL descarta a transação
            }
            throw e;
        } finally {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException ignorada) {
                // nada a fazer se o fechamento falhar
            }
        }
    }
}