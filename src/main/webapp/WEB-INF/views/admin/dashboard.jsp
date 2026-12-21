<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Administration"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<h1>Tableau de bord de la plateforme</h1>
<div class="stats">
    <div class="stat"><span>Fans</span><strong>${stats.fans}</strong></div>
    <div class="stat"><span>Createurs</span><strong>${stats.creators}</strong></div>
    <div class="stat"><span>Abonnements actifs</span><strong>${stats.activeSubscriptions}</strong></div>
    <div class="stat"><span>Contenus</span><strong>${stats.contents}</strong>
        <small><a href="${ctx}/admin/moderation">${stats.flagged} signale(s)</a></small></div>
    <div class="stat"><span>Volume encaisse</span><strong>${fmtx.money(stats.volume)}</strong><small>${stats.transactions} transaction(s)</small></div>
    <div class="stat"><span>Commissions plateforme</span><strong>${fmtx.money(stats.commission)}</strong><small>taux ${fmtx.percent(applicationScope.commissionRate)}</small></div>
</div>
<div class="grid two">
    <section class="card"><h2>Volume et commissions par mois</h2><canvas id="volumeChart" height="190"></canvas></section>
    <section class="card"><h2>Repartition des utilisateurs</h2><canvas id="rolesChart" height="190"></canvas></section>
    <section class="card">
        <h2>Top createurs (revenus nets)</h2>
        <table class="table">
            <thead><tr><th>Createur</th><th>Revenus nets</th></tr></thead>
            <c:forEach var="row" items="${stats.topCreators}">
                <tr><td><a href="${ctx}/explore/creator?id=${row.creator.id}">${fn:escapeXml(row.creator.username)}</a></td><td>${fmtx.money(row.revenue)}</td></tr>
            </c:forEach>
        </table>
    </section>
</div>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
    new Chart(document.getElementById('volumeChart'), {type: 'bar',
        data: {labels: ${stats.volumeLabels}, datasets: [
            {label: 'Volume (MAD)', data: ${stats.volumeValues}, backgroundColor: '#5b4bdb'},
            {label: 'Commissions (MAD)', data: ${stats.commissionValues}, backgroundColor: '#16a37f'}]},
        options: {scales: {y: {beginAtZero: true}}}});
    new Chart(document.getElementById('rolesChart'), {type: 'doughnut',
        data: {labels: ${stats.roleLabels}, datasets: [{data: ${stats.roleValues}, backgroundColor: ['#5b4bdb', '#16a37f', '#e0a526']}]}});
</script>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
