$(document).ready(function () {
  const CATALOG_API_URL = "http://localhost:8081/catalogo/api/prodotti";
  let prodottiAttuali = [];
  let prodottoModal   = null;
  console.log("READY");
  
  // Caricamento iniziale da categoria
  const categoriaIniziale = $("#select-category").val();
  caricaProdottiXML(categoriaIniziale);

  // Event listener per cambio categoria
  $("#select-category").on("change", function () {
    const XMLFile = $(this).val();
    caricaProdottiXML(XMLFile);
  });

  // EL per ricerca
  $("#input-search").on("input", function () {
    applicaFiltri();
  });

  // EL per ordinamento 
  $("#select-order").on("input", function () {
    applicaFiltri();
  });

  // Funzione AJAX per caricare l'XML 
  function caricaProdottiXML(XMLFile) {
    $.ajax({
      type: "GET",
      url: CATALOG_API_URL,
      data: { categoria: categoriaIniziale },
      dataType: "xml",
      success: function (xml) {
        prodottiAttuali = []; // reset dei prodotti 
        // cerca ogni tag "prodotto"
        $(xml).find("prodotto").each(function () {
          const prodotto = {
            id: parseInt($(this).find("id").text()),
            nome: $(this).find("nome").text(),
            descrizione: $(this).find("descrizione").text(),
            prezzo: parseFloat($(this).find("prezzo").text()),
            marca: $(this).find("marca").text(),
            immagine: $(this).find("immagine").text(),
            stock: $(this).find("disponibilita").text()
          };
          prodottiAttuali.push(prodotto);
        });
        applicaFiltri();
      },
      error: function (xhr, status, error) {
        console.error("Errore nel caricamento XML", status, error);
        alert("Si è verificato un errore.");
      }
    });
  }

  function applicaFiltri() {
    const query = $("#input-search").val().toLowerCase().trim();
    const criterion = $("#select-order").val();

    let results = prodottiAttuali.filter(function(p) {
      return  p.nome.toLowerCase().includes(query) ||
              p.marca.toLowerCase().includes(query) ||
              p.descrizione.toLowerCase().includes(query);
    });

    results.sort(function(a, b) {
      switch (criterion) {
        case "prezzo-crescente":
          return a.prezzo - b.prezzo;
        case "prezzo-decrescente":
          return b.prezzo - a.prezzo;
        case "nome-ascendente":
          return a.nome.localeCompare(b.nome);
        case "nome-discendente":
          return b.nome.localeCompare(a.nome);
        default:
          return 0;
      }
    });

    renderGrid(results);
  }

  function renderGrid(results) {
    const $grid = $("#prodotti-grid");
    const $noResults = $("#no-results");

    $grid.empty();
    
    if (results.length === 0) {
      $noResults.removeClass("hidden");
    } else {
      $noResults.addClass("hidden");
    }

    results.forEach(function(p) {
      const statusClass = p.stock === "Disponibile" ? "Disponibile" : "Esaurito";
      
      // Crea la card manualmente con gli elementi necessari e le classi per CSS
      const cardHTML = `
        <div class="card ${p.stock}" data-id="${p.id}">
          <img src="${p.immagine}" alt="${p.nome}" class="card-img">
            <div class="card-content">
              <span class="card-brand">${p.marca}</span>
              <h3 class="card-title">${p.nome}</h3>
              <p class="card-desc">${p.descrizione}</p>
              <div class="card-footer">
                <span class="card-price">€ ${p.prezzo.toFixed(2)}</span>
                <span class="status-tag ${statusClass}">${p.stock}</span>
              </div>
              <button class="btn btn-primary btn-add-cart" data-id="${p.id}">Aggiungi al carrello</button>
            </div>
        </div>`

      $grid.append(cardHTML);
    });
  }

  // EL per apertura modale e aggiunte al carrello 
  $("#prodotti-grid").on("click", ".btn-add-cart", function(e) {
    e.stopPropagation(); // previene che l'evento si propaghi più volte
    const idProdotto = $(this).data("id");
    addToCart(idProdotto);
  });

  $("#prodotti-grid").on("click", ".card", function() {
    const idProdotto = $(this).data("id");
    apriModaleDettagli(idProdotto);
  });

  function apriModaleDettagli(idProdotto) {
    const prodotto = prodottiAttuali.find(p => p.id === idProdotto);
    if (!prodotto) return;

    prodottoModal = prodotto;

    $("#modal-img").attr("src", prodotto.immagine).attr("alt", prodotto.nome);
    $("#modal-title").text(prodotto.nome);
    $("#modal-brand").text("Marca: " + prodotto.marca);
    $("#modal-desc").text(prodotto.descrizione);
    $("#modal-price").text("€ " + prodotto.prezzo.toFixed(2));

    $("#modal-dettagli").removeClass("hidden");

  }

  function chiudiModale() {
    $("#modal-dettagli").addClass("hidden");
    prodottoModal = null;
  }

  $("#modal-close").on("click", function() {
    chiudiModale();
  });

  $("#modal-dettagli").on("click", function(e) {
    if ($(e.target).is("#modal-dettagli")) chiudiModale();
  });

  $("#modal-add-btn").on("click", function() {
    if (prodottoModal) addToCart(prodottoModal.id);
    chiudiModale();
  });

  function addToCart(idProdotto) {
    $.ajax({
      type: "POST",
      url: "/api/cart/add",
      data: { productID: idProdotto, quantity: 1 },
      dataType: "xml",
      success: function (xml) {
        calcolaEAggiornaBadge(xml);
      }
    });
  }

  function aggiornaBadgeCarrello() {
    $.ajax({
      type: "GET",
      url: "/api/cart",
      dataType: "xml",
      success: function (xml) {
        calcolaEAggiornaBadge(xml);
      }
    });
  }

  function calcolaEAggiornaBadge(xml) {
    let totalePezzi = 0;
    $(xml).find("elemento").each(function () {
      totalePezzi += parseInt($(this).find("quantita").text()) || 0;
    });
    $("#cart-count-badge").text(totalePezzi);
  }
  
  aggiornaBadgeCarrello();
});
