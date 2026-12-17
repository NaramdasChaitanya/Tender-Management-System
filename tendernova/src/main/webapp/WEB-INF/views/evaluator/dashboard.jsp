<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Evaluation queue"/>
<%@ include file="../common/head.jsp" %>
<div class="grid g3 mb">
  <div class="stat"><div class="n">${fn:escapeXml(fn:length(tenders))}</div><div class="l">Tenders awaiting evaluation</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(scoredCount)}</div><div class="l">Scores you have recorded</div></div>
  <div class="stat"><div class="n">${fn:escapeXml(sessionScope.user.expertise)}</div><div class="l">Expertise</div></div>
</div>

<div class="card">
  <h2>Tenders under evaluation</h2>
  <div class="sub">Closed tenders with unsealed bids. Score every bid, then compare and rank.</div>
  <table>
    <thead><tr><th>Reference</th><th>Tender</th><th>Category</th><th>Closed</th><th>Bids</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="t" items="${tenders}">
        <tr>
          <td class="mono">${fn:escapeXml(t.refNo)}</td>
          <td><strong>${fn:escapeXml(t.title)}</strong><div class="small">${fn:escapeXml(t.location)}</div></td>
          <td>${fn:escapeXml(t.category)}</td>
          <td>${fn:escapeXml(t.deadline)}</td>
          <td>${fn:escapeXml(t.bidCount)}</td>
          <td>
            <a class="btn ghost sm" href="${fn:escapeXml(ctx)}/evaluator/tender?id=${fn:escapeXml(t.id)}">Open board</a>
            <a class="btn sm" href="${fn:escapeXml(ctx)}/evaluator/compare?tenderId=${fn:escapeXml(t.id)}">Compare bids</a>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty tenders}"><tr><td colspan="6" class="empty">No tenders are currently under evaluation.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>