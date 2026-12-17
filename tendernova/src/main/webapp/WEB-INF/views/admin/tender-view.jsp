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
      <div class="k">Published</div><div>${fn:escapeXml(empty tender.publishDate ? '-' : tender.publishDate)}</div>
      <div class="k">Deadline</div><div>${fn:escapeXml(tender.deadline)}</div>
      <div class="k">Opened</div><div>${fn:escapeXml(empty tender.openingDate ? '-' : tender.openingDate)}</div>
      <div class="k">Created by</div><div>${fn:escapeXml(tender.createdByName)}</div>
    </div>
    <p class="mt">${fn:escapeXml(tender.description)}</p>

    <div class="row mt">
      <c:if test="${tender.status == 'DRAFT'}">
        <form class="inline" method="post" action="${fn:escapeXml(ctx)}/admin/tenders/publish">
          <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
          <input type="hidden" name="id" value="${fn:escapeXml(tender.id)}">
          <button class="btn green" type="submit">Publish tender</button>
        </form>
        <a class="btn ghost" href="${fn:escapeXml(ctx)}/admin/tenders/edit?id=${fn:escapeXml(tender.id)}">Edit draft</a>
      </c:if>
      <c:if test="${tender.status == 'PUBLISHED'}">
        <form class="inline" method="post" action="${fn:escapeXml(ctx)}/admin/tenders/close">
          <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
          <input type="hidden" name="id" value="${fn:escapeXml(tender.id)}">
          <button class="btn amber" type="submit" onclick="return confirm('Close this tender now and unseal all bids?')">Close now</button>
        </form>
        <a class="btn ghost" href="${fn:escapeXml(ctx)}/admin/tenders/edit?id=${fn:escapeXml(tender.id)}">Edit</a>
      </c:if>
      <a class="btn ghost" href="${fn:escapeXml(ctx)}/admin/tenders">Back to register</a>
    </div>
  </div>

  <div class="card">
    <h2>Eligibility criteria</h2>
    <div class="sub">Validated automatically when the tender closes.</div>
    <table>
      <thead><tr><th>Code</th><th>Rule</th></tr></thead>
      <tbody>
        <c:forEach var="c" items="${tender.eligibilityCriteria}">
          <tr><td class="mono">${fn:escapeXml(c.code)}</td><td class="small">${fn:escapeXml(c.description)}</td></tr>
        </c:forEach>
      </tbody>
    </table>
    <h2 class="mt">Evaluation criteria</h2>
    <table>
      <thead><tr><th>Code</th><th>Criterion</th><th>Weight</th></tr></thead>
      <tbody>
        <c:forEach var="c" items="${tender.evaluationCriteria}">
          <tr><td class="mono">${fn:escapeXml(c.code)}</td><td>${fn:escapeXml(c.name)}</td><td>${fn:escapeXml(c.weightPct)}%</td></tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</div>

<div class="card mt">
  <h2>Bids (${fn:escapeXml(empty bids ? 0 : bids.size())})</h2>
  <div class="sub">Amounts stay sealed until the tender closes, then the eligibility check runs and evaluators score the bids.</div>
  <table>
    <thead><tr><th>Bid</th><th>Supplier</th><th>Amount</th><th>Submitted</th><th>Eligibility</th><th>Weighted score</th><th>Status</th><th>Award</th></tr></thead>
    <tbody>
      <c:forEach var="b" items="${bids}">
        <tr>
          <td class="mono">${fn:escapeXml(b.refNo)}<div class="small">rev ${fn:escapeXml(b.currentRevision)}</div></td>
          <td><strong>${fn:escapeXml(b.companyName)}</strong><div class="small">${fn:escapeXml(b.supplierName)}</div></td>
          <td>${fn:escapeXml(b.amountLabel)}</td>
          <td class="small">${fn:escapeXml(b.submittedAt)}</td>
          <td>
            <c:choose>
              <c:when test="${empty b.eligibilityResults}"><span class="badge grey">Pending</span></c:when>
              <c:when test="${b.eligible}"><span class="badge green">Eligible</span></c:when>
              <c:otherwise><span class="badge red">Disqualified</span></c:otherwise>
            </c:choose>
          </td>
          <td>${fn:escapeXml(empty b.weightedScore ? '-' : b.weightedScore)}</td>
          <td><span class="badge ${fn:escapeXml(b.status == 'ACCEPTED' ? 'green' : (b.status == 'DISQUALIFIED' || b.status == 'REJECTED' ? 'red' : 'grey'))}">${fn:escapeXml(b.status)}</span></td>
          <td>
            <c:if test="${empty award and (tender.status == 'CLOSED' or tender.status == 'UNDER_EVALUATION') and b.status != 'WITHDRAWN' and b.status != 'DISQUALIFIED'}">
              <form method="post" action="${fn:escapeXml(ctx)}/admin/award">
                <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
                <input type="hidden" name="tenderId" value="${fn:escapeXml(tender.id)}">
                <input type="hidden" name="bidId" value="${fn:escapeXml(b.id)}">
                <input type="hidden" name="rationale" value="Best evaluated offer.">
                <button class="btn green sm" type="submit" data-confirm="Award this tender to ${fn:escapeXml(b.companyName)}?" onclick="return confirm(this.dataset.confirm)">Award</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty bids}"><tr><td colspan="8" class="empty">No bids received.</td></tr></c:if>
    </tbody>
  </table>
