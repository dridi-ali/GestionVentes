package servlets;

import beans.Client;
import dao.ClientDAO;
import dao.CommandeDAO;
import dao.FactureDAO;
import util.Acces;
import java.io.IOException;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/clients")
public class ClientServlet extends HttpServlet {

    private final ClientDAO dao = new ClientDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res, "COMMERCIAL")) {
            return;
        }
        try {
            String action = req.getParameter("action");
            if ("nouveau".equals(action)) {
                forward(req, res, "/WEB-INF/jsp/clientForm.jsp");
            } else if ("modifier".equals(action)) {
                req.setAttribute("client", dao.trouver(Integer.parseInt(req.getParameter("id"))));
                forward(req, res, "/WEB-INF/jsp/clientForm.jsp");
            } else if ("historique".equals(action)) {
                int id;
                try {
                    id = Integer.parseInt(req.getParameter("id"));
                } catch (NumberFormatException e) {
                    res.sendRedirect(req.getContextPath() + "/clients");
                    return;
                }
                Client c = dao.trouver(id);
                if (c == null) {
                    res.sendRedirect(req.getContextPath() + "/clients");
                    return;
                }
                req.setAttribute("client", c);
                req.setAttribute("commandes", new CommandeDAO().lister(id, null, null, ""));
                req.setAttribute("factures", new FactureDAO().lister("", id, ""));
                forward(req, res, "/WEB-INF/jsp/clientHistorique.jsp");
            } else {
                req.setAttribute("clients", dao.lister(req.getParameter("q")));
                forward(req, res, "/WEB-INF/jsp/clients.jsp");
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!Acces.verifier(req, res, "COMMERCIAL")) {
            return;
        }
        try {
            if ("desactiver".equals(req.getParameter("action"))) {
                dao.desactiver(Integer.parseInt(req.getParameter("id")));
                res.sendRedirect(req.getContextPath() + "/clients");
                return;
            }
            Client c = new Client();
            c.setRaisonSociale(trim(req.getParameter("raisonSociale")));
            c.setAdresse(trim(req.getParameter("adresse")));
            c.setTelephone(trim(req.getParameter("telephone")));
            c.setEmail(trim(req.getParameter("email")));
            c.setIdentifiantFiscal(trim(req.getParameter("identifiantFiscal")));

            String id = req.getParameter("idClient");
            if (id != null && !id.isEmpty()) {
                c.setIdClient(Integer.parseInt(id));
            }

            // Validation
            String erreur = null;
            if (c.getRaisonSociale().isEmpty()) {
                erreur = "La raison sociale est obligatoire.";
            } else if (c.getTelephone().isEmpty() && c.getEmail().isEmpty()) {
                erreur = "Indiquez au moins un téléphone ou un email.";
            } else if (!c.getTelephone().isEmpty() && !c.getTelephone().matches("[0-9+ ]{8,15}")) {
                erreur = "Téléphone invalide : 8 à 15 chiffres, sans lettres.";
            } else if (!c.getEmail().isEmpty() && !c.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                erreur = "Adresse email invalide.";
            }

            if (erreur != null) {
                req.setAttribute("erreur", erreur);
                req.setAttribute("client", c);   // keeps what the user typed in the form
                forward(req, res, "/WEB-INF/jsp/clientForm.jsp");
                return;
            }

            if (c.getIdClient() == 0) {
                dao.ajouter(c);
            } else {
                dao.modifier(c);
            }
            res.sendRedirect(req.getContextPath() + "/clients");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private void forward(HttpServletRequest req, HttpServletResponse res, String page)
            throws ServletException, IOException {
        RequestDispatcher rd = getServletContext().getRequestDispatcher(page);
        rd.forward(req, res);
    }
}
