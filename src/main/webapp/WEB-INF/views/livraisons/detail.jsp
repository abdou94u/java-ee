<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Bon de livraison"/>
<c:set var="pageSubtitle" value="Détail de la livraison"/>
<c:set var="activeMenu" value="livraisons"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="entete-doc">
        <div>
            <h2>Bon de livraison <span class="num-doc"><c:out value="${bon.numero}"/></span></h2>
            <div class="muted">
                Émis le <fmt:formatDate value="${bon.dateBl}" pattern="dd/MM/yyyy"/>
                &middot; Commande <span class="mono"><c:out value="${bon.commandeNumero}"/></span>
            </div>
            <div style="margin-top:7px;">
                <span class="badge badge-bleu"><c:out value="${bon.statutLibelle}"/></span>
                <c:choose>
                    <c:when test="${bon.facture}"><span class="badge badge-vert">Facturé</span></c:when>
                    <c:otherwise><span class="badge badge-orange">À facturer</span></c:otherwise>
                </c:choose>
            </div>
        </div>
        <div class="barre-actions">
            <button type="button" class="btn btn-secondaire" onclick="window.print()">Imprimer</button>
            <a class="btn btn-secondaire" href="${ctx}/app/livraisons">&larr; Liste</a>
        </div>
    </div>

    <div class="meta-grid">
        <div>
            <div class="meta-label">Client</div>
            <div class="meta-valeur"><c:out value="${bon.clientNom}"/></div>
        </div>
        <div>
            <div class="meta-label">Quantité totale livrée</div>
            <div class="meta-valeur">${bon.totalQuantite}</div>
        </div>
        <div>
            <div class="meta-label">Montant HT</div>
            <div class="meta-valeur"><fmt:formatNumber value="${bon.totalHt}" minFractionDigits="2" maxFractionDigits="2"/></div>
        </div>
        <div>
            <div class="meta-label">Montant TTC</div>
            <div class="meta-valeur"><fmt:formatNumber value="${bon.totalTtc}" minFractionDigits="2" maxFractionDigits="2"/></div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Lignes livrées</h2>
            <p>Quantités effectivement remises au client.</p>
        </div>
    </div>

    <div class="tableau">
        <table>
            <thead>
            <tr>
                <th>Référence</th>
                <th>Désignation</th>
                <th class="num">Quantité livrée</th>
                <th class="num">Prix unitaire HT</th>
                <th class="num">TVA</th>
                <th class="num">Montant HT</th>
                <th class="num">Facturé</th>
                <th class="num">Reste à facturer</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="ligne" items="${bon.lignes}">
                <tr>
                    <td class="mono"><c:out value="${ligne.reference}"/></td>
                    <td><c:out value="${ligne.designation}"/></td>
                    <td class="num">${ligne.quantiteLivree}</td>
                    <td class="num"><fmt:formatNumber value="${ligne.prixUnitaireHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td class="num"><fmt:formatNumber value="${ligne.tauxTva}" minFractionDigits="2" maxFractionDigits="2"/> %</td>
                    <td class="num"><fmt:formatNumber value="${ligne.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td class="num">${ligne.quantiteFacturee}</td>
                    <td class="num">${ligne.resteAFacturer}</td>
                </tr>
            </c:forEach>
            </tbody>
            <tfoot>
            <tr>
                <td colspan="2">Totaux</td>
                <td class="num">${bon.totalQuantite}</td>
                <td colspan="2"></td>
                <td class="num"><fmt:formatNumber value="${bon.totalHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                <td colspan="2"></td>
            </tr>
            </tfoot>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
