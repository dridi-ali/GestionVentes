package servlets;

import beans.Utilisateur;
import dao.UtilisateurDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.Securite;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UtilisateurDAO dao = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("utilisateur") != null) {
            res.sendRedirect(req.getContextPath() + "/accueil");   // already logged in
            return;
        }
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String email = req.getParameter("email");
        String mdp = req.getParameter("motDePasse");

        if (email == null || mdp == null || email.trim().isEmpty() || mdp.isEmpty()) {
            echec(req, res, "Veuillez saisir l'email et le mot de passe.");
            return;
        }
        try {
            Utilisateur u = dao.authentifier(email.trim(), Securite.hash(mdp));
            if (u == null) {
                echec(req, res, "Email ou mot de passe incorrect.");   // same message in both cases
                return;
            }
            HttpSession ancienne = req.getSession(false);
            if (ancienne != null) ancienne.invalidate();              // new session at each login
            HttpSession session = req.getSession(true);
            session.setAttribute("utilisateur", u);
            session.setMaxInactiveInterval(30 * 60);                  // 30 minutes
            res.sendRedirect(req.getContextPath() + "/accueil");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void echec(HttpServletRequest req, HttpServletResponse res, String message)
            throws ServletException, IOException {
        req.setAttribute("erreur", message);
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, res);
    }
}