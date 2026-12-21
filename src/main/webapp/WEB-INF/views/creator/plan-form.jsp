<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="${empty plan.id ? 'Nouveau plan' : 'Modifier le plan'}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<section class="card narrow">
    <h1>${empty plan.id ? 'Nouveau plan' : 'Modifier le plan'}</h1>
    <form method="post" action="${ctx}/creator/plans/save" class="form">
        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
        <input type="hidden" name="id" value="${plan.id}">
        <label>Nom <input type="text" name="name" value="${fn:escapeXml(plan.name)}" required maxlength="80" placeholder="ex. Bronze"></label>
        <label>Prix mensuel (MAD) <input type="number" name="monthlyPrice" value="${plan.monthlyPrice}" min="1" max="10000" step="0.01" required></label>
        <label>Niveau (1 a 10) <input type="number" name="tierLevel" value="${empty plan.id ? 1 : plan.tierLevel}" min="1" max="10" required></label>
        <label>Avantages <textarea name="benefits" rows="4" maxlength="1000">${fn:escapeXml(plan.benefits)}</textarea></label>
        <button class="btn" type="submit">Enregistrer</button>
        <a href="${ctx}/creator/plans">Annuler</a>
    </form>
</section>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
