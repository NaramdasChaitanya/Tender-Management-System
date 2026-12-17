<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Notifications"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Notifications</h2>
  <div class="sub">Bid, close and award events addressed to you.</div>
  <table>
    <thead><tr><th>Type</th><th>Message</th><th>Received</th><th>Read</th></tr></thead>
    <tbody>
      <c:forEach var="n" items="${notifications}">
        <tr><td><span class="badge">${fn:escapeXml(n.type)}</span></td><td>${fn:escapeXml(n.message)}</td><td>${fn:escapeXml(n.createdAt)}</td><td>${fn:escapeXml(n.read ? 'Yes' : 'No')}</td></tr>
      </c:forEach>
      <c:if test="${empty notifications}"><tr><td colspan="4" class="empty">Nothing yet.</td></tr></c:if>
    </tbody>
  </table>
  <form method="post" action="${fn:escapeXml(ctx)}/supplier/notifications/read" class="mt">
    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
    <button class="btn ghost" type="submit">Mark all as read</button>
  </form>
</div>
<%@ include file="../common/foot.jsp" %>