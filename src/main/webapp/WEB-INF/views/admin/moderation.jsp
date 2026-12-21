<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Moderation"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<h1>Contenus signales</h1>
<table class="table">
    <thead><tr><th>Titre</th><th>Createur</th><th>Type</th><th>Publie le</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="ct" items="${contents}">
        <tr>
            <td><a href="${ctx}/watch?id=${ct.id}">${fn:escapeXml(ct.title)}</a></td>
            <td>${fn:escapeXml(ct.creator.username)}</td>
            <td>${ct.type}</td>
            <td>${fmtx.date(ct.publishedAt)}</td>
            <td class="actions-cell">
                <form method="post" action="${ctx}/admin/moderation/approve" class="inline">
                    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                    <input type="hidden" name="id" value="${ct.id}">
                    <button class="btn btn-small" type="submit">Valider</button>
                </form>
                <form method="post" action="${ctx}/admin/moderation/delete" class="inline">
                    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                    <input type="hidden" name="id" value="${ct.id}">
                    <button class="btn btn-small btn-danger" type="submit" onclick="return confirm('Supprimer definitivement ce contenu ?')">Supprimer</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<c:if test="${empty contents}"><p class="muted">Aucun contenu signale. Tout est en ordre.</p></c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
