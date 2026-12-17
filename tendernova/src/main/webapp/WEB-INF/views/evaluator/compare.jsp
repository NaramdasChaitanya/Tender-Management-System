<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Compare bids"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Comparison report</h2>
  <div class="sub">${fn:escapeXml(tender.refNo)} — ${fn:escapeXml(tender.title)}</div>
  <table>
    <thead><tr><th>Rank</th><th>Bid</th><th>Supplier</th><th>Amount</th><th>Weighted score</th><th>Final score</th><th>Status</th></tr></thead>
    <tbody>
      <c:forEach var="e" items="${comparison}">
        <tr>
          <td><strong>${fn:escapeXml(e.rank)}</strong></td>
          <td class="mono">${fn:escapeXml(e.bidRef)}</td>
          <td>${fn:escapeXml(e.companyName)}</td>
          <td>${fn:escapeXml(e.amountVisible)}</td>
          <td>${fn:escapeXml(e.weightedScore)}</td>
          <td><strong>${fn:escapeXml(e.finalScore)}</strong></td>
          <td><span class="badge ${fn:escapeXml(e.status == 'ACCEPTED' ? 'green' : (e.status == 'DISQUALIFIED' ? 'red' : 'grey'))}">${fn:escapeXml(e.status)}</span></td>
        </tr>
      </c:forEach>
      <c:if test="${empty comparison}"><tr><td colspan="7" class="empty">No comparison report has been generated yet.</td></tr></c:if>
    </tbody>
  </table>
</div>

<div class="card mt">
  <h2>Live ranking</h2>
  <div class="sub">Calculated from the scores recorded so far. Highest weighted score wins; ties are broken by the lower amount.</div>
  <table>
    <thead><tr><th>#</th><th>Bid</th><th>Supplier</th><th>Amount</th><th>Weighted score</th><th>Status</th></tr></thead>
    <tbody>
      <c:forEach var="b" items="${ranking}" varStatus="i">
        <tr>
          <td>${fn:escapeXml(i.index + 1)}</td>
          <td class="mono">${fn:escapeXml(b.refNo)}</td>
          <td>${fn:escapeXml(b.companyName)}</td>
          <td>${fn:escapeXml(b.amountLabel)}</td>
          <td>${fn:escapeXml(empty b.weightedScore ? '0.00' : b.weightedScore)}</td>
          <td><span class="badge ${fn:escapeXml(b.status == 'ACCEPTED' ? 'green' : (b.status == 'DISQUALIFIED' ? 'red' : 'grey'))}">${fn:escapeXml(b.status)}</span></td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
  <form method="post" action="${fn:escapeXml(ctx)}/evaluator/compare" class="mt">
    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
    <input type="hidden" name="tenderId" value="${fn:escapeXml(tender.id)}">
    <button class="btn" type="submit">Regenerate comparison report</button>
    <a class="btn ghost" href="${fn:escapeXml(ctx)}/evaluator/tender?id=${fn:escapeXml(tender.id)}">Back to board</a>
  </form>
</div>
<%@ include file="../common/foot.jsp" %>