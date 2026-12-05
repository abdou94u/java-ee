<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Installation - VentePro</title>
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

        <h2>Installation</h2>
        <p class="sous-titre">Créez le compte administrateur qui vous permettra d'ouvrir l'application.</p>

        <c:if test="${not empty erreur}">
            <div class="alert alert-erreur"><span>&#9888;</span><div><c:out value="${erreur}"/></div></div>
        </c:if>

        <form method="post" action="${ctx}/setup" class="formulaire">
            <div class="champ">
                <label for="prenom">Prénom <span class="obligatoire">*</span></label>
                <input type="text" id="prenom" name="prenom" maxlength="60" required autofocus
                       value="<c:out value='${prenom}'/>">
            </div>
            <div class="champ">
                <label for="nom">Nom <span class="obligatoire">*</span></label>
                <input type="text" id="nom" name="nom" maxlength="60" required
                       value="<c:out value='${nom}'/>">
            </div>
            <div class="champ">
                <label for="email">Adresse e-mail <span class="obligatoire">*</span></label>
                <input type="email" id="email" name="email" maxlength="150" required
                       value="<c:out value='${email}'/>">
            </div>
            <div class="champ">
                <label for="motDePasse">Mot de passe <span class="obligatoire">*</span></label>
                <input type="password" id="motDePasse" name="motDePasse" minlength="8" required
                       placeholder="Au moins 8 caractères">
            </div>
            <div class="champ">
                <label for="confirmation">Confirmation du mot de passe <span class="obligatoire">*</span></label>
                <input type="password" id="confirmation" name="confirmation" minlength="8" required
                       placeholder="Répétez le mot de passe">
            </div>
            <button type="submit" class="btn btn-primaire">Créer le compte administrateur</button>
        </form>

        <p class="muted petit" style="margin:16px 0 0;">
            Ce formulaire n'est disponible que si aucun compte n'existe. Le mot de passe est stocké
            de façon irréversible (PBKDF2-HMAC-SHA256).
        </p>
        <p style="margin:12px 0 0;">
            <a class="lien-retour" href="${ctx}/login">&larr; Retour à la connexion</a>
        </p>
    </div>
</div>
</body>
</html>
