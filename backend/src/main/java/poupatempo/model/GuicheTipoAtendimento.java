
package poupatempo.model;

public class GuicheTipoAtendimento {

    private int guicheId;
    private int tipoAtendimentoId;

    public GuicheTipoAtendimento() {
    }

    public GuicheTipoAtendimento(
            int guicheId,
            int tipoAtendimentoId
    ) {
        this.guicheId = guicheId;
        this.tipoAtendimentoId = tipoAtendimentoId;
    }

    public int getGuicheId() {
        return guicheId;
    }

    public void setGuicheId(int guicheId) {
        this.guicheId = guicheId;
    }

    public int getTipoAtendimentoId() {
        return tipoAtendimentoId;
    }

    public void setTipoAtendimentoId(int tipoAtendimentoId) {
        this.tipoAtendimentoId = tipoAtendimentoId;
    }
}