</div>

<c:if test="${not empty award}">
  <div class="card mt">
    <h2>Award</h2>
    <div class="sub">Issued award notice.</div>
    <div class="kv">
      <div class="k">Supplier</div><div>${fn:escapeXml(award.companyName)}</div>
      <div class="k">Winning bid</div><div class="mono">${fn:escapeXml(award.winningBidRef)}</div>
      <div class="k">Amount</div><div><strong>${fn:escapeXml(award.awardAmount)}</strong></div>
      <div class="k">Awarded by</div><div>${fn:escapeXml(award.awardedByName)}</div>
      <div class="k">Awarded at</div><div>${fn:escapeXml(award.awardedAt)}</div>
      <div class="k">Rationale</div><div>${fn:escapeXml(award.rationale)}</div>
    </div>
  </div>
</c:if>

<c:if test="${not empty comparison}">
  <div class="card mt">
    <h2>Comparison report</h2>
    <div class="sub">Generated by the evaluators.</div>
    <table>
      <thead><tr><th>Rank</th><th>Bid</th><th>Supplier</th><th>Amount</th><th>Weighted</th><th>Final</th></tr></thead>
      <tbody>
        <c:forEach var="e" items="${comparison}">
          <tr><td>${fn:escapeXml(e.rank)}</td><td class="mono">${fn:escapeXml(e.bidRef)}</td><td>${fn:escapeXml(e.companyName)}</td><td>${fn:escapeXml(e.amountVisible)}</td><td>${fn:escapeXml(e.weightedScore)}</td><td><strong>${fn:escapeXml(e.finalScore)}</strong></td></tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</c:if>

<div class="card mt">
  <h2>Tender documents</h2>
  <div class="sub">Upload the scope, BOQ and specifications that suppliers download.</div>
  <table>
    <thead><tr><th>File</th><th>Type</th><th>Size</th><th>Uploaded</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="d" items="${tender.documents}">
        <tr>
          <td>${fn:escapeXml(d.fileName)}</td><td class="small">${fn:escapeXml(d.mimeType)}</td><td class="small">${fn:escapeXml(d.sizeBytes)} B</td><td class="small">${fn:escapeXml(d.uploadedAt)}</td>
          <td><a class="btn ghost sm" href="${fn:escapeXml(ctx)}/admin/documents/download?id=${fn:escapeXml(d.id)}">Download</a></td>
        </tr>
      </c:forEach>
      <c:if test="${empty tender.documents}"><tr><td colspan="5" class="empty">No documents uploaded.</td></tr></c:if>
    </tbody>
  </table>
  <form method="post" action="${fn:escapeXml(ctx)}/admin/tenders/document" enctype="multipart/form-data" class="row mt">
    <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
    <input type="hidden" name="id" value="${fn:escapeXml(tender.id)}">
    <div class="field" style="margin:0"><input type="file" name="file" aria-label="Tender document" required></div>
    <button class="btn" type="submit">Upload document</button>
  </form>
</div>
<%@ include file="../common/foot.jsp" %>