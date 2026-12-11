package lovemika.tcb;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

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

    private static Scanner scanner = new Scanner(System.in);
    private static UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static CategoriaDAO categoriaDAO = new CategoriaDAO();
    private static PerguntaDAO perguntaDAO = new PerguntaDAO();
    private static TentativaDAO tentativaDAO = new TentativaDAO();
    private static RespostaDAO respostaDAO = new RespostaDAO();

    public static void main(String[] args) {
        int opcao = -1;

        // Sempre inicia deslogado, pedindo ação manual do usuário
        while (opcao != 0) {
            System.out.println("\n==========================================");
            System.out.println("      QUIZ JAVA - SISTEMA EDUCACIONAL     ");
            System.out.println("==========================================");
            System.out.println("1 - Entrar (Login Manual)");
            System.out.println("2 - Cadastrar novo usuário");
            System.out.println("3 - Gerenciar Usuários (CRUD)");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            //numeros corespondentes au menu inicial
            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {
                    case 1:
                        realizarLogin();
                        break;
                    case 2:
                        cadastrarUsuario();
                        break;
                    case 3:
                        gerenciarUsuarios();
                        break;
                    case 0:
                        System.out.println("Encerrando o sistema. Até logo!");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }

                // verificação das informações tipo ver se está escolhendo a coisa certa
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida! Digite apenas números.");
            } catch (SQLException e) {
                System.out.println("Erro de banco de dados: " + e.getMessage());
            }
        }
    }

    // coisa LINDAAA tipo é onde vc loga
    // ==================== LOGIN MANUAL ====================
    private static void realizarLogin() throws SQLException {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Digite seu e-mail: ");
        String email = scanner.nextLine().trim();
        System.out.print("Digite sua senha: ");
        String senha = scanner.nextLine();

        List<Usuario> usuarios = usuarioDAO.listar();
        Usuario usuarioLogado = null;

        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getSenha().equals(senha)) {
                usuarioLogado = u;
                break;
            }
        }

        // verificação do login
        if (usuarioLogado == null) {
            System.out.println("E-mail ou senha incorretos! Tente novamente.");
            return;
        }

        //login do professor ou do aluno 
        System.out.println("\nLogin realizado! Bem-vindo(a), " + usuarioLogado.getNome() + "!");
        if (usuarioLogado.getTipo_perfil().equalsIgnoreCase("Professor")) {
            menuProfessor(usuarioLogado);
        } else {
            menuAluno(usuarioLogado);
        }
        // Quando sair de menuProfessor ou menuAluno, usuarioLogado deixa de existir e volta deslogado!
    }

    // vc quer ser professor ou aluno
    // ==================== CRUD DE USUÁRIOS (RF01) ====================
    private static void cadastrarUsuario() throws SQLException {
        System.out.println("\n--- CADASTRO DE USUÁRIO ---");
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("E-mail: ");
        String email = scanner.nextLine();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();
        System.out.print("Perfil (1 - Aluno | 2 - Professor): ");
        int perfilOp = Integer.parseInt(scanner.nextLine());
        String tipoPerfil = (perfilOp == 2) ? "Professor" : "Aluno";

        Usuario novoUsuario = new Usuario(0, nome, email, senha, tipoPerfil, 0);
        usuarioDAO.inserir(novoUsuario);
    }

    // escolhe 3 e vc verá quem já está logado MENU 
    private static void gerenciarUsuarios() throws SQLException {
        System.out.println("\n--- USUÁRIOS CADASTRADOS ---");
        List<Usuario> lista = usuarioDAO.listar();
        if (lista.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        for (Usuario u : lista) {
            System.out.println(u.getId() + " - " + u.getNome() + " | E-mail: " + u.getEmail()
                    + " | Perfil: " + u.getTipo_perfil() + " | Pontos: " + u.getPontos());
        }

        System.out.println("\n1 - Alterar Usuário | 2 - Excluir Usuário | 0 - Voltar");
        System.out.print("Opção: ");
        int op = Integer.parseInt(scanner.nextLine());

        if (op == 1) {
            System.out.print("Digite o ID do usuário para alterar: ");
            int id = Integer.parseInt(scanner.nextLine());
            Usuario alvo = null;
            for (Usuario u : lista) {
                if (u.getId() == id) {
                    alvo = u;
                    break;
                }
            }
            if (alvo == null) {
                System.out.println("Usuário não encontrado.");
                return;
            }
            System.out.print("Novo nome (" + alvo.getNome() + "): ");
            String nome = scanner.nextLine();
            System.out.print("Novo e-mail (" + alvo.getEmail() + "): ");
            String email = scanner.nextLine();
            System.out.print("Nova senha: ");
            String senha = scanner.nextLine();
            System.out.print("Novo perfil (Aluno / Professor): ");
            String perfil = scanner.nextLine();

            alvo.setNome(nome.isEmpty() ? alvo.getNome() : nome);
            alvo.setEmail(email.isEmpty() ? alvo.getEmail() : email);
            alvo.setSenha(senha.isEmpty() ? alvo.getSenha() : senha);
            alvo.setTipo_perfil(perfil.isEmpty() ? alvo.getTipo_perfil() : perfil);
            usuarioDAO.alterar(alvo);

        } else if (op == 2) {
            System.out.print("Digite o ID do usuário para excluir: ");
            int id = Integer.parseInt(scanner.nextLine());
            usuarioDAO.excluir(id);
        }
    }

    // ==================== ÁREA DO PROFESSOR (RF02 e RF03) ====================
    private static void menuProfessor(Usuario professor) throws SQLException {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- ÁREA DO PROFESSOR (" + professor.getNome() + ") ---");
            System.out.println("1 - Cadastrar Categoria");
            System.out.println("2 - Listar / Alterar / Excluir Categorias");
            System.out.println("3 - Cadastrar Pergunta");
            System.out.println("4 - Listar / Alterar / Excluir Perguntas");
            System.out.println("0 - Sair da conta (Deslogar)");
            System.out.print("Escolha: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());
                switch (opcao) {
                    case 1:
                        System.out.print("Nome da nova categoria: ");
                        String nomeCat = scanner.nextLine();
                        categoriaDAO.inserir(new Categoria(0, nomeCat));
                        break;
                    case 2:
                        gerenciarCategorias();
                        break;
                    case 3:
                        cadastrarPergunta();
                        break;
                    case 4:
                        gerenciarPerguntas();
                        break;
                    case 0:
                        System.out.println("Deslogando...");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    private static void gerenciarCategorias() throws SQLException {
        List<Categoria> categorias = categoriaDAO.listar();
        System.out.println("\n--- CATEGORIAS CADASTRADAS ---");
        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada.");
            return;
        }
        for (Categoria c : categorias) {
            System.out.println(c.getId() + " - " + c.getNome());
        }

        System.out.println("\n1 - Alterar Categoria | 2 - Excluir Categoria | 0 - Voltar");
        System.out.print("Opção: ");
        int op = Integer.parseInt(scanner.nextLine());

        if (op == 1) {
            System.out.print("ID da categoria para alterar: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Novo nome da categoria: ");
            String novoNome = scanner.nextLine();
            categoriaDAO.alterar(new Categoria(id, novoNome));
        } else if (op == 2) {
            System.out.print("ID da categoria para excluir: ");
            int id = Integer.parseInt(scanner.nextLine());
            categoriaDAO.excluir(id);
        }
    }

    private static void cadastrarPergunta() throws SQLException {
        List<Categoria> categorias = categoriaDAO.listar();
        if (categorias.isEmpty()) {
            System.out.println("Cadastre pelo menos uma categoria antes de criar perguntas!");
            return;
        }

        System.out.println("\nEscolha a categoria da pergunta:");
        for (Categoria c : categorias) {
            System.out.println(c.getId() + " - " + c.getNome());
        }
        System.out.print("ID da Categoria: ");
        int idCat = Integer.parseInt(scanner.nextLine());

        Categoria catSelecionada = null;
        for (Categoria c : categorias) {
            if (c.getId() == idCat) {
                catSelecionada = c;
                break;
            }
        }

        if (catSelecionada == null) {
            System.out.println("Categoria não encontrada!");
            return;
        }

        System.out.print("Enunciado da pergunta: ");
        String enunciado = scanner.nextLine();
        System.out.print("Resposta correta: ");
        String respostaCorreta = scanner.nextLine();
        System.out.print("Dificuldade (Facil / Medio / Dificil): ");
        String dificuldade = scanner.nextLine();

        Pergunta nova = new Pergunta(0, enunciado, respostaCorreta, dificuldade, catSelecionada);
        perguntaDAO.inserir(nova);
    }

    private static void gerenciarPerguntas() throws SQLException {
        List<Pergunta> perguntas = perguntaDAO.listar();
        System.out.println("\n--- PERGUNTAS CADASTRADAS ---");
        if (perguntas.isEmpty()) {
            System.out.println("Nenhuma pergunta cadastrada.");
            return;
        }
        for (Pergunta p : perguntas) {
            System.out.println(p.getId_pergunta() + " [Cat: " + p.getCategoria().getId() + " | " + p.getDificuldade() + "] "
                    + p.getEnunciado() + " -> Resp: " + p.getOpcao_correta());
        }

        System.out.println("\n1 - Alterar Pergunta | 2 - Excluir Pergunta | 0 - Voltar");
        System.out.print("Opção: ");
        int op = Integer.parseInt(scanner.nextLine());

        if (op == 1) {
            System.out.print("ID da pergunta para alterar: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Novo enunciado: ");
            String enunciado = scanner.nextLine();
            System.out.print("Nova resposta correta: ");
            String resp = scanner.nextLine();
            System.out.print("Nova dificuldade (Facil / Medio / Dificil): ");
            String dif = scanner.nextLine();
            System.out.print("Novo ID da Categoria: ");
            int idCat = Integer.parseInt(scanner.nextLine());

            Categoria cat = new Categoria();
            cat.setId(idCat);
            perguntaDAO.alterar(new Pergunta(id, enunciado, resp, dif, cat));

        } else if (op == 2) {
            System.out.print("ID da pergunta para excluir: ");
            int id = Integer.parseInt(scanner.nextLine());
            perguntaDAO.excluir(id);
        }
    }

    // ==================== ÁREA DO ALUNO (RF04, RF05, RF06, RF07) ====================
    private static void menuAluno(Usuario aluno) throws SQLException {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- ÁREA DO ALUNO (" + aluno.getNome() + " | Pontos: " + aluno.getPontos() + ") ---");
            System.out.println("1 - Iniciar Quiz (Aleatório ou por Categoria)");
            System.out.println("2 - Consultar Histórico de Tentativas e Notas");
            System.out.println("3 - Excluir uma Tentativa do Histórico");
            System.out.println("0 - Sair da conta (Deslogar)");
            System.out.print("Escolha: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());
                switch (opcao) {
                    case 1:
                        iniciarQuiz(aluno);
                        break;
                    case 2:
                        consultarHistorico(aluno);
                        break;
                    case 3:
                        System.out.print("Digite o ID da tentativa que deseja excluir: ");
                        int idTent = Integer.parseInt(scanner.nextLine());
                        tentativaDAO.excluir(idTent);
                        break;
                    case 0:
                        System.out.println("Deslogando...");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    // QUE TAL escolher qual que vamos responder alunos!!!
    private static void iniciarQuiz(Usuario aluno) throws SQLException {
        List<Pergunta> todasPerguntas = perguntaDAO.listar();
        if (todasPerguntas.isEmpty()) {
            System.out.println("Ainda não há perguntas cadastradas no sistema!");
            return;
        }

        System.out.println("\n--- CONFIGURAR QUIZ ---");
        System.out.println("1 - Quiz Aleatório (Todas as categorias)");
        System.out.println("2 - Escolher Categoria");
        System.out.print("Opção: ");
        int modo = Integer.parseInt(scanner.nextLine());

        List<Pergunta> selecionadas = new ArrayList<>();

        if (modo == 2) {
            List<Categoria> categorias = categoriaDAO.listar();
            for (Categoria c : categorias) {
                System.out.println(c.getId() + " - " + c.getNome());
            }
            System.out.print("Digite o ID da categoria desejada: ");
            int idCat = Integer.parseInt(scanner.nextLine());

            for (Pergunta p : todasPerguntas) {
                if (p.getCategoria().getId() == idCat) {
                    selecionadas.add(p);
                }
            }
        } else {
            selecionadas.addAll(todasPerguntas);
        }

        if (selecionadas.isEmpty()) {
            System.out.println("Nenhuma pergunta encontrada para essa seleção.");
            return;
        }

        Collections.shuffle(selecionadas);

        //escolha quantas vc quer responder 
        System.out.print("Quantas questões deseja responder? (Disponíveis: " + selecionadas.size() + "): ");
        int qtd = Integer.parseInt(scanner.nextLine());
        if (qtd <= 0) qtd = 1;
        if (qtd > selecionadas.size()) qtd = selecionadas.size();

        //hjistorico BUNITIMMM
        String dataAtual = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Tentativa tentativa = new Tentativa();
        tentativa.setData_inicio(dataAtual);
        tentativa.setNota_final(0.0);
        tentativa.setUsuario(aluno);

        // O banco gera o id_tentativa via AUTO_INCREMENT e retorna para vincular às respostas
        int idTentativaGerado = tentativaDAO.inserir(tentativa);
        tentativa.setId(idTentativaGerado);

        int acertos = 0;

        // que tal dica heinn
        for (int i = 0; i < qtd; i++) {
            Pergunta p = selecionadas.get(i);
            System.out.println("\nQuestão " + (i + 1) + "/" + qtd + " [" + p.getDificuldade() + "]");
            System.out.println(p.getEnunciado());

            if (aluno.getPontos() >= 5) {
                System.out.print("Gastar 5 pontos para receber uma dica? (S/N): ");
                if (scanner.nextLine().equalsIgnoreCase("S")) {
                    aluno.setPontos(aluno.getPontos() - 5);
                    usuarioDAO.atualizarPontos(aluno.getId(), aluno.getPontos());
                    String resp = p.getOpcao_correta();
                    int corte = Math.max(1, resp.length() / 2);
                    System.out.println(">> DICA: A resposta começa com \"" + resp.substring(0, corte) + "...\"");
                }
            }

            System.out.print("Sua resposta: ");
            String respostaAluno = scanner.nextLine();
            boolean acertou = respostaAluno.trim().equalsIgnoreCase(p.getOpcao_correta().trim());

            //sabe então gaste e acerteee
            if (!acertou && aluno.getPontos() >= 10) {
                System.out.print("Incorreto! Gastar 10 pontos para uma segunda chance? (S/N): ");
                if (scanner.nextLine().equalsIgnoreCase("S")) {
                    aluno.setPontos(aluno.getPontos() - 10);
                    usuarioDAO.atualizarPontos(aluno.getId(), aluno.getPontos());
                    System.out.print("Nova tentativa: ");
                    respostaAluno = scanner.nextLine();
                    acertou = respostaAluno.trim().equalsIgnoreCase(p.getOpcao_correta().trim());
                }
            }

            // acertou ganhouu
            if (acertou) {
                System.out.println("Correto! (+10 pontos)");
                acertos++;
                aluno.setPontos(aluno.getPontos() + 10);
                usuarioDAO.atualizarPontos(aluno.getId(), aluno.getPontos());
            } else {
                System.out.println("Incorreto! Resposta correta: " + p.getOpcao_correta());
            }

            Resposta r = new Resposta(0, respostaAluno, acertou, tentativa, p);
            respostaDAO.inserir(r);
        }

        // contabilização dos pontos
        double notaFinal = ((double) acertos / qtd) * 10.0;
        tentativa.setNota_final(notaFinal);
        tentativaDAO.alterar(tentativa);

        //que tal mostrar do que foi capaz
        System.out.println("\n==========================================");
        System.out.printf("QUIZ FINALIZADO! Acertos: %d/%d | Nota Final: %.2f\n", acertos, qtd, notaFinal);
        System.out.println("Saldo de pontos atualizado: " + aluno.getPontos());
        System.out.println("==========================================");
    }

    
    private static void consultarHistorico(Usuario aluno) throws SQLException {
        System.out.println("\n--- HISTÓRICO DE TENTATIVAS ---");
        List<Tentativa> todas = tentativaDAO.listar();
        List<Resposta> todasRespostas = respostaDAO.listar();
        boolean encontrou = false;

        for (Tentativa t : todas) {
            if (t.getUsuario().getId() == aluno.getId()) {
                System.out.printf("Tentativa #%d | Data: %s | Nota Final: %.2f\n",
                        t.getId(), t.getData_inicio(), t.getNota_final());
                for (Resposta r : todasRespostas) {
                    if (r.getTentativa().getId() == t.getId()) {
                        System.out.println("   -> Pergunta ID " + r.getPergunta().getId_pergunta()
                                + " | Sua resp: " + r.getOpcao_escolhida()
                                + " | Acertou: " + (r.getAcertou() ? "Sim" : "Não"));
                    }
                }
                encontrou = true;
            }
        }

        if (!encontrou) {
            System.out.println("Você ainda não realizou nenhuma tentativa.");
        }
    }
}