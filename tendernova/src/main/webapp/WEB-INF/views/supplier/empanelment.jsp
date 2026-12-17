<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Empanelment status"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Empanelment</h2>
  <div class="sub">Only approved suppliers may submit bids; approval must remain valid on the closing date.</div>
  <c:choose>
    <c:when test="${empty empanelment}">
      <div class="empty">No application on record.</div>
      <form method="post" action="${fn:escapeXml(ctx)}/supplier/empanelment/apply">
        <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
        <button class="btn" type="submit">Apply for empanelment</button>
      </form>
    </c:when>
    <c:otherwise>
      <div class="kv mb">
        <div class="k">Company</div><div>${fn:escapeXml(empanelment.companyName)}</div>
        <div class="k">Categories</div><div>${fn:escapeXml(empanelment.categories)}</div>
        <div class="k">Status</div><div><span class="badge ${fn:escapeXml(empanelment.status == 'APPROVED' ? 'green' : (empanelment.status == 'PENDING' ? 'amber' : 'red'))}">${fn:escapeXml(empanelment.status)}</span></div>
        <div class="k">Applied</div><div>${fn:escapeXml(empanelment.appliedAt)}</div>
        <div class="k">Reviewed</div><div>${fn:escapeXml(empty empanelment.reviewedAt ? '-' : empanelment.reviewedAt)}</div>
        <div class="k">Valid until</div><div>${fn:escapeXml(empty empanelment.validUntil ? '-' : empanelment.validUntil)}</div>
        <div class="k">Remarks</div><div>${fn:escapeXml(empty empanelment.remarks ? '-' : empanelment.remarks)}</div>
      </div>
      <c:if test="${empanelment.status != 'PENDING'}">
        <form method="post" action="${fn:escapeXml(ctx)}/supplier/empanelment/apply">
          <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
          <button class="btn ghost" type="submit">Re-apply for review</button>
        </form>
      </c:if>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="../common/foot.jsp" %>