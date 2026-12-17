<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Suppliers"/>
<%@ include file="../common/head.jsp" %>
<div class="card">
  <h2>Registered suppliers</h2>
  <div class="sub">Suspend accounts or apply a blacklist flag. Blacklisted suppliers fail eligibility.</div>
  <table>
    <thead><tr><th>Company</th><th>Contact</th><th>Categories</th><th>Empanelment</th><th>Account</th><th>Actions</th></tr></thead>
    <tbody>
      <c:forEach var="s" items="${suppliers}">
        <tr>
          <td><strong>${fn:escapeXml(s.companyName)}</strong><div class="small mono">${fn:escapeXml(s.email)}</div></td>
          <td>${fn:escapeXml(s.fullName)}<div class="small">${fn:escapeXml(s.phone)}</div></td>
          <td class="small">${fn:escapeXml(s.categories)}</td>
          <td>
            <span class="badge ${fn:escapeXml(s.empanelmentStatus == 'APPROVED' ? 'green' : (s.empanelmentStatus == 'PENDING' ? 'amber' : 'red'))}">${fn:escapeXml(empty s.empanelmentStatus ? 'NONE' : s.empanelmentStatus)}</span>
            <c:if test="${s.blacklisted}"><span class="badge red">BLACKLISTED</span></c:if>
          </td>
          <td><span class="badge ${fn:escapeXml(s.status == 'ACTIVE' ? 'green' : 'grey')}">${fn:escapeXml(s.status)}</span></td>
          <td>
            <form class="inline" method="post" action="${fn:escapeXml(ctx)}/admin/suppliers/status">
              <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
              <input type="hidden" name="userId" value="${fn:escapeXml(s.id)}">
              <input type="hidden" name="status" value="${fn:escapeXml(s.status == 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE')}">
              <button class="btn ghost sm" type="submit">${fn:escapeXml(s.status == 'ACTIVE' ? 'Suspend' : 'Reactivate')}</button>
            </form>
            <form class="inline" method="post" action="${fn:escapeXml(ctx)}/admin/suppliers/blacklist">
              <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
              <input type="hidden" name="userId" value="${fn:escapeXml(s.id)}">
              <input type="hidden" name="blacklisted" value="${fn:escapeXml(s.blacklisted ? 'false' : 'true')}">
              <button class="btn ${fn:escapeXml(s.blacklisted ? 'ghost' : 'red')} sm" type="submit">${fn:escapeXml(s.blacklisted ? 'Clear flag' : 'Blacklist')}</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty suppliers}"><tr><td colspan="6" class="empty">No suppliers registered.</td></tr></c:if>
    </tbody>
  </table>
</div>
<%@ include file="../common/foot.jsp" %>