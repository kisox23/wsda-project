$(document).ready(function () {

    $.ajax({
        type: "GET",
        url: "/api/orders",
        dataType: "xml",
        success: function (xml) {
            const $ordini = $(xml).find("ordine");
            const $container = $("#ordini-list");
            const $emptyMsg = $("#orders-empty-msg");

            if ($ordini.length === 0) {
                $emptyMsg.removeClass("hidden");
                return;
            }

            $ordini.each(function () {
                const id = $(this).find("id").first().text();
                const data = $(this).find("data").first().text().replace("T", " ").substring(0, 16);
                const totale = parseFloat($(this).find("totale").first().text()).toFixed(2);
                const stato = $(this).find("stato").first().text();

                let righeProdotti = "";
                $(this).find("elemento").each(function () {
                    const nome = $(this).find("nome").text();
                    const qty = $(this).find("quantita").text();
                    const prezzo = parseFloat($(this).find("prezzoUnitario").text()).toFixed(2);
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
