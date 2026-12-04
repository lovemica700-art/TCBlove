package lovemika.tcb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import lovemika.tcb.model.Tentativa;
import lovemika.tcb.model.Usuario;

public class TentativaDAO {

    public int inserir(Tentativa tentativa) throws SQLException {
        String sql = "INSERT INTO TENTATIVA(data_inicio, nota_final, id_usuario) VALUES (?, ?, ?);";
        Connection conexao = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        int idGerado = -1;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, tentativa.getData_inicio());
            stmt.setDouble(2, tentativa.getNota_final());
            stmt.setInt(3, tentativa.getUsuario().getId());
            stmt.executeUpdate();

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                idGerado = rs.getInt(1);
                tentativa.setId(idGerado);
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir tentativa: " + ex.getMessage());
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
        return idGerado;
    }

    public List<Tentativa> listar() throws SQLException {
        String sql = "SELECT * FROM TENTATIVA";
        List<Tentativa> tentativas = new ArrayList<>();
        Connection conexao = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                Tentativa t = new Tentativa();
                t.setId(rs.getInt("id_tentativa"));
                t.setData_inicio(rs.getString("data_inicio"));
                t.setNota_final(rs.getDouble("nota_final"));

                Usuario u = new Usuario();
                u.setId(rs.getInt("id_usuario"));
                t.setUsuario(u);

                tentativas.add(t);
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao listar tentativas: " + ex.getMessage());
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
        return tentativas;
    }

    public void alterar(Tentativa tentativa) throws SQLException {
        String sql = "UPDATE TENTATIVA SET data_inicio = ?, nota_final = ?, id_usuario = ? WHERE id_tentativa = ?;";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, tentativa.getData_inicio());
            stmt.setDouble(2, tentativa.getNota_final());
            stmt.setInt(3, tentativa.getUsuario().getId());
            stmt.setInt(4, tentativa.getId());
            stmt.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Erro ao alterar tentativa: " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM TENTATIVA WHERE id_tentativa = ?;";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, id);
            int linhas = stmt.executeUpdate();
            if (linhas > 0) {
                System.out.println("Tentativa (e suas respostas) excluída com sucesso!");
            } else {
                System.out.println("Tentativa não encontrada.");
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir tentativa: " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }
}