$(document).ready(function () {
    caricaCarrello();

    function caricaCarrello() {
        $.ajax({
            type: "GET",
            url: "/api/cart",
            dataType: "xml",
            success: renderizzaCarrelloDaXml,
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
                idProdotto: parseInt($(this).find("idProdotto").text(), 10),
                nome: $(this).find("nome").text(),
                prezzoUnitario: parseFloat($(this).find("prezzoUnitario").text()),
                quantita: parseInt($(this).find("quantita").text(), 10),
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

            // Costruiamo il DOM usando .text() per non interpretare i dati dei prodotti come HTML.
            const $row = $("<tr>").attr("data-id", item.idProdotto);
            const $info = $("<td>").addClass("cart-item-info");
            $("<img>").attr({ src: item.immagine, alt: item.nome }).addClass("cart-item-thumb").appendTo($info);
            $("<span>").addClass("cart-item-name").text(item.nome).appendTo($info);
            $row.append($info);
            $row.append($("<td>").text("€ " + item.prezzoUnitario.toFixed(2)));

            const $qtyControls = $("<div>").addClass("qty-controls");
            $("<button>").attr({ type: "button", "data-id": item.idProdotto, "data-qty": item.quantita })
                .addClass("btn-qty btn-minus").text("-").appendTo($qtyControls);
            $("<span>").addClass("qty-value").text(item.quantita).appendTo($qtyControls);
            $("<button>").attr({ type: "button", "data-id": item.idProdotto, "data-qty": item.quantita })
                .addClass("btn-qty btn-plus").text("+").appendTo($qtyControls);
            $row.append($("<td>").append($qtyControls));
            $row.append($("<td>").addClass("item-subtotal").text("€ " + totaleParziale.toFixed(2)));

            const $remove = $("<button>").attr({ type: "button", "data-id": item.idProdotto })
                .addClass("btn-delete").text("Rimuovi");
            $row.append($("<td>").append($remove));
            $tbody.append($row);
        });

        $("#totale-complessivo").text("€ " + totaleComplessivo.toFixed(2));
    }

    $("#carrello-tbody").on("click", ".btn-plus", function () {
        aggiornaQuantitaServer($(this).data("id"), parseInt($(this).data("qty"), 10) + 1);
    });

    $("#carrello-tbody").on("click", ".btn-minus", function () {
        aggiornaQuantitaServer($(this).data("id"), parseInt($(this).data("qty"), 10) - 1);
    });

    function aggiornaQuantitaServer(idProdotto, nuovaQuantita) {
        $.ajax({
            type: "POST",
            url: "/api/cart/update",
            data: { productID: idProdotto, quantity: nuovaQuantita },
            dataType: "xml",
            success: renderizzaCarrelloDaXml,
            error: function () {
                alert("Errore durante l'aggiornamento della quantità.");
            }
        });
    }

    $("#carrello-tbody").on("click", ".btn-delete", function () {
        $.ajax({
            type: "POST",
            url: "/api/cart/remove",
            data: { productID: $(this).data("id") },
            dataType: "xml",
            success: renderizzaCarrelloDaXml,
            error: function () {
                alert("Errore durante la rimozione del prodotto.");
            }
        });
    });

    $("#btn-checkout").on("click", function () {
        const $button = $(this).prop("disabled", true);
        $.ajax({
            type: "POST",
            url: "/api/orders/checkout",
            dataType: "xml",
            success: function (xml) {
                const orderId = $(xml).find("id").first().text();
                const total = $(xml).find("total").first().text();
                window.location.href = "conferma.html?id=" +
                    encodeURIComponent(orderId) + "&total=" + encodeURIComponent(total);
            },
            error: function () {
                $button.prop("disabled", false);
                alert("Errore durante il checkout. Assicurati che il carrello non sia vuoto.");
            }
        });
    });
});