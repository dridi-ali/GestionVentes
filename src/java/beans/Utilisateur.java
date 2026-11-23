package beans;

import java.io.Serializable;

public class Utilisateur implements Serializable {
    private int idUtilisateur;
    private String nom = "", prenom = "", email = "", role = "";
    private boolean actif = true;

    public Utilisateur() { }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int v) { this.idUtilisateur = v; }
    public String getNom() { return nom; }
    public void setNom(String v) { this.nom = (v == null) ? "" : v; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String v) { this.prenom = (v == null) ? "" : v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = (v == null) ? "" : v; }
    public String getRole() { return role; }
    public void setRole(String v) { this.role = (v == null) ? "" : v; }
    public boolean isActif() { return actif; }
    public void setActif(boolean v) { this.actif = v; }

    // true if this user's role is in the list (ADMIN always passes)
    public boolean aAcces(String... rolesAutorises) {
        if ("ADMIN".equals(role)) return true;
        for (String r : rolesAutorises) {
            if (r.equals(role)) return true;
        }
        return false;
    }
}