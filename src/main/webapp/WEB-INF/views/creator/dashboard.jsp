<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Tableau de bord"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<h1>Tableau de bord createur</h1>
<div class="stats">
    <div class="stat"><span>Abonnes actifs</span><strong>${stats.activeSubscribers}</strong></div>
    <div class="stat"><span>Vues totales</span><strong>${stats.totalViews}</strong><small>${stats.views30} sur 30 jours</small></div>
    <div class="stat"><span>Contenus</span><strong>${stats.contentCount}</strong></div>
    <div class="stat"><span>Revenus nets</span><strong>${fmtx.money(stats.netRevenue)}</strong><small>brut ${fmtx.money(stats.grossRevenue)}</small></div>
    <div class="stat"><span>dont abonnements</span><strong>${fmtx.money(stats.subscriptionRevenue)}</strong></div>
    <div class="stat"><span>dont pourboires</span><strong>${fmtx.money(stats.tipsRevenue)}</strong></div>
</div>

<div class="grid two">
    <section class="card"><h2>Vues (30 derniers jours)</h2><canvas id="viewsChart" height="180"></canvas></section>
    <section class="card"><h2>Revenus nets par mois</h2><canvas id="revenueChart" height="180"></canvas></section>
    <section class="card"><h2>Abonnes actifs par plan</h2><canvas id="plansChart" height="180"></canvas></section>
    <section class="card">
        <h2>Contenus les plus vus</h2>
        <table class="table">
            <thead><tr><th>Contenu</th><th>Vues</th></tr></thead>
            <c:forEach var="row" items="${stats.topContents}">
                <tr><td><a href="${ctx}/watch?id=${row.id}">${fn:escapeXml(row.title)}</a></td><td>${row.views}</td></tr>
            </c:forEach>
        </table>
        <h2>Derniers pourboires</h2>
        <c:forEach var="t" items="${stats.recentTips}">
            <p><strong>${fmtx.money(t.amount)}</strong> de ${empty t.fan ? 'un ancien membre' : fn:escapeXml(t.fan.username)}
                <span class="muted small">${fmtx.date(t.sentAt)}</span><br><span class="muted">${fn:escapeXml(t.message)}</span></p>
        </c:forEach>
        <c:if test="${empty stats.recentTips}"><p class="muted">Aucun pourboire pour le moment.</p></c:if>
    </section>
</div>
<p><a class="btn" href="${ctx}/creator/earnings">Detail des revenus</a> <a class="btn btn-ghost" href="${ctx}/creator/contents/new">Publier un contenu</a></p>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
    const accent = '#5b4bdb', accent2 = '#16a37f';
    new Chart(document.getElementById('viewsChart'), {type: 'line',
        data: {labels: ${stats.viewsLabels}, datasets: [{label: 'Vues', data: ${stats.viewsValues}, borderColor: accent, backgroundColor: 'rgba(91,75,219,.12)', fill: true, tension: .3}]},
        options: {plugins: {legend: {display: false}}, scales: {y: {beginAtZero: true, ticks: {precision: 0}}}}});
    new Chart(document.getElementById('revenueChart'), {type: 'bar',
        data: {labels: ${stats.revenueLabels}, datasets: [{label: 'MAD', data: ${stats.revenueValues}, backgroundColor: accent2}]},
        options: {plugins: {legend: {display: false}}, scales: {y: {beginAtZero: true}}}});
    new Chart(document.getElementById('plansChart'), {type: 'bar',
        data: {labels: ${stats.planLabels}, datasets: [{label: 'Abonnes', data: ${stats.planValues}, backgroundColor: accent}]},
        options: {indexAxis: 'y', plugins: {legend: {display: false}}, scales: {x: {beginAtZero: true, ticks: {precision: 0}}}}});
</script>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
