<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="My account"/>
<%@ include file="head.jsp" %>
<div class="grid g2">
  <div class="card">
    <h2>Profile</h2>
    <div class="sub">Role <strong><c:out value="${account.role}"/></strong> · member since <c:out value="${account.createdAt}"/></div>
    <form method="post" action="${fn:escapeXml(ctx)}/account/profile">
      <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
      <div class="field"><label for="f-email">Email</label><input id="f-email" type="email" value="<c:out value='${account.email}'/>" disabled><span class="hint">Email is your sign-in name and cannot be changed.</span></div>
      <div class="field"><label for="f-fullName">Full name</label><input id="f-fullName" type="text" name="fullName" value="<c:out value='${account.fullName}'/>" required></div>
      <c:if test="${account.role == 'SUPPLIER'}">
        <div class="field"><label for="f-company">Company</label><input id="f-company" type="text" name="company" value="<c:out value='${account.companyName}'/>" required></div>
        <div class="field"><label for="f-regNo">Registration no.</label><input id="f-regNo" type="text" name="regNo" value="<c:out value='${account.regNo}'/>"></div>
        <div class="field"><label for="f-taxId">Tax ID</label><input id="f-taxId" type="text" name="taxId" value="<c:out value='${account.taxId}'/>"></div>
        <div class="field"><label for="f-categories">Categories</label><input id="f-categories" type="text" name="categories" value="<c:out value='${account.categories}'/>"><span class="hint">Comma separated. Must match tender categories to be eligible.</span></div>
        <div class="field"><label for="f-phone">Phone</label><input id="f-phone" type="text" name="phone" value="<c:out value='${account.phone}'/>"></div>
        <div class="field"><label for="f-address">Address</label><input id="f-address" type="text" name="address" value="<c:out value='${account.address}'/>"></div>
      </c:if>
      <button class="btn" type="submit">Save profile</button>
    </form>
  </div>
  <div class="card">
    <h2>Change password</h2>
    <div class="sub">Passwords are stored as PBKDF2-HMAC-SHA256 hashes. Every change is recorded in the audit log.</div>
    <form method="post" action="${fn:escapeXml(ctx)}/account/password" autocomplete="off">
      <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
      <div class="field"><label for="f-currentPassword">Current password</label><input id="f-currentPassword" type="password" name="currentPassword" required></div>
      <div class="field"><label for="f-newPassword">New password</label><input id="f-newPassword" type="password" name="newPassword" minlength="8" required><span class="hint">At least 8 characters.</span></div>
      <div class="field"><label for="f-confirmPassword">Confirm new password</label><input id="f-confirmPassword" type="password" name="confirmPassword" minlength="8" required></div>
      <button class="btn" type="submit">Change password</button>
    </form>
  </div>
</div>
<%@ include file="foot.jsp" %>
