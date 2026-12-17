<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Empanelment review"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Empanelment applications</h2>
  <div class="sub">Approve, reject or suspend suppliers. Approval may carry an expiry date.</div>
  <form method="get" action="${fn:escapeXml(ctx)}/admin/empanelment" class="row mb">
    <div class="field" style="margin:0">
      <select name="status" aria-label="Filter by status" onchange="this.form.submit()">
        <option value="">All statuses</option>
        <option value="PENDING">Pending</option>
        <option value="APPROVED">Approved</option>
        <option value="REJECTED">Rejected</option>
        <option value="SUSPENDED">Suspended</option>
      </select>
    </div>
  </form>
  <table>
    <thead><tr><th>Company</th><th>Categories</th><th>Status</th><th>Applied</th><th>Valid until</th><th>Decision</th></tr></thead>
    <tbody>
      <c:forEach var="e" items="${applications}">
        <tr>
          <td><strong>${fn:escapeXml(e.companyName)}</strong><div class="small">${fn:escapeXml(e.supplierName)}</div></td>
          <td class="small">${fn:escapeXml(e.categories)}</td>
          <td><span class="badge ${fn:escapeXml(e.status == 'APPROVED' ? 'green' : (e.status == 'PENDING' ? 'amber' : 'red'))}">${fn:escapeXml(e.status)}</span></td>
          <td class="small">${fn:escapeXml(e.appliedAt)}</td>
          <td class="small">${fn:escapeXml(empty e.validUntil ? '-' : e.validUntil)}</td>
          <td>
            <form method="post" action="${fn:escapeXml(ctx)}/admin/empanelment/review">
              <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
              <input type="hidden" name="id" value="${fn:escapeXml(e.id)}">
              <div class="row" style="gap:6px">
                <select name="decision" aria-label="Decision" style="width:auto">
                  <option value="APPROVED">Approve</option>
                  <option value="REJECTED">Reject</option>
                  <option value="SUSPENDED">Suspend</option>
                </select>
                <input type="date" name="validUntil" aria-label="Valid until" style="width:auto" title="Valid until">
                <input type="text" name="remarks" aria-label="Remarks" placeholder="Remarks" style="width:150px">
                <button class="btn sm" type="submit">Apply</button>
              </div>
            </form>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty applications}"><tr><td colspan="6" class="empty">No applications in this view.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>