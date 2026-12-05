<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:useBean id="compte" class="com.commercial.model.Utilisateur" scope="request"/>
<c:set var="vPrenom"><jsp:getProperty name="compte" property="prenom"/></c:set>
<c:set var="vNom"><jsp:getProperty name="compte" property="nom"/></c:set>
<c:set var="vEmail"><jsp:getProperty name="compte" property="email"/></c:set>
<c:set var="pageTitle" value="${compte.idUtilisateur > 0 ? 'Modifier un compte' : 'Nouveau compte'}"/>
<c:set var="pageSubtitle" value="Identité, rôle et mot de passe"/>
<c:set var="activeMenu" value="utilisateurs"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>${compte.idUtilisateur > 0 ? 'Compte utilisateur' : 'Création d un compte'}</h2>
            <p>Le mot de passe est stocké sous forme hachée (PBKDF2), jamais en clair.</p>
        </div>
        <a class="btn btn-secondaire" href="${ctx}/app/utilisateurs">&larr; Retour</a>
    </div>

    <form method="post" action="${ctx}/app/utilisateurs" class="formulaire">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${compte.idUtilisateur}">

        <div class="grille-form">
            <div class="champ">
                <label for="prenom">Prénom <span class="obligatoire">*</span></label>
                <input type="text" id="prenom" name="prenom" maxlength="60" required
                       value="<c:out value='${vPrenom}'/>">
            </div>

            <div class="champ">
                <label for="nom">Nom <span class="obligatoire">*</span></label>
                <input type="text" id="nom" name="nom" maxlength="60" required
                       value="<c:out value='${vNom}'/>">
            </div>

            <div class="champ">
                <label for="email">Adresse e-mail <span class="obligatoire">*</span></label>
                <input type="email" id="email" name="email" maxlength="150" required
                       value="<c:out value='${vEmail}'/>">
            </div>

            <div class="champ">
                <label for="role">Rôle <span class="obligatoire">*</span></label>
                <select id="role" name="role" required>
                    <option value="ADMIN" ${compte.role == 'ADMIN' ? 'selected' : ''}>Administrateur</option>
                    <option value="COMMERCIAL" ${compte.role == 'COMMERCIAL' ? 'selected' : ''}>Commercial</option>
                    <option value="MAGASINIER" ${compte.role == 'MAGASINIER' ? 'selected' : ''}>Gestionnaire / magasinier</option>
                    <option value="COMPTABLE" ${compte.role == 'COMPTABLE' ? 'selected' : ''}>Comptable</option>
                </select>
            </div>

            <div class="champ">
                <label for="motDePasse">Mot de passe ${compte.idUtilisateur > 0 ? '' : '*'}</label>
                <input type="password" id="motDePasse" name="motDePasse" minlength="8"
                       ${compte.idUtilisateur > 0 ? '' : 'required'}
                       placeholder="${compte.idUtilisateur > 0 ? 'Laisser vide pour conserver le mot de passe' : 'Au moins 8 caractères'}">
            </div>

            <div class="champ-check">
                <input type="checkbox" id="actif" name="actif" ${compte.actif ? 'checked' : ''}>
                <label for="actif">Compte actif</label>
            </div>
        </div>

        <div class="barre-actions">
            <button type="submit" class="btn btn-primaire">Enregistrer</button>
            <a class="btn btn-secondaire" href="${ctx}/app/utilisateurs">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
