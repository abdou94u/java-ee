<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:useBean id="client" class="com.commercial.model.Client" scope="request"/>
<c:set var="vRaisonSociale"><jsp:getProperty name="client" property="raisonSociale"/></c:set>
<c:set var="vTelephone"><jsp:getProperty name="client" property="telephone"/></c:set>
<c:set var="vEmail"><jsp:getProperty name="client" property="email"/></c:set>
<c:set var="vIdentifiantFiscal"><jsp:getProperty name="client" property="identifiantFiscal"/></c:set>
<c:set var="vAdresse"><jsp:getProperty name="client" property="adresse"/></c:set>
<c:set var="pageTitle" value="${client.idClient > 0 ? 'Modifier un client' : 'Nouveau client'}"/>
<c:set var="pageSubtitle" value="Informations administratives et coordonnées"/>
<c:set var="activeMenu" value="clients"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>${client.idClient > 0 ? 'Fiche client' : 'Nouveau client'}</h2>
            <p>Les champs marqués d'un astérisque sont obligatoires.</p>
        </div>
        <a class="btn btn-secondaire" href="${ctx}/app/clients">&larr; Retour à la liste</a>
    </div>

    <form method="post" action="${ctx}/app/clients" class="formulaire">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${client.idClient}">

        <div class="grille-form">
            <div class="champ pleine">
                <label for="raisonSociale">Raison sociale / nom <span class="obligatoire">*</span></label>
                <input type="text" id="raisonSociale" name="raisonSociale" maxlength="150" required
                       value="<c:out value='${vRaisonSociale}'/>">
            </div>

            <div class="champ">
                <label for="telephone">Téléphone</label>
                <input type="text" id="telephone" name="telephone" maxlength="30"
                       value="<c:out value='${vTelephone}'/>">
            </div>

            <div class="champ">
                <label for="email">Adresse e-mail</label>
                <input type="email" id="email" name="email" maxlength="150"
                       value="<c:out value='${vEmail}'/>">
            </div>

            <div class="champ">
                <label for="identifiantFiscal">Identifiant fiscal</label>
                <input type="text" id="identifiantFiscal" name="identifiantFiscal" maxlength="50"
                       value="<c:out value='${vIdentifiantFiscal}'/>">
            </div>

            <div class="champ">
                <label for="adresse">Adresse</label>
                <input type="text" id="adresse" name="adresse" maxlength="255"
                       value="<c:out value='${vAdresse}'/>">
            </div>

            <div class="champ-check pleine">
                <input type="checkbox" id="actif" name="actif" ${client.actif ? 'checked' : ''}>
                <label for="actif">Client actif (peut recevoir de nouvelles commandes)</label>
            </div>
        </div>

        <div class="barre-actions">
            <button type="submit" class="btn btn-primaire">Enregistrer</button>
            <a class="btn btn-secondaire" href="${ctx}/app/clients">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
