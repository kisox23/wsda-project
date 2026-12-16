$(document).ready(function () {

    // Carica il carrello dal database tramite Spring Boot
    caricaCarrello();

    function caricaCarrello() {
        $.ajax({
            type: "GET",
            url: "/api/cart",
            dataType: "xml",
            success: function (xml) {
                renderizzaCarrelloDaXml(xml);
            },
            error: function (xhr, status, error) {
                console.error("Errore nel caricamento del carrello:", status, error);
                alert("Impossibile caricare il carrello dal server.");
            }
        });
    }

    function renderizzaCarrelloDaXml(xml) {
        const elementiCarrello = [];

        $(xml).find("elemento").each(function () {
            elementiCarrello.push({
                idProdotto: parseInt($(this).find("idProdotto").text()),
                nome: $(this).find("nome").text(),
                prezzoUnitario: parseFloat($(this).find("prezzoUnitario").text()),
                quantita: parseInt($(this).find("quantita").text()),
                immagine: $(this).find("immagine").text()
            });
        });

        const $tbody = $("#carrello-tbody");
        const $container = $("#carrello-container");
        const $summary = $("#carrello-summary");
        const $emptyMsg = $("#cart-empty-msg");

        $tbody.empty();

        if (elementiCarrello.length === 0) {
            $container.addClass("hidden");
            $summary.addClass("hidden");
            $emptyMsg.removeClass("hidden");
            return;
        }

        $container.removeClass("hidden");
        $summary.removeClass("hidden");
        $emptyMsg.addClass("hidden");

        let totaleComplessivo = 0;

        elementiCarrello.forEach(item => {
            const totaleParziale = item.prezzoUnitario * item.quantita;
            totaleComplessivo += totaleParziale;

            const rowHTML = `
                <tr data-id="${item.idProdotto}">
                    <td class="cart-item-info">
                        <img src="${item.immagine}" alt="${item.nome}" class="cart-item-thumb">
                        <span class="cart-item-name">${item.nome}</span>
                    </td>
                    <td>€ ${item.prezzoUnitario.toFixed(2)}</td>
                    <td>
                        <div class="qty-controls">
                            <button class="btn-qty btn-minus" data-id="${item.idProdotto}" data-qty="${item.quantita}">-</button>
                            <span class="qty-value">${item.quantita}</span>
                            <button class="btn-qty btn-plus" data-id="${item.idProdotto}" data-qty="${item.quantita}">+</button>
                        </div>
                    </td>
                    <td class="item-subtotal">€ ${totaleParziale.toFixed(2)}</td>
                    <td>
                        <button class="btn-delete" data-id="${item.idProdotto}">Rimuovi</button>
                    </td>
                </tr>
            `;
            $tbody.append(rowHTML);
        });

        $("#totale-complessivo").text("€ " + totaleComplessivo.toFixed(2));
    }

    // Incrementa quantità (+1)
    $("#carrello-tbody").on("click", ".btn-plus", function () {
        const idProdotto = $(this).data("id");
        const nuovaQty = parseInt($(this).data("qty")) + 1;
        aggiornaQuantitaServer(idProdotto, nuovaQty);
    });

    // Decrementa quantità (-1)
    $("#carrello-tbody").on("click", ".btn-minus", function () {
        const idProdotto = $(this).data("id");
        const nuovaQty = parseInt($(this).data("qty")) - 1;
        aggiornaQuantitaServer(idProdotto, nuovaQty);
    });

    function aggiornaQuantitaServer(idProdotto, nuovaQuantita) {
        $.ajax({
            type: "POST",
            url: "/api/cart/update",
            data: { productID: idProdotto, quantity: nuovaQuantita },
            dataType: "xml",
            success: function (xml) {
                renderizzaCarrelloDaXml(xml);
            },
            error: function () {
                alert("Errore durante l'aggiornamento della quantità.");
            }
        });
    }

    // Rimuovi prodotto dal database
    $("#carrello-tbody").on("click", ".btn-delete", function () {
        const idProdotto = $(this).data("id");
        $.ajax({
            type: "POST",
            url: "/api/cart/remove",
            data: { productID: idProdotto },
            dataType: "xml",
            success: function (xml) {
                renderizzaCarrelloDaXml(xml);
            },
            error: function () {
                alert("Errore durante la rimozione del prodotto.");
            }
        });
    });

    // Checkout reale: crea l'ordine nel DB, svuota il carrello e porta allo storico ordini
    $("#btn-checkout").on("click", function () {
        $.ajax({
            type: "POST",
            url: "/api/orders/checkout",
            dataType: "xml",
            success: function (xml) {
                const orderId = $(xml).find("id").first().text();
                alert("Ordine #" + orderId + " confermato con successo!");
                window.location.href = "ordini.html";
            },
            error: function () {
                alert("Errore durante il checkout. Assicurati che il carrello non sia vuoto.");
            }
        });
    });
});
