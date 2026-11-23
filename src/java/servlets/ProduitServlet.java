package servlets;

import beans.Produit;
import dao.ProduitDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.Acces;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {
    private final ProduitDAO dao = new ProduitDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        boolean edition = "nouveau".equals(action) || "modifier".equals(action);

        // Form pages: MAGASINIER only. List: COMMERCIAL or MAGASINIER. (ADMIN always passes.)
        boolean autorise = edition ? Acces.verifier(req, res, "MAGASINIER")
                                   : Acces.verifier(req, res, "COMMERCIAL", "MAGASINIER");
        if (!autorise) return;

        try {
            if ("nouveau".equals(action)) {
                forward(req, res, "/WEB-INF/jsp/produitForm.jsp");
            } else if ("modifier".equals(action)) {
                Produit p = dao.trouver(Integer.parseInt(req.getParameter("id")));
                if (p == null) {
                    res.sendRedirect(req.getContextPath() + "/produits");
                    return;
                }
                req.setAttribute("produit", p);
                forward(req, res, "/WEB-INF/jsp/produitForm.jsp");
            } else {
                req.setAttribute("produits", dao.lister(req.getParameter("q")));
                forward(req, res, "/WEB-INF/jsp/produits.jsp");
            }
        } catch (NumberFormatException e) {            // missing or invalid id in the URL
            res.sendRedirect(req.getContextPath() + "/produits");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!Acces.verifier(req, res, "MAGASINIER")) return;
        req.setCharacterEncoding("UTF-8");
        try {
            Produit p = new Produit();
            p.setReference(trim(req.getParameter("reference")));
            p.setDesignation(trim(req.getParameter("designation")));
            p.setActif(req.getParameter("actif") != null);     // an unchecked box sends nothing
            String id = req.getParameter("idProduit");
            if (id != null && !id.isEmpty()) {
                p.setIdProduit(Integer.parseInt(id));
            }

            String erreur = lireNombres(req, p);
            if (erreur == null) {
                erreur = valider(p);
            }
            if (erreur != null) {
                req.setAttribute("erreur", erreur);
                req.setAttribute("produit", p);               // keeps what the user typed
                forward(req, res, "/WEB-INF/jsp/produitForm.jsp");
                return;
            }

            if (p.getIdProduit() == 0) {
                dao.ajouter(p);
            } else {
                dao.modifier(p);
            }
            res.sendRedirect(req.getContextPath() + "/produits");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // Converts the three numeric fields. Returns an error message, or null if all are valid numbers.
    private String lireNombres(HttpServletRequest req, Produit p) {
        try {
            p.setPrixHt(new BigDecimal(nombre(req.getParameter("prixHt"))));
            p.setTauxTva(new BigDecimal(nombre(req.getParameter("tauxTva"))));
            p.setQuantiteStock(Integer.parseInt(trim(req.getParameter("quantiteStock"))));
            return null;
        } catch (NumberFormatException e) {
            return "Prix, TVA et stock doivent être des nombres valides (stock : nombre entier).";
        }
    }

    // Business rules. Returns an error message, or null if everything is valid.
    private String valider(Produit p) throws SQLException {
        if (p.getReference().isEmpty()) return "La référence est obligatoire.";
        if (p.getReference().length() > 30) return "La référence ne doit pas dépasser 30 caractères.";
        if (p.getDesignation().isEmpty()) return "La désignation est obligatoire.";
        if (p.getDesignation().length() > 100) return "La désignation ne doit pas dépasser 100 caractères.";

        if (p.getPrixHt().signum() < 0) return "Le prix HT ne peut pas être négatif.";
        if (p.getPrixHt().stripTrailingZeros().scale() > 3) return "Le prix HT accepte 3 décimales au maximum.";
        if (p.getPrixHt().compareTo(new BigDecimal("999999999")) > 0) return "Le prix HT est trop grand.";

        if (p.getTauxTva().signum() < 0 || p.getTauxTva().compareTo(new BigDecimal("100")) > 0)
            return "Le taux de TVA doit être compris entre 0 et 100.";
        if (p.getTauxTva().stripTrailingZeros().scale() > 2) return "Le taux de TVA accepte 2 décimales au maximum.";

        if (p.getQuantiteStock() < 0) return "Le stock ne peut pas être négatif.";

        if (dao.referenceExiste(p.getReference(), p.getIdProduit()))
            return "Cette référence existe déjà.";
        return null;
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    // Trims and accepts a comma as the decimal separator
    private String nombre(String s) {
        return trim(s).replace(',', '.');
    }

    private void forward(HttpServletRequest req, HttpServletResponse res, String page)
            throws ServletException, IOException {
        RequestDispatcher rd = getServletContext().getRequestDispatcher(page);
        rd.forward(req, res);
    }
}