<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Supplier empanelment"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Empanelment register</h2>
  <div class="sub">Read-only view of supplier empanelment, so you can confirm a bidder was empanelled when you score its bid. Decisions are made by administrators.</div>
  <form method="get" action="${fn:escapeXml(ctx)}/evaluator/empanelment" class="row mb">
    <div class="field" style="margin:0">
      <select name="status" aria-label="Filter by status" onchange="this.form.submit()">
        <option value="">All statuses</option>
        <c:forEach var="s" items="PENDING,APPROVED,REJECTED,SUSPENDED">
          <option value="${fn:escapeXml(s)}" ${fn:escapeXml(status == s ? 'selected' : '')}>${fn:escapeXml(s)}</option>
        </c:forEach>
      </select>
    </div>
  </form>
  <table>
    <thead><tr><th>Company</th><th>Categories</th><th>Status</th><th>Applied</th><th>Valid until</th><th>Remarks</th></tr></thead>
    <tbody>
      <c:forEach var="e" items="${applications}">
        <tr>
          <td><strong><c:out value="${e.companyName}"/></strong><div class="small"><c:out value="${e.supplierName}"/></div></td>
          <td class="small"><c:out value="${e.categories}"/></td>
          <td><span class="badge ${fn:escapeXml(e.status == 'APPROVED' ? 'green' : (e.status == 'PENDING' ? 'amber' : 'red'))}">${fn:escapeXml(e.status)}</span></td>
          <td class="small">${fn:escapeXml(e.appliedAt)}</td>
          <td class="small">${fn:escapeXml(empty e.validUntil ? '-' : e.validUntil)}</td>
          <td class="small"><c:out value="${empty e.remarks ? '-' : e.remarks}"/></td>
        </tr>
      </c:forEach>
      <c:if test="${empty applications}"><tr><td colspan="6" class="empty">No suppliers in this view.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>
