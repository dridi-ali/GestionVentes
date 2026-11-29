<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, beans.*, util.Securite" %>
<%
    Client client = (Client) request.getAttribute("client");
    List<Commande> commandes = (List<Commande>) request.getAttribute("commandes");
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Historique client</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="clients">Liste des clients</a>
                    <h1>Historique de <%= Securite.echapper(client.getRaisonSociale())%></h1>
                </div>
            </div>
            <dl class="faits">
                <div><dt>Téléphone</dt><dd><%= Securite.echapper(client.getTelephone())%></dd></div>
                <div><dt>Email</dt><dd><%= Securite.echapper(client.getEmail())%></dd></div>
                <div><dt>Statut</dt><dd><span class="statut <%= client.isActif() ? "actif" : "inactif"%>"><%= client.isActif() ? "Actif" : "Désactivé"%></span></dd></div>
            </dl>

            <h3>Commandes (<%= commandes.size()%>)</h3>
            <div class="tableau">
                <table>
                    <tr><th>Numéro</th><th>Date</th><th>Statut</th><th class="num">Total TTC</th></tr>
                            <% for (Commande c : commandes) {%>
                    <tr>
                        <td><a class="code" href="commandes?action=detail&id=<%= c.getIdCommande()%>"><%= Securite.echapper(c.getNumero())%></a></td>
                        <td><%= c.getDateCommande()%></td>
                        <td><span class="statut <%= c.getStatut().toLowerCase()%>"><%= c.getStatutLibelle()%></span></td>
                        <td class="num"><%= c.getTotalTtc().toPlainString()%></td>
                    </tr>
                    <% }%>
                    <% if (commandes.isEmpty()) { %>
                    <tr><td colspan="4" class="vide">Aucune commande pour ce client.</td></tr>
                    <% }%>
                </table>
            </div>

            <h3>Factures (<%= factures.size()%>)</h3>
            <div class="tableau">
                <table>
                    <tr><th>Numéro</th><th>Date</th><th class="num">Total TTC</th><th class="num">Réglé</th><th class="num">Reste à payer</th><th>Statut</th></tr>
                            <% for (Facture f : factures) {%>
                    <tr>
                        <td><a class="code" href="factures?action=detail&id=<%= f.getIdFacture()%>"><%= Securite.echapper(f.getNumero())%></a></td>
                        <td><%= f.getDateFacture()%></td>
                        <td class="num"><%= f.getMontantTtc().toPlainString()%></td>
                        <td class="num"><%= f.getMontantRegle().toPlainString()%></td>
                        <td class="num"><%= "ANNULEE".equals(f.getStatut()) ? "-" : f.getResteAPayer().toPlainString()%></td>
                        <td><span class="statut <%= f.getStatut().toLowerCase()%>"><%= f.getStatutLibelle()%></span></td>
                    </tr>
                    <% }%>
                    <% if (factures.isEmpty()) { %>
                    <tr><td colspan="6" class="vide">Aucune facture pour ce client.</td></tr>
                    <% }%>
                </table>
            </div>
        </main>
    </body>
</html>
