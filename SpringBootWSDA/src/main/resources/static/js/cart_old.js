$(document).ready(function() {
  console.log("OK RIGHT");
  let elementiCarrello = [];
  var total = 0;

  caricaCarrelloXML();

  function caricaCarrelloXML() {
    const carrelloLocale = localStorage.getItem("carrello_utente");
    if (carrelloLocale) {
      elementiCarrello = JSON.parse(carrelloLocale);
      renderizzaCarrello();
    } else {
    $.ajax({
      type: "GET",
      url: "xml/carrello.xml",
      dataType: "xml",
      success: function(xml) {
        elementiCarrello = []
        $(xml).find("elemento").each(function() {
          const elemento = {
            idProdotto: parseInt($(this).find("idProdotto").text()),
            nome: $(this).find("nome").text(),
            prezzo: parseFloat($(this).find("prezzo").text()),
            quantita: parseInt($(this).find("quantita").text()),
            immagine: $(this).find("immagine").text()
          };
          elementiCarrello.push(elemento);
        });
        renderizzaCarrello();
      },
      error: function(xhr, status, error) {
        console.error("Errore nel render del carrello: ", status, error);
        alert("Errore nel caricamento del carrello. Riprovare.");
      }
    });
  }}

  function renderizzaCarrello() {
    const $tbody =      $("#carrello-tbody");
    const $container =  $("#carrello-container");
    const $summary =    $("#carrello-summary");
    const $emptyMsg =   $("#cart-empty-msg");

    $tbody.empty();

    if (elementiCarrello === 0) {
      $container.addClass("hidden");
      $summary.addClass("hidden");
      $emptyMsg.removeClass("hidden");
      return;
    } else {
      $container.removeClass("hidden");
      $summary.removeClass("hidden");
      $emptyMsg.addClass("hidden");
    }

    total = 0;
    elementiCarrello.forEach(function (item) {
      const partial = item.prezzo * item.quantita;
      total += partial;

      const rowHTML = `
        <tr data-id="${item.idProdotto}">
          <td class="cart-item-info">
            <img src="${item.immagine}" alt="${item.nome}" class="cart-item-thumb">
              <span class="cart-item-name">${item.nome}</span>
          </td>
          <td>€ ${item.prezzo.toFixed(2)}</td>
          <td>
            <div class="qty-controls">
              <button class="btn-qty btn-minus" data-id="${item.idProdotto}">-</button>
              <span class="qty-value">${item.quantita}</span>
              <button class="btn-qty btn-plus" data-id="${item.idProdotto}">+</button>
            </div>
          </td>
          <td class="item-subtotal">€ ${partial.toFixed(2)}</td>
          <td>
            <button class="btn-delete" data-id="${item.idProdotto}">Rimuovi</button>
          </td>
        </tr>
      `;

      $tbody.append(rowHTML);
    });
    
    $("#totale-complessivo").text("€ " + total.toFixed(2));
  }

  $("#carrello-tbody").on("click", ".btn-plus", function() {
    const idProdotto = $(this).data("id");
    modificaQuantita(idProdotto, 1);
  });

  $("#carrello-tbody").on("click", ".btn-minus", function() {
    const idProdotto = $(this).data("id");
    modificaQuantita(idProdotto, -1);
  });

  function modificaQuantita(idProdotto, n) {
    const item = elementiCarrello.find(el => el.idProdotto === idProdotto);
    if (!item) return;

    const nuovaQuantita = item.quantita + n;

    if (nuovaQuantita <= 0) {
      rimuoviProdotto(idProdotto);
      return;
    }

    item.quantita = nuovaQuantita;
    renderizzaCarrello();
  }

  $("#carrello-tbody").on("click", ".btn-delete", function() {
    const idProdotto = $(this).data("id");
    rimuoviProdotto(idProdotto);
  });

  function rimuoviProdotto(idProdotto) {
    const index = elementiCarrello.findIndex(el => el.idProdotto === idProdotto);
    if (index === -1) return;

    const nomeProdotto = elementiCarrello[index].nome;
    elementiCarrello.splice(index, 1);

    // elimina da localStorage
    let carrelloLocale = JSON.parse(localStorage.getItem("carrello_utente")) || [];
    carrelloLocale = carrelloLocale.filter(p => p.idProdotto !== idProdotto);
    localStorage.setItem("carrello_utente", JSON.stringify(carrelloLocale));
    
    renderizzaCarrello();
  }

  $("#btn-checkout").on("click", function() {
    if (total === 0) alert("Nessun elemento nel carrello!");
    else alert("Checkout simulato! :)");
  })
})
