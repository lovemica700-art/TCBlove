package lovemika.tcb;

import java.sql.SQLException;
import java.util.List;

import lovemika.tcb.dao.CategoriaDAO;
import lovemika.tcb.dao.PerguntaDAO;
import lovemika.tcb.dao.RespostaDAO;
import lovemika.tcb.dao.TentativaDAO;
import lovemika.tcb.dao.UsuarioDAO;

import lovemika.tcb.model.Categoria;
import lovemika.tcb.model.Pergunta;
import lovemika.tcb.model.Resposta;
import lovemika.tcb.model.Tentativa;
import lovemika.tcb.model.Usuario;

public class Main {

    public static void main(String[] args) {
        try {
            
            // TESTANDO USUARIO

            UsuarioDAO usuarioDAO = new UsuarioDAO();
            Usuario usuario = new Usuario();
            usuario.setId(1);
            usuario.setNome("Lovemika Cilus");
            usuario.setEmail("lovemika@ifpr.edu.br");
            usuario.setSenha("123456");
            usuario.setTipo_perfil("Aluno");
            usuario.setPontos(10);
            usuarioDAO.inserir(usuario);

            System.out.println("--- LISTA DE USUÁRIOS ---");
            List<Usuario> usuarios = usuarioDAO.listar();
            for (Usuario u : usuarios) {
                System.out.println(u.getId() + " - " + u.getNome() + " (" + u.getTipo_perfil() + ")");
            }

            
            // TESTANDO CATEGORIA
            
            CategoriaDAO categoriaDAO = new CategoriaDAO();
            Categoria categoria = new Categoria();
            categoria.setId(1);
            categoria.setNome("Sintaxe Java");
            categoriaDAO.inserir(categoria);

            System.out.println("\n--- LISTA DE CATEGORIAS ---");
            List<Categoria> categorias = categoriaDAO.listar();
            for (Categoria c : categorias) {
                System.out.println(c.getId() + " - " + c.getNome());
            }

            
            //TESTANDO PERGUNTA (depende da Categoria 1)

            PerguntaDAO perguntaDAO = new PerguntaDAO();
            Pergunta pergunta = new Pergunta();
            pergunta.setId(1);
            pergunta.setEnunciado("Qual comando imprime texto no console em Java?");
            pergunta.setOpcao_correta("System.out.println()");
            pergunta.setDificuldade("Facil");
            pergunta.setCategoria(categoria);
            perguntaDAO.inserir(pergunta);

            System.out.println("\n--- LISTA DE PERGUNTAS ---");
            List<Pergunta> perguntas = perguntaDAO.listar();
            for (Pergunta p : perguntas) {
                System.out.println(p.getId() + " - " + p.getEnunciado() + " | Resposta: " + p.getOpcao_correta());
            }

            
            // TESTANDO TENTATIVA (depende do Usuario 1)

            TentativaDAO tentativaDAO = new TentativaDAO();
            Tentativa tentativa = new Tentativa();
            tentativa.setId(1);
            tentativa.setData_inicio("2026-11-27 10:00:00");
            tentativa.setNota_final(10.0);
            tentativa.setUsuario(usuario);
            tentativaDAO.inserir(tentativa);

            System.out.println("\n--- LISTA DE TENTATIVAS ---");
            List<Tentativa> tentativas = tentativaDAO.listar();
            for (Tentativa t : tentativas) {
                System.out.println("Tentativa " + t.getId() + " | Data: " + t.getData_inicio() + " | Nota: " + t.getNota_final());
            }

            
            // TESTANDO RESPOSTA (depende da Tentativa 1 e da Pergunta 1)
            
            RespostaDAO respostaDAO = new RespostaDAO();
            Resposta resposta = new Resposta();
            resposta.setId(1);
            resposta.setOpcao_escolhida("System.out.println()");
            resposta.setAcertou(true);
            resposta.setTentativa(tentativa);
            resposta.setPergunta(pergunta);
            respostaDAO.inserir(resposta);

            System.out.println("\n--- LISTA DE RESPOSTAS ---");
            List<Resposta> respostas = respostaDAO.listar();
            for (Resposta r : respostas) {
                System.out.println("Resposta " + r.getId() + " | Escolhida: " + r.getOpcao_escolhida() + " | Acertou: " + r.getAcertou());
            }

        } catch (SQLException ex) {
            System.out.println("Erro geral no banco de dados: " + ex.getMessage());
        }
    }
}