<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="theme-color" content="#0a403d">
  <title>${fn:escapeXml(pageTitle)} · TenderNova</title>
  <link rel="icon" type="image/svg+xml" href="${fn:escapeXml(ctx)}/assets/favicon.svg">
  <link rel="stylesheet" href="${fn:escapeXml(ctx)}/assets/app.css">
  <script>document.documentElement.classList.add('js');</script>
  <script src="${fn:escapeXml(ctx)}/assets/app.js" defer></script>
</head>
<body>
<%-- Icon sprite (stroke icons, inherit currentColor) --%>
<svg class="sprite" aria-hidden="true" focusable="false">
  <symbol id="i-home" viewBox="0 0 24 24"><path d="M3 10.5 12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z"/></symbol>
  <symbol id="i-search" viewBox="0 0 24 24"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></symbol>
  <symbol id="i-bid" viewBox="0 0 24 24"><path d="M14 3H6a1 1 0 0 0-1 1v16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V8z"/><path d="M14 3v5h5M9 13h6M9 17h6"/></symbol>
  <symbol id="i-award" viewBox="0 0 24 24"><path d="M8 4h8v5a4 4 0 0 1-8 0z"/><path d="M16 5.5h3V7a3 3 0 0 1-3 3M8 5.5H5V7a3 3 0 0 0 3 3M12 13v4M8.5 21h7M10 17h4v4h-4z"/></symbol>
  <symbol id="i-shield" viewBox="0 0 24 24"><path d="M12 3 4.5 6v6c0 4.5 3.2 7.8 7.5 9 4.3-1.2 7.5-4.5 7.5-9V6z"/><path d="m9 12 2 2 4-4"/></symbol>
  <symbol id="i-bell" viewBox="0 0 24 24"><path d="M6 16v-5a6 6 0 0 1 12 0v5l1.5 2h-15z"/><path d="M10 20.5a2 2 0 0 0 4 0"/></symbol>
  <symbol id="i-clipboard" viewBox="0 0 24 24"><rect x="5" y="4.5" width="14" height="16.5" rx="1.5"/><path d="M9 4.5V3h6v1.5M9 11.5l2 2 4-4M9 17h6"/></symbol>
  <symbol id="i-users" viewBox="0 0 24 24"><circle cx="9" cy="8" r="3.5"/><path d="M3 20a6 6 0 0 1 12 0M16 4.5a3.5 3.5 0 0 1 0 7M17.5 14.5A6 6 0 0 1 21 20"/></symbol>
  <symbol id="i-folder" viewBox="0 0 24 24"><path d="M3 6.5A1.5 1.5 0 0 1 4.5 5H9l2 2.5h8.5A1.5 1.5 0 0 1 21 9v9.5a1.5 1.5 0 0 1-1.5 1.5h-15A1.5 1.5 0 0 1 3 18.5z"/></symbol>
  <symbol id="i-megaphone" viewBox="0 0 24 24"><path d="M3 10v4h3l8 4.5v-13L6 10zM6 14l1.5 5h2.5L9 15"/><path d="M17.5 9a4 4 0 0 1 0 6"/></symbol>
  <symbol id="i-list" viewBox="0 0 24 24"><path d="M9 6h11M9 12h11M9 18h11M4.5 6h.01M4.5 12h.01M4.5 18h.01"/></symbol>
  <symbol id="i-clock" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></symbol>
  <symbol id="i-user" viewBox="0 0 24 24"><circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/></symbol>
  <symbol id="i-logout" viewBox="0 0 24 24"><path d="M15 4h3a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-3M10 8l-4 4 4 4M6 12h10"/></symbol>
  <symbol id="i-lock" viewBox="0 0 24 24"><rect x="5" y="10.5" width="14" height="10" rx="1.5"/><path d="M8 10.5V8a4 4 0 0 1 8 0v2.5"/></symbol>
  <symbol id="i-scale" viewBox="0 0 24 24"><path d="M12 3v18M7 21h10M5 7h14M5 7l-3 6a3 3 0 0 0 6 0zM19 7l-3 6a3 3 0 0 0 6 0z"/></symbol>
  <symbol id="i-menu" viewBox="0 0 24 24"><path d="M4 7h16M4 12h16M4 17h16"/></symbol>
  <symbol id="i-close" viewBox="0 0 24 24"><path d="M6 6l12 12M18 6 6 18"/></symbol>
  <symbol id="i-star"viewBox="0 0 24 24"><path d="M12 3c.8 5 2.9 7.2 8 8-5.1.8-7.2 3-8 8-.8-5-2.9-7.2-8-8 5.1-.8 7.2-3 8-8z"/></symbol>
