<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<c:set var="pageTitle" value="Utilisateurs"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<div class="page-head"><h1>Utilisateurs</h1><a class="btn" href="${ctx}/admin/users/new">+ Nouvel utilisateur</a></div>
<form method="get" action="${ctx}/admin/users" class="filters">
    <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Nom ou email...">
    <select name="role">
        <option value="">Tous les roles</option>
        <c:forEach var="r" items="${roles}"><option value="${r}" ${r == selectedRole ? 'selected' : ''}>${r}</option></c:forEach>
    </select>
    <button class="btn" type="submit">Filtrer</button>
</form>
<table class="table">
    <thead><tr><th>ID</th><th>Nom</th><th>Email</th><th>Role</th><th>Inscrit le</th><th>Etat</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="u" items="${users}">
        <tr>
            <td>${u.id}</td>
            <td>${fn:escapeXml(u.username)}</td>
            <td>${fn:escapeXml(u.email)}</td>
            <td>${u.role}</td>
            <td>${fmtx.date(u.createdAt)}</td>
            <td><span class="badge badge-${u.active ? 'ok' : 'off'}">${u.active ? 'Actif' : 'Desactive'}</span></td>
            <td class="actions-cell">
                <a class="btn btn-small btn-ghost" href="${ctx}/admin/users/edit?id=${u.id}">Modifier</a>
                <c:if test="${u.id != me.id}">
                <form method="post" action="${ctx}/admin/users/delete" class="inline">
                    <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                    <input type="hidden" name="id" value="${u.id}">
                    <button class="btn btn-small btn-danger" type="submit" onclick="return confirm('Supprimer definitivement cet utilisateur ?')">Supprimer</button>
                </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
<c:if test="${empty users}"><p class="muted">Aucun utilisateur.</p></c:if>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
