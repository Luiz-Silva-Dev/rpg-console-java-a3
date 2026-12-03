package model;

public class Quest {
    private String id;
    private String titulo;
    private String descricao;
    private String tipoObjetivo; // BATALHA_CAMPO, TESOURO_CAVERNA, VISITAR_CIDADE
    private String alvoId;       // QUALQUER ou ID especifico (ex: K1, K2, C3)
    private int metaQuantidade;
    private int progressoAtual;
    private int recompensaOuro;
    private int recompensaXp;
    private boolean aceita;
    private boolean concluida;
    private boolean entregue;

    public Quest(String id, String titulo, String descricao, String tipoObjetivo, String alvoId, int metaQuantidade, int recompensaOuro, int recompensaXp) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.tipoObjetivo = tipoObjetivo;
        this.alvoId = alvoId;
        this.metaQuantidade = metaQuantidade;
        this.progressoAtual = 0;
        this.recompensaOuro = recompensaOuro;
        this.recompensaXp = recompensaXp;
        this.aceita = false;
        this.concluida = false;
        this.entregue = false;
    }

    public void registrarEvento(String tipo, String localId) {
        if (!aceita || concluida) return;
        if (this.tipoObjetivo.equals(tipo)) {
            if ("QUALQUER".equals(alvoId) || this.alvoId.equals(localId)) {
                this.progressoAtual++;
                if (this.progressoAtual >= this.metaQuantidade) {
                    this.progressoAtual = this.metaQuantidade;
                    this.concluida = true;
                }
            }
        }
    }

    public String getStatusTexto() {
        if (entregue) return "[ENTREGUE]";
        if (concluida) return "[PRONTA PARA ENTREGAR]";
        if (aceita) return "[EM ANDAMENTO: " + progressoAtual + "/" + metaQuantidade + "]";
        return "[DISPONIVEL]";
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public String getTipoObjetivo() { return tipoObjetivo; }
    public String getAlvoId() { return alvoId; }
    public int getMetaQuantidade() { return metaQuantidade; }
    public int getProgressoAtual() { return progressoAtual; }
    public void setProgressoAtual(int progressoAtual) { this.progressoAtual = progressoAtual; }
    public int getRecompensaOuro() { return recompensaOuro; }
    public int getRecompensaXp() { return recompensaXp; }
    public boolean isAceita() { return aceita; }
    public void setAceita(boolean aceita) { this.aceita = aceita; }
    public boolean isConcluida() { return concluida; }
    public void setConcluida(boolean concluida) { this.concluida = concluida; }
    public boolean isEntregue() { return entregue; }
    public void setEntregue(boolean entregue) { this.entregue = entregue; }
}
