<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Create tender"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>New tender</h2>
  <div class="sub">Saved as a draft. Publish it when the documents are ready — publishing schedules the deadline job.</div>
  <form method="post" action="${fn:escapeXml(ctx)}/admin/tenders/new">
    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
    <div class="grid g2">
      <div class="field"><label for="f-title">Title</label><input id="f-title" type="text" name="title" required></div>
      <div class="field"><label for="f-category">Category</label><input id="f-category" type="text" name="category" required placeholder="Construction"></div>
      <div class="field"><label for="f-location">Location</label><input id="f-location" type="text" name="location"></div>
      <div class="field"><label for="f-deadline">Deadline</label><input id="f-deadline" type="datetime-local" name="deadline" required></div>
      <div class="field"><label for="f-estimatedValue">Estimated value</label><input id="f-estimatedValue" type="number" step="0.01" name="estimatedValue" required></div>
      <div class="field"><label for="f-evaluation-method">Evaluation method</label><input id="f-evaluation-method" type="text" value="QCBS" disabled></div>
      <div class="field"><label for="f-minBidValue">Minimum bid value</label><input id="f-minBidValue" type="number" step="0.01" name="minBidValue"></div>
      <div class="field"><label for="f-maxBidValue">Maximum bid value</label><input id="f-maxBidValue" type="number" step="0.01" name="maxBidValue"></div>
    </div>
    <div class="field"><label for="f-description">Description</label><textarea id="f-description" name="description"></textarea></div>
    <button class="btn" type="submit">Create draft</button>
    <a class="btn ghost" href="${fn:escapeXml(ctx)}/admin/tenders">Cancel</a>
  </form>
</div>
<%@ include file="../common/foot.jsp" %>