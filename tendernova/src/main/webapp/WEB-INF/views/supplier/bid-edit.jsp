<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Edit bid"/>
<%@ include file="../common/head.jsp" %>
<div class="grid g2">
  <div class="card">
    <h2>Edit revision ${fn:escapeXml(bid.currentRevision + 1)}</h2>
    <div class="sub">${fn:escapeXml(tender.title)} · closes ${fn:escapeXml(tender.deadline)}</div>
    <form method="post" action="${fn:escapeXml(ctx)}/supplier/bid/edit" enctype="multipart/form-data">
      <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
      <input type="hidden" name="bidId" value="${fn:escapeXml(bid.id)}">
      <div class="field"><label for="f-amount">New bid amount</label><input id="f-amount" type="number" step="0.01" name="amount" required value="${fn:escapeXml(bid.sealedAmount)}"></div>
      <div class="field"><label for="f-documents">Add documents</label><input id="f-documents" type="file" name="documents" multiple><span class="hint">Existing documents are retained.</span></div>
      <button class="btn" type="submit">Save revision</button>
      <a class="btn ghost" href="${fn:escapeXml(ctx)}/supplier/bids">Cancel</a>
    </form>
  </div>
  <div class="card">
    <h2>Revision history</h2>
    <div class="sub">Every edit is retained for audit.</div>
    <table>
      <thead><tr><th>Rev</th><th>Amount</th><th>When</th></tr></thead>
      <tbody>
        <c:forEach var="r" items="${bid.revisions}">
          <tr><td>${fn:escapeXml(r.revisionNo)}</td><td>${fn:escapeXml(r.amountValue)}</td><td>${fn:escapeXml(r.createdAt)}</td></tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</div>
<%@ include file="../common/foot.jsp" %>