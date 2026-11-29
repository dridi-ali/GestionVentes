<%@ page contentType="text/html;charset=UTF-8" import="util.Securite" %>
<jsp:useBean id="client" class="beans.Client" scope="request" />
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Client</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="clients">Clients</a>
                    <h1><%= client.getIdClient() == 0 ? "Nouveau client" : "Modifier le client"%></h1>
                </div>
            </div>

            <% if (request.getAttribute("erreur") != null) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% }%>

            <div class="panneau">
                <form method="POST" action="clients" class="formulaire">
                    <input type="hidden" name="idClient"
                           value="<%= client.getIdClient() == 0 ? "" : String.valueOf(client.getIdClient())%>">

                    <label class="champ large"><span>Raison sociale</span>
                        <input type="text" name="raisonSociale" required maxlength="100"
                               value="<%= Securite.echapper(client.getRaisonSociale())%>"></label>

                    <label class="champ large"><span>Adresse</span>
                        <input type="text" name="adresse" maxlength="200"
                               value="<%= Securite.echapper(client.getAdresse())%>"></label>

                    <label class="champ"><span>Téléphone <span class="aide">8 à 15 chiffres</span></span>
                        <input type="tel" name="telephone" maxlength="20" pattern="[0-9+ ]{8,15}"
                               title="8 à 15 chiffres (le + et les espaces sont acceptés)"
                               value="<%= Securite.echapper(client.getTelephone())%>"></label>

                    <label class="champ"><span>Email</span>
                        <input type="email" name="email" maxlength="100"
                               value="<%= Securite.echapper(client.getEmail())%>"></label>

                    <label class="champ"><span>Identifiant fiscal</span>
                        <input type="text" name="identifiantFiscal" maxlength="30"
                               value="<%= Securite.echapper(client.getIdentifiantFiscal())%>"></label>

                    <div class="boutons">
                        <input type="submit" value="Enregistrer">
                        <a class="btn secondaire" href="clients">Retour</a>
                    </div>
                </form>
            </div>
        </main>
    </body>
</html>
