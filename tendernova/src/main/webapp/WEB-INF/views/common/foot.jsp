<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:choose>
  <c:when test="${empty sessionScope.user}">
        </div>
      </section>
    </div>
  </c:when>
  <c:otherwise>
          <footer class="page-foot">TenderNova Procurement Portal · sealed bidding, weighted evaluation, audited awards</footer>
        </div>
      </main>
    </div>
  </c:otherwise>
</c:choose>
</body>
</html>
