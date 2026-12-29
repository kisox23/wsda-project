$(document).ready(function () {
    const $container = $("#ordini-list");

    $.ajax({
        type: "GET",
        url: "/api/orders",
        dataType: "xml",
        success: function (xml) {
            const $ordini = $(xml).find("order");
            if ($ordini.length === 0) {
                $("#orders-empty-msg").removeClass("hidden");
                return;
            }

            $ordini.each(function () {
                const $ordine = $(this);
                const id = $ordine.children("id").first().text();
                const data = $ordine.children("date").first().text()
                    .replace("T", " ").substring(0, 16);
                const totale = Number($ordine.children("total").first().text());
                const stato = $ordine.children("state").first().text();
                const prodotti = [];

                $ordine.children("elemento").each(function () {
                    const $elemento = $(this);
                    const prodotto = {
                        id: parseInt($elemento.children("idProdotto").text(), 10),
                        nome: $elemento.children("nome").text(),
                        prezzo: Number($elemento.children("prezzoUnitario").text()),
                        quantita: parseInt($elemento.children("quantita").text(), 10),
                        immagine: $elemento.children("immagine").text()
                    };
                    prodotti.push(prodotto);
                });

                // Il contenuto proveniente dal DB viene inserito come testo, non interpretato come HTML.
                const $card = $("<section>").addClass("controls-bar order-card")
                    .css({ flexDirection: "column", alignItems: "stretch" });
                const $header = $("<div>").css({
                    display: "flex", justifyContent: "space-between", width: "100%",
                    borderBottom: "1px solid #eee", paddingBottom: "8px"
                });
                $("<strong>").text("Ordine #" + id + " — " + data).appendTo($header);
                $("<span>").addClass("status-tag Disponibile").text(stato).appendTo($header);
                $card.append($header);

                const $list = $("<ul>").css({ margin: "10px 0 10px 20px" });
                prodotti.forEach(prodotto => {
                    $("<li>").text(
                        prodotto.quantita + " × " + prodotto.nome +
                        " (€ " + prodotto.prezzo.toFixed(2) + " cad.)"
                    ).appendTo($list);
                });
                $card.append($list);
                $("<div>").css({ alignSelf: "flex-end", fontWeight: "bold" })
                    .text("Totale pagato: € " + totale.toFixed(2)).appendTo($card);

                if (prodotti.length > 0) {
                    $("<button>").attr("type", "button")
                        .addClass("btn btn-primary btn-reorder")
                        .text("Aggiungi nuovamente al carrello")
                        .data("products", prodotti)
                        .appendTo($card);
                }

                $container.append($card);
            });
        },
        error: function () {
            alert("Errore nel caricamento dello storico ordini.");
        }
    });

    // Aggiunge al carrello tutti i prodotti dell'ordine, mantenendo le quantità acquistate.
    $container.on("click", ".btn-reorder", function () {
        const products = $(this).data("products") || [];
        const $button = $(this).prop("disabled", true);
        let index = 0;

        function addNextProduct() {
            if (index >= products.length) {
                alert("I prodotti dell'ordine sono stati aggiunti al carrello.");
                window.location.href = "cart.html";
                return;
            }

            const product = products[index++];
            $.ajax({
                type: "POST",
                url: "/api/cart/add",
                data: { productID: product.id, quantity: product.quantita },
                dataType: "xml",
                success: addNextProduct,
                error: function () {
                    $button.prop("disabled", false);
                    alert("Non è stato possibile aggiungere tutti i prodotti. Controlla il carrello.");
                }
            });
        }

        if (products.length > 0) addNextProduct();
    });
});