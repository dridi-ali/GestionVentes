package servlets;

import beans.Utilisateur;
import dao.UtilisateurDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.Acces;
import util.Securite;

@WebServlet("/utilisateurs")
public class UtilisateurServlet extends HttpServlet {

    private static final List<String> ROLES
            = Arrays.asList("ADMIN", "COMMERCIAL", "MAGASINIER", "COMPTABLE");
    private final UtilisateurDAO dao = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res, "ADMIN")) {
            return;
        }
        try {
            String action = req.getParameter("action");
            if ("nouveau".equals(action)) {
                forward(req, res, "/WEB-INF/jsp/utilisateurForm.jsp");
            } else if ("modifier".equals(action)) {
                Utilisateur c = dao.trouver(Integer.parseInt(req.getParameter("id")));
                if (c == null) {
                    res.sendRedirect(req.getContextPath() + "/utilisateurs");
                    return;
                }
                req.setAttribute("compte", c);
                forward(req, res, "/WEB-INF/jsp/utilisateurForm.jsp");
            } else {
                afficherListe(req, res, null);
            }
        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/utilisateurs");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res, "ADMIN")) {
            return;
        }
        req.setCharacterEncoding("UTF-8");
        Utilisateur moi = (Utilisateur) req.getSession().getAttribute("utilisateur");
        try {
            String action = req.getParameter("action");

            // Activate / deactivate from the list
            if ("desactiver".equals(action) || "activer".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                if ("desactiver".equals(action) && id == moi.getIdUtilisateur()) {
                    afficherListe(req, res, "Vous ne pouvez pas désactiver votre propre compte.");
                    return;
                }
                dao.changerActif(id, "activer".equals(action));
                res.sendRedirect(req.getContextPath() + "/utilisateurs");
                return;
            }

            // Create / edit
            Utilisateur c = new Utilisateur();
            c.setNom(trim(req.getParameter("nom")));
            c.setPrenom(trim(req.getParameter("prenom")));
            c.setEmail(trim(req.getParameter("email")));
            c.setRole(trim(req.getParameter("role")));
            String id = req.getParameter("idUtilisateur");
            if (id != null && !id.isEmpty()) {
                c.setIdUtilisateur(Integer.parseInt(id));
            }
            String mdp = req.getParameter("motDePasse") == null ? "" : req.getParameter("motDePasse");

            String erreur = valider(c, mdp, moi);
            if (erreur != null) {
                req.setAttribute("erreur", erreur);
                req.setAttribute("compte", c);              // keeps what the user typed (not the password)
                forward(req, res, "/WEB-INF/jsp/utilisateurForm.jsp");
                return;
            }

            if (c.getIdUtilisateur() == 0) {
                dao.ajouter(c, Securite.hash(mdp));
            } else {
                dao.modifier(c, mdp.isEmpty() ? null : Securite.hash(mdp));
            }
            res.sendRedirect(req.getContextPath() + "/utilisateurs");
        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/utilisateurs");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // Returns an error message, or null if everything is valid
    private String valider(Utilisateur c, String mdp, Utilisateur moi) throws SQLException {
        boolean nouveau = c.getIdUtilisateur() == 0;

        if (c.getNom().isEmpty()) {
            return "Le nom est obligatoire.";
        }
        if (c.getNom().length() > 50) {
            return "Le nom ne doit pas dépasser 50 caractères.";
        }
        if (c.getPrenom().length() > 50) {
            return "Le prénom ne doit pas dépasser 50 caractères.";
        }

        if (c.getEmail().isEmpty()) {
            return "L'email est obligatoire.";
        }
        if (c.getEmail().length() > 100) {
            return "L'email ne doit pas dépasser 100 caractères.";
        }
        if (!c.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return "Adresse email invalide.";
        }

        if (!ROLES.contains(c.getRole())) {
            return "Rôle invalide.";
        }

        if (nouveau && mdp.isEmpty()) {
            return "Le mot de passe est obligatoire pour un nouveau compte.";
        }
        if (!mdp.isEmpty() && mdp.length() < 6) {
            return "Le mot de passe doit contenir au moins 6 caractères.";
        }

        if (!nouveau) {
            Utilisateur existant = dao.trouver(c.getIdUtilisateur());
            if (existant == null) {
                return "Compte introuvable.";
            }
            if (c.getIdUtilisateur() == moi.getIdUtilisateur() && !c.getRole().equals(moi.getRole())) {
                return "Vous ne pouvez pas modifier votre propre rôle.";
            }
        }

        if (dao.emailExiste(c.getEmail(), c.getIdUtilisateur())) {
            return "Cet email est déjà utilisé.";
        }
        return null;
    }

    private void afficherListe(HttpServletRequest req, HttpServletResponse res, String erreur)
            throws ServletException, IOException, SQLException {
        req.setAttribute("comptes", dao.lister());
        if (erreur != null) {
            req.setAttribute("erreur", erreur);
        }
        forward(req, res, "/WEB-INF/jsp/utilisateurs.jsp");
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private void forward(HttpServletRequest req, HttpServletResponse res, String page)
            throws ServletException, IOException {
        req.getRequestDispatcher(page).forward(req, res);
    }
}
