<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Browse tenders"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Open tenders</h2>
  <div class="sub">Download the documents, then submit a sealed bid before the deadline.</div>
  <form method="get" action="${fn:escapeXml(ctx)}/supplier/tenders" class="row mb">
    <div class="field" style="flex:1;margin:0"><input type="text" name="q" aria-label="Search tenders" value="${fn:escapeXml(q)}" placeholder="Search title, reference or category"></div>
    <button class="btn" type="submit">Search</button>
  </form>
  <table>
    <thead><tr><th>Reference</th><th>Tender</th><th>Category</th><th>Deadline</th><th>Docs</th><th>My bid</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="t" items="${tenders}">
        <tr>
          <td class="mono">${fn:escapeXml(t.refNo)}</td>
          <td><strong>${fn:escapeXml(t.title)}</strong><div class="small">${fn:escapeXml(t.location)} · est. ${fn:escapeXml(t.estimatedValue)}</div></td>
          <td>${fn:escapeXml(t.category)}</td>
          <td>${fn:escapeXml(t.deadline)}</td>
          <td>${fn:escapeXml(t.documentCount)}</td>
          <td>
            <c:choose>
              <c:when test="${t.supplierHasBid}"><span class="badge green">Submitted</span></c:when>
              <c:otherwise><span class="badge grey">Not bid</span></c:otherwise>
            </c:choose>
          </td>
          <td><a class="btn ghost sm" href="${fn:escapeXml(ctx)}/supplier/tender?id=${fn:escapeXml(t.id)}">Open</a></td>
        </tr>
      </c:forEach>
      <c:if test="${empty tenders}"><tr><td colspan="7" class="empty">No open tenders match your search.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>