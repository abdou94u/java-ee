<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Tableau de bord"/>
<c:set var="pageSubtitle" value="Vue d'ensemble de l'activité commerciale"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="stats">
    <div class="stat">
        <div class="stat-label">Commandes</div>
        <div class="stat-valeur">${stats.nombreCommandes}</div>
        <div class="stat-note">${stats.nombreCommandesALivrer} à livrer</div>
    </div>
    <div class="stat">
        <div class="stat-label">Ventes facturées</div>
        <div class="stat-valeur petit"><fmt:formatNumber value="${stats.montantVentes}" minFractionDigits="2" maxFractionDigits="2"/></div>
        <div class="stat-note">Total TTC des factures</div>
    </div>
    <div class="stat">
        <div class="stat-label">Factures non réglées</div>
        <div class="stat-valeur">${stats.nombreFacturesImpayees}</div>
        <div class="stat-note">Reste à payer :
            <strong><fmt:formatNumber value="${stats.montantImpaye}" minFractionDigits="2" maxFractionDigits="2"/></strong>
        </div>
    </div>
    <div class="stat">
        <div class="stat-label">Règlements enregistrés</div>
        <div class="stat-valeur">${stats.nombreReglements}</div>
        <div class="stat-note"><fmt:formatNumber value="${stats.montantReglements}" minFractionDigits="2" maxFractionDigits="2"/></div>
    </div>
    <div class="stat">
        <div class="stat-label">Alertes stock</div>
        <div class="stat-valeur">${stats.nombreProduitsStockFaible}</div>
        <div class="stat-note">produits à 5 unités ou moins</div>
    </div>
</div>

<div class="barre-actions" style="margin-bottom:20px;">
    <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL'}">
        <a class="btn btn-primaire" href="${ctx}/app/commandes?action=form">+ Nouvelle commande</a>
        <a class="btn btn-secondaire" href="${ctx}/app/clients?action=form">+ Nouveau client</a>
    </c:if>
    <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'MAGASINIER'}">
        <a class="btn btn-secondaire" href="${ctx}/app/livraisons?action=form">Préparer une livraison</a>
    </c:if>
    <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMPTABLE'}">
        <a class="btn btn-secondaire" href="${ctx}/app/factures?action=form">Établir une facture</a>
        <a class="btn btn-secondaire" href="${ctx}/app/reglements?action=form">Enregistrer un règlement</a>
    </c:if>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Dernières commandes</h2>
            <p>Les six commandes les plus récentes.</p>
        </div>
        <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMMERCIAL' || utilisateur.role == 'MAGASINIER'}">
            <a class="btn btn-secondaire btn-petit" href="${ctx}/app/commandes">Tout voir</a>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty dernieresCommandes}">
            <div class="empty">Aucune commande enregistrée pour le moment.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Date</th>
                        <th>Client</th>
                        <th class="num">Montant TTC</th>
                        <th>Statut</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="commande" items="${dernieresCommandes}">
                        <tr>
                            <td class="mono"><c:out value="${commande.numero}"/></td>
                            <td><fmt:formatDate value="${commande.dateCommande}" pattern="dd/MM/yyyy"/></td>
                            <td><c:out value="${commande.client.raisonSociale}"/></td>
                            <td class="num"><fmt:formatNumber value="${commande.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td><span class="${commande.statutCss}"><c:out value="${commande.statutLibelle}"/></span></td>
                            <td class="texte-droit">
                                <a class="btn-lien" href="${ctx}/app/commandes?action=detail&amp;id=${commande.idCommande}">Détail</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Factures en attente de règlement</h2>
            <p>Suivi du reste à payer par facture.</p>
        </div>
        <c:if test="${utilisateur.role == 'ADMIN' || utilisateur.role == 'COMPTABLE'}">
            <a class="btn btn-secondaire btn-petit" href="${ctx}/app/factures">Tout voir</a>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty facturesImpayees}">
            <div class="empty">Aucune facture impayée.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Client</th>
                        <th class="num">Montant TTC</th>
                        <th class="num">Réglé</th>
                        <th class="num">Reste</th>
                        <th>Statut</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="facture" items="${facturesImpayees}">
                        <tr>
                            <td class="mono"><c:out value="${facture.numero}"/></td>
                            <td><c:out value="${facture.client.raisonSociale}"/></td>
                            <td class="num"><fmt:formatNumber value="${facture.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><fmt:formatNumber value="${facture.montantRegle}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><strong><fmt:formatNumber value="${facture.resteAPayer}" minFractionDigits="2" maxFractionDigits="2"/></strong></td>
                            <td><span class="${facture.statutCss}"><c:out value="${facture.statutLibelle}"/></span></td>
                            <td class="texte-droit">
                                <a class="btn-lien" href="${ctx}/app/factures?action=detail&amp;id=${facture.idFacture}">Détail</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Processus commercial</h2>
            <p>Chaîne de traitement appliquée par l'application.</p>
        </div>
    </div>
    <div class="meta-grid">
        <div>
            <div class="meta-label">1. Commande</div>
            <div class="meta-valeur">Création puis validation (brouillon &rarr; validée).</div>
        </div>
        <div>
            <div class="meta-label">2. Livraison</div>
            <div class="meta-valeur">Un ou plusieurs BL, partiels ou complets, avec mise à jour du stock.</div>
        </div>
        <div>
            <div class="meta-label">3. Facturation</div>
            <div class="meta-valeur">Facture établie uniquement sur les quantités livrées et non encore facturées.</div>
        </div>
        <div>
            <div class="meta-label">4. Règlement</div>
            <div class="meta-valeur">Paiements partiels ou total, statut de la facture recalculé automatiquement.</div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
