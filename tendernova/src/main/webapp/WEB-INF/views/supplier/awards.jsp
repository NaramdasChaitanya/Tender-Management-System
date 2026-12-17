<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Award result"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Award result</h2>
  <div class="sub">The published outcome of tenders your company participated in.</div>
  <c:choose>
    <c:when test="${empty award}"><div class="empty">No award has been issued to your company yet.</div></c:when>
    <c:otherwise>
      <div class="kv">
        <div class="k">Tender</div><div>${fn:escapeXml(award.tenderRef)} — ${fn:escapeXml(award.tenderTitle)}</div>
        <div class="k">Winning bid</div><div class="mono">${fn:escapeXml(award.winningBidRef)}</div>
        <div class="k">Award amount</div><div><strong>${fn:escapeXml(award.awardAmount)}</strong></div>
        <div class="k">Awarded by</div><div>${fn:escapeXml(award.awardedByName)}</div>
        <div class="k">Awarded at</div><div>${fn:escapeXml(award.awardedAt)}</div>
        <div class="k">Rationale</div><div>${fn:escapeXml(award.rationale)}</div>
        <div class="k">Status</div><div><span class="badge green">${fn:escapeXml(award.status)}</span></div>
      </div>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="../common/foot.jsp" %>