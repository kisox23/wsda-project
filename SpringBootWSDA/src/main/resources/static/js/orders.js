$(document).ready(function () {
    $.ajax({
        type: "GET",
        url: "/api/orders",
        dataType: "xml",
        success: function (xml) {
            const $ordini = $(xml).find("order");
            const $container = $("#ordini-list");
            const $emptyMsg = $("#orders-empty-msg");

            if ($ordini.length === 0) {
                $emptyMsg.removeClass("hidden");
                return;
            }

            $ordini.each(function () {
                const id = $(this).find("id").first().text();
                const data = $(this).find("date").first().text().replace("T", " ").substring(0, 16);
                const totale = parseFloat($(this).find("total").first().text()).toFixed(2);
                const stato = $(this).find("state").first().text();

                let righeProdotti = "";
                $(this).find("element").each(function () {
                    const nome = $(this).find("name").text();
                    const qty = $(this).find("quantity").text();
                    const prezzo = parseFloat($(this).find("unit_price").text()).toFixed(2);
                    righeProdotti += `<li>${qty}x <strong>${nome}</strong> (€ ${prezzo} cad.)</li>`;
                });

                const orderCard = `
                    <div class="controls-bar" style="flex-direction: column; align-items: flex-start;">
                        <div style="display: flex; justify-content: space-between; width: 100%; border-bottom: 1px solid #eee; padding-bottom: 8px;">
                            <span><strong>Ordine #${id}</strong> — ${data}</span>
                            <span class="status-tag Disponibile">${stato}</span>
                        </div>
                        <ul style="margin: 10px 0 10px 20px;">
                            ${righeProdotti}
                        </ul>
                        <div style="align-self: flex-end; font-weight: bold; color: #1a73e8;">
                            Totale Pagato: € ${totale}
                        </div>
                    </div>
                `;
                $container.append(orderCard);
            });
        },
        error: function () {
            alert("Errore nel caricamento dello storico ordini.");
        }
    });
});