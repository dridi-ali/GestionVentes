<%@ page contentType="text/html;charset=UTF-8"
         import="java.util.*, java.math.BigDecimal, beans.Reglement, util.Securite" %>
<%
    List<Reglement> reglements = (List<Reglement>) request.getAttribute("reglements");
    BigDecimal total = BigDecimal.ZERO;
    for (Reglement r : reglements)
        total = total.add(r.getMontant());
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Règlements</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <h1>Règlements</h1>
                    <p class="sous-titre">Pour enregistrer un règlement, ouvrez la facture concernée.</p>
                </div>
                <div class="actions"><a class="btn secondaire" href="factures">Voir les factures</a></div>
            </div>

            <div class="tableau">
                <table>
                    <tr><th>Date</th><th>Facture</th><th>Client</th><th>Mode</th><th>Référence</th><th class="num">Montant</th></tr>
                            <% for (Reglement r : reglements) {%>
                    <tr>
                        <td><%= r.getDateReglement()%></td>
                        <td><a class="code" href="factures?action=detail&id=<%= r.getIdFacture()%>"><%= Securite.echapper(r.getNumeroFacture())%></a></td>
                        <td class="fort"><%= Securite.echapper(r.getNomClient())%></td>
                        <td><%= Securite.echapper(r.getModeLibelle())%></td>
                        <td><%= Securite.echapper(r.getReference())%></td>
                        <td class="num"><%= r.getMontant().toPlainString()%></td>
                    </tr>
                    <% }%>
                    <% if (reglements.isEmpty()) { %>
                    <tr><td colspan="6" class="vide">Aucun règlement enregistré.</td></tr>
                    <% }%>
                </table>
            </div>
            <dl class="totaux">
                <dt class="total">Total des règlements</dt><dd class="total"><%= total.toPlainString()%></dd>
            </dl>
        </main>
    </body>
</html>
