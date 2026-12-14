import java.time.LocalDate;

public class Emprestimo {
    String titulo, usuario;
    LocalDate dataEmprestimo, dataDevolucao;

    public Emprestimo(String titulo, String usuario) {
        this.titulo = titulo;
        this.usuario = usuario;
        dataEmprestimo = LocalDate.now();
    }
}
