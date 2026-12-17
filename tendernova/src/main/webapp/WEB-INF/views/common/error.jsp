<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Something went wrong · TenderNova</title>
<link rel="icon" type="image/svg+xml" href="${fn:escapeXml(pageContext.request.contextPath)}/assets/favicon.svg">
<link rel="stylesheet" href="${fn:escapeXml(pageContext.request.contextPath)}/assets/app.css"></head>
<body><div class="auth-wrap"><div class="auth-card">
<img class="logo" src="${fn:escapeXml(pageContext.request.contextPath)}/assets/logo.svg" alt="TenderNova">
<h1>Something went wrong</h1><p class="sub"><c:out value="${pageContext.exception.message}"/></p>
<a class="btn" href="${fn:escapeXml(pageContext.request.contextPath)}/home">Back to dashboard</a>
</div></div></body></html>
