<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Mes abonnements"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<h1>Mes abonnements</h1>
<table class="table">
    <thead><tr><th>Createur</th><th>Plan</th><th>Prix</th><th>Debut</th><th>Fin</th><th>Statut</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="s" items="${subscriptions}">
        <tr>
            <td><a href="${ctx}/explore/creator?id=${s.plan.creator.id}">${fn:escapeXml(s.plan.creator.username)}</a></td>
            <td>${fn:escapeXml(s.plan.name)} (niv. ${s.plan.tierLevel})</td>
            <td>${fmtx.money(s.plan.monthlyPrice)}</td>
            <td>${fmtx.date(s.startDate)}</td>
            <td>${fmtx.date(s.endDate)}</td>
            <td><span class="badge badge-${s.active ? 'ok' : 'off'}">${s.active ? 'ACTIF' : s.status}</span></td>
            <td class="actions-cell">
                <c:if test="${s.plan.active}">
                <form method="post" action="${ctx}/fan/renew" class="inline">
                    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                    <input type="hidden" name="subscriptionId" value="${s.id}">
                    <button class="btn btn-small" type="submit" onclick="return confirm('Renouveler pour 1 mois (${fmtx.money(s.plan.monthlyPrice)}) ?')">Renouveler</button>
                </form>
                </c:if>
                <c:if test="${s.active}">
                <form method="post" action="${ctx}/fan/cancel" class="inline">
                    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                    <input type="hidden" name="subscriptionId" value="${s.id}">
                    <button class="btn btn-ghost btn-small" type="submit" onclick="return confirm('Annuler cet abonnement ? L\'acces premium cessera immediatement.')">Annuler</button>
                </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<c:if test="${empty subscriptions}"><p class="muted">Vous n'avez aucun abonnement. <a href="${ctx}/explore">Decouvrez les createurs</a>.</p></c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
