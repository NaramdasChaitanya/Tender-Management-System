<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="${tender.title}"/>
<%@ include file="../common/head.jsp" %>
<div class="card mb">
  <h2>${fn:escapeXml(tender.title)}</h2>
  <div class="sub mono">${fn:escapeXml(tender.refNo)} · ${fn:escapeXml(tender.category)} · ${fn:escapeXml(tender.status)}</div>
  <div class="kv">
    <div class="k">Estimated value</div><div>${fn:escapeXml(tender.estimatedValue)}</div>
    <div class="k">Bid range</div><div>${fn:escapeXml(empty tender.minBidValue ? 'No minimum' : tender.minBidValue)} – ${fn:escapeXml(empty tender.maxBidValue ? 'No maximum' : tender.maxBidValue)}</div>
    <div class="k">Closed</div><div>${fn:escapeXml(tender.openingDate)}</div>
    <div class="k">Evaluation method</div><div>${fn:escapeXml(tender.evaluationMethod)}</div>
  </div>
</div>

<div class="card">
  <h2>Bid board</h2>
  <div class="sub">Amounts are revealed because the tender has closed. Eligibility is validated automatically.</div>
  <table>
    <thead><tr><th>Bid</th><th>Supplier</th><th>Amount</th><th>Eligibility</th><th>Weighted score</th><th>Status</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="b" items="${bids}">
        <tr>
          <td class="mono">${fn:escapeXml(b.refNo)}</td>
          <td><strong>${fn:escapeXml(b.companyName)}</strong><div class="small">${fn:escapeXml(b.supplierName)}</div></td>
          <td>${fn:escapeXml(b.amountLabel)}</td>
          <td>
            <c:choose>
              <c:when test="${empty b.eligibilityResults}"><span class="badge grey">Not checked</span></c:when>
              <c:when test="${b.eligible}"><span class="badge green">Eligible</span></c:when>
              <c:otherwise><span class="badge red">Disqualified</span></c:otherwise>
            </c:choose>
          </td>
          <td>${fn:escapeXml(empty b.weightedScore ? '-' : b.weightedScore)}</td>
          <td><span class="badge ${fn:escapeXml(b.status == 'ACCEPTED' ? 'green' : (b.status == 'DISQUALIFIED' ? 'red' : 'grey'))}">${fn:escapeXml(b.status)}</span></td>
          <td><a class="btn sm" href="${fn:escapeXml(ctx)}/evaluator/score?bidId=${fn:escapeXml(b.id)}">Score</a></td>
        </tr>
      </c:forEach>
      <c:if test="${empty bids}"><tr><td colspan="7" class="empty">No bids were received for this tender.</td></tr></c:if>
    </tbody>
  </table>
</div>

<div class="card mt">
  <h2>Evaluation criteria</h2>
  <div class="sub">Weighted quality and cost based selection (QCBS).</div>
  <table>
    <thead><tr><th>Code</th><th>Criterion</th><th>Weight</th><th>Max score</th></tr></thead>
    <tbody>
      <c:forEach var="c" items="${tender.evaluationCriteria}">
        <tr><td class="mono">${fn:escapeXml(c.code)}</td><td>${fn:escapeXml(c.name)}</td><td>${fn:escapeXml(c.weightPct)}%</td><td>${fn:escapeXml(c.maxScore)}</td></tr>
      </c:forEach>
    </tbody>
  </table>
  <a class="btn ghost mt" href="${fn:escapeXml(ctx)}/evaluator/compare?tenderId=${fn:escapeXml(tender.id)}">Open comparison report</a>
</div>
<%@ include file="../common/foot.jsp" %>