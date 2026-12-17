<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Administrator dashboard"/>
<%@ include file="../common/head.jsp" %>
<div class="grid g4 mb">
  <div class="stat"><div class="n">${fn:escapeXml(published)}</div><div class="l">Open tenders</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(draft)}</div><div class="l">Drafts</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(evaluation)}</div><div class="l">Under evaluation</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(awarded)}</div><div class="l">Awarded</div></div>
</div>
<div class="grid g4 mb">
  <div class="stat"><div class="n">${fn:escapeXml(totalTenders)}</div><div class="l">Total tenders</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(supplierCount)}</div><div class="l">Registered suppliers</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(pendingEmpanelment)}</div><div class="l">Pending empanelment</div></div>
  <div class="stat"><div class="n text"><c:out value="${sessionScope.user.designation}"/></div><div class="l">Your designation</div></div>
</div>

<div class="grid g2">
  <div class="card">
    <h2>Recent tenders</h2>
    <div class="sub">Newest first.</div>
    <table>
      <thead><tr><th>Reference</th><th>Title</th><th>Status</th><th></th></tr></thead>
      <tbody>
        <c:forEach var="t" items="${recentTenders}">
          <tr>
            <td class="mono">${fn:escapeXml(t.refNo)}</td>
            <td>${fn:escapeXml(t.title)}</td>
            <td><span class="badge ${fn:escapeXml(t.status == 'PUBLISHED' ? 'green' : (t.status == 'AWARDED' ? 'violet' : (t.status == 'DRAFT' ? 'grey' : 'amber')))}">${fn:escapeXml(t.status)}</span></td>
            <td><a class="btn ghost sm" href="${fn:escapeXml(ctx)}/admin/tenders/view?id=${fn:escapeXml(t.id)}">Open</a></td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <a class="btn mt" href="${fn:escapeXml(ctx)}/admin/tenders/new">Create tender</a>
  </div>

  <div class="card">
    <h2>Awards issued</h2>
    <div class="sub">Most recent first.</div>
    <table>
      <thead><tr><th>Tender</th><th>Supplier</th><th>Amount</th></tr></thead>
      <tbody>
        <c:forEach var="a" items="${awards}">
          <tr><td class="mono">${fn:escapeXml(a.tenderRef)}</td><td>${fn:escapeXml(a.companyName)}</td><td>${fn:escapeXml(a.awardAmount)}</td></tr>
        </c:forEach>
        <c:if test="${empty awards}"><tr><td colspan="3" class="empty">No awards issued yet.</td></tr></c:if>
      </tbody>
    </table>
    <a class="btn ghost mt" href="${fn:escapeXml(ctx)}/admin/awards">All awards</a>
  </div>
</div>

<div class="card mt">
  <h2>Recent audit trail</h2>
  <div class="sub">Every privileged action is recorded.</div>
  <table>
    <thead><tr><th>When</th><th>Actor</th><th>Action</th><th>Entity</th><th>Details</th></tr></thead>
    <tbody>
      <c:forEach var="l" items="${logs}">
        <tr>
          <td class="small">${fn:escapeXml(l.createdAt)}</td>
          <td>${fn:escapeXml(empty l.actorName ? 'system' : l.actorName)}</td>
          <td class="mono">${fn:escapeXml(l.action)}</td>
          <td class="small">${fn:escapeXml(l.entityType)} ${fn:escapeXml(l.entityId)}</td>
          <td class="small">${fn:escapeXml(l.details)}</td>
        </tr>
      </c:forEach>
      <c:if test="${empty logs}"><tr><td colspan="5" class="empty">No audit entries yet.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>