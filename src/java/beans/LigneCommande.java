package beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class LigneCommande implements Serializable {

    private int idLigne, idCommande, idProduit, quantite, quantiteLivree, quantiteStock;
    private String reference = "", designation = "";
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;
    private boolean produitActif = true;

    public LigneCommande() {
    }

    public int getIdLigne() {
        return idLigne;
    }

    public void setIdLigne(int v) {
        this.idLigne = v;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int v) {
        this.idCommande = v;
    }

    public int getIdProduit() {
        return idProduit;
    }

    public void setIdProduit(int v) {
        this.idProduit = v;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int v) {
        this.quantite = v;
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

    public BigDecimal getPrixUnitaireHt() {
        return prixUnitaireHt;
    }

    public void setPrixUnitaireHt(BigDecimal v) {
        this.prixUnitaireHt = (v == null) ? BigDecimal.ZERO : v;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal v) {
        this.tauxTva = (v == null) ? BigDecimal.ZERO : v;
    }

    public boolean isProduitActif() {
        return produitActif;
    }

    public void setProduitActif(boolean v) {
        this.produitActif = v;
    }

    // Computed amounts (no setters)
    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(new BigDecimal(quantite)).setScale(3, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTva() {
        return getMontantHt().multiply(tauxTva).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int v) {
        this.quantiteLivree = v;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(int v) {
        this.quantiteStock = v;
    }

    public int getResteALivrer() {
        return quantite - quantiteLivree;
    }
}
