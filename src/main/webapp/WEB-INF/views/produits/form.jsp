<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:useBean id="produit" class="com.commercial.model.Produit" scope="request"/>
<c:set var="vReference"><jsp:getProperty name="produit" property="reference"/></c:set>
<c:set var="vDesignation"><jsp:getProperty name="produit" property="designation"/></c:set>
<c:set var="pageTitle" value="${produit.idProduit > 0 ? 'Modifier un produit' : 'Nouveau produit'}"/>
<c:set var="pageSubtitle" value="Référence, prix HT, TVA et stock"/>
<c:set var="activeMenu" value="produits"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>${produit.idProduit > 0 ? 'Fiche produit' : 'Nouveau produit'}</h2>
            <p>Le prix appliqué à une ligne de commande sera figé au moment de la saisie.</p>
        </div>
        <a class="btn btn-secondaire" href="${ctx}/app/produits">&larr; Retour à la liste</a>
    </div>

    <form method="post" action="${ctx}/app/produits" class="formulaire">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${produit.idProduit}">

        <div class="grille-form">
            <div class="champ">
                <label for="reference">Référence <span class="obligatoire">*</span></label>
                <input type="text" id="reference" name="reference" maxlength="50" required
                       value="<c:out value='${vReference}'/>">
                <span class="aide">Identifiant unique du produit (ex. PROD-001).</span>
            </div>

            <div class="champ">
                <label for="designation">Désignation <span class="obligatoire">*</span></label>
                <input type="text" id="designation" name="designation" maxlength="150" required
                       value="<c:out value='${vDesignation}'/>">
            </div>

            <div class="champ">
                <label for="prixHt">Prix unitaire HT <span class="obligatoire">*</span></label>
                <input type="number" id="prixHt" name="prixHt" step="0.01" min="0" required
                       value="${produit.prixHt}">
            </div>

            <div class="champ">
                <label for="tauxTva">Taux de TVA (%) <span class="obligatoire">*</span></label>
                <input type="number" id="tauxTva" name="tauxTva" step="0.01" min="0" max="100" required
                       value="${produit.tauxTva}">
            </div>

            <div class="champ">
                <label for="quantiteStock">Quantité en stock <span class="obligatoire">*</span></label>
                <input type="number" id="quantiteStock" name="quantiteStock" step="1" min="0" required
                       value="${produit.quantiteStock}">
            </div>

            <div class="champ-check">
                <input type="checkbox" id="actif" name="actif" ${produit.actif ? 'checked' : ''}>
                <label for="actif">Produit actif (proposé à la vente)</label>
            </div>
        </div>

        <div class="barre-actions">
            <button type="submit" class="btn btn-primaire">Enregistrer</button>
            <a class="btn btn-secondaire" href="${ctx}/app/produits">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
