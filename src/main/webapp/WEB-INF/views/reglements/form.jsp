<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Enregistrer un règlement"/>
<c:set var="pageSubtitle" value="Paiement total ou partiel d'une facture"/>
<c:set var="activeMenu" value="reglements"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:choose>
    <c:when test="${empty factures}">
        <div class="card">
            <div class="card-titre">
                <div>
                    <h2>Aucune facture à régler</h2>
                    <p>Toutes les factures sont réglées ou aucune facture n'a encore été émise.</p>
                </div>
                <a class="btn btn-secondaire" href="${ctx}/app/reglements">&larr; Retour</a>
            </div>
            <div class="empty">Il n'y a pas de facture en attente de règlement.</div>
        </div>
    </c:when>
    <c:otherwise>
        <div class="card">
            <div class="card-titre">
                <div>
                    <h2>Nouveau règlement</h2>
                    <p>Le montant ne peut pas dépasser le reste à payer de la facture.</p>
                </div>
                <a class="btn btn-secondaire" href="${ctx}/app/reglements">&larr; Retour</a>
            </div>

            <c:if test="${not empty factureChoisie}">
                <div class="alert alert-info">
                    <span>&#8505;</span>
                    <div>
                        Facture <strong><c:out value="${factureChoisie.numero}"/></strong> -
                        <c:out value="${factureChoisie.client.raisonSociale}"/> :
                        total TTC <strong><fmt:formatNumber value="${factureChoisie.montantTtc}" minFractionDigits="2" maxFractionDigits="2"/></strong>,
                        reste à payer <strong><fmt:formatNumber value="${factureChoisie.resteAPayer}" minFractionDigits="2" maxFractionDigits="2"/></strong>.
                    </div>
                </div>
            </c:if>

            <form method="post" action="${ctx}/app/reglements" class="formulaire">
                <input type="hidden" name="action" value="creer">

                <div class="grille-form">
                    <div class="champ pleine">
                        <label for="factureId">Facture <span class="obligatoire">*</span></label>
                        <select id="factureId" name="factureId" required>
                            <option value="">-- Sélectionner une facture --</option>
                            <c:forEach var="facture" items="${factures}">
                                <option value="${facture.idFacture}"
                                        data-reste="${facture.resteAPayer}"
                                        ${param.factureId == facture.idFacture ? 'selected' : ''}>
                                    <c:out value="${facture.numero}"/> -
                                    <c:out value="${facture.client.raisonSociale}"/> -
                                    reste : <fmt:formatNumber value="${facture.resteAPayer}" minFractionDigits="2" maxFractionDigits="2"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="champ">
                        <label for="dateReglement">Date du règlement <span class="obligatoire">*</span></label>
                        <input type="date" id="dateReglement" name="dateReglement" required value="${dateAujourdhui}">
                    </div>

                    <div class="champ">
                        <label for="montant">Montant <span class="obligatoire">*</span></label>
                        <input type="number" id="montant" name="montant" step="0.01" min="0.01" required
                               value="${not empty factureChoisie ? factureChoisie.resteAPayer : ''}">
                        <span class="aide" id="aideMontant">Montant strictement positif, limité au reste à payer.</span>
                    </div>

                    <div class="champ">
                        <label for="modeReglement">Mode de règlement <span class="obligatoire">*</span></label>
                        <select id="modeReglement" name="modeReglement" required>
                            <option value="ESPECES">Espèces</option>
                            <option value="VIREMENT">Virement</option>
                            <option value="CHEQUE">Chèque</option>
                            <option value="AUTRE">Autre</option>
                        </select>
                    </div>

                    <div class="champ">
                        <label for="reference">Référence</label>
                        <input type="text" id="reference" name="reference" maxlength="100"
                               placeholder="N° de chèque, de virement...">
                    </div>
                </div>

                <div class="barre-actions">
                    <button type="submit" class="btn btn-primaire">Enregistrer le règlement</button>
                    <a class="btn btn-secondaire" href="${ctx}/app/reglements">Annuler</a>
                </div>
            </form>
        </div>
    </c:otherwise>
</c:choose>

<script>
    (function () {
        var select = document.getElementById('factureId');
        var montant = document.getElementById('montant');
        var aide = document.getElementById('aideMontant');
        if (!select || !montant) {
            return;
        }
        select.addEventListener('change', function () {
            var option = select.options[select.selectedIndex];
            if (!option || !option.value) {
                return;
            }
            var reste = option.getAttribute('data-reste');
            montant.value = reste;
            montant.max = reste;
            if (aide) {
                aide.textContent = 'Reste à payer : ' + reste + '.';
            }
        });
    })();
</script>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
