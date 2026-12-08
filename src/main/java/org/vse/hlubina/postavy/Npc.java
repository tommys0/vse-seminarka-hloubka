package org.vse.hlubina.postavy;

public class Npc {
    private String id;
    private String jmeno;
    private String popis;
    private String idLokality;

    protected Npc() {
    }

    public Npc(String id, String jmeno, String popis, String idLokality) {
        this.id = id;
        this.jmeno = jmeno;
        this.popis = popis;
        this.idLokality = idLokality;
    }

    public String getId() {
        return id;
    }

    public String getJmeno() {
        return jmeno;
    }

    public String getPopis() {
        return popis;
    }

    public String getIdLokality() {
        return idLokality;
    }

    protected void setIdLokality(String idLokality) {
        this.idLokality = idLokality;
    }
}
