<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Revenus"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>Mes revenus</h1><a class="btn" href="${ctx}/creator/earnings/export">Exporter en CSV</a></div>
<div class="stats">
    <div class="stat"><span>Revenus nets</span><strong>${fmtx.money(totalNet)}</strong></div>
    <div class="stat"><span>Commission plateforme</span><strong>${fmtx.money(totalCommission)}</strong><small>taux ${fmtx.percent(applicationScope.commissionRate)}</small></div>
    <div class="stat"><span>Transactions</span><strong>${fn:length(payments)}</strong></div>
</div>
<h2>Paiements recus</h2>
<table class="table">
    <thead><tr><th>Date</th><th>Type</th><th>Fan</th><th>Montant</th><th>Commission</th><th>Ma part</th></tr></thead>
    <tbody>
    <c:forEach var="p" items="${payments}">
        <tr>
            <td>${fmtx.date(p.paidAt)}</td>
            <td>${p.type == 'TIP' ? 'Pourboire' : 'Abonnement'}</td>
            <td>${empty p.payer ? '-' : fn:escapeXml(p.payer.username)}</td>
            <td>${fmtx.money(p.amount)}</td>
            <td>${fmtx.money(p.commission)}</td>
            <td><strong>${fmtx.money(p.computeCreatorShare())}</strong></td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<h2>Mes abonnes</h2>
<table class="table">
    <thead><tr><th>Fan</th><th>Plan</th><th>Debut</th><th>Fin</th><th>Statut</th></tr></thead>
    <tbody>
    <c:forEach var="s" items="${subscribers}">
        <tr>
            <td>${fn:escapeXml(s.fan.username)}</td><td>${fn:escapeXml(s.plan.name)}</td>
            <td>${fmtx.date(s.startDate)}</td><td>${fmtx.date(s.endDate)}</td>
            <td><span class="badge badge-${s.active ? 'ok' : 'off'}">${s.active ? 'ACTIF' : s.status}</span></td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
