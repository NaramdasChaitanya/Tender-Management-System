<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Sign in"/>
<%@ include file="../common/head.jsp" %>
<h1>Sign in</h1>
<p class="sub">Welcome back. Use your organisation email to reach your workspace.</p>
<c:if test="${not empty error}"><div class="err"><c:out value="${error}"/></div></c:if>
<c:if test="${not empty sessionScope.flash}">
  <div class="flash ${fn:escapeXml(sessionScope.flashType)}"><c:out value="${sessionScope.flash}"/></div>
  <c:remove var="flash" scope="session"/><c:remove var="flashType" scope="session"/>
</c:if>
<form method="post" action="${fn:escapeXml(ctx)}/auth/login" id="login-form">
  <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrf)}">
  <div class="field"><label for="email">Email</label><input id="email" type="email" name="email" required autofocus autocomplete="username" placeholder="you@company.test"></div>
  <div class="field"><label for="password">Password</label><input id="password" type="password" name="password" required autocomplete="current-password"></div>
  <button class="btn" type="submit" style="width:100%;padding:11px 16px">Sign in</button>
</form>
<p class="small mt">New supplier? <a href="${fn:escapeXml(ctx)}/auth/register">Register and apply for empanelment</a></p>
<div class="card mt">
  <h2>Demo accounts</h2>
  <div class="sub" style="margin-bottom:8px">Click an account to fill the form (mock data).</div>
  <div class="demo-list">
    <button type="button" class="demo" data-email="admin@tendernova.test" data-pass="Admin@123"><span class="e">admin@tendernova.test / Admin@123</span><span class="r">Admin</span></button>
    <button type="button" class="demo" data-email="evaluator1@tendernova.test" data-pass="Eval@123"><span class="e">evaluator1@tendernova.test / Eval@123</span><span class="r">Evaluator</span></button>
    <button type="button" class="demo" data-email="acme@supplier.test" data-pass="Supplier@123"><span class="e">acme@supplier.test / Supplier@123</span><span class="r">Supplier</span></button>
    <button type="button" class="demo" data-email="scheduler@tendernova.test" data-pass="Sched@123"><span class="e">scheduler@tendernova.test / Sched@123</span><span class="r">Scheduler</span></button>
  </div>
</div>
<script>
  document.querySelectorAll('.demo').forEach(function (b) {
    b.addEventListener('click', function () {
      document.getElementById('email').value = b.dataset.email;
      document.getElementById('password').value = b.dataset.pass;
      document.getElementById('password').focus();
    });
  });
</script>
<%@ include file="../common/foot.jsp" %>
