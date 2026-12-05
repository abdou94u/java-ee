<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Facture"/>
<c:set var="pageSubtitle" value="Détail de la facture et des règlements"/>
<c:set var="activeMenu" value="factures"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card">
    <div class="entete-doc">
        <div>
            <h2>Facture <span class="num-doc"><c:out value="${facture.numero}"/></span></h2>
            <div class="muted">Émise le <fmt:formatDate value="${facture.dateFacture}" pattern="dd/MM/yyyy"/></div>
            <div style="margin-top:7px;">
                <span class="${facture.statutCss}"><c:out value="${facture.statutLibelle}"/></span>
            </div>
        </div>
        <div class="barre-actions">
            <c:if test="${not facture.soldee && (utilisateur.role == 'ADMIN' || utilisateur.role == 'COMPTABLE')}">
                <a class="btn btn-primaire" href="${ctx}/app/reglements?action=form&amp;factureId=${facture.idFacture}">
                    Enregistrer un règlement
                </a>
            </c:if>
            <button type="button" class="btn btn-secondaire" onclick="window.print()">Imprimer</button>
            <a class="btn btn-secondaire" href="${ctx}/app/factures">&larr; Liste</a>
        </div>
    </div>

    <div class="meta-grid">
        <div>
            <div class="meta-label">Client</div>
            <div class="meta-valeur"><c:out value="${facture.client.raisonSociale}"/></div>
            <div class="muted petit"><c:out value="${facture.client.adresse}"/></div>
        </div>
        <div>
            <div class="meta-label">Contact</div>
            <div class="meta-valeur"><c:out value="${facture.client.telephone}"/></div>
            <div class="muted petit"><c:out value="${facture.client.email}"/></div>
        </div>
        <div>
            <div class="meta-label">Identifiant fiscal</div>
            <div class="meta-valeur mono"><c:out value="${facture.client.identifiantFiscal}"/></div>
        </div>
        <div>
            <div class="meta-label">Montant TTC</div>
            <div class="meta-valeur"><strong><fmt:formatNumber value="${facture.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Lignes facturées</h2>
            <p>Chaque ligne correspond à des quantités effectivement livrées.</p>
        </div>
    </div>

    <div class="tableau">
        <table>
            <thead>
            <tr>
                <th>BL</th>
                <th>Référence</th>
                <th>Désignation</th>
                <th class="num">Quantité</th>
                <th class="num">Prix unitaire HT</th>
                <th class="num">TVA</th>
                <th class="num">Montant HT</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="ligne" items="${facture.lignes}">
                <tr>
                    <td class="mono"><c:out value="${ligne.blNumero}"/></td>
                    <td class="mono"><c:out value="${ligne.reference}"/></td>
                    <td><c:out value="${ligne.designation}"/></td>
                    <td class="num">${ligne.quantiteFacturee}</td>
                    <td class="num"><fmt:formatNumber value="${ligne.prixUnitaireHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td class="num"><fmt:formatNumber value="${ligne.tauxTva}" minFractionDigits="2" maxFractionDigits="2"/> %</td>
                    <td class="num"><fmt:formatNumber value="${ligne.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="bloc-total">
        <div class="resume">
            <div class="ligne">
                <span class="cle">Total HT</span>
                <span><fmt:formatNumber value="${facture.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></span>
            </div>
            <div class="ligne">
                <span class="cle">TVA</span>
                <span><fmt:formatNumber value="${facture.montantTva}" minFractionDigits="2" maxFractionDigits="2"/></span>
            </div>
            <div class="ligne total">
                <span class="cle">Total TTC</span>
                <span><fmt:formatNumber value="${facture.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></span>
            </div>
            <div class="ligne">
                <span class="cle">Déjà réglé</span>
                <span><fmt:formatNumber value="${facture.montantRegle}" minFractionDigits="2" maxFractionDigits="2"/></span>
            </div>
            <div class="ligne total">
                <span class="cle">Reste à payer</span>
                <span><fmt:formatNumber value="${facture.resteAPayer}" minFractionDigits="2" maxFractionDigits="2"/></span>
            </div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-titre">
        <div>
            <h2>Règlements</h2>
            <p>Un ou plusieurs règlements peuvent être associés à cette facture.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty reglements}">
            <div class="empty">Aucun règlement enregistré pour cette facture.</div>
        </c:when>
        <c:otherwise>
            <div class="tableau">
                <table>
                    <thead>
                    <tr>
                        <th>Date</th>
                        <th>Mode</th>
                        <th>Référence</th>
                        <th class="num">Montant</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="reglement" items="${reglements}">
                        <tr>
                            <td><fmt:formatDate value="${reglement.dateReglement}" pattern="dd/MM/yyyy"/></td>
                            <td><c:out value="${reglement.modeLibelle}"/></td>
                            <td class="mono"><c:out value="${reglement.reference}"/></td>
                            <td class="num"><fmt:formatNumber value="${reglement.montant}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr>
                        <td colspan="3">Total réglé</td>
                        <td class="num"><fmt:formatNumber value="${facture.montantRegle}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    </tr>
                    </tfoot>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
