package beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.math.RoundingMode;

public class Commande implements Serializable {

    private int idCommande, idClient, idUtilisateur;
    private String numero = "", statut = "BROUILLON", nomClient = "";
    private boolean clientActif = true;
    private LocalDate dateCommande = LocalDate.now();
    private BigDecimal totalHt = BigDecimal.ZERO;
    private BigDecimal totalTva = BigDecimal.ZERO;
    private List<LigneCommande> lignes = new ArrayList<>();

    public Commande() {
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

    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(int v) {
        this.idUtilisateur = v;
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

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String v) {
        this.nomClient = (v == null) ? "" : v;
    }

    public boolean isClientActif() {
        return clientActif;
    }

    public void setClientActif(boolean v) {
        this.clientActif = v;
    }

    public LocalDate getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDate v) {
        this.dateCommande = (v == null) ? LocalDate.now() : v;
    }

    public BigDecimal getTotalHt() {
        return totalHt;
    }

    public void setTotalHt(BigDecimal v) {
        this.totalHt = (v == null) ? BigDecimal.ZERO : v.setScale(3, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalTva() {
        return totalTva;
    }

    public void setTotalTva(BigDecimal v) {
        this.totalTva = (v == null) ? BigDecimal.ZERO : v.setScale(3, RoundingMode.HALF_UP);
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }

    public BigDecimal getTotalTtc() {
        return totalHt.add(totalTva);
    }

    public String getStatutLibelle() {
        return statut.replace('_', ' ');
    }

    // Total quantity still to deliver over all the lines (computed property, no setter)
    public int getResteALivrer() {
        int reste = 0;
        for (LigneCommande l : lignes) {
            reste += l.getResteALivrer();
        }
        return reste;
    }

    // Sums the lines (used by the detail page)
    public void recalculerTotaux() {
        BigDecimal ht = BigDecimal.ZERO, tva = BigDecimal.ZERO;
        for (LigneCommande l : lignes) {
            ht = ht.add(l.getMontantHt());
            tva = tva.add(l.getMontantTva());
        }
        this.totalHt = ht;
        this.totalTva = tva;
    }
}
