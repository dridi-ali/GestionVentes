<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Connexion</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <div class="connexion">
            <section class="connexion-cote">
                <span class="marque">GestionVentes <span class="marque-plaque">GV</span></span>
                <div>
                    <h1>Toute la chaîne de vente, au même endroit.</h1>
                    <ul class="cycle">
                        <li>Client</li>
                        <li>Commande</li>
                        <li>Livraison</li>
                        <li>Facture</li>
                        <li>Règlement</li>
                    </ul>
                </div>
                <p class="pied">Commercial · Magasinier · Comptable · Administrateur</p>
            </section>

            <main class="connexion-form">
                <form method="POST" action="login">
                    <h2>Connexion</h2>
                    <p>Identifiez-vous avec votre compte.</p>
                    <% if (request.getAttribute("erreur") != null) {%>
                    <div class="alerte" role="alert"><%= request.getAttribute("erreur")%></div>
                    <% }%>
                    <label class="champ"><span>Email</span>
                        <input type="email" name="email" required autocomplete="username" autofocus></label>
                    <label class="champ"><span>Mot de passe</span>
                        <input type="password" name="motDePasse" required autocomplete="current-password"></label>
                    <input type="submit" value="Se connecter">
                </form>
            </main>
        </div>
    </body>
</html>
