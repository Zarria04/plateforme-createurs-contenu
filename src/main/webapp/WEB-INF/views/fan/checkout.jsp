<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Paiement"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<section class="card narrow">
    <h1>Confirmer l'abonnement</h1>
    <table class="table">
        <tr><th>Createur</th><td>${fn:escapeXml(plan.creator.username)}</td></tr>
        <tr><th>Plan</th><td>${fn:escapeXml(plan.name)} (niveau ${plan.tierLevel})</td></tr>
        <tr><th>Avantages</th><td class="pre">${fn:escapeXml(plan.benefits)}</td></tr>
        <tr><th>Duree</th><td>1 mois, renouvelable</td></tr>
        <tr><th>Montant</th><td><strong>${fmtx.money(plan.monthlyPrice)}</strong></td></tr>
        <tr><th>dont commission plateforme</th><td>${fmtx.money(commission)} (${fmtx.percent(applicationScope.commissionRate)})</td></tr>
    </table>
    <c:choose>
        <c:when test="${plan.active}">
            <form method="post" action="${ctx}/fan/subscribe" class="form">
                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                <input type="hidden" name="planId" value="${plan.id}">
                <p class="muted small">Paiement simule : aucune donnee bancaire n'est demandee dans ce projet academique.</p>
                <button class="btn" type="submit">Payer ${fmtx.money(plan.monthlyPrice)}</button>
            </form>
        </c:when>
        <c:otherwise><div class="alert alert-error">Ce plan n'accepte plus de nouveaux abonnes.</div></c:otherwise>
    </c:choose>
    <a href="${ctx}/explore/creator?id=${plan.creator.id}">Annuler</a>
</section>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
