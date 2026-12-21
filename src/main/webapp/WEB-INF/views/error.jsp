<%@ include file="/WEB-INF/views/layout/taglibs.jspf" %>
<%@ page isErrorPage="true" %>
<c:set var="pageTitle" value="Erreur"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="msg" value="${requestScope['jakarta.servlet.error.message']}"/>
<section class="card center narrow">
    <h1 class="error-code">${empty code ? 500 : code}</h1>
    <c:choose>
        <c:when test="${code == 404}"><h2>Page introuvable</h2></c:when>
        <c:when test="${code == 403}"><h2>Acces refuse</h2></c:when>
        <c:otherwise><h2>Une erreur est survenue</h2></c:otherwise>
    </c:choose>
    <c:if test="${not empty msg and code != 500}"><p class="muted">${fn:escapeXml(msg)}</p></c:if>
    <c:if test="${code == 500 or empty code}"><p class="muted">L'incident a ete journalise. Reessayez dans un instant.</p></c:if>
    <a class="btn" href="${ctx}/">Retour a l'accueil</a>
</section>
<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