</svg>
<c:choose>
  <c:when test="${empty sessionScope.user}">
    <div class="auth-shell">
      <section class="auth-hero">
        <a class="hero-brand" href="${fn:escapeXml(ctx)}/auth/login"><img src="${fn:escapeXml(ctx)}/assets/logo-mark.svg" alt="" width="42" height="42"><span>Tender<b>Nova</b></span></a>
        <div class="hero-copy">
          <p class="eyebrow">Procurement portal · Bidding &amp; award</p>
          <h2>Sealed bids.<br>Fair evaluation.<br><em>Transparent awards.</em></h2>
          <ul class="hero-points">
            <li><svg class="ico"><use href="#i-lock"/></svg><span>Bid amounts stay sealed and hash-stamped until the deadline closes the tender.</span></li>
            <li><svg class="ico"><use href="#i-scale"/></svg><span>Evaluators score against weighted criteria; rankings are computed, not guessed.</span></li>
            <li><svg class="ico"><use href="#i-star"/></svg><span>Every award, decision and revision is recorded in an audit trail.</span></li>
          </ul>
        </div>
        <div class="hero-foot">UEL Tender Management System · TenderNova 2.0</div>
      </section>
      <section class="auth-panel">
        <div class="auth-card">
  </c:when>
  <c:otherwise>
    <c:set var="me" value="${sessionScope.user}"/>
    <div class="layout">
      <aside class="sidebar">
        <div class="sidebar-head">
          <a class="brand" href="${fn:escapeXml(ctx)}/home"><img src="${fn:escapeXml(ctx)}/assets/logo-mark.svg" alt="" width="34" height="34"><span>Tender<b>Nova</b></span></a>
          <button type="button" class="nav-toggle" aria-controls="main-nav" aria-expanded="false" aria-label="Toggle navigation">
            <svg class="ico i-open" aria-hidden="true"><use href="#i-menu"/></svg>
            <svg class="ico i-close" aria-hidden="true"><use href="#i-close"/></svg>
          </button>
        </div>
        <div class="desk">
          <c:choose>
            <c:when test="${me.role == 'SUPPLIER'}">Supplier portal</c:when>
            <c:when test="${me.role == 'EVALUATOR'}">Evaluation desk</c:when>
            <c:when test="${me.role == 'ADMIN'}">Administration</c:when>
            <c:otherwise>Deadline service</c:otherwise>
          </c:choose>
        </div>
        <nav id="main-nav" aria-label="Main">
          <c:choose>
            <c:when test="${me.role == 'SUPPLIER'}">
              <ui:navlink href="/supplier/" exact="true" icon="home" label="Dashboard"/>
              <ui:navlink href="/supplier/tenders" match="/supplier/tender" icon="search" label="Browse tenders"/>
              <ui:navlink href="/supplier/bids" match="/supplier/bid" icon="bid" label="My bids"/>
              <ui:navlink href="/supplier/awards" icon="award" label="Award result"/>
              <ui:navlink href="/supplier/empanelment" icon="shield" label="Empanelment"/>
              <ui:navlink href="/supplier/notifications" icon="bell" label="Notifications"/>
            </c:when>
            <c:when test="${me.role == 'EVALUATOR'}">
              <ui:navlink href="/evaluator/" exclude="/evaluator/empanelment" icon="clipboard" label="Evaluation queue"/>
              <ui:navlink href="/evaluator/empanelment" icon="shield" label="Empanelment"/>
            </c:when>
            <c:when test="${me.role == 'ADMIN'}">
              <ui:navlink href="/admin/" exact="true" icon="home" label="Dashboard"/>
              <ui:navlink href="/admin/tenders" icon="folder" label="Tenders"/>
              <ui:navlink href="/admin/suppliers" icon="users" label="Suppliers"/>
              <ui:navlink href="/admin/empanelment" icon="shield" label="Empanelment"/>
              <ui:navlink href="/admin/awards" icon="award" label="Awards"/>
              <ui:navlink href="/admin/notices" icon="megaphone" label="Notices"/>
              <ui:navlink href="/admin/audit" icon="list" label="Audit log"/>
              <ui:navlink href="/admin/jobs" icon="clock" label="Deadline jobs"/>
            </c:when>
            <c:otherwise>
              <ui:navlink href="/scheduler/" icon="clock" label="Scheduler"/>
            </c:otherwise>
          </c:choose>
          <div class="nav-sep"></div>
          <ui:navlink href="/account" icon="user" label="My account"/>
        </nav>
        <div class="sidebar-foot">
          <div class="avatar" aria-hidden="true">${fn:escapeXml(fn:toUpperCase(fn:substring(me.fullName, 0, 1)))}</div>
          <div class="who-wrap">
            <div class="who"><c:out value="${me.fullName}"/></div>
            <div class="role">${fn:escapeXml(me.role)}</div>
          </div>
          <a class="signout" href="${fn:escapeXml(ctx)}/auth/logout" title="Sign out" aria-label="Sign out"><svg class="ico"><use href="#i-logout"/></svg></a>
        </div>
      </aside>
      <main class="main">
        <header class="topbar">
          <div>
            <div class="crumb">TenderNova <span>/</span>
              <c:choose>
                <c:when test="${me.role == 'SUPPLIER'}">Supplier portal</c:when>
                <c:when test="${me.role == 'EVALUATOR'}">Evaluation desk</c:when>
                <c:when test="${me.role == 'ADMIN'}">Administration</c:when>
                <c:otherwise>Deadline service</c:otherwise>
              </c:choose>
            </div>
            <h1>${fn:escapeXml(pageTitle)}</h1>
          </div>
          <div class="top-actions">
            <span class="pill"><span class="dot"></span><c:out value="${me.email}"/></span>
          </div>
        </header>
        <div class="content">
          <c:if test="${not empty sessionScope.flash}">
            <div class="flash ${fn:escapeXml(sessionScope.flashType)}" role="status"><c:out value="${sessionScope.flash}"/></div>
            <c:remove var="flash" scope="session"/>
            <c:remove var="flashType" scope="session"/>
          </c:if>
  </c:otherwise>
</c:choose>
