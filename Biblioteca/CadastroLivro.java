import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.text.Collator;
import java.util.Locale;

public class CadastroLivro {
    static Scanner scanner = new Scanner(System.in);
    static ArrayList<Livro> livros = new ArrayList<>();
    static ArrayList<Emprestimo> emprestimos = new ArrayList<>();
    static DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        String opcao;
        do {
            System.out.println("\n=== Biblioteca ===");
            System.out.println("1 - Cadastrar livro\n2 - Emprestar livro\n3 - Devolver livro");
            System.out.println("4 - Livros disponíveis\n5 - Livros emprestados\n6 - Histórico\n0 - Sair");
            opcao = ler("Opção: ");
            switch (opcao) {
                case "1": cadastrar(); break;
                case "2": emprestar(); break;
                case "3": devolver(); break;
                case "4": listar(true); break;
                case "5": listar(false); break;
                case "6": historico(); break;
                case "0": break;
                default: System.out.println("Opção inválida.");
            }
        } while (!opcao.equals("0"));
        scanner.close();
    }

    static String ler(String mensagem) {
        String texto;
        do {
            System.out.print(mensagem);
            texto = scanner.nextLine().trim();
        } while (texto.isEmpty());
        return texto;
    }

    static Livro buscar(String titulo) {
        for (Livro livro : livros) {
            if (livro.titulo.equalsIgnoreCase(titulo)) return livro;
        }
        return null;
    }

    static void cadastrar() {
        String titulo = ler("Título: ");
        if (buscar(titulo) != null) {
            System.out.println("Título já cadastrado.");
            return;
        }
        String autor = ler("Autor: ");
        int ano;
        try {
            ano = Integer.parseInt(ler("Ano: "));
        } catch (NumberFormatException e) {
            System.out.println("Ano inválido.");
            return;
        }
        if (ano < 1 || ano > LocalDate.now().getYear()) {
            System.out.println("Ano inválido.");
            return;
        }
        livros.add(new Livro(titulo, autor, ano));
        ordenar();
        System.out.println("Livro cadastrado.");
    }

    static void emprestar() {
        Livro livro = buscar(ler("Título: "));
        if (livro == null || !livro.disponivel) {
            System.out.println("Livro inexistente ou indisponível.");
            return;
        }
        String usuario = ler("Nome do usuário: ");
        emprestimos.add(new Emprestimo(livro.titulo, usuario));
        livro.disponivel = false;
        System.out.println("Empréstimo registrado.");
    }

    static void devolver() {
        Livro livro = buscar(ler("Título: "));
        if (livro == null || livro.disponivel) {
            System.out.println("Não existe empréstimo ativo para esse livro.");
            return;
        }
        for (Emprestimo registro : emprestimos) {
            if (registro.titulo.equals(livro.titulo) && registro.dataDevolucao == null) {
                registro.dataDevolucao = LocalDate.now();
                livro.disponivel = true;
                System.out.println("Devolução registrada.");
                break;
            }
        }
    }

    static void listar(boolean disponivel) {
        boolean encontrou = false;
        for (Livro livro : livros) {
            if (livro.disponivel == disponivel) {
                System.out.println(livro.titulo + " - " + livro.autor + " (" + livro.ano + ")");
                encontrou = true;
            }
        }
        if (!encontrou) System.out.println("Nenhum livro nessa situação.");
    }

    static void historico() {
        if (emprestimos.isEmpty()) System.out.println("Nenhum empréstimo registrado.");
        for (Emprestimo registro : emprestimos) {
            System.out.println(registro.titulo + " | " + registro.usuario);
            System.out.println("Empréstimo: " + registro.dataEmprestimo.format(formato));
            if (registro.dataDevolucao == null) System.out.println("Devolução pendente");
            else System.out.println("Devolução: " + registro.dataDevolucao.format(formato));
        }
    }

    // Bubble Sort: compara títulos vizinhos e troca suas posições.
    static void ordenar() {
        Collator comparador = Collator.getInstance(Locale.forLanguageTag("pt-BR"));
        for (int i = 0; i < livros.size() - 1; i++) {
            for (int j = 0; j < livros.size() - 1 - i; j++) {
                if (comparador.compare(livros.get(j).titulo, livros.get(j + 1).titulo) > 0) {
                    Livro aux = livros.get(j);
                    livros.set(j, livros.get(j + 1));
                    livros.set(j + 1, aux);
                }
            }
        }
    }
}
