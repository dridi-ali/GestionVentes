<%@ page contentType="text/html;charset=UTF-8" import="util.Securite" %>
<jsp:useBean id="produit" class="beans.Produit" scope="request" />
<%
    boolean nouveau = produit.getIdProduit() == 0;
    boolean avecErreur = request.getAttribute("erreur") != null;
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Produit</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="produits">Produits</a>
                    <h1><%= nouveau ? "Nouveau produit" : "Modifier le produit"%></h1>
                </div>
            </div>

            <% if (avecErreur) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% }%>

            <div class="panneau">
                <form method="POST" action="produits" class="formulaire">
                    <input type="hidden" name="idProduit"
                           value="<%= nouveau ? "" : String.valueOf(produit.getIdProduit())%>">

                    <label class="champ"><span>Référence</span>
                        <input type="text" name="reference" required maxlength="30"
                               value="<%= Securite.echapper(produit.getReference())%>"></label>

                    <label class="champ"><span>Désignation</span>
                        <input type="text" name="designation" required maxlength="100"
                               value="<%= Securite.echapper(produit.getDesignation())%>"></label>

                    <label class="champ"><span>Prix unitaire HT</span>
                        <input type="number" name="prixHt" required min="0" step="0.001"
                               value="<%= (nouveau && !avecErreur) ? "" : produit.getPrixHt().toPlainString()%>"></label>

                    <label class="champ"><span>Taux de TVA (%)</span>
                        <input type="number" name="tauxTva" required min="0" max="100" step="0.01"
                               value="<%= produit.getTauxTva().toPlainString()%>"></label>

                    <label class="champ"><span>Quantité en stock</span>
                        <input type="number" name="quantiteStock" required min="0" step="1"
                               value="<%= (nouveau && !avecErreur) ? "" : String.valueOf(produit.getQuantiteStock())%>"></label>

                    <label class="champ case">
                        <input type="checkbox" name="actif" <%= produit.isActif() ? "checked" : ""%>>
                        <span>Actif</span></label>

                    <div class="boutons">
                        <input type="submit" value="Enregistrer">
                        <a class="btn secondaire" href="produits">Retour</a>
                    </div>
                </form>
            </div>
        </main>
    </body>
</html>
