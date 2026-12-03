package servlets;

import beans.Client;
import beans.Commande;
import beans.Facture;
import beans.LigneCommande;
import beans.Produit;
import beans.Reglement;
import beans.Utilisateur;
import dao.ClientDAO;
import dao.CommandeDAO;
import dao.ProduitDAO;
import dao.BonLivraisonDAO;
import dao.FactureDAO;
import dao.ReglementDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.Acces;

@WebServlet("/commandes")
public class CommandeServlet extends HttpServlet {

    private static final List<String> STATUTS = Arrays.asList(
            "BROUILLON", "VALIDEE", "PARTIELLEMENT_LIVREE", "LIVREE", "ANNULEE");
    private final CommandeDAO dao = new CommandeDAO();
    private final ClientDAO clientDao = new ClientDAO();
    private final ProduitDAO produitDao = new ProduitDAO();
    private final BonLivraisonDAO bonDao = new BonLivraisonDAO();
    private final FactureDAO factureDao = new FactureDAO();
    private final ReglementDAO reglementDao = new ReglementDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        boolean edition = "nouveau".equals(action) || "modifier".equals(action);
        boolean autorise = edition ? Acces.verifier(req, res, "COMMERCIAL")
                : Acces.verifier(req, res, "COMMERCIAL", "MAGASINIER");
        if (!autorise) {
            return;
        }

