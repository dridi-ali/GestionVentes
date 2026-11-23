package beans;

import java.io.Serializable;

public class LigneBL implements Serializable {

    private int idLigneBl, idBl, idLigneCommande, quantiteLivree;
    private String reference = "", designation = "";

    public LigneBL() {
    }

    public int getIdLigneBl() {
        return idLigneBl;
    }

    public void setIdLigneBl(int v) {
        this.idLigneBl = v;
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int v) {
        this.idBl = v;
    }

    public int getIdLigneCommande() {
        return idLigneCommande;
    }

    public void setIdLigneCommande(int v) {
        this.idLigneCommande = v;
    }

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int v) {
        this.quantiteLivree = v;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String v) {
        this.reference = (v == null) ? "" : v;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String v) {
        this.designation = (v == null) ? "" : v;
    }
}
