package servlets;

import beans.BonLivraison;
import beans.Commande;
import beans.LigneCommande;
import dao.BonLivraisonDAO;
import dao.CommandeDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.Acces;
import util.RegleMetierException;

@WebServlet("/bons")
public class BonLivraisonServlet extends HttpServlet {

    private final BonLivraisonDAO dao = new BonLivraisonDAO();
    private final CommandeDAO commandeDao = new CommandeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        boolean creation = "nouveau".equals(action);
        boolean autorise = creation ? Acces.verifier(req, res, "MAGASINIER")
                : Acces.verifier(req, res, "COMMERCIAL", "MAGASINIER", "COMPTABLE");
        if (!autorise) {
            return;
        }

        try {
            if (creation) {
                afficherFormulaire(req, res, Integer.parseInt(req.getParameter("commande")), null, null);
            } else if ("detail".equals(action)) {
                BonLivraison bl = dao.trouver(Integer.parseInt(req.getParameter("id")));
                if (bl == null) {
                    redirigerListe(req, res);
                    return;
                }
                req.setAttribute("bon", bl);
                req.getRequestDispatcher("/WEB-INF/jsp/bonDetail.jsp").forward(req, res);
            } else {
                req.setAttribute("bons", dao.listerParCommande(0));
                req.getRequestDispatcher("/WEB-INF/jsp/bons.jsp").forward(req, res);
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
        if (!Acces.verifier(req, res, "MAGASINIER")) {
            return;
        }
        req.setCharacterEncoding("UTF-8");
        try {
            int idCommande = Integer.parseInt(req.getParameter("idCommande"));
            Commande c = commandeDao.trouver(idCommande);
            if (c == null) {
                redirigerListe(req, res);
                return;
            }

            String erreur = null;
            Map<String, String> saisies = new HashMap<>();      // what the user typed, to refill the form

            String dateTxt = trim(req.getParameter("dateBl"));
            saisies.put("date", dateTxt);
            LocalDate date = null;
            try {
                date = LocalDate.parse(dateTxt);
            } catch (DateTimeParseException e) {
                erreur = "La date du bon de livraison est obligatoire et doit être valide.";
            }

            // Only the lines of THIS order are read, so a forged parameter cannot touch another order
            Map<Integer, Integer> quantites = new LinkedHashMap<>();
            for (LigneCommande l : c.getLignes()) {
                String txt = trim(req.getParameter("qte_" + l.getIdLigne()));
                saisies.put("qte_" + l.getIdLigne(), txt);
                int q = 0;
                if (!txt.isEmpty()) {
                    try {
                        q = Integer.parseInt(txt);
                    } catch (NumberFormatException e) {
                        if (erreur == null) {
                            erreur = "Les quantités doivent être des nombres entiers.";
                        }
                    }
                }
                quantites.put(l.getIdLigne(), q);
            }

            if (erreur == null) {
                try {
                    int id = dao.creer(idCommande, date, quantites);
                    res.sendRedirect(req.getContextPath() + "/bons?action=detail&id=" + id);
                    return;
                } catch (RegleMetierException e) {
                    erreur = e.getMessage();
                }
            }
            afficherFormulaire(req, res, idCommande, erreur, saisies);
        } catch (NumberFormatException e) {
            redirigerListe(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse res, int idCommande,
            String erreur, Map<String, String> saisies)
            throws ServletException, IOException, SQLException {
        Commande c = commandeDao.trouver(idCommande);
        if (c == null) {
            redirigerListe(req, res);
            return;
        }
        if (!"VALIDEE".equals(c.getStatut()) && !"PARTIELLEMENT_LIVREE".equals(c.getStatut())) {
            // not deliverable (any more): show the order, whose status explains why
            res.sendRedirect(req.getContextPath() + "/commandes?action=detail&id=" + idCommande);
            return;
        }
        req.setAttribute("commande", c);
        if (erreur != null) {
            req.setAttribute("erreur", erreur);
        }
        if (saisies != null) {
            req.setAttribute("saisies", saisies);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/bonForm.jsp").forward(req, res);
    }

    private void redirigerListe(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/bons");
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
