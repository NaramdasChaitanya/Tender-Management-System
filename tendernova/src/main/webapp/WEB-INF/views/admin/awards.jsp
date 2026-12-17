<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Awards"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Awards issued</h2>
  <div class="sub">Every award closes its tender and notifies all participants.</div>
  <table>
    <thead><tr><th>Tender</th><th>Supplier</th><th>Winning bid</th><th>Amount</th><th>Awarded by</th><th>Awarded at</th><th>Status</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="a" items="${awards}">
        <tr>
          <td><strong>${fn:escapeXml(a.tenderRef)}</strong><div class="small">${fn:escapeXml(a.tenderTitle)}</div></td>
          <td>${fn:escapeXml(a.companyName)}</td>
          <td class="mono">${fn:escapeXml(a.winningBidRef)}</td>
          <td>${fn:escapeXml(a.awardAmount)}</td>
          <td>${fn:escapeXml(a.awardedByName)}</td>
          <td class="small">${fn:escapeXml(a.awardedAt)}</td>
          <td><span class="badge green">${fn:escapeXml(a.status)}</span></td>
          <td><a class="btn ghost sm" href="${fn:escapeXml(ctx)}/admin/tenders/view?id=${fn:escapeXml(a.tenderId)}">Open</a></td>
        </tr>
      </c:forEach>
      <c:if test="${empty awards}"><tr><td colspan="8" class="empty">No awards have been issued yet.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>