        try {
            if ("nouveau".equals(action)) {
                afficherFormulaire(req, res, new Commande());
            } else if ("modifier".equals(action)) {
                Commande c = dao.trouver(Integer.parseInt(req.getParameter("id")));
                if (c == null || !"BROUILLON".equals(c.getStatut())) {
                    redirigerListe(req, res);
                    return;
                }
                afficherFormulaire(req, res, c);
            } else if ("detail".equals(action)) {
                afficherDetail(req, res, Integer.parseInt(req.getParameter("id")), null);
            } else {
                afficherListe(req, res);
            }
        } catch (NumberFormatException e) {
            redirigerListe(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res, "COMMERCIAL")) {
            return;
        }
        req.setCharacterEncoding("UTF-8");
        Utilisateur moi = (Utilisateur) req.getSession().getAttribute("utilisateur");
        try {
            String action = req.getParameter("action");
            if ("enregistrer".equals(action)) {
                enregistrer(req, res, moi);
                return;
            }
            int id = Integer.parseInt(req.getParameter("id"));
            if ("ajouterLigne".equals(action)) {
                ajouterLigne(req, res, id);
            } else if ("supprimerLigne".equals(action)) {
                supprimerLigne(req, res, id);
            } else if ("valider".equals(action)) {
                valider(req, res, id);
            } else if ("annuler".equals(action)) {
                annuler(req, res, id);
            } else {
                redirigerListe(req, res);
            }
        } catch (NumberFormatException e) {
            redirigerListe(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // ---------- header: create / edit ----------
    private void enregistrer(HttpServletRequest req, HttpServletResponse res, Utilisateur moi)
            throws ServletException, IOException, SQLException {
        String idParam = trim(req.getParameter("idCommande"));
        boolean nouveau = idParam.isEmpty();

        Commande c = new Commande();
        if (!nouveau) {
            c.setIdCommande(Integer.parseInt(idParam));
        }
        c.setIdUtilisateur(moi.getIdUtilisateur());

        Client client = null;
        try {
            client = clientDao.trouver(Integer.parseInt(trim(req.getParameter("idClient"))));
        } catch (NumberFormatException e) {
            // no client chosen: handled below
        }
        LocalDate date = parseDate(req.getParameter("dateCommande"));
        if (client != null) {
            c.setIdClient(client.getIdClient());
        }
        if (date != null) {
            c.setDateCommande(date);
        }

        String erreur = null;
        if (client == null || !client.isActif()) {
            erreur = "Choisissez un client actif.";
        } else if (date == null) {
            erreur = "La date de la commande est obligatoire et doit être valide.";
        }
        if (erreur != null) {
            req.setAttribute("erreur", erreur);
            afficherFormulaire(req, res, c);
            return;
        }

        if (nouveau) {
            int id = dao.creer(c);
            res.sendRedirect(req.getContextPath() + "/commandes?action=detail&id=" + id);
        } else {
            if (dao.modifierEntete(c) == 0) {          // not found or no longer a draft
                redirigerListe(req, res);
                return;
            }
            res.sendRedirect(req.getContextPath() + "/commandes?action=detail&id=" + c.getIdCommande());
        }
    }

    // ---------- lines ----------
    private void ajouterLigne(HttpServletRequest req, HttpServletResponse res, int id)
            throws ServletException, IOException, SQLException {
        Commande c = dao.trouver(id);
        if (c == null) {
            redirigerListe(req, res);
            return;
        }
        if (!"BROUILLON".equals(c.getStatut())) {
            afficherDetail(req, res, id, "Cette commande n'est plus modifiable.");
            return;
        }

        int idProduit = 0, quantite = 0;
        BigDecimal prix = null;
        String erreur = null;
        try {
            idProduit = Integer.parseInt(trim(req.getParameter("idProduit")));
            quantite = Integer.parseInt(trim(req.getParameter("quantite")));
            String texte = nombre(req.getParameter("prix"));
            if (!texte.isEmpty()) {
                prix = new BigDecimal(texte);
            }
        } catch (NumberFormatException e) {
            erreur = "Produit, quantité et prix doivent être des valeurs valides.";
        }

        Produit p = null;
        if (erreur == null) {
            p = produitDao.trouver(idProduit);
            if (p == null || !p.isActif()) {
                erreur = "Produit introuvable ou inactif.";
            } else if (quantite <= 0) {
                erreur = "La quantité doit être strictement positive.";
            } else if (quantite > 100000) {
                erreur = "La quantité est trop grande (maximum 100 000).";
            } else {
                if (prix == null) {
                    prix = p.getPrixHt();
                }
                if (prix.signum() < 0) {
                    erreur = "Le prix ne peut pas être négatif.";
                } else if (prix.stripTrailingZeros().scale() > 3) {
                    erreur = "Le prix accepte 3 décimales au maximum.";
                } else if (prix.multiply(new BigDecimal(quantite)).compareTo(new BigDecimal("999999999")) > 0) {
                    erreur = "Le montant de la ligne est trop grand.";
                } else {
                    for (LigneCommande l : c.getLignes()) {
                        if (l.getIdProduit() == idProduit) {
                            erreur = "Ce produit est déjà dans la commande. Supprimez sa ligne pour la refaire.";
                        }
                    }
                }
            }
        }
        if (erreur != null) {
            afficherDetail(req, res, id, erreur);
            return;
        }

        LigneCommande l = new LigneCommande();
        l.setIdCommande(id);
        l.setIdProduit(idProduit);
        l.setQuantite(quantite);
        l.setPrixUnitaireHt(prix);
        l.setTauxTva(p.getTauxTva());                   // VAT rate frozen on the line too
        dao.ajouterLigne(l);
        redirigerDetail(req, res, id);
    }

    private void supprimerLigne(HttpServletRequest req, HttpServletResponse res, int id)
            throws ServletException, IOException, SQLException {
        Commande c = dao.trouver(id);
        if (c == null) {
            redirigerListe(req, res);
            return;
        }
        if (!"BROUILLON".equals(c.getStatut())) {
            afficherDetail(req, res, id, "Cette commande n'est plus modifiable.");
            return;
        }
        dao.supprimerLigne(Integer.parseInt(req.getParameter("idLigne")), id);
        redirigerDetail(req, res, id);
    }

    // ---------- status changes ----------
    private void valider(HttpServletRequest req, HttpServletResponse res, int id)
            throws ServletException, IOException, SQLException {
        Commande c = dao.trouver(id);
        if (c == null) {
            redirigerListe(req, res);
            return;
        }

        String erreur = null;
        if (!"BROUILLON".equals(c.getStatut())) {
            erreur = "Seule une commande en brouillon peut être validée.";
        } else if (!c.isClientActif()) {
            erreur = "Le client de cette commande est désactivé : changez de client.";
        } else if (c.getLignes().isEmpty()) {
            erreur = "Une commande doit contenir au moins une ligne pour être validée.";
        } else {
            for (LigneCommande l : c.getLignes()) {
                if (!l.isProduitActif()) {
                    erreur = "Le produit " + l.getReference() + " est désactivé : supprimez sa ligne.";
                }
            }
        }
        if (erreur == null && dao.changerStatut(id, "BROUILLON", "VALIDEE") == 0) {
            erreur = "La commande a été modifiée entre-temps. Rechargez la page.";
        }
        if (erreur != null) {
            afficherDetail(req, res, id, erreur);
            return;
        }
        redirigerDetail(req, res, id);
    }

    private void annuler(HttpServletRequest req, HttpServletResponse res, int id)
            throws ServletException, IOException, SQLException {
        if (dao.annuler(id) == 0) {
            afficherDetail(req, res, id,
                    "Annulation impossible : la commande a déjà des bons de livraison ou n'est plus annulable.");
            return;
        }
        redirigerDetail(req, res, id);
    }

    // ---------- display ----------
    private void afficherListe(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException, SQLException {
        int idClient = 0;
        try {
            idClient = Integer.parseInt(trim(req.getParameter("client")));
        } catch (NumberFormatException e) {
            // no client filter
        }
        String statut = trim(req.getParameter("statut"));
        if (!STATUTS.contains(statut)) {
            statut = "";
        }
        req.setAttribute("commandes",
                dao.lister(idClient, parseDate(req.getParameter("du")), parseDate(req.getParameter("au")), statut));
        req.setAttribute("clients", clientDao.listerTous());
        req.getRequestDispatcher("/WEB-INF/jsp/commandes.jsp").forward(req, res);
    }

    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse res, Commande c)
            throws ServletException, IOException, SQLException {
        req.setAttribute("commande", c);
        req.setAttribute("clients", clientDao.lister(""));       // active clients only
        req.getRequestDispatcher("/WEB-INF/jsp/commandeForm.jsp").forward(req, res);
    }

    private void afficherDetail(HttpServletRequest req, HttpServletResponse res, int id, String erreur)
            throws ServletException, IOException, SQLException {
        Commande c = dao.trouver(id);
        if (c == null) {
            redirigerListe(req, res);
            return;
        }
        if ("BROUILLON".equals(c.getStatut())) {
            List<Produit> actifs = new ArrayList<>();
            for (Produit p : produitDao.lister("")) {
                if (p.isActif()) {
                    actifs.add(p);
                }
            }
            req.setAttribute("produits", actifs);
            req.setAttribute("reglements", reglementDao.listerParCommande(id));
            req.setAttribute("resteAFacturer", dao.resteAFacturerTtc(id));
        }
        req.setAttribute("commande", c);
        if (erreur != null) {
            req.setAttribute("erreur", erreur);
        }
        List<Facture> factures = factureDao.listerParCommande(id);
        List<Reglement> reglements = reglementDao.listerParCommande(id);
        req.setAttribute("bons", bonDao.listerParCommande(id));
        req.setAttribute("factures", factures);
        req.setAttribute("reglements", reglements);
        req.setAttribute("resteAFacturer", dao.resteAFacturerTtc(id));

        // Follow-up: TTC of the non-cancelled invoices of this order minus the payments received
        BigDecimal ttcFacture = BigDecimal.ZERO;
        for (Facture f : factures) {
            if (!"ANNULEE".equals(f.getStatut())) {
                ttcFacture = ttcFacture.add(f.getMontantTtc());
            }
        }
        BigDecimal regle = BigDecimal.ZERO;
        for (Reglement r : reglements) {
            regle = regle.add(r.getMontant());
        }
        req.setAttribute("resteAPayer", ttcFacture.subtract(regle));
        req.getRequestDispatcher("/WEB-INF/jsp/commandeDetail.jsp").forward(req, res);
    }

    private void redirigerListe(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/commandes");
    }

    private void redirigerDetail(HttpServletRequest req, HttpServletResponse res, int id) throws IOException {
        res.sendRedirect(req.getContextPath() + "/commandes?action=detail&id=" + id);
    }

    // ---------- helpers ----------
    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    // trims and accepts a comma as decimal separator
    private String nombre(String s) {
        return trim(s).replace(',', '.');
    }

    private LocalDate parseDate(String s) {
        try {
            return trim(s).isEmpty() ? null : LocalDate.parse(trim(s));
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
