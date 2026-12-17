<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Score bid"/>
<%@ include file="../common/head.jsp" %>
<div class="grid g2">
  <div class="card">
    <h2>Score ${fn:escapeXml(bid.refNo)}</h2>
    <div class="sub">${fn:escapeXml(tender.title)} · ${fn:escapeXml(bid.companyName)}</div>
    <div class="kv mb">
      <div class="k">Bid amount</div><div>${fn:escapeXml(bid.amountLabel)}</div>
      <div class="k">Eligibility</div>
      <div>
        <c:choose>
          <c:when test="${bid.eligible}"><span class="badge green">Eligible</span></c:when>
          <c:otherwise><span class="badge red">Disqualified</span></c:otherwise>
        </c:choose>
      </div>
      <div class="k">Current weighted score</div><div>${fn:escapeXml(empty bid.weightedScore ? '-' : bid.weightedScore)}</div>
    </div>
    <form method="post" action="${fn:escapeXml(ctx)}/evaluator/score">
      <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
      <input type="hidden" name="bidId" value="${fn:escapeXml(bid.id)}">
      <c:forEach var="c" items="${criteria}">
        <div class="field">
          <label for="score-${fn:escapeXml(c.id)}">${fn:escapeXml(c.name)} <span class="small">(${fn:escapeXml(c.weightPct)}% weight, max ${fn:escapeXml(c.maxScore)})</span></label>
          <input id="score-${fn:escapeXml(c.id)}" type="number" min="0" max="${fn:escapeXml(c.maxScore)}" step="1" name="score_${fn:escapeXml(c.id)}" placeholder="0 – ${fn:escapeXml(c.maxScore)}">
        </div>
        <div class="field">
          <input type="text" name="comment_${fn:escapeXml(c.id)}" placeholder="Comment for ${fn:escapeXml(c.code)}" aria-label="Comment for ${fn:escapeXml(c.name)}">
        </div>
      </c:forEach>
      <button class="btn" type="submit">Save scores</button>
      <a class="btn ghost" href="${fn:escapeXml(ctx)}/evaluator/tender?id=${fn:escapeXml(tender.id)}">Cancel</a>
    </form>
  </div>

  <div class="card">
    <h2>Eligibility results</h2>
    <div class="sub">Automatically validated when the tender closed.</div>
    <table>
      <thead><tr><th>Rule</th><th>Result</th><th>Reason</th></tr></thead>
      <tbody>
        <c:forEach var="r" items="${bid.eligibilityResults}">
          <tr>
            <td class="mono">${fn:escapeXml(r.criterionCode)}</td>
            <td><span class="badge ${fn:escapeXml(r.passed ? 'green' : 'red')}">${fn:escapeXml(r.passed ? 'PASS' : 'FAIL')}</span></td>
            <td class="small">${fn:escapeXml(r.reason)}</td>
          </tr>
        </c:forEach>
        <c:if test="${empty bid.eligibilityResults}"><tr><td colspan="3" class="empty">No eligibility run yet.</td></tr></c:if>
      </tbody>
    </table>

    <h2 class="mt">Documents</h2>
    <table>
      <thead><tr><th>File</th><th>Type</th><th>Size</th></tr></thead>
      <tbody>
        <c:forEach var="d" items="${bid.documents}">
          <tr><td>${fn:escapeXml(d.fileName)}</td><td>${fn:escapeXml(d.mimeType)}</td><td>${fn:escapeXml(d.sizeBytes)} B</td></tr>
        </c:forEach>
        <c:if test="${empty bid.documents}"><tr><td colspan="3" class="empty">No documents.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>
<%@ include file="../common/foot.jsp" %>