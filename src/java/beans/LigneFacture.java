package beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class LigneFacture implements Serializable {

    private int idLigneFacture, idFacture, idLigneBl, idBl, quantiteFacturee;
    private String reference = "", designation = "", numeroBl = "";
    private LocalDate dateBl = LocalDate.now();
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;

    public LigneFacture() {
    }

    public int getIdLigneFacture() {
        return idLigneFacture;
    }

    public void setIdLigneFacture(int v) {
        this.idLigneFacture = v;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int v) {
        this.idFacture = v;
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

    public int getQuantiteFacturee() {
        return quantiteFacturee;
    }

    public void setQuantiteFacturee(int v) {
        this.quantiteFacturee = v;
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

    public String getNumeroBl() {
        return numeroBl;
    }

    public void setNumeroBl(String v) {
        this.numeroBl = (v == null) ? "" : v;
    }

    public LocalDate getDateBl() {
        return dateBl;
    }

    public void setDateBl(LocalDate v) {
        this.dateBl = (v == null) ? LocalDate.now() : v;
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

    // Same formulas as LigneCommande
    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(new BigDecimal(quantiteFacturee)).setScale(3, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTva() {
        return getMontantHt().multiply(tauxTva).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }
}
