$(document).ready(function () {
    const params = new URLSearchParams(window.location.search);
    const orderId = params.get("id");
    const total = Number(params.get("total"));

    if (!orderId || !Number.isFinite(total)) {
        $("#order-id").text("Non disponibile");
        $("#order-total").text("Consulta lo storico per verificare l'ordine.");
        return;
    }

    $("#order-id").text("#" + orderId);
    $("#order-total").text("€ " + total.toFixed(2));
});