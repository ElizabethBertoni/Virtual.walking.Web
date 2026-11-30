
package poupatempo.model;

public class Guiche {

    private int id;
    private String nome;
    private boolean ativo;
    private int prioritariasConsecutivas;

    public Guiche() {
    }

    public Guiche(
            int id,
            String nome,
            boolean ativo,
            int prioritariasConsecutivas
    ) {
        this.id = id;
        this.nome = nome;
        this.ativo = ativo;
        this.prioritariasConsecutivas = prioritariasConsecutivas;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public int getPrioritariasConsecutivas() {
        return prioritariasConsecutivas;
    }

    public void setPrioritariasConsecutivas(int prioritariasConsecutivas) {
        this.prioritariasConsecutivas = prioritariasConsecutivas;
    }
}
