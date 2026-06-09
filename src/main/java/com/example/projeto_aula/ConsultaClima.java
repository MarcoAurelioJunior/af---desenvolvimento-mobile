package com.example.projeto_aula;

public class ConsultaClima {

    private String id;
    private String uid;
    private String dataHora;
    private String cidade;
    private Double latitude;
    private Double longitude;
    private String temperatura;
    private String sensacao;
    private String condicao;
    private String vento;
    private String observacao;
    private Boolean favorito;

    public ConsultaClima() {
    }

    public ConsultaClima(String id, String uid, String dataHora, String cidade,
                         Double latitude, Double longitude, String temperatura,
                         String sensacao, String condicao, String vento,
                         String observacao, Boolean favorito) {
        this.id = id;
        this.uid = uid;
        this.dataHora = dataHora;
        this.cidade = cidade;
        this.latitude = latitude;
        this.longitude = longitude;
        this.temperatura = temperatura;
        this.sensacao = sensacao;
        this.condicao = condicao;
        this.vento = vento;
        this.observacao = observacao;
        this.favorito = favorito;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getDataHora() { return dataHora; }
    public void setDataHora(String dataHora) { this.dataHora = dataHora; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getTemperatura() { return temperatura; }
    public void setTemperatura(String temperatura) { this.temperatura = temperatura; }

    public String getSensacao() { return sensacao; }
    public void setSensacao(String sensacao) { this.sensacao = sensacao; }

    public String getCondicao() { return condicao; }
    public void setCondicao(String condicao) { this.condicao = condicao; }

    public String getVento() { return vento; }
    public void setVento(String vento) { this.vento = vento; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public Boolean getFavorito() { return favorito; }
    public void setFavorito(Boolean favorito) { this.favorito = favorito; }
}