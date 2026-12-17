<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="${tender.title}"/>
<%@ include file="../common/head.jsp" %>
<div class="grid g2">
  <div class="card">
    <h2>${fn:escapeXml(tender.title)}</h2>
    <div class="sub mono">${fn:escapeXml(tender.refNo)} · ${fn:escapeXml(tender.category)} · ${fn:escapeXml(tender.status)}</div>
    <div class="kv">
      <div class="k">Estimated value</div><div>${fn:escapeXml(tender.estimatedValue)}</div>
      <div class="k">Bid range</div><div>${fn:escapeXml(empty tender.minBidValue ? 'No minimum' : tender.minBidValue)} – ${fn:escapeXml(empty tender.maxBidValue ? 'No maximum' : tender.maxBidValue)}</div>
      <div class="k">Location</div><div>${fn:escapeXml(tender.location)}</div>
      <div class="k">Published</div><div>${fn:escapeXml(tender.publishDate)}</div>
      <div class="k">Deadline</div><div>${fn:escapeXml(tender.deadline)}</div>
      <div class="k">Evaluation</div><div>${fn:escapeXml(tender.evaluationMethod)}</div>
    </div>
    <p class="mt">${fn:escapeXml(tender.description)}</p>
  </div>

  <div class="card">
    <h2>Your bid</h2>
    <div class="sub">Sealed until the tender closes.</div>
    <c:choose>
      <c:when test="${empty ownBid}">
        <div class="empty">You have not submitted a bid for this tender.</div>
        <c:choose>
          <c:when test="${canBid}"><a class="btn" href="${fn:escapeXml(ctx)}/supplier/bid?tenderId=${fn:escapeXml(tender.id)}">Submit sealed bid</a></c:when>
          <c:otherwise><div class="err">Your empanelment must be approved before you can bid.</div></c:otherwise>
        </c:choose>
      </c:when>
      <c:otherwise>
        <div class="kv">
          <div class="k">Reference</div><div class="mono">${fn:escapeXml(ownBid.refNo)}</div>
          <div class="k">Status</div><div><span class="badge ${fn:escapeXml(ownBid.status == 'SUBMITTED' ? 'green' : (ownBid.status == 'WITHDRAWN' ? 'grey' : 'amber'))}">${fn:escapeXml(ownBid.status)}</span></div>
          <div class="k">Amount</div><div>${fn:escapeXml(ownBid.amountLabel)}</div>
          <div class="k">Revision</div><div>${fn:escapeXml(ownBid.currentRevision)}</div>
          <div class="k">Submitted</div><div>${fn:escapeXml(ownBid.submittedAt)}</div>
          <div class="k">Documents</div><div>${fn:escapeXml(ownBid.documentsCount)}</div>
        </div>
        <div class="row mt">
          <a class="btn ghost sm" href="${fn:escapeXml(ctx)}/supplier/bids">My bids</a>
          <c:if test="${ownBid.status == 'SUBMITTED'}">
            <a class="btn sm" href="${fn:escapeXml(ctx)}/supplier/bid/edit?bidId=${fn:escapeXml(ownBid.id)}">Edit bid</a>
          </c:if>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</div>

<div class="card mt">
  <h2>Tender documents</h2>
  <div class="sub">Download the scope, BOQ and specifications before bidding.</div>
  <table>
    <thead><tr><th>File</th><th>Type</th><th>Size</th><th>Uploaded</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="d" items="${tender.documents}">
        <tr>
          <td>${fn:escapeXml(d.fileName)}</td><td>${fn:escapeXml(d.mimeType)}</td><td>${fn:escapeXml(d.sizeBytes)} B</td><td>${fn:escapeXml(d.uploadedAt)}</td>
          <td><a class="btn ghost sm" href="${fn:escapeXml(ctx)}/supplier/documents/download?id=${fn:escapeXml(d.id)}">Download</a></td>
        </tr>
      </c:forEach>
      <c:if test="${empty tender.documents}"><tr><td colspan="5" class="empty">No documents uploaded yet.</td></tr></c:if>
    </tbody>
  </table>
</div>

<div class="card mt">
  <h2>Eligibility criteria</h2>
  <div class="sub">Every bid is validated against these rules when the tender closes.</div>
  <table>
    <thead><tr><th>Code</th><th>Rule</th><th>Mandatory</th></tr></thead>
    <tbody>
      <c:forEach var="c" items="${tender.eligibilityCriteria}">
        <tr><td class="mono">${fn:escapeXml(c.code)}</td><td>${fn:escapeXml(c.description)}</td><td>${fn:escapeXml(c.mandatory ? 'Yes' : 'No')}</td></tr>
      </c:forEach>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>