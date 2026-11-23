package beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class Reglement implements Serializable {

    public static final List<String> MODES = Arrays.asList("ESPECES", "VIREMENT", "CHEQUE", "AUTRE");

    private int idReglement, idFacture;
    private String numeroFacture = "", nomClient = "", modeReglement = "", reference = "";
    private LocalDate dateReglement = LocalDate.now();
    private BigDecimal montant = BigDecimal.ZERO.setScale(3);

    public Reglement() {
    }

    public int getIdReglement() {
        return idReglement;
    }

    public void setIdReglement(int v) {
        this.idReglement = v;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int v) {
        this.idFacture = v;
    }

    public String getNumeroFacture() {
        return numeroFacture;
    }

    public void setNumeroFacture(String v) {
        this.numeroFacture = (v == null) ? "" : v;
    }

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String v) {
        this.nomClient = (v == null) ? "" : v;
    }

    public String getModeReglement() {
        return modeReglement;
    }

    public void setModeReglement(String v) {
        this.modeReglement = (v == null) ? "" : v;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String v) {
        this.reference = (v == null) ? "" : v;
    }

    public LocalDate getDateReglement() {
        return dateReglement;
    }

    public void setDateReglement(LocalDate v) {
        this.dateReglement = (v == null) ? LocalDate.now() : v;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal v) {
        this.montant = (v == null) ? BigDecimal.ZERO.setScale(3) : v.setScale(3, RoundingMode.HALF_UP);
    }

    // Readable label of the mode
    public static String libelle(String mode) {
        switch (mode) {
            case "ESPECES":
                return "Espèces";
            case "VIREMENT":
                return "Virement";
            case "CHEQUE":
                return "Chèque";
            case "AUTRE":
                return "Autre";
            default:
                return mode;
        }
    }

    public String getModeLibelle() {
        return libelle(modeReglement);
    }
}
