package beans;

import java.io.Serializable;

public class Client implements Serializable {
    private int idClient;
    private String raisonSociale = "", adresse = "", telephone = "", email = "", identifiantFiscal = "";
    private boolean actif = true;

    public Client() { }   // needed by jsp:useBean

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String v) { this.raisonSociale = (v == null) ? "" : v; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String v) { this.adresse = (v == null) ? "" : v; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String v) { this.telephone = (v == null) ? "" : v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = (v == null) ? "" : v; }
    public String getIdentifiantFiscal() { return identifiantFiscal; }
    public void setIdentifiantFiscal(String v) { this.identifiantFiscal = (v == null) ? "" : v; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}