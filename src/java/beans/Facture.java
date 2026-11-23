package beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Facture implements Serializable {

    private int idFacture, idClient;
    private String numero = "", statut = "NON_REGLEE", nomClient = "";
    private LocalDate dateFacture = LocalDate.now();
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private BigDecimal montantRegle = BigDecimal.ZERO;
    private List<LigneFacture> lignes = new ArrayList<>();

    public Facture() {
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int v) {
        this.idFacture = v;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int v) {
        this.idClient = v;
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

    public LocalDate getDateFacture() {
        return dateFacture;
    }

    public void setDateFacture(LocalDate v) {
        this.dateFacture = (v == null) ? LocalDate.now() : v;
    }

    public BigDecimal getMontantHt() {
        return montantHt;
    }

    public void setMontantHt(BigDecimal v) {
        this.montantHt = scale(v);
    }

    public BigDecimal getMontantTva() {
        return montantTva;
    }

    public void setMontantTva(BigDecimal v) {
        this.montantTva = scale(v);
    }

    public BigDecimal getMontantTtc() {
        return montantTtc;
    }

    public void setMontantTtc(BigDecimal v) {
        this.montantTtc = scale(v);
    }

    public BigDecimal getMontantRegle() {
        return montantRegle;
    }

    public void setMontantRegle(BigDecimal v) {
        this.montantRegle = scale(v);
    }

    public List<LigneFacture> getLignes() {
        return lignes;
    }

    public BigDecimal getResteAPayer() {
        return montantTtc.subtract(montantRegle);
    }

    public String getStatutLibelle() {
        return statut.replace('_', ' ');
    }

    private BigDecimal scale(BigDecimal v) {
        return (v == null) ? BigDecimal.ZERO.setScale(3) : v.setScale(3, RoundingMode.HALF_UP);
    }
}
