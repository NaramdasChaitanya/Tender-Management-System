<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Deadline scheduler"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Deadline service</h2>
  <div class="sub">Runs automatically every 30 seconds. You can also trigger a sweep manually.</div>
  <div class="kv mb">
    <div class="k">Service</div><div>${fn:escapeXml(sessionScope.user.serviceName)}</div>
    <div class="k">Operation</div><div>Close expired tenders, unseal bids, validate eligibility</div>
  </div>
  <form method="post" action="${fn:escapeXml(ctx)}/scheduler/run">
    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
    <button class="btn" type="submit">Run due jobs now</button>
  </form>
</div>

<div class="card mt">
  <h2>Deadline jobs</h2>
  <div class="sub">Every published tender has one closing job.</div>
  <table>
    <thead><tr><th>#</th><th>Tender</th><th>Job</th><th>Due</th><th>Executed</th><th>Status</th></tr></thead>
    <tbody>
      <c:forEach var="j" items="${jobs}">
        <tr>
          <td>${fn:escapeXml(j.id)}</td>
          <td><strong>${fn:escapeXml(j.tenderRef)}</strong><div class="small">${fn:escapeXml(j.tenderTitle)}</div></td>
          <td class="mono">${fn:escapeXml(j.jobType)}</td>
          <td class="small">${fn:escapeXml(j.dueAt)}</td>
          <td class="small">${fn:escapeXml(empty j.executedAt ? '-' : j.executedAt)}</td>
          <td><span class="badge ${fn:escapeXml(j.status == 'PENDING' ? 'amber' : (j.status == 'EXECUTED' ? 'green' : 'grey'))}">${fn:escapeXml(j.status)}</span></td>
        </tr>
      </c:forEach>
      <c:if test="${empty jobs}"><tr><td colspan="6" class="empty">No jobs scheduled.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>