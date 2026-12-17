<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Supplier registration"/>
<%@ include file="../common/head.jsp" %>
<h1>Supplier registration</h1>
<p class="sub">Register your company. An administrator must approve empanelment before you can bid.</p>
<c:if test="${not empty error}"><div class="err"><c:out value="${error}"/></div></c:if>
<form method="post" action="${fn:escapeXml(ctx)}/auth/register">
  <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
  <div class="field"><label for="f-fullName">Contact name</label><input id="f-fullName" type="text" name="fullName" required></div>
  <div class="field"><label for="f-company">Company</label><input id="f-company" type="text" name="company" required></div>
  <div class="field"><label for="f-email">Email</label><input id="f-email" type="email" name="email" required></div>
  <div class="field"><label for="f-password">Password</label><input id="f-password" type="password" name="password" minlength="8" required><span class="hint">At least 8 characters.</span></div>
  <div class="field"><label for="f-categories">Categories</label><input id="f-categories" type="text" name="categories" placeholder="Construction,Roads,Bridges"><span class="hint">Comma separated. Must match tender categories.</span></div>
  <div class="field"><label for="f-phone">Phone</label><input id="f-phone" type="text" name="phone"></div>
  <div class="field"><label for="f-address">Address</label><input id="f-address" type="text" name="address"></div>
  <button class="btn" type="submit" style="width:100%">Create account</button>
</form>
<p class="small mt"><a href="${fn:escapeXml(ctx)}/auth/login">Back to sign in</a></p>
<%@ include file="../common/foot.jsp" %>