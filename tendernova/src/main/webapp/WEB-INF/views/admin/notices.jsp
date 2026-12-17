<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Notices"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Portal notices</h2>
  <div class="sub">Published to all suppliers on the tender listing pages.</div>
  <table>
    <thead><tr><th>Title</th><th>Notice</th><th>By</th><th>Published</th><th>Actions</th></tr></thead>
    <tbody>
      <c:forEach var="n" items="${notices}">
        <tr>
          <td><strong>${fn:escapeXml(n.title)}</strong></td>
          <td class="small">${fn:escapeXml(n.info)}</td>
          <td class="small">${fn:escapeXml(n.createdByName)}</td>
          <td class="small">${fn:escapeXml(n.createdAt)}</td>
          <td>
            <form method="post" action="${fn:escapeXml(ctx)}/admin/notices/update" class="row" style="gap:6px">
              <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
              <input type="hidden" name="id" value="${fn:escapeXml(n.id)}">
              <input type="text" name="title" aria-label="Notice title" value="${fn:escapeXml(n.title)}" style="width:120px">
              <input type="text" name="info" aria-label="Notice text" value="${fn:escapeXml(n.info)}" style="width:180px">
              <button class="btn ghost sm" type="submit">Update</button>
            </form>
            <form class="inline" method="post" action="${fn:escapeXml(ctx)}/admin/notices/delete" onsubmit="return confirm('Delete this notice?')">
              <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
              <input type="hidden" name="id" value="${fn:escapeXml(n.id)}">
              <button class="btn red sm" type="submit">Delete</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty notices}"><tr><td colspan="5" class="empty">No notices published.</td></tr></c:if>
    </tbody>
  </table>
</div>

<div class="card mt">
  <h2>Publish a notice</h2>
  <form method="post" action="${fn:escapeXml(ctx)}/admin/notices/create">
    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
    <div class="field"><label for="f-title">Title</label><input id="f-title" type="text" name="title" required></div>
    <div class="field"><label for="f-info">Notice text</label><textarea id="f-info" name="info" required></textarea></div>
    <button class="btn" type="submit">Publish notice</button>
  </form>
</div>
<%@ include file="../common/foot.jsp" %>