package servlets;

import beans.Utilisateur;
import dao.StatistiquesDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.Acces;

@WebServlet("/accueil")
public class AccueilServlet extends HttpServlet {

    private final StatistiquesDAO stats = new StatistiquesDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res)) {
            return;   // any logged-in user
        }
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");
        try {
            if (u.aAcces("COMMERCIAL", "COMPTABLE")) {
                req.setAttribute("indicateurs", stats.calculer());
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/accueil.jsp").forward(req, res);
    }
}
