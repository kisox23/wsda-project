<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Gestione Catalogo - Admin</title>
    <style>
        body { font-family: sans-serif; background: #f4f6f9; padding: 20px; }
        .top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
        table { width: 100%; border-collapse: collapse; background: #fff; margin-bottom: 25px; }
        th, td { padding: 10px; border-bottom: 1px solid #ddd; text-align: left; }
        th { background: #1a73e8; color: #fff; }
        .card { background: #fff; padding: 20px; border-radius: 8px; max-width: 600px; }
        input, select { width: 100%; padding: 6px; margin: 5px 0 12px; box-sizing: border-box; }
        .btn { padding: 6px 12px; border: none; border-radius: 4px; cursor: pointer; text-decoration: none; color: #fff; background: #1a73e8; }
        .btn-del { background: #ff3b30; }
    </style>
</head>
<body>
<div class="top">
    <h1>Pannello Admin Catalogo</h1>
    <a href="${pageContext.request.contextPath}/auth" class="btn btn-del">Logout</a>
</div>

<table>
    <thead>
    <tr>
        <th>ID</th><th>Categoria</th><th>Nome</th><th>Marca</th><th>Prezzo</th><th>Disponibilità</th><th>Stock</th><th>Azioni</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="p" items="${products}">
        <tr>
            <td><c:out value="${p.id}"/></td>
            <td><c:out value="${p.category}"/></td>
            <td><c:out value="${p.name}"/></td>
            <td><c:out value="${p.brand}"/></td>
            <td>€ <c:out value="${p.price}"/></td>
            <td><c:out value="${p.availability}"/></td>
            <td><c:out value="${p.stockQuantity}"/></td>
            <td>
                <a href="${pageContext.request.contextPath}/admin?action=edit&id=${p.id}" class="btn">Modifica</a>
                <form action="${pageContext.request.contextPath}/admin" method="post" style="display:inline;">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${p.id}">
                    <button type="submit" class="btn btn-del">Elimina</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<div class="card">
    <h3>Aggiungi Nuovo Prodotto</h3>
    <form action="${pageContext.request.contextPath}/admin" method="post">
        <input type="hidden" name="action" value="create">
        <label>Categoria</label>
        <select name="category">
            <option value="elettronica">Elettronica</option>
            <option value="libri">Libri</option>
            <option value="abbigliamento">Abbigliamento</option>
        </select>
        <label>Nome</label><input type="text" name="name" required>
        <label>Marca</label><input type="text" name="brand" required>
        <label>Descrizione</label><input type="text" name="description" required>
        <label>Prezzo (€)</label><input type="number" step="0.01" min="0" name="price" required>
        <label>Percorso Immagine</label><input type="text" name="image" value="images/default.jpg" required>
        <label>Disponibilità</label>
        <select name="availability">
            <option value="Disponibile">Disponibile</option>
            <option value="Esaurito">Esaurito</option>
        </select>
        <label>Quantità Magazzino</label><input type="number" min="0" name="stockQuantity" value="10" required>
        <button type="submit" class="btn">Salva Prodotto</button>
    </form>
</div>
</body>
</html>