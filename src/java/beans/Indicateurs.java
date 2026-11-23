package beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Indicateurs implements Serializable {

    private int nbCommandes, nbCommandesALivrer, nbFacturesImpayees, nbReglements;
    private BigDecimal ventesTtc = BigDecimal.ZERO.setScale(3);
    private BigDecimal resteAPayer = BigDecimal.ZERO.setScale(3);
    private BigDecimal totalReglements = BigDecimal.ZERO.setScale(3);

    public Indicateurs() {
    }

    public int getNbCommandes() {
        return nbCommandes;
    }

    public void setNbCommandes(int v) {
        this.nbCommandes = v;
    }

    public int getNbCommandesALivrer() {
        return nbCommandesALivrer;
    }

    public void setNbCommandesALivrer(int v) {
        this.nbCommandesALivrer = v;
    }

    public int getNbFacturesImpayees() {
        return nbFacturesImpayees;
    }

    public void setNbFacturesImpayees(int v) {
        this.nbFacturesImpayees = v;
    }

    public int getNbReglements() {
        return nbReglements;
    }

    public void setNbReglements(int v) {
        this.nbReglements = v;
    }

    public BigDecimal getVentesTtc() {
        return ventesTtc;
    }

    public void setVentesTtc(BigDecimal v) {
        this.ventesTtc = scale(v);
    }

    public BigDecimal getResteAPayer() {
        return resteAPayer;
    }

    public void setResteAPayer(BigDecimal v) {
        this.resteAPayer = scale(v);
    }

    public BigDecimal getTotalReglements() {
        return totalReglements;
    }

    public void setTotalReglements(BigDecimal v) {
        this.totalReglements = scale(v);
    }

    private BigDecimal scale(BigDecimal v) {
        return (v == null) ? BigDecimal.ZERO.setScale(3) : v.setScale(3, RoundingMode.HALF_UP);
    }
}
