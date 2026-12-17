<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Audit trail"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Audit trail</h2>
  <div class="sub">Append-only log of authentication, bidding, evaluation and award events.</div>
  <table>
    <thead><tr><th>When</th><th>Actor</th><th>Action</th><th>Entity</th><th>Details</th><th>IP</th></tr></thead>
    <tbody>
      <c:forEach var="l" items="${logs}">
        <tr>
          <td class="small">${fn:escapeXml(l.createdAt)}</td>
          <td>${fn:escapeXml(empty l.actorName ? 'system' : l.actorName)}</td>
          <td class="mono">${fn:escapeXml(l.action)}</td>
          <td class="small">${fn:escapeXml(l.entityType)} ${fn:escapeXml(l.entityId)}</td>
          <td class="small">${fn:escapeXml(l.details)}</td>
          <td class="small mono">${fn:escapeXml(l.ip)}</td>
        </tr>
      </c:forEach>
      <c:if test="${empty logs}"><tr><td colspan="6" class="empty">No audit entries yet.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>