<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login - Fitness Class Booking</title>
</head>
<body>
    <h2>Sign In</h2>
    <c:if test="${not empty error}">
        <p style="color:red;"><c:out value="${error}"/></p>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.CSRF_TOKEN}'/>"/>
        <div>
            <label>Email: <input type="email" name="email" required/></label>
        </div>
        <div>
            <label>Password: <input type="password" name="password" required/></label>
        </div>
        <button type="submit">Login</button>
    </form>
</body>
</html>