<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.*, util.Securite" %>
<jsp:useBean id="commande" class="beans.Commande" scope="request" />
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    boolean peutModifier = u.aAcces("COMMERCIAL");
    boolean brouillon = "BROUILLON".equals(commande.getStatut());
    boolean valide = "VALIDEE".equals(commande.getStatut());
    boolean partielle = "PARTIELLEMENT_LIVREE".equals(commande.getStatut());
    boolean editable = peutModifier && brouillon;
    boolean livraison = !brouillon;                       // show delivered / remaining columns
    List<Produit> produits = (List<Produit>) request.getAttribute("produits");
    List<BonLivraison> bons = (List<BonLivraison>) request.getAttribute("bons");
%>
<html>
    <head>
        <title>Commande <%= Securite.echapper(commande.getNumero())%></title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <h2>Commande <%= Securite.echapper(commande.getNumero())%></h2>
        <a href="accueil">Accueil</a> | <a href="commandes">Liste des commandes</a>

        <% if (request.getAttribute("erreur") != null) {%>
        <p style="color:red"><%= Securite.echapper((String) request.getAttribute("erreur"))%></p>
        <% }%>

        <p>
            <b>Client :</b> <%= Securite.echapper(commande.getNomClient())%><br>
            <b>Date :</b> <%= commande.getDateCommande()%><br>
            <b>Statut :</b> <%= commande.getStatutLibelle()%>
            <% if (editable) {%> | <a href="commandes?action=modifier&id=<%= commande.getIdCommande()%>">Modifier l'en-tête</a><% } %>
            <% if (u.aAcces("MAGASINIER") && (valide || partielle)) {%>
            | <a href="bons?action=nouveau&commande=<%= commande.getIdCommande()%>">Créer un bon de livraison</a>
            <% } %>
        </p>

        <table>
            <tr><th>Référence</th><th>Désignation</th><th>Quantité</th>
                <% if (livraison) { %><th>Livré</th><th>Reste à livrer</th><% } %>
                <th>Prix unitaire HT</th><th>TVA %</th>
                <th>Montant HT</th><th>Montant TTC</th><% if (editable) { %><th>Action</th><% } %></tr>
                    <% for (LigneCommande l : commande.getLignes()) {%>
            <tr>
                <td><%= Securite.echapper(l.getReference())%></td>
                <td><%= Securite.echapper(l.getDesignation())%></td>
                <td><%= l.getQuantite()%></td>
                <% if (livraison) {%>
                <td><%= l.getQuantiteLivree()%></td>
                <td><%= l.getResteALivrer()%></td>
                <% }%>
                <td><%= l.getPrixUnitaireHt().toPlainString()%></td>
                <td><%= l.getTauxTva().toPlainString()%></td>
                <td><%= l.getMontantHt().toPlainString()%></td>
                <td><%= l.getMontantTtc().toPlainString()%></td>
                <% if (editable) {%>
                <td>
                    <form method="POST" action="commandes" style="display:inline">
                        <input type="hidden" name="action" value="supprimerLigne">
                        <input type="hidden" name="id" value="<%= commande.getIdCommande()%>">
                        <input type="hidden" name="idLigne" value="<%= l.getIdLigne()%>">
                        <input type="submit" value="Supprimer" class="lien-bouton">
                    </form>
                </td>
                <% } %>
            </tr>
            <% }%>
        </table>

        <p>
            <b>Total HT :</b> <%= commande.getTotalHt().toPlainString()%><br>
            <b>TVA :</b> <%= commande.getTotalTva().toPlainString()%><br>
            <b>Total TTC :</b> <%= commande.getTotalTtc().toPlainString()%>
        </p>

        <% if (bons != null && !bons.isEmpty()) { %>
        <h3>Bons de livraison</h3>
        <table>
            <tr><th>Numéro</th><th>Date</th><th>Quantité livrée</th></tr>
                    <% for (BonLivraison b : bons) {%>
            <tr>
                <td><a href="bons?action=detail&id=<%= b.getIdBl()%>"><%= Securite.echapper(b.getNumero())%></a></td>
                <td><%= b.getDateBl()%></td>
                <td><%= b.getTotalQuantite()%></td>
            </tr>
            <% } %>
        </table>
        <% } %>
        <%
            List<Facture> factures = (List<Facture>) request.getAttribute("factures");
            if (u.aAcces("COMMERCIAL", "COMPTABLE") && factures != null && !factures.isEmpty()) {
        %>
        <h3>Factures</h3>
        <table>
            <tr><th>Numéro</th><th>Date</th><th>Total TTC</th><th>Statut</th></tr>
                    <% for (Facture f : factures) {%>
            <tr>
                <td><a href="factures?action=detail&id=<%= f.getIdFacture()%>"><%= Securite.echapper(f.getNumero())%></a></td>
                <td><%= f.getDateFacture()%></td>
                <td><%= f.getMontantTtc().toPlainString()%></td>
                <td><%= f.getStatutLibelle()%></td>
            </tr>
            <% } %>
        </table>
        <% } %>
        <%
            List<Reglement> reglements = (List<Reglement>) request.getAttribute("reglements");
            if (u.aAcces("COMMERCIAL", "COMPTABLE") && reglements != null && !reglements.isEmpty()) {
        %>
        <h3>Règlements</h3>
        <p>Règlements des factures ci-dessus (une facture peut aussi couvrir d'autres commandes du même client).</p>
        <table>
            <tr><th>Date</th><th>Facture</th><th>Mode</th><th>Référence</th><th>Montant</th></tr>
                    <% for (Reglement r : reglements) {%>
            <tr>
                <td><%= r.getDateReglement()%></td>
                <td><a href="factures?action=detail&id=<%= r.getIdFacture()%>"><%= Securite.echapper(r.getNumeroFacture())%></a></td>
                <td><%= Securite.echapper(r.getModeLibelle())%></td>
                <td><%= Securite.echapper(r.getReference())%></td>
                <td><%= r.getMontant().toPlainString()%></td>
            </tr>
            <% } %>
        </table>
        <% } %>
        <%
            if (!brouillon && !"ANNULEE".equals(commande.getStatut())) {
                int resteLivrer = 0;
                for (LigneCommande lc : commande.getLignes())
                    resteLivrer += lc.getResteALivrer();
        %>
        <h3>Suivi de la commande</h3>
        <table>
            <tr><th>Reste à livrer (quantités)</th><td><%= resteLivrer%></td></tr>
                    <%
                        if (u.aAcces("COMMERCIAL", "COMPTABLE")) {
                            java.math.BigDecimal ttcFacture = java.math.BigDecimal.ZERO;
                            java.math.BigDecimal regle = java.math.BigDecimal.ZERO;
                            List<Facture> suiviF = (List<Facture>) request.getAttribute("factures");
                            List<Reglement> suiviR = (List<Reglement>) request.getAttribute("reglements");
                            if (suiviF != null) {
                                for (Facture sf : suiviF) {
                                    if (!"ANNULEE".equals(sf.getStatut())) {
                                        ttcFacture = ttcFacture.add(sf.getMontantTtc());
                                    }
                                }
                            }
                            if (suiviR != null) {
                                for (Reglement sr : suiviR) {
                                    regle = regle.add(sr.getMontant());
                                }
                            }
                            java.math.BigDecimal raf = (java.math.BigDecimal) request.getAttribute("resteAFacturer");
                    %>
            <tr><th>Reste à facturer (livré, non facturé, TTC)</th><td><%= raf.toPlainString()%></td></tr>
            <tr><th>Reste à payer (factures de la commande)</th><td><%= ttcFacture.subtract(regle).toPlainString()%></td></tr>
                    <%  } %>
        </table>
        <p><small>Le reste à payer couvre les factures qui contiennent des lignes de cette commande.
                Une facture peut aussi couvrir d'autres commandes du même client.</small></p>
                <% } %>
                <% if (editable) {%>
        <h3>Ajouter une ligne</h3>
        <form method="POST" action="commandes">
            <input type="hidden" name="action" value="ajouterLigne">
            <input type="hidden" name="id" value="<%= commande.getIdCommande()%>">
            Produit :
            <select name="idProduit" required>
                <option value="">-- choisir --</option>
                <% for (Produit p : produits) {%>
                <option value="<%= p.getIdProduit()%>">
                    <%= Securite.echapper(p.getReference() + " - " + p.getDesignation()
                            + " (" + p.getPrixHt().toPlainString() + " HT, stock " + p.getQuantiteStock() + ")")%></option>
                    <% } %>
            </select>
            Quantité : <input type="number" name="quantite" min="1" step="1" required>
            Prix HT (vide = prix du produit) : <input type="number" name="prix" min="0" step="0.001">
            <input type="submit" value="Ajouter">
        </form>
        <% } %>

        <% if (peutModifier && (brouillon || valide)) { %>
        <div>
            <% if (brouillon) {%>
            <form method="POST" action="commandes" style="display:inline">
                <input type="hidden" name="action" value="valider">
                <input type="hidden" name="id" value="<%= commande.getIdCommande()%>">
                <input type="submit" value="Valider la commande">
            </form>
            <% }%>
            <form method="POST" action="commandes" style="display:inline"
                  onsubmit="return confirm('Annuler cette commande ?');">
                <input type="hidden" name="action" value="annuler">
                <input type="hidden" name="id" value="<%= commande.getIdCommande()%>">
                <input type="submit" value="Annuler la commande">
            </form>
        </div>
        <% }%>
    </body>
</html>