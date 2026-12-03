<%@ page contentType="text/html;charset=UTF-8" import="beans.Utilisateur, util.Securite" %>
<jsp:useBean id="compte" class="beans.Utilisateur" scope="request">
    <%-- Body runs only when the servlet sent no "compte" (new account): preselect the safest role --%>
    <jsp:setProperty name="compte" property="role" value="COMMERCIAL" />
    <jsp:setProperty name="compte" property="actif" value="true" />
</jsp:useBean>
<%
    Utilisateur moi = (Utilisateur) session.getAttribute("utilisateur");
    boolean nouveau = compte.getIdUtilisateur() == 0;
    boolean soiMeme = !nouveau && compte.getIdUtilisateur() == moi.getIdUtilisateur();
    String[] roles = {"ADMIN", "COMMERCIAL", "MAGASINIER", "COMPTABLE"};
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Compte utilisateur</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="page">
            <div class="entete-page">
                <div>
                    <a class="retour" href="utilisateurs">Utilisateurs</a>
                    <h1><%= nouveau ? "Nouveau compte" : "Modifier le compte"%></h1>
                </div>
            </div>

            <% if (request.getAttribute("erreur") != null) {%>
            <div class="alerte" role="alert"><%= Securite.echapper((String) request.getAttribute("erreur"))%></div>
            <% }%>

            <div class="panneau">
                <form method="POST" action="utilisateurs" class="formulaire">
                    <input type="hidden" name="idUtilisateur"
                           value="<%= nouveau ? "" : String.valueOf(compte.getIdUtilisateur())%>">

                    <label class="champ"><span>Nom</span>
                        <input type="text" name="nom" required maxlength="50"
                               value="<%= Securite.echapper(compte.getNom())%>"></label>

                    <label class="champ"><span>Prénom</span>
                        <input type="text" name="prenom" maxlength="50"
                               value="<%= Securite.echapper(compte.getPrenom())%>"></label>

                    <label class="champ"><span>Email</span>
                        <input type="email" name="email" required maxlength="100"
                               value="<%= Securite.echapper(compte.getEmail())%>"></label>

                    <% if (soiMeme) {%>
                    <div class="champ"><span class="libelle">Rôle</span>
                        <input type="hidden" name="role" value="<%= Securite.echapper(compte.getRole())%>">
                        <div><span class="statut role"><%= Securite.echapper(compte.getRole())%></span>
                            <span class="aide">(vous ne pouvez pas modifier votre propre rôle)</span></div>
                    </div>
                    <% } else { %>
                    <label class="champ"><span>Rôle</span>
                        <select name="role">
                            <% for (String r : roles) {%>
                            <option value="<%= r%>" <%= r.equals(compte.getRole()) ? "selected" : ""%>><%= r%></option>
                            <% } %>
                        </select></label>
                    <% }%>

                    <label class="champ large"><span>Mot de passe <span class="aide"><%= nouveau ? "" : "(laisser vide pour ne pas le changer)"%></span></span>
                        <input type="password" name="motDePasse" maxlength="72" autocomplete="new-password"
                               <%= nouveau ? "required" : ""%>></label>

                    <div class="boutons">
                        <input type="submit" value="Enregistrer">
                        <a class="btn secondaire" href="utilisateurs">Retour</a>
                    </div>
                </form>
            </div>
        </main>
    </body>
</html>
