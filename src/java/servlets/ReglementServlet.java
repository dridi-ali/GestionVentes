package servlets;

import beans.Facture;
import beans.Reglement;
import dao.FactureDAO;
import dao.ReglementDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.Acces;
import util.RegleMetierException;

@WebServlet("/reglements")
public class ReglementServlet extends HttpServlet {

    private final ReglementDAO dao = new ReglementDAO();
    private final FactureDAO factureDao = new FactureDAO();

    // List of all payments
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res, "COMPTABLE", "COMMERCIAL")) {
            return;
        }
        try {
            List<Reglement> reglements = dao.lister();
            BigDecimal total = BigDecimal.ZERO;
            for (Reglement r : reglements) {
                total = total.add(r.getMontant());
            }
            req.setAttribute("reglements", reglements);
            req.setAttribute("totalReglements", total);
            req.getRequestDispatcher("/WEB-INF/jsp/reglements.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // Record a payment (the form is on the invoice detail page)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res, "COMPTABLE")) {
            return;
        }
        req.setCharacterEncoding("UTF-8");
        try {
            int idFacture = entier(req.getParameter("idFacture"));
            if (idFacture <= 0) {
                res.sendRedirect(req.getContextPath() + "/factures");
                return;
            }

            String dateTxt = trim(req.getParameter("dateReglement"));
            String montantTxt = trim(req.getParameter("montant")).replace(',', '.');
            String mode = trim(req.getParameter("mode"));
            String reference = trim(req.getParameter("reference"));

            Map<String, String> saisies = new HashMap<>();      // to refill the form after an error
            saisies.put("date", dateTxt);
            saisies.put("montant", montantTxt);
            saisies.put("mode", mode);
            saisies.put("reference", reference);

            String erreur = null;
            LocalDate date = null;
            BigDecimal montant = null;
            try {
                date = LocalDate.parse(dateTxt);
            } catch (DateTimeParseException e) {
                erreur = "La date du règlement est obligatoire et doit être valide.";
            }
            try {
                montant = new BigDecimal(montantTxt);
            } catch (NumberFormatException e) {
                if (erreur == null) {
                    erreur = "Le montant doit être un nombre valide.";
                }
            }
            if (erreur == null && !Reglement.MODES.contains(mode)) {
                erreur = "Mode de règlement invalide.";
            }
            if (erreur == null && reference.length() > 50) {
                erreur = "La référence ne doit pas dépasser 50 caractères.";
            }

            if (erreur == null) {
                try {
                    dao.creer(idFacture, date, montant, mode, reference);
                    res.sendRedirect(req.getContextPath() + "/factures?action=detail&id=" + idFacture);
                    return;
                } catch (RegleMetierException e) {
                    erreur = e.getMessage();
                }
            }

            // Error: show the invoice page again with the message and the typed values
            Facture f = factureDao.trouver(idFacture);
            if (f == null) {
                res.sendRedirect(req.getContextPath() + "/factures");
                return;
            }
            req.setAttribute("facture", f);
            req.setAttribute("reglements", dao.listerParFacture(idFacture));
            req.setAttribute("erreur", erreur);
            req.setAttribute("saisies", saisies);
            req.getRequestDispatcher("/WEB-INF/jsp/factureDetail.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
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
