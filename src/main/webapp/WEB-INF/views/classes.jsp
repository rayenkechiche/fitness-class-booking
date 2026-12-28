<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Classes - Fitness Class Booking</title>
</head>
<body>
    <p>Logged in as: <strong><c:out value="${sessionScope.AUTH_USER.fullName}"/></strong> (<c:out value="${sessionScope.AUTH_USER.role}"/>)</p>
    <form method="post" action="${pageContext.request.contextPath}/logout">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>"/>
        <button type="submit">Logout</button>
    </form>

    <h2>Available Classes</h2>
    <c:if test="${not empty flashMessage}">
        <p><c:out value="${flashMessage}"/></p>
    </c:if>
    <table border="1" cellpadding="6">
        <tr>
            <th>Name</th><th>Room</th><th>Capacity</th><th>Actions</th>
        </tr>
        <c:forEach var="fc" items="${classes}">
            <tr>
                <td><c:out value="${fc.name}"/></td>
                <td><c:out value="${fc.room}"/></td>
                <td><c:out value="${fc.capacity}"/></td>
                <td>
                    <form method="post" action="${pageContext.request.contextPath}/app/classes" style="display:inline;">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>"/>
                        <input type="hidden" name="action" value="book"/>
                        <input type="hidden" name="classId" value="${fc.id}"/>
                        <button type="submit">Book</button>
                    </form>
                    <form method="post" action="${pageContext.request.contextPath}/app/classes" style="display:inline;">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>"/>
                        <input type="hidden" name="action" value="waitlist"/>
                        <input type="hidden" name="classId" value="${fc.id}"/>
                        <button type="submit">Join Waitlist</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
</body>
</html>