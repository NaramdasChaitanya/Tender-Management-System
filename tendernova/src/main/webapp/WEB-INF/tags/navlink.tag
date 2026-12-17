<%@ tag body-content="empty" pageEncoding="UTF-8" description="Sidebar link with icon and active state" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ attribute name="href" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="icon" required="true" %>
<%@ attribute name="match" required="false" description="Path prefix that marks the link active; defaults to href" %>
<%@ attribute name="exact" required="false" type="java.lang.Boolean" %>
<%@ attribute name="exclude" required="false" description="Path prefix that must NOT mark the link active" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- Views are reached by forward, so the browser's path is in the forward attribute. --%>
<c:set var="uri" value="${empty requestScope['javax.servlet.forward.request_uri'] ? pageContext.request.requestURI : requestScope['javax.servlet.forward.request_uri']}"/>
<c:set var="here" value="${empty ctx ? uri : fn:substringAfter(uri, ctx)}"/>
<c:set var="m" value="${empty match ? href : match}"/>
<c:set var="on" value="${(exact ? here == m : fn:startsWith(here, m)) and (empty exclude or not fn:startsWith(here, exclude))}"/>
<a href="${ctx}${href}" class="nav-link${on ? ' active' : ''}"${on ? ' aria-current="page"' : ''}><svg class="ico" aria-hidden="true"><use href="#i-${icon}"/></svg><span>${label}</span></a>
