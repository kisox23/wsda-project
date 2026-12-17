<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Admin Login - TechShop</title>
    <style>
        body { font-family: sans-serif; background: #f4f6f9; display: flex; justify-content: center; align-items: center; height: 100vh; }
        .box { background: #fff; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); width: 320px; }
        input { width: 100%; padding: 8px; margin: 8px 0 15px; box-sizing: border-box; }
        button { width: 100%; padding: 10px; background: #1a73e8; color: #fff; border: none; border-radius: 4px; cursor: pointer; }
        .err { color: #c5221f; font-size: 0.9rem; margin-bottom: 10px; }
    </style>
</head>
<body>
<div class="box">
    <h2>Area Amministratore</h2>
    <% if ("1".equals(request.getParameter("error"))) { %>
        <p class="err">Credenziali non valide (usa admin / admin123)</p>
    <% } %>
    <form action="${pageContext.request.contextPath}/auth" method="post">
        <label>Username</label>
        <input type="text" name="username" required>
        <label>Password</label>
        <input type="password" name="password" required>
        <button type="submit">Accedi</button>
    </form>
</div>
</body>
</html>