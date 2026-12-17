<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Submit sealed bid"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>${fn:escapeXml(tender.title)}</h2>
  <div class="sub mono">${fn:escapeXml(tender.refNo)} · closes ${fn:escapeXml(tender.deadline)}</div>
  <div class="kv mb">
    <div class="k">Estimated value</div><div>${fn:escapeXml(tender.estimatedValue)}</div>
    <div class="k">Allowed range</div><div>${fn:escapeXml(empty tender.minBidValue ? 'No minimum' : tender.minBidValue)} – ${fn:escapeXml(empty tender.maxBidValue ? 'No maximum' : tender.maxBidValue)}</div>
  </div>
  <form method="post" action="${fn:escapeXml(ctx)}/supplier/bid" enctype="multipart/form-data">
    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
    <input type="hidden" name="tenderId" value="${fn:escapeXml(tender.id)}">
    <div class="field"><label for="f-amount">Bid amount</label><input id="f-amount" type="number" step="0.01" name="amount" required value="${fn:escapeXml(tender.estimatedValue)}"><span class="hint">The amount is sealed and hidden from evaluators until the deadline.</span></div>
    <div class="field"><label for="f-documents">Supporting documents</label><input id="f-documents" type="file" name="documents" multiple><span class="hint">Attach the technical and financial proposal. At least one document is required.</span></div>
    <button class="btn" type="submit">Submit sealed bid</button>
    <a class="btn ghost" href="${fn:escapeXml(ctx)}/supplier/tender?id=${fn:escapeXml(tender.id)}">Cancel</a>
  </form>
</div>
<%@ include file="../common/foot.jsp" %>