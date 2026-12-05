<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="fr_FR"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion - VentePro</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="login-page">
    <div class="login-card">
        <div class="brand">
            <span class="brand-logo">VP</span>
            <div>
                <strong>VentePro</strong>
                <small>Application commerciale JEE</small>
            </div>
        </div>

        <h2>Connexion</h2>
        <p class="sous-titre">Suivi des commandes, livraisons, factures et règlements.</p>

        <c:if test="${param.installation == '1'}">
            <div class="alert alert-succes"><span>&#10003;</span><div>Installation terminée. Connectez-vous avec votre compte administrateur.</div></div>
        </c:if>
        <c:if test="${param.deconnexion == '1'}">
            <div class="alert alert-succes"><span>&#10003;</span><div>Vous êtes déconnecté.</div></div>
        </c:if>
        <c:if test="${param.expire == '1'}">
            <div class="alert alert-info"><span>&#8505;</span><div>Votre session a expiré. Veuillez vous reconnecter.</div></div>
        </c:if>
        <c:if test="${not empty erreur}">
            <div class="alert alert-erreur"><span>&#9888;</span><div><c:out value="${erreur}"/></div></div>
        </c:if>

        <form method="post" action="${ctx}/login" class="formulaire">
            <div class="champ">
                <label for="email">Adresse e-mail</label>
                <input type="email" id="email" name="email" value="<c:out value="${email}"/>"
                       placeholder="prenom.nom@entreprise.com" required autofocus>
            </div>
            <div class="champ">
                <label for="motDePasse">Mot de passe</label>
                <input type="password" id="motDePasse" name="motDePasse" placeholder="Votre mot de passe" required>
            </div>
            <button type="submit" class="btn btn-primaire">Se connecter</button>
        </form>
    </div>
</div>
</body>
</html>
