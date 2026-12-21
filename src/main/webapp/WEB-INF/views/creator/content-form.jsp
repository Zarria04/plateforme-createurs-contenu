<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="${empty content.id ? 'Nouveau contenu' : 'Modifier le contenu'}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<section class="card narrow">
    <h1>${empty content.id ? 'Nouveau contenu' : 'Modifier le contenu'}</h1>
    <form method="post" action="${ctx}/creator/contents/save" class="form">
        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
        <input type="hidden" name="id" value="${content.id}">
        <label>Titre <input type="text" name="title" value="${fn:escapeXml(content.title)}" required maxlength="150"></label>
        <label>Type
            <select name="type" required>
                <c:forEach var="t" items="${types}"><option value="${t}" ${t == content.type ? 'selected' : ''}>${t}</option></c:forEach>
            </select>
        </label>
        <label>Description / texte <textarea name="description" rows="8" maxlength="5000">${fn:escapeXml(content.description)}</textarea></label>
        <label>Lien du media (URL d'image, video ou audio) <input type="text" name="filePath" value="${fn:escapeXml(content.filePath)}" maxlength="500" placeholder="https://..."></label>
        <label>Visibilite
            <select name="visibility" id="visibility">
                <option value="FREE" ${content.visibility != 'PREMIUM' ? 'selected' : ''}>Gratuit (tout le monde)</option>
                <option value="PREMIUM" ${content.visibility == 'PREMIUM' ? 'selected' : ''}>Premium (abonnes)</option>
            </select>
        </label>
        <label id="tierField">Niveau minimal requis
            <select name="minTierLevel">
                <c:forEach var="p" items="${plans}">
                    <option value="${p.tierLevel}" ${p.tierLevel == content.minTierLevel ? 'selected' : ''}>Niveau ${p.tierLevel} : ${fn:escapeXml(p.name)} et plus</option>
                </c:forEach>
            </select>
            <c:if test="${empty plans}"><small class="muted">Creez d'abord un plan pour publier du contenu premium.</small></c:if>
        </label>
        <button class="btn" type="submit">Enregistrer</button>
        <a href="${ctx}/creator/contents">Annuler</a>
    </form>
</section>
<script>
    const vis = document.getElementById('visibility'), tier = document.getElementById('tierField');
    const sync = () => tier.style.display = vis.value === 'PREMIUM' ? '' : 'none';
    vis.addEventListener('change', sync); sync();
</script>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
