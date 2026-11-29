<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Accès refusé</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="message">
            <span class="code-erreur">ERREUR 403</span>
            <h1>Accès refusé</h1>
            <p>Votre profil n'est pas autorisé à utiliser cette fonction.</p>
            <a class="btn secondaire" href="accueil">Retour à l'accueil</a>
        </main>
    </body>
</html>
