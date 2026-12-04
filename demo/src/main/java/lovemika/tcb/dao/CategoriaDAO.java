package lovemika.tcb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lovemika.tcb.model.Categoria;

public class CategoriaDAO {

    public void inserir(Categoria categoria) throws SQLException {
        String sql = "INSERT INTO CATEGORIA(nome_categoria) VALUES (?);";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, categoria.getNome());
            stmt.executeUpdate();
            System.out.println("Categoria inserida com sucesso!");
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir categoria: " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }

    public List<Categoria> listar() throws SQLException {
        String sql = "SELECT * FROM CATEGORIA";
        List<Categoria> categorias = new ArrayList<>();
        Connection conexao = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                Categoria c = new Categoria();
                c.setId(rs.getInt("id_categoria"));
                c.setNome(rs.getString("nome_categoria"));
                categorias.add(c);
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao listar categorias: " + ex.getMessage());
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
        return categorias;
    }

    public void alterar(Categoria categoria) throws SQLException {
        String sql = "UPDATE CATEGORIA SET nome_categoria = ? WHERE id_categoria = ?;";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, categoria.getNome());
            stmt.setInt(2, categoria.getId());
            int linhas = stmt.executeUpdate();
            if (linhas > 0) {
                System.out.println("Categoria alterada com sucesso!");
            } else {
                System.out.println("Categoria não encontrada.");
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao alterar categoria: " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM CATEGORIA WHERE id_categoria = ?;";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, id);
            int linhas = stmt.executeUpdate();
            if (linhas > 0) {
                System.out.println("Categoria excluída com sucesso!");
            } else {
                System.out.println("Categoria não encontrada.");
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir categoria (verifique se há perguntas vinculadas): " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }
}