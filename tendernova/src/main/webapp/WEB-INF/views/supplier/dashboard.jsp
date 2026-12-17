<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Supplier dashboard"/>
<%@ include file="../common/head.jsp" %>
<div class="grid g4 mb">
  <div class="stat"><div class="n">${fn:escapeXml(fn:length(tenders))}</div><div class="l">Open tenders</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(fn:length(myBids))}</div><div class="l">My bids</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(unread)}</div><div class="l">Unread notices</div></div>
  <div class="stat"><div class="n text">${fn:escapeXml(empty empanelment ? 'NONE' : empanelment.status)}</div><div class="l">Empanelment</div></div>
</div>

<div class="grid g2">
  <div class="card">
    <h2>Empanelment</h2>
    <div class="sub">Only approved suppliers may submit bids.</div>
    <c:choose>
      <c:when test="${empty empanelment}"><div class="empty">No application on record.</div></c:when>
      <c:otherwise>
        <div class="kv">
          <div class="k">Status</div><div><span class="badge ${fn:escapeXml(empanelment.status == 'APPROVED' ? 'green' : (empanelment.status == 'PENDING' ? 'amber' : 'red'))}">${fn:escapeXml(empanelment.status)}</span></div>
          <div class="k">Applied</div><div>${fn:escapeXml(empanelment.appliedAt)}</div>
          <div class="k">Valid until</div><div>${fn:escapeXml(empty empanelment.validUntil ? '-' : empanelment.validUntil)}</div>
          <div class="k">Remarks</div><div>${fn:escapeXml(empty empanelment.remarks ? '-' : empanelment.remarks)}</div>
        </div>
      </c:otherwise>
    </c:choose>
    <a class="btn ghost sm mt" href="${fn:escapeXml(ctx)}/supplier/empanelment">Manage empanelment</a>
  </div>

  <div class="card">
    <h2>Award result</h2>
    <div class="sub">Published outcome of tenders you participated in.</div>
    <c:choose>
      <c:when test="${empty award}"><div class="empty">No award issued to your company yet.</div></c:when>
      <c:otherwise>
        <div class="kv">
          <div class="k">Tender</div><div>${fn:escapeXml(award.tenderRef)} — ${fn:escapeXml(award.tenderTitle)}</div>
          <div class="k">Award amount</div><div>${fn:escapeXml(award.awardAmount)}</div>
          <div class="k">Awarded</div><div>${fn:escapeXml(award.awardedAt)}</div>
        </div>
        <a class="btn ghost sm mt" href="${fn:escapeXml(ctx)}/supplier/awards">View award result</a>
      </c:otherwise>
    </c:choose>
  </div>
</div>

<div class="card mt">
  <h2>Open tenders</h2>
  <div class="sub">Closing soonest first.</div>
  <table>
    <thead><tr><th>Reference</th><th>Tender</th><th>Category</th><th>Deadline</th><th>Estimated value</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="t" items="${tenders}">
        <tr>
          <td class="mono">${fn:escapeXml(t.refNo)}</td>
          <td><strong>${fn:escapeXml(t.title)}</strong><div class="small">${fn:escapeXml(t.location)}</div></td>
          <td>${fn:escapeXml(t.category)}</td>
          <td>${fn:escapeXml(t.deadline)}</td>
          <td>${fn:escapeXml(t.estimatedValue)}</td>
          <td><a class="btn ghost sm" href="${fn:escapeXml(ctx)}/supplier/tender?id=${fn:escapeXml(t.id)}">View</a></td>
        </tr>
      </c:forEach>
      <c:if test="${empty tenders}"><tr><td colspan="6" class="empty">No tenders are open right now.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>