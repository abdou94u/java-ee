<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Nouvelle commande"/>
<c:set var="pageSubtitle" value="Étape 1 : en-tête de la commande"/>
<c:set var="activeMenu" value="commandes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Créer une commande</h2>
            <p>Choisissez le client et la date. Les lignes seront ajoutées à l'étape suivante.</p>
        </div>
        <a class="btn btn-secondaire" href="${ctx}/app/commandes">&larr; Retour à la liste</a>
    </div>

    <c:choose>
        <c:when test="${empty clients}">
            <div class="empty">
                Aucun client actif n'est disponible.
                <a href="${ctx}/app/clients?action=form">Créer un client</a> avant de saisir une commande.
            </div>
        </c:when>
        <c:otherwise>
            <form method="post" action="${ctx}/app/commandes" class="formulaire">
                <input type="hidden" name="action" value="create">

                <div class="grille-form">
                    <div class="champ">
                        <label for="clientId">Client <span class="obligatoire">*</span></label>
                        <select id="clientId" name="clientId" required>
                            <option value="">-- Sélectionner un client --</option>
                            <c:forEach var="client" items="${clients}">
                                <option value="${client.idClient}" ${param.clientId == client.idClient ? 'selected' : ''}>
                                    <c:out value="${client.raisonSociale}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="champ">
                        <label for="dateCommande">Date de la commande <span class="obligatoire">*</span></label>
                        <input type="date" id="dateCommande" name="dateCommande" required
                               value="<c:out value='${empty param.dateCommande ? dateAujourdhui : param.dateCommande}'/>">
                    </div>
                </div>

                <div class="alert alert-info" style="margin-bottom:0;">
                    <span>&#8505;</span>
                    <div>La commande est créée au statut <strong>brouillon</strong>. Elle devra contenir au moins une
                        ligne puis être validée pour pouvoir être livrée.</div>
                </div>

                <div class="barre-actions">
                    <button type="submit" class="btn btn-primaire">Créer et ajouter des lignes</button>
                    <a class="btn btn-secondaire" href="${ctx}/app/commandes">Annuler</a>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
