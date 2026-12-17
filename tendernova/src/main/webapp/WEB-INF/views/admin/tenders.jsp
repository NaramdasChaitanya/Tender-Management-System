<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Tenders"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Tender register</h2>
  <div class="sub">Create drafts, publish them and follow them through to award.</div>
  <form method="get" action="${fn:escapeXml(ctx)}/admin/tenders" class="row mb">
    <div class="field" style="margin:0"><input type="text" name="q" aria-label="Search tenders" value="${fn:escapeXml(param.q)}" placeholder="Search title, reference, category"></div>
    <div class="field" style="margin:0">
      <select name="status" aria-label="Filter by status">
        <option value="">All statuses</option>
        <option value="DRAFT">Draft</option>
        <option value="PUBLISHED">Published</option>
        <option value="CLOSED">Closed</option>
        <option value="UNDER_EVALUATION">Under evaluation</option>
        <option value="AWARDED">Awarded</option>
        <option value="CANCELLED">Cancelled</option>
      </select>
    </div>
    <button class="btn" type="submit">Filter</button>
    <a class="btn ghost" href="${fn:escapeXml(ctx)}/admin/tenders/new">New tender</a>
  </form>
  <table>
    <thead><tr><th>Reference</th><th>Title</th><th>Category</th><th>Deadline</th><th>Bids</th><th>Status</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="t" items="${tenders}">
        <tr>
          <td class="mono">${fn:escapeXml(t.refNo)}</td>
          <td><strong>${fn:escapeXml(t.title)}</strong><div class="small">${fn:escapeXml(t.location)}</div></td>
          <td>${fn:escapeXml(t.category)}</td>
          <td class="small">${fn:escapeXml(t.deadline)}</td>
          <td>${fn:escapeXml(t.bidCount)}</td>
          <td><span class="badge ${fn:escapeXml(t.status == 'PUBLISHED' ? 'green' : (t.status == 'AWARDED' ? 'violet' : (t.status == 'DRAFT' ? 'grey' : 'amber')))}">${fn:escapeXml(t.status)}</span></td>
          <td><a class="btn ghost sm" href="${fn:escapeXml(ctx)}/admin/tenders/view?id=${fn:escapeXml(t.id)}">Open</a></td>
        </tr>
      </c:forEach>
      <c:if test="${empty tenders}"><tr><td colspan="7" class="empty">No tenders match this filter.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>