package beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Produit implements Serializable {
    private int idProduit;
    private String reference = "", designation = "";
    private BigDecimal prixHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = new BigDecimal("19");   // default rate shown in the form
    private int quantiteStock;
    private boolean actif = true;

    public Produit() { }

    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int v) { this.idProduit = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = (v == null) ? "" : v; }
    public String getDesignation() { return designation; }
    public void setDesignation(String v) { this.designation = (v == null) ? "" : v; }
    public BigDecimal getPrixHt() { return prixHt; }
    public void setPrixHt(BigDecimal v) { this.prixHt = (v == null) ? BigDecimal.ZERO : v; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal v) { this.tauxTva = (v == null) ? BigDecimal.ZERO : v; }
    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int v) { this.quantiteStock = v; }
    public boolean isActif() { return actif; }
    public void setActif(boolean v) { this.actif = v; }

    // Computed property (no setter): unit price including VAT
    public BigDecimal getPrixTtc() {
        BigDecimal coef = BigDecimal.ONE.add(tauxTva.divide(new BigDecimal("100")));
        return prixHt.multiply(coef).setScale(3, RoundingMode.HALF_UP);
    }
}