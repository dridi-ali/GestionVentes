package servlets;

import beans.Client;
import beans.Facture;
import beans.LigneFacture;
import dao.ClientDAO;
import dao.FactureDAO;
import dao.ReglementDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.Acces;
import util.RegleMetierException;

@WebServlet("/factures")
public class FactureServlet extends HttpServlet {

    private static final List<String> STATUTS
            = Arrays.asList("NON_REGLEE", "PARTIELLEMENT_REGLEE", "REGLEE", "ANNULEE");
    private final FactureDAO dao = new FactureDAO();
    private final ClientDAO clientDao = new ClientDAO();
    private final ReglementDAO reglementDao = new ReglementDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        boolean creation = "nouveau".equals(action);
        boolean autorise = creation ? Acces.verifier(req, res, "COMPTABLE")
                : Acces.verifier(req, res, "COMPTABLE", "COMMERCIAL");
        if (!autorise) {
            return;
        }

        try {
            if (creation) {
                afficherFormulaire(req, res, entier(req.getParameter("client")), null, null, null);
            } else if ("detail".equals(action)) {
                afficherDetail(req, res, entier(req.getParameter("id")), null);
            } else {
                String statut = trim(req.getParameter("statut"));
                if (!STATUTS.contains(statut)) {
                    statut = "";
                }
                req.setAttribute("factures",
                        dao.lister(trim(req.getParameter("q")), entier(req.getParameter("client")), statut));
                req.setAttribute("clients", clientDao.listerTous());
                req.getRequestDispatcher("/WEB-INF/jsp/factures.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res, "COMPTABLE")) {
            return;
        }
        req.setCharacterEncoding("UTF-8");
        try {
            String action = req.getParameter("action");
            if ("creer".equals(action)) {
                creer(req, res);
            } else if ("annuler".equals(action)) {
                int id = entier(req.getParameter("id"));
                if (dao.annuler(id) == 0) {
                    afficherDetail(req, res, id,
                            "Annulation impossible : la facture a des règlements ou n'est plus annulable.");
                    return;
                }
                res.sendRedirect(req.getContextPath() + "/factures?action=detail&id=" + id);
            } else {
                res.sendRedirect(req.getContextPath() + "/factures");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void creer(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException, SQLException {
        int idClient = entier(req.getParameter("idClient"));
        String dateTxt = trim(req.getParameter("dateFacture"));

        Set<Integer> selection = new LinkedHashSet<>();
        String[] coches = req.getParameterValues("bl");
        if (coches != null) {
            for (String s : coches) {
                int id = entier(s);
                if (id > 0) {
                    selection.add(id);
                }
            }
        }

        String erreur = null;
        LocalDate date = null;
        try {
            date = LocalDate.parse(dateTxt);
        } catch (DateTimeParseException e) {
            erreur = "La date de la facture est obligatoire et doit être valide.";
        }

        if (erreur == null) {
            try {
                int id = dao.creer(idClient, date, selection);
                res.sendRedirect(req.getContextPath() + "/factures?action=detail&id=" + id);
                return;
            } catch (RegleMetierException e) {
                erreur = e.getMessage();
            }
        }
        afficherFormulaire(req, res, idClient, erreur, selection, dateTxt);
    }

    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse res, int idClient,
            String erreur, Set<Integer> selection, String dateSaisie)
            throws ServletException, IOException, SQLException {
        Client client = idClient > 0 ? clientDao.trouver(idClient) : null;
        req.setAttribute("clients", dao.clientsAFacturer());
        req.setAttribute("client", client);
        if (client != null) {
            Map<Integer, List<LigneFacture>> groupes = new LinkedHashMap<>();
            Map<Integer, java.math.BigDecimal> totaux = new HashMap<>();   // TTC still to invoice per BL
            for (LigneFacture l : dao.lignesAFacturer(client.getIdClient())) {
                groupes.computeIfAbsent(l.getIdBl(), k -> new ArrayList<>()).add(l);
                totaux.merge(l.getIdBl(), l.getMontantTtc(), java.math.BigDecimal::add);
            }
            req.setAttribute("groupes", groupes);
            req.setAttribute("totaux", totaux);
        }
        if (selection != null) {
            req.setAttribute("selection", selection);
        }
        if (dateSaisie != null) {
            req.setAttribute("dateSaisie", dateSaisie);
        }
        if (erreur != null) {
            req.setAttribute("erreur", erreur);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/factureForm.jsp").forward(req, res);
    }

    private void afficherDetail(HttpServletRequest req, HttpServletResponse res, int id, String erreur)
            throws ServletException, IOException, SQLException {
        Facture f = id > 0 ? dao.trouver(id) : null;
        if (f == null) {
            res.sendRedirect(req.getContextPath() + "/factures");
            return;
        }
        req.setAttribute("facture", f);
        req.setAttribute("reglements", reglementDao.listerParFacture(id));
        if (erreur != null) {
            req.setAttribute("erreur", erreur);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/factureDetail.jsp").forward(req, res);
    }

    private int entier(String s) {
        try {
            return Integer.parseInt(trim(s));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
