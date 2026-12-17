<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="My bid history"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Bid history</h2>
  <div class="sub">Sealed bids, revisions and outcomes across every tender.</div>
  <table>
    <thead><tr><th>Reference</th><th>Tender</th><th>Amount</th><th>Status</th><th>Rev</th><th>Documents</th><th>Submitted</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="b" items="${bids}">
        <tr>
          <td class="mono">${fn:escapeXml(b.refNo)}</td>
          <td>${fn:escapeXml(b.tenderTitle)}<div class="small mono">${fn:escapeXml(b.tenderRef)}</div></td>
          <td>${fn:escapeXml(b.amountLabel)}</td>
          <td><span class="badge ${fn:escapeXml(b.status == 'SUBMITTED' ? 'green' : (b.status == 'WITHDRAWN' ? 'grey' : (b.status == 'ACCEPTED' ? 'green' : 'red')))}">${fn:escapeXml(b.status)}</span></td>
          <td>${fn:escapeXml(b.currentRevision)}</td>
          <td>${fn:escapeXml(b.documentsCount)}</td>
          <td>${fn:escapeXml(b.submittedAt)}</td>
          <td>
            <c:if test="${b.status == 'SUBMITTED'}">
              <a class="btn ghost sm" href="${fn:escapeXml(ctx)}/supplier/bid/edit?bidId=${fn:escapeXml(b.id)}">Edit</a>
              <form class="inline" method="post" action="${fn:escapeXml(ctx)}/supplier/bid/withdraw">
                <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
                <input type="hidden" name="bidId" value="${fn:escapeXml(b.id)}">
                <input type="hidden" name="reason" value="Withdrawn by supplier">
                <button class="btn red sm" type="submit">Withdraw</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty bids}"><tr><td colspan="8" class="empty">You have not submitted any bids yet.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>