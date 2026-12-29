<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Modifica Prodotto</title>
    <style>
        body { font-family: sans-serif; background: #f4f6f9; padding: 20px; }
        .card { background: #fff; padding: 20px; border-radius: 8px; max-width: 500px; margin: auto; }
        input, select { width: 100%; padding: 6px; margin: 5px 0 12px; box-sizing: border-box; }
        .btn { padding: 8px 14px; border: none; border-radius: 4px; cursor: pointer; color: #fff; background: #1a73e8; text-decoration: none; }
    </style>
</head>
<body>
<div class="card">
    <h2>Modifica Prodotto #${product.id}</h2>
    <form action="${pageContext.request.contextPath}/admin" method="post">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="id" value="${product.id}">
        <label>Categoria</label><input type="text" name="category" value="${product.category}" required>
        <label>Nome</label><input type="text" name="name" value="${product.name}" required>
        <label>Marca</label><input type="text" name="brand" value="${product.brand}" required>
        <label>Descrizione</label><input type="text" name="description" value="${product.description}" required>
        <label>Prezzo (€)</label><input type="number" min="0" step="0.01" name="price" value="${product.price}" required>
        <label>Immagine</label><input type="text" name="image" value="${product.image}" required>
        <label>Disponibilità</label>
        <select name="availability">
            <option value="Disponibile" ${product.availability == 'Disponibile' ? 'selected' : ''}>Disponibile</option>
            <option value="Esaurito" ${product.availability == 'Esaurito' ? 'selected' : ''}>Esaurito</option>
        </select>
        <label>Quantità Magazzino</label><input type="number" min="0" name="stockQuantity" value="${product.stockQuantity}" required>
        <button type="submit" class="btn">Aggiorna</button>
        <a href="${pageContext.request.contextPath}/admin" class="btn" style="background:#777;">Annulla</a>
    </form>
</div>
</body>
</html>