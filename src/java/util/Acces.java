package util;

import beans.Utilisateur;
import dao.UtilisateurDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class Acces {

    private static final UtilisateurDAO DAO = new UtilisateurDAO();

    // Returns true if the request may continue.
    // Not logged in, deleted or deactivated account -> redirect to /login.
    // Wrong role -> 403 page. No roles given -> any logged-in user is accepted.
    public static boolean verifier(HttpServletRequest req, HttpServletResponse res, String... roles)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Utilisateur u = (session == null) ? null : (Utilisateur) session.getAttribute("utilisateur");

        if (u == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }

        // Re-check the account in the database: a deactivation or a role change applies immediately
        try {
            Utilisateur frais = DAO.trouver(u.getIdUtilisateur());
            if (frais == null || !frais.isActif()) {
                session.invalidate();
                res.sendRedirect(req.getContextPath() + "/login");
                return false;
            }
            session.setAttribute("utilisateur", frais);
            u = frais;
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        if (roles.length == 0 || u.aAcces(roles)) {
            return true;
        }
        res.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.getRequestDispatcher("/WEB-INF/jsp/acces-refuse.jsp").forward(req, res);
        return false;
    }
}
