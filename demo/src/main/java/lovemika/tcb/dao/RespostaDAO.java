package lovemika.tcb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lovemika.tcb.model.Pergunta;
import lovemika.tcb.model.Resposta;
import lovemika.tcb.model.Tentativa;

public class RespostaDAO {

    public void inserir(Resposta resposta) throws SQLException {
        String sql = "INSERT INTO RESPOSTA(id_resposta, opcao_escolhida, acertou, id_tentativa, id_pergunta) VALUES (?, ?, ?, ?, ?);";
        Connection conexao = null;
        PreparedStatement stmt = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, resposta.getId());
            stmt.setString(2, resposta.getOpcao_escolhida());
            stmt.setBoolean(3, resposta.getAcertou());
            stmt.setInt(4, resposta.getTentativa().getId());
            stmt.setInt(5, resposta.getPergunta().getId());
            stmt.executeUpdate();
            System.out.println("Resposta inserida com sucesso!");
        } catch (SQLException ex) {
            System.out.println("Erro ao inserir resposta: " + ex.getMessage());
        } finally {
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
    }

    public List<Resposta> listar() throws SQLException {
        String sql = "SELECT * FROM RESPOSTA";
        List<Resposta> respostas = new ArrayList<>();
        Connection conexao = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conexao = Conexao.conectar();
            stmt = conexao.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                Resposta r = new Resposta();
                r.setId(rs.getInt("id_resposta"));
                r.setOpcao_escolhida(rs.getString("opcao_escolhida"));
                r.setAcertou(rs.getBoolean("acertou"));

                Tentativa t = new Tentativa();
                t.setId(rs.getInt("id_tentativa"));
                r.setTentativa(t);

                Pergunta p = new Pergunta();
                p.setId(rs.getInt("id_pergunta"));
                r.setPergunta(p);

                respostas.add(r);
            }
        } catch (SQLException ex) {
            System.out.println("Erro ao listar respostas: " + ex.getMessage());
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conexao != null) conexao.close();
        }
        return respostas;
    }
}