<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Établir une facture"/>
<c:set var="pageSubtitle" value="Facturation des quantités livrées et non encore facturées"/>
<c:set var="activeMenu" value="factures"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Bons de livraison à facturer</h2>
            <p>Seules les quantités livrées et non encore facturées sont proposées.</p>
        </div>
        <a class="btn btn-secondaire" href="${ctx}/app/factures">&larr; Retour</a>
    </div>

    <c:choose>
        <c:when test="${empty bonsFacturables}">
            <div class="empty">Aucune quantité livrée en attente de facturation.</div>
        </c:when>
        <c:otherwise>
            <form method="post" action="${ctx}/app/factures" class="formulaire">
                <input type="hidden" name="action" value="creer">

                <div class="champ" style="max-width:260px;">
                    <label for="dateFacture">Date de la facture <span class="obligatoire">*</span></label>
                    <input type="date" id="dateFacture" name="dateFacture" required value="${dateAujourdhui}">
                </div>

                <div class="tableau">
                    <table>
                        <thead>
                        <tr>
                            <th style="width:34px;"></th>
                            <th>Bon de livraison</th>
                            <th>Date</th>
                            <th>Client</th>
                            <th>Commande</th>
                            <th class="num">Quantité à facturer</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="bon" items="${bonsFacturables}">
                            <tr>
                                <td class="centre">
                                    <input type="checkbox" name="blId" value="${bon.idBl}"
                                           style="width:16px;height:16px;">
                                </td>
                                <td class="mono"><c:out value="${bon.numero}"/></td>
                                <td><fmt:formatDate value="${bon.dateBl}" pattern="dd/MM/yyyy"/></td>
                                <td><c:out value="${bon.clientNom}"/></td>
                                <td class="mono"><c:out value="${bon.commandeNumero}"/></td>
                                <td class="num">${bon.resteAFacturer}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>

                <div class="alert alert-info">
                    <span>&#8505;</span>
                    <div>Une facture peut regrouper plusieurs bons de livraison, à condition qu'ils concernent
                        <strong>le même client</strong>. Une ligne de livraison ne peut être facturée qu'une seule fois.</div>
                </div>

                <div class="barre-actions">
                    <button type="submit" class="btn btn-primaire">Créer la facture</button>
                    <a class="btn btn-secondaire" href="${ctx}/app/factures">Annuler</a>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
