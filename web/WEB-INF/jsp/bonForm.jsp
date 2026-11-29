<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.*, util.Securite" %>
<jsp:useBean id="commande" class="beans.Commande" scope="request" />
<%
    Map<String, String> saisies = (Map<String, String>) request.getAttribute("saisies");
    String dateVal = (saisies != null && saisies.get("date") != null)
            ? saisies.get("date") : java.time.LocalDate.now().toString();
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Nouveau bon de livraison</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="commandes?action=detail&id=<%= commande.getIdCommande()%>">Retour à la commande</a>
                    <h1>Nouveau bon de livraison</h1>
                </div>
            </div>
            <dl class="faits">
                <div><dt>Commande</dt><dd><span class="code"><%= Securite.echapper(commande.getNumero())%></span></dd></div>
                <div><dt>Statut</dt><dd><span class="statut <%= commande.getStatut().toLowerCase()%>"><%= commande.getStatutLibelle()%></span></dd></div>
                <div><dt>Client</dt><dd><%= Securite.echapper(commande.getNomClient())%></dd></div>
            </dl>

            <% if (request.getAttribute("erreur") != null) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% }%>

            <form method="POST" action="bons">
                <input type="hidden" name="idCommande" value="<%= commande.getIdCommande()%>">
                <div class="filtres">
                    <label class="champ etroit"><span>Date du BL</span>
                        <input type="date" name="dateBl" required
                               min="<%= commande.getDateCommande()%>" max="<%= java.time.LocalDate.now()%>"
                               value="<%= Securite.echapper(dateVal)%>"></label>
                </div>

                <div class="tableau">
                    <table>
                        <tr><th>Référence</th><th>Désignation</th><th class="num">Commandé</th><th class="num">Déjà livré</th>
                            <th class="num">Reste à livrer</th><th class="num">Stock</th><th class="num">Quantité à livrer</th></tr>
                                <% for (LigneCommande l : commande.getLignes()) {
                                        int reste = l.getResteALivrer();
                                        int max = Math.min(reste, l.getQuantiteStock());
                                        String saisie = (saisies != null && saisies.get("qte_" + l.getIdLigne()) != null)
                                                ? saisies.get("qte_" + l.getIdLigne()) : "";
                                %>
                        <tr>
                            <td><span class="code"><%= Securite.echapper(l.getReference())%></span></td>
                            <td class="fort"><%= Securite.echapper(l.getDesignation())%></td>
                            <td class="num"><%= l.getQuantite()%></td>
                            <td class="num"><%= l.getQuantiteLivree()%></td>
                            <td class="num"><%= reste%></td>
                            <td class="num"><%= l.getQuantiteStock()%></td>
                            <td class="num">
                                <input type="number" name="qte_<%= l.getIdLigne()%>" min="0" max="<%= max%>" step="1" class="saisie-qte"
                                       value="<%= Securite.echapper(saisie)%>" <%= reste == 0 ? "disabled" : ""%>>
                            </td>
                        </tr>
                        <% }%>
                    </table>
                </div>
                <div class="barre-actions">
                    <input type="submit" value="Créer le bon de livraison">
                    <a class="btn secondaire" href="commandes?action=detail&id=<%= commande.getIdCommande()%>">Retour à la commande</a>
                </div>
            </form>
        </main>
    </body>
</html>
