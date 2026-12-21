<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Transactions"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>Transactions</h1>
    <a class="btn" href="${ctx}/admin/transactions/export?${fn:escapeXml(query)}">Exporter en CSV</a></div>
<form method="get" action="${ctx}/admin/transactions" class="filters">
    <input type="search" name="q" value="${fn:escapeXml(param.q)}" placeholder="Payeur ou createur...">
    <select name="type">
        <option value="">Tous les types</option>
        <c:forEach var="t" items="${types}"><option value="${t}" ${t == selectedType ? 'selected' : ''}>${t}</option></c:forEach>
    </select>
    <select name="status">
        <option value="">Tous les statuts</option>
        <c:forEach var="s" items="${statuses}"><option value="${s}" ${s == selectedStatus ? 'selected' : ''}>${s}</option></c:forEach>
    </select>
    <label class="small">Du <input type="date" name="from" value="${fn:escapeXml(param.from)}"></label>
    <label class="small">Au <input type="date" name="to" value="${fn:escapeXml(param.to)}"></label>
    <button class="btn" type="submit">Filtrer</button>
</form>
<div class="stats">
    <div class="stat"><span>Transactions</span><strong>${fn:length(payments)}</strong></div>
    <div class="stat"><span>Montant encaisse</span><strong>${fmtx.money(totalAmount)}</strong></div>
    <div class="stat"><span>Commissions</span><strong>${fmtx.money(totalCommission)}</strong></div>
</div>
<table class="table">
    <thead><tr><th>ID</th><th>Date</th><th>Type</th><th>Payeur</th><th>Beneficiaire</th><th>Montant</th><th>Commission</th><th>Statut</th></tr></thead>
    <tbody>
    <c:forEach var="p" items="${payments}">
        <tr>
            <td>${p.id}</td>
            <td>${fmtx.date(p.paidAt)}</td>
            <td>${p.type}</td>
            <td>${empty p.payer ? '-' : fn:escapeXml(p.payer.username)}</td>
            <td>${fn:escapeXml(p.beneficiary.username)}</td>
            <td>${fmtx.money(p.amount)}</td>
            <td>${fmtx.money(p.commission)}</td>
            <td><span class="badge badge-${p.status == 'COMPLETED' ? 'ok' : 'off'}">${p.status}</span></td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
