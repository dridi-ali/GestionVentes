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
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Commande <%= Securite.echapper(commande.getNumero())%></title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="commandes">Liste des commandes</a>
                    <h1>Commande <span class="code"><%= Securite.echapper(commande.getNumero())%></span></h1>
                </div>
                <div class="actions">
                    <% if (editable) {%><a class="btn secondaire" href="commandes?action=modifier&id=<%= commande.getIdCommande()%>">Modifier l'en-tête</a><% } %>
                    <% if (u.aAcces("MAGASINIER") && (valide || partielle)) {%>
                    <a class="btn" href="bons?action=nouveau&commande=<%= commande.getIdCommande()%>">Créer un bon de livraison</a>
                    <% } %>
                </div>
            </div>

            <% if (request.getAttribute("erreur") != null) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% }%>

            <dl class="faits">
                <div><dt>Client</dt><dd><%= Securite.echapper(commande.getNomClient())%></dd></div>
                <div><dt>Date</dt><dd><%= commande.getDateCommande()%></dd></div>
                <div><dt>Statut</dt><dd><span class="statut <%= commande.getStatut().toLowerCase()%>"><%= commande.getStatutLibelle()%></span></dd></div>
            </dl>

            <div class="tableau">
                <table>
                    <tr><th>Référence</th><th>Désignation</th><th class="num">Quantité</th>
                        <% if (livraison) { %><th class="num">Livré</th><th class="num">Reste à livrer</th><% } %>
                        <th class="num">Prix unitaire HT</th><th class="num">TVA %</th>
                        <th class="num">Montant HT</th><th class="num">Montant TTC</th><% if (editable) { %><th>Action</th><% } %></tr>
                            <% for (LigneCommande l : commande.getLignes()) {%>
                    <tr>
                        <td><span class="code"><%= Securite.echapper(l.getReference())%></span></td>
                        <td class="fort"><%= Securite.echapper(l.getDesignation())%></td>
                        <td class="num"><%= l.getQuantite()%></td>
                        <% if (livraison) {%>
                        <td class="num"><%= l.getQuantiteLivree()%></td>
                        <td class="num"><%= l.getResteALivrer()%></td>
                        <% }%>
                        <td class="num"><%= l.getPrixUnitaireHt().toPlainString()%></td>
                        <td class="num"><%= l.getTauxTva().toPlainString()%></td>
                        <td class="num"><%= l.getMontantHt().toPlainString()%></td>
                        <td class="num"><%= l.getMontantTtc().toPlainString()%></td>
                        <% if (editable) {%>
                        <td>
                            <form method="POST" action="commandes" style="display:inline">
                                <input type="hidden" name="action" value="supprimerLigne">
                                <input type="hidden" name="id" value="<%= commande.getIdCommande()%>">
                                <input type="hidden" name="idLigne" value="<%= l.getIdLigne()%>">
                                <input type="submit" value="Supprimer" class="lien-bouton danger">
                            </form>
                        </td>
                        <% } %>
                    </tr>
                    <% }%>
                    <% if (commande.getLignes().isEmpty()) { %>
                    <tr><td colspan="10" class="vide">Aucune ligne pour l'instant.<%= editable ? " Ajoutez un produit ci-dessous." : ""%></td></tr>
                    <% }%>
                </table>
            </div>

            <dl class="totaux">
                <dt>Total HT</dt><dd><%= commande.getTotalHt().toPlainString()%></dd>
                <dt>TVA</dt><dd><%= commande.getTotalTva().toPlainString()%></dd>
                <dt class="total">Total TTC</dt><dd class="total"><%= commande.getTotalTtc().toPlainString()%></dd>
            </dl>

            <% if (editable) {%>
            <div class="panneau">
                <h3>Ajouter une ligne</h3>
                <form method="POST" action="commandes" class="filtres nu">
                    <input type="hidden" name="action" value="ajouterLigne">
                    <input type="hidden" name="id" value="<%= commande.getIdCommande()%>">
                    <label class="champ large"><span>Produit</span>
                        <select name="idProduit" required>
                            <option value="">-- choisir --</option>
                            <% for (Produit p : produits) {%>
                            <option value="<%= p.getIdProduit()%>">
                                <%= Securite.echapper(p.getReference() + " - " + p.getDesignation()
                                        + " (" + p.getPrixHt().toPlainString() + " HT, stock " + p.getQuantiteStock() + ")")%></option>
                                <% } %>
                        </select></label>
                    <label class="champ etroit"><span>Quantité</span> <input type="number" name="quantite" min="1" step="1" required></label>
                    <label class="champ"><span>Prix HT <span class="aide">(vide = prix du produit)</span></span> <input type="number" name="prix" min="0" step="0.001"></label>
                    <div class="boutons"><input type="submit" value="Ajouter"></div>
                </form>
            </div>
            <% } %>

            <% if (peutModifier && (brouillon || valide)) { %>
            <div class="barre-actions">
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
                    <input type="submit" value="Annuler la commande" class="danger">
                </form>
            </div>
            <% }%>

            <% if (bons != null && !bons.isEmpty()) { %>
            <h3>Bons de livraison</h3>
            <div class="tableau">
                <table>
                    <tr><th>Numéro</th><th>Date</th><th class="num">Quantité livrée</th></tr>
                            <% for (BonLivraison b : bons) {%>
                    <tr>
                        <td><a class="code" href="bons?action=detail&id=<%= b.getIdBl()%>"><%= Securite.echapper(b.getNumero())%></a></td>
                        <td><%= b.getDateBl()%></td>
                        <td class="num"><%= b.getTotalQuantite()%></td>
                    </tr>
                    <% } %>
                </table>
            </div>
            <% } %>
            <%
                List<Facture> factures = (List<Facture>) request.getAttribute("factures");
                if (u.aAcces("COMMERCIAL", "COMPTABLE") && factures != null && !factures.isEmpty()) {
            %>
            <h3>Factures</h3>
            <div class="tableau">
                <table>
                    <tr><th>Numéro</th><th>Date</th><th class="num">Total TTC</th><th>Statut</th></tr>
                            <% for (Facture f : factures) {%>
                    <tr>
                        <td><a class="code" href="factures?action=detail&id=<%= f.getIdFacture()%>"><%= Securite.echapper(f.getNumero())%></a></td>
                        <td><%= f.getDateFacture()%></td>
                        <td class="num"><%= f.getMontantTtc().toPlainString()%></td>
                        <td><span class="statut <%= f.getStatut().toLowerCase()%>"><%= f.getStatutLibelle()%></span></td>
                    </tr>
                    <% } %>
                </table>
            </div>
            <% } %>
            <%
                List<Reglement> reglements = (List<Reglement>) request.getAttribute("reglements");
                if (u.aAcces("COMMERCIAL", "COMPTABLE") && reglements != null && !reglements.isEmpty()) {
            %>
            <h3>Règlements</h3>
            <p><small>Règlements des factures ci-dessus (une facture peut aussi couvrir d'autres commandes du même client).</small></p>
            <div class="tableau">
                <table>
                    <tr><th>Date</th><th>Facture</th><th>Mode</th><th>Référence</th><th class="num">Montant</th></tr>
                            <% for (Reglement r : reglements) {%>
                    <tr>
                        <td><%= r.getDateReglement()%></td>
                        <td><a class="code" href="factures?action=detail&id=<%= r.getIdFacture()%>"><%= Securite.echapper(r.getNumeroFacture())%></a></td>
                        <td><%= Securite.echapper(r.getModeLibelle())%></td>
                        <td><%= Securite.echapper(r.getReference())%></td>
                        <td class="num"><%= r.getMontant().toPlainString()%></td>
                    </tr>
                    <% } %>
                </table>
            </div>
            <% } %>
            <%
                if (!brouillon && !"ANNULEE".equals(commande.getStatut())) {
                    int resteLivrer = 0;
                    for (LigneCommande lc : commande.getLignes())
                        resteLivrer += lc.getResteALivrer();
            %>
            <h3>Suivi de la commande</h3>
            <div class="tableau">
                <table class="cles">
                    <tr><th>Reste à livrer (quantités)</th><td class="num"><%= resteLivrer%></td></tr>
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
                    <tr><th>Reste à facturer (livré, non facturé, TTC)</th><td class="num"><%= raf.toPlainString()%></td></tr>
                    <tr><th>Reste à payer (factures de la commande)</th><td class="num"><%= ttcFacture.subtract(regle).toPlainString()%></td></tr>
                            <%  } %>
                </table>
            </div>
            <p><small>Le reste à payer couvre les factures qui contiennent des lignes de cette commande.
                    Une facture peut aussi couvrir d'autres commandes du même client.</small></p>
                    <% } %>
        </main>
    </body>
</html>
