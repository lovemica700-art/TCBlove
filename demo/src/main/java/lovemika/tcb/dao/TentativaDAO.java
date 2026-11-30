package lovemika.tcb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lovemika.tcb.model.Tentativa;
import lovemika.tcb.model.Usuario;

public class TentativaDAO {

    public void inserir(Tentativa tentativa) throws SQLException {
        String sql = "INSERT INTO TENTATIVA(id_tentativa, data_inicio, nota_final, id_usuario) VALUES (?, ?, ?, ?);";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, tentativa.getId());
            stmt.setString(2, tentativa.getData_inicio());
            stmt.setDouble(3, tentativa.getNota_final());
            stmt.setInt(4, tentativa.getUsuario().getId());
            stmt.executeUpdate();
            System.out.println("Tentativa inserida com sucesso!");
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir tentativa: " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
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
}