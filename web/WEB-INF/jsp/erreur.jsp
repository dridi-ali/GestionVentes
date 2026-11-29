<%@ page contentType="text/html;charset=UTF-8" %>
<%
    // the real cause goes to the server log, not to the user
    Throwable t = (Throwable) request.getAttribute("javax.servlet.error.exception");
    if (t != null)
        t.printStackTrace();
%>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Erreur</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="entete.jspf" %>
        <main class="message">
            <span class="code-erreur">ERREUR</span>
            <h1>Une erreur est survenue</h1>
            <p>La page demandée est introuvable ou l'opération a échoué. Veuillez réessayer.</p>
            <a class="btn secondaire" href="${pageContext.request.contextPath}/accueil">Retour à l'accueil</a>
        </main>
    </body>
</html>
