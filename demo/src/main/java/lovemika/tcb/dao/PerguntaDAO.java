package lovemika.tcb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lovemika.tcb.model.Categoria;
import lovemika.tcb.model.Pergunta;

public class PerguntaDAO {
    
    public void inserir(Pergunta pergunta) throws SQLException {
        String sql = "INSERT INTO PERGUNTA(enunciado, opcao_correta, dificuldade, id_categoria) VALUES (?, ?, ?, ?);";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, pergunta.getEnunciado());
            stmt.setString(2, pergunta.getOpcao_correta());
            stmt.setString(3, pergunta.getDificuldade());
            stmt.setInt(4, pergunta.getCategoria().getId());
            stmt.executeUpdate();
            System.out.println("Pergunta inserida com sucesso!");
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir pergunta: " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }

    public List<Pergunta> listar() throws SQLException {
        String sql = "SELECT * FROM PERGUNTA";
        List<Pergunta> perguntas = new ArrayList<>();
        Connection conexao = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                Pergunta pergunta = new Pergunta();
                pergunta.setId_pergunta(rs.getInt("id_pergunta"));
                pergunta.setEnunciado(rs.getString("enunciado"));
                pergunta.setOpcao_correta(rs.getString("opcao_correta"));
                pergunta.setDificuldade(rs.getString("dificuldade"));
                
                Categoria categoria = new Categoria();
                categoria.setId(rs.getInt("id_categoria"));
                pergunta.setCategoria(categoria);

                perguntas.add(pergunta);
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao listar perguntas: " + ex.getMessage());
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
        return perguntas;
    }

    public void alterar(Pergunta pergunta) throws SQLException {
        String sql = "UPDATE PERGUNTA SET enunciado = ?, opcao_correta = ?, dificuldade = ?, id_categoria = ? WHERE id_pergunta = ?;";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, pergunta.getEnunciado());
            stmt.setString(2, pergunta.getOpcao_correta());
            stmt.setString(3, pergunta.getDificuldade());
            stmt.setInt(4, pergunta.getCategoria().getId());
            stmt.setInt(5, pergunta.getId_pergunta());
            int linhas = stmt.executeUpdate();
            if (linhas > 0) {
                System.out.println("Pergunta alterada com sucesso!");
            } else {
                System.out.println("Pergunta não encontrada.");
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao alterar pergunta: " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM PERGUNTA WHERE id_pergunta = ?;";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, id);
            int linhas = stmt.executeUpdate();
            if (linhas > 0) {
                System.out.println("Pergunta excluída com sucesso!");
            } else {
                System.out.println("Pergunta não encontrada.");
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao excluir pergunta (verifique se já foi respondida em alguma tentativa): " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }
}