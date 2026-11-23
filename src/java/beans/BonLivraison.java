package beans;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BonLivraison implements Serializable {

    private int idBl, idCommande, idClient, totalQuantite;
    private String numero = "", statut = "EMIS", numeroCommande = "", nomClient = "";
    private LocalDate dateBl = LocalDate.now();
    private List<LigneBL> lignes = new ArrayList<>();

    public BonLivraison() {
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int v) {
        this.idBl = v;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int v) {
        this.idCommande = v;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int v) {
        this.idClient = v;
    }

    public int getTotalQuantite() {
        return totalQuantite;
    }

    public void setTotalQuantite(int v) {
        this.totalQuantite = v;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String v) {
        this.numero = (v == null) ? "" : v;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String v) {
        this.statut = (v == null) ? "" : v;
    }

    public String getNumeroCommande() {
        return numeroCommande;
    }

    public void setNumeroCommande(String v) {
        this.numeroCommande = (v == null) ? "" : v;
    }

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String v) {
        this.nomClient = (v == null) ? "" : v;
    }

    public LocalDate getDateBl() {
        return dateBl;
    }

    public void setDateBl(LocalDate v) {
        this.dateBl = (v == null) ? LocalDate.now() : v;
    }

    public List<LigneBL> getLignes() {
        return lignes;
    }
}
