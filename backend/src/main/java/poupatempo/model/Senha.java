
package poupatempo.model;

import java.sql.Timestamp;

public class Senha {

    private int id;
    private String numero;
    private int tipoAtendimentoId;
    private boolean prioridade;
    private String status;
    private Integer guicheId;
    private Timestamp criadoEm;
    private Timestamp chamadoEm;
    private Timestamp iniciadoEm;
    private Timestamp finalizadoEm;

    public Senha() {
    }

    public Senha(
            int id,
            String numero,
            int tipoAtendimentoId,
            boolean prioridade,
            String status,
            Integer guicheId,
            Timestamp criadoEm,
            Timestamp chamadoEm,
            Timestamp iniciadoEm,
            Timestamp finalizadoEm) {

        this.id = id;
        this.numero = numero;
        this.tipoAtendimentoId = tipoAtendimentoId;
        this.prioridade = prioridade;
        this.status = status;
        this.guicheId = guicheId;
        this.criadoEm = criadoEm;
        this.chamadoEm = chamadoEm;
        this.iniciadoEm = iniciadoEm;
        this.finalizadoEm = finalizadoEm;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public int getTipoAtendimentoId() {
        return tipoAtendimentoId;
    }

    public void setTipoAtendimentoId(int tipoAtendimentoId) {
        this.tipoAtendimentoId = tipoAtendimentoId;
    }

    public boolean isPrioridade() {
        return prioridade;
    }

    public void setPrioridade(boolean prioridade) {
        this.prioridade = prioridade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getGuicheId() {
        return guicheId;
    }

    public void setGuicheId(Integer guicheId) {
        this.guicheId = guicheId;
    }

    public Timestamp getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Timestamp criadoEm) {
        this.criadoEm = criadoEm;
    }

    public Timestamp getChamadoEm() {
        return chamadoEm;
    }

    public void setChamadoEm(Timestamp chamadoEm) {
        this.chamadoEm = chamadoEm;
    }

    public Timestamp getIniciadoEm() {
        return iniciadoEm;
    }

    public void setIniciadoEm(Timestamp iniciadoEm) {
        this.iniciadoEm = iniciadoEm;
    }

    public Timestamp getFinalizadoEm() {
        return finalizadoEm;
    }

    public void setFinalizadoEm(Timestamp finalizadoEm) {
        this.finalizadoEm = finalizadoEm;
    }
}
