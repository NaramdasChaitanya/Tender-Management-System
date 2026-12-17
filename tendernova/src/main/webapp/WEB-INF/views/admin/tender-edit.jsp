<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Edit tender"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Edit ${fn:escapeXml(tender.refNo)}</h2>
  <div class="sub">Awarded tenders can no longer be edited.</div>
  <form method="post" action="${fn:escapeXml(ctx)}/admin/tenders/update">
    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
    <input type="hidden" name="id" value="${fn:escapeXml(tender.id)}">
    <div class="grid g2">
      <div class="field"><label for="f-title">Title</label><input id="f-title" type="text" name="title" value="${fn:escapeXml(tender.title)}" required></div>
      <div class="field"><label for="f-category">Category</label><input id="f-category" type="text" name="category" value="${fn:escapeXml(tender.category)}" required></div>
      <div class="field"><label for="f-location">Location</label><input id="f-location" type="text" name="location" value="${fn:escapeXml(tender.location)}"></div>
      <div class="field"><label for="f-deadline">Deadline</label><input id="f-deadline" type="datetime-local" name="deadline" value="${fn:escapeXml(tender.deadline)}" required></div>
      <div class="field"><label for="f-estimatedValue">Estimated value</label><input id="f-estimatedValue" type="number" step="0.01" name="estimatedValue" value="${fn:escapeXml(tender.estimatedValue)}" required></div>
      <div class="field"><label for="f-minBidValue">Minimum bid value</label><input id="f-minBidValue" type="number" step="0.01" name="minBidValue" value="${fn:escapeXml(tender.minBidValue)}"></div>
      <div class="field"><label for="f-maxBidValue">Maximum bid value</label><input id="f-maxBidValue" type="number" step="0.01" name="maxBidValue" value="${fn:escapeXml(tender.maxBidValue)}"></div>
    </div>
    <div class="field"><label for="f-description">Description</label><textarea id="f-description" name="description">${fn:escapeXml(tender.description)}</textarea></div>
    <button class="btn" type="submit">Save changes</button>
    <a class="btn ghost" href="${fn:escapeXml(ctx)}/admin/tenders/view?id=${fn:escapeXml(tender.id)}">Cancel</a>
  </form>
</div>
<%@ include file="../common/foot.jsp" %>