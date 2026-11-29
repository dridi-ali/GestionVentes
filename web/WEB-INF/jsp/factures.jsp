<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, beans.Facture, beans.Client, beans.Utilisateur, util.Securite" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    String fQ = request.getParameter("q") == null ? "" : request.getParameter("q");
    String fClient = request.getParameter("client") == null ? "" : request.getParameter("client");
    String fStatut = request.getParameter("statut") == null ? "" : request.getParameter("statut");
    String[] statuts = {"NON_REGLEE", "PARTIELLEMENT_REGLEE", "REGLEE", "ANNULEE"};
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Factures</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <h1>Factures</h1>
                <% if (u.aAcces("COMPTABLE")) { %>
                <div class="actions"><a class="btn" href="factures?action=nouveau">+ Nouvelle facture</a></div>
                <% }%>
            </div>

            <form method="GET" action="factures" class="filtres">
                <label class="champ"><span>Numéro</span> <input type="text" name="q" value="<%= Securite.echapper(fQ)%>"></label>
                <label class="champ"><span>Client</span>
                    <select name="client">
                        <option value="">Tous</option>
                        <% for (Client c : clients) {%>
                        <option value="<%= c.getIdClient()%>" <%= String.valueOf(c.getIdClient()).equals(fClient) ? "selected" : ""%>>
                            <%= Securite.echapper(c.getRaisonSociale())%></option>
                            <% } %>
                    </select></label>
                <label class="champ"><span>Statut</span>
                    <select name="statut">
                        <option value="">Tous</option>
                        <% for (String s : statuts) {%>
                        <option value="<%= s%>" <%= s.equals(fStatut) ? "selected" : ""%>><%= s.replace('_', ' ')%></option>
                        <% } %>
                    </select></label>
                <div class="boutons">
                    <input type="submit" value="Filtrer">
                    <a href="factures">Réinitialiser</a>
                </div>
            </form>

            <div class="tableau">
                <table>
                    <tr><th>Numéro</th><th>Date</th><th>Client</th><th class="num">Total HT</th><th class="num">TVA</th><th class="num">Total TTC</th>
                        <th class="num">Réglé</th><th class="num">Reste à payer</th><th>Statut</th></tr>
                            <% for (Facture f : factures) {%>
                    <tr>
                        <td><a class="code" href="factures?action=detail&id=<%= f.getIdFacture()%>"><%= Securite.echapper(f.getNumero())%></a></td>
                        <td><%= f.getDateFacture()%></td>
                        <td class="fort"><%= Securite.echapper(f.getNomClient())%></td>
                        <td class="num"><%= f.getMontantHt().toPlainString()%></td>
                        <td class="num"><%= f.getMontantTva().toPlainString()%></td>
                        <td class="num fort"><%= f.getMontantTtc().toPlainString()%></td>
                        <td class="num"><%= f.getMontantRegle().toPlainString()%></td>
                        <td class="num"><%= "ANNULEE".equals(f.getStatut()) ? "-" : f.getResteAPayer().toPlainString()%></td>
                        <td><span class="statut <%= f.getStatut().toLowerCase()%>"><%= f.getStatutLibelle()%></span></td>
                    </tr>
                    <% }%>
                    <% if (factures.isEmpty()) { %>
                    <tr><td colspan="9" class="vide">Aucune facture ne correspond à ces filtres.</td></tr>
                    <% }%>
                </table>
            </div>
        </main>
    </body>
</html>
