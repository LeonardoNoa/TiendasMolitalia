'use strict';

// ============================================================
// CONFIGURACIÓN GENERAL
// ============================================================
const IGV_RATE = 0.18;        // IGV 18% (Perú)
const TOAST_MS = 2500;        // duración del aviso flotante
const REDIRECT_MS = 900;      // espera antes de volver al inicio tras comprar
const PRECIO_BAJO = 2;        // filtro "Menos de S/ 2"
const PRECIO_ALTO = 5;        // filtro "Más de S/ 5"

// Imagen de respaldo en línea: no necesita archivo ni internet
const IMAGEN_POR_DEFECTO =
  "data:image/svg+xml;charset=UTF-8," +
  encodeURIComponent(
    "<svg xmlns='http://www.w3.org/2000/svg' width='70' height='70'>" +
    "<rect width='70' height='70' fill='#f8f9fa'/>" +
    "<text x='35' y='40' font-family='Arial,sans-serif' font-size='10' " +
    "fill='#6c757d' text-anchor='middle'>Sin imagen</text></svg>"
  );

// Estado compartido de filtros y búsqueda del catálogo
const estadoCatalogo = {
  categorias: [],
  marca: false,
  precio: "all",
  texto: ""
};

let toastTimer = null;

// ============================================================
// UTILIDADES
// ============================================================

// Escapa texto antes de insertarlo en HTML (evita romper la tarjeta)
function escapeHtml(texto) {
  return String(texto == null ? "" : texto)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

// Lee el carrito guardado; si el localStorage está corrupto, no rompe la página
function cart() {
  try {
    const data = localStorage.getItem("cart");
    const items = data ? JSON.parse(data) : [];
    return Array.isArray(items) ? items : [];
  } catch (error) {
    console.warn("Carrito local corrupto; se reinicia.", error);
    localStorage.removeItem("cart");
    return [];
  }
}

// Guarda el carrito y actualiza el contador del menú
function saveCart(data) {
  localStorage.setItem("cart", JSON.stringify(data));
  updateCount();
}

// Contador total de unidades en el ícono "Carrito"
function updateCount() {
  const items = cart();
  const totalUnidades = items.reduce((s, i) => s + (Number(i.qty) || 1), 0);
  document.querySelectorAll(".cart-count").forEach(el => {
    el.textContent = totalUnidades > 0 ? ` (${totalUnidades})` : "";
  });
}

// Muestra el aviso flotante (toast)
function message(text) {
  const toast = document.getElementById("toast");
  if (!toast) return;
  toast.textContent = text;
  toast.classList.add("show");
  if (toastTimer) clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("show"), TOAST_MS);
}

// ============================================================
// AGREGAR PRODUCTO DESDE INICIO Y CATÁLOGO
// ============================================================

// Botón "Agregar": lee la tarjeta más cercana (funciona en ambas páginas)
function agregarAlCarrito(boton) {
  const id = boton.getAttribute("data-id");
  if (!id) {
    message("No se pudo identificar el producto");
    return;
  }

  const tarjeta = boton.closest(".product-card");
  let nombre = "Producto";
  let precio = 0;
  let imagen = IMAGEN_POR_DEFECTO;

  if (tarjeta) {
    const nombreEl = tarjeta.querySelector(".product-name");
    if (nombreEl) nombre = nombreEl.textContent.trim();

    const precioEl = tarjeta.querySelector(".price");
    if (precioEl) {
      precio = parseFloat(precioEl.textContent.replace(/[^0-9.]/g, "")) || 0;
    }

    const imgEl = tarjeta.querySelector("img");
    if (imgEl && (imgEl.currentSrc || imgEl.src)) {
      imagen = imgEl.currentSrc || imgEl.src;
    }
  }

  const items = cart();
  const idx = items.findIndex(i => String(i.id) === String(id));

  if (idx >= 0) {
    items[idx].qty = (Number(items[idx].qty) || 1) + 1;
  } else {
    items.push({
      id: String(id),
      nombre: nombre,
      precio: Number(precio) || 0,
      imagen: imagen,
      qty: 1
    });
  }

  saveCart(items);
  message(`${nombre} agregado ✅`);
}

// Alias por si algún botón antiguo usa addProduct(id)
function addProduct(id) {
  const tarjeta = document.querySelector(
    `.product-column[data-id="${id}"], .product-card [data-id="${id}"]`
  );
  const boton = tarjeta ? tarjeta.querySelector("button[data-id]") : null;
  if (boton) agregarAlCarrito(boton);
  else message("No se encontró el producto");
}

// ============================================================
// PÁGINA DEL CARRITO — lista con cantidades y resumen
// ============================================================

function renderCart() {
  const container = document.getElementById("cart-items");
  if (!container) return;

  const items = cart();

  if (items.length === 0) {
    container.innerHTML = `
      <div class="text-center p-5">
        <p class="lead">Tu carrito está vacío 🛒</p>
        <a href="/catalogo" class="btn-red mt-3">Ir al Catálogo</a>
      </div>`;
    updateSummary(0);
    return;
  }

  let subtotalGeneral = 0;
  let html = "";

  items.forEach(item => {
    const precio = Number(item.precio) || 0;
    const qty = Number(item.qty) || 1;
    const subtotal = precio * qty;
    subtotalGeneral += subtotal;

    const nombreSeguro = escapeHtml(item.nombre || "Producto");
    const imagenSegura = escapeHtml(item.imagen || IMAGEN_POR_DEFECTO);

    html += `
      <div class="cart-item d-flex align-items-center justify-content-between py-3 border-bottom">
        <div class="d-flex align-items-center gap-3" style="flex: 2;">
          <img
            src="${imagenSegura}"
            alt="${nombreSeguro}"
            style="width: 70px; height: 70px; object-fit: contain; border-radius: 8px; background: #f8f9fa; padding: 4px;"
            onerror="this.onerror=null;this.src='${IMAGEN_POR_DEFECTO}';"
          />
          <div>
            <h5 class="mb-1 fw-bold">${nombreSeguro}</h5>
            <p class="mb-0 text-muted">S/ ${precio.toFixed(2)} c/u</p>
          </div>
        </div>

        <div class="d-flex align-items-center justify-content-center gap-2" style="flex: 1;">
          <button type="button" aria-label="Quitar una unidad"
            onclick="changeQty('${item.id}', -1)"
            style="width: 32px; height: 32px; border: none; background: #e9ecef; border-radius: 6px; font-weight: bold; cursor: pointer;">−</button>
          <span style="min-width: 30px; text-align: center; font-weight: 600;">${qty}</span>
          <button type="button" aria-label="Agregar una unidad"
            onclick="changeQty('${item.id}', 1)"
            style="width: 32px; height: 32px; border: none; background: #e9ecef; border-radius: 6px; font-weight: bold; cursor: pointer;">+</button>
        </div>

        <div style="flex: 1; text-align: right;">
          <strong>S/ ${subtotal.toFixed(2)}</strong>
        </div>
      </div>`;
  });

  container.innerHTML = html;
  updateSummary(subtotalGeneral);
}

// Aumenta / disminuye la cantidad; si llega a 0 elimina el producto
function changeQty(id, delta) {
  const items = cart();
  const idx = items.findIndex(i => String(i.id) === String(id));
  if (idx < 0) return;

  items[idx].qty = (Number(items[idx].qty) || 1) + delta;
  if (items[idx].qty <= 0) {
    items.splice(idx, 1);
  }

  saveCart(items);
  renderCart();
}

// Resumen: Subtotal → IGV 18% → Total
function updateSummary(subtotal) {
  const seguro = Number(subtotal) || 0;
  const igv = seguro * IGV_RATE;
  const total = seguro + igv;
  const fmt = v => `S/ ${v.toFixed(2)}`;

  const subtotalEl = document.getElementById("subtotal");
  const igvEl = document.getElementById("igv");
  const totalEl = document.getElementById("total");
  const btnComprar = document.getElementById("btn-finalizar");

  if (subtotalEl) subtotalEl.textContent = fmt(seguro);
  if (igvEl) igvEl.textContent = fmt(igv);
  if (totalEl) totalEl.textContent = fmt(total);
  if (btnComprar) btnComprar.disabled = seguro <= 0;
}

// Finaliza la compra: limpia el carrito y vuelve al inicio
function finishPurchase() {
  if (cart().length === 0) {
    message("El carrito está vacío");
    return;
  }
  localStorage.removeItem("cart");
  updateCount();
  message("¡Compra realizada con éxito! ✅");
  renderCart();
  setTimeout(() => { window.location.href = "/"; }, REDIRECT_MS);
}

// ============================================================
// FILTROS, ORDEN Y BÚSQUEDA DEL CATÁLOGO
// ============================================================

// Lee las casillas y radios del panel de filtros
function leerFiltros() {
  estadoCatalogo.categorias = [
    document.getElementById("cat-abarrotes")?.checked ? "abarrotes" : null,
    document.getElementById("cat-golosinas")?.checked ? "golosinas" : null,
    document.getElementById("cat-mascotas")?.checked ? "mascotas" : null,
    document.getElementById("cat-ofertas")?.checked ? "ofertas" : null
  ].filter(Boolean);

  estadoCatalogo.marca = !!document.getElementById("brand-molitalia")?.checked;

  const precioEl = document.querySelector('input[name="price"]:checked');
  estadoCatalogo.precio = precioEl ? precioEl.value : "all";
}

// Aplica filtros de categoría/marca/precio + texto de búsqueda juntos
function actualizarVisibilidad() {
  const contenedor = document.getElementById("products-container");
  if (!contenedor) return;

  let contador = 0;
  contenedor.querySelectorAll(".product-column").forEach(tarjeta => {
    const categoria = tarjeta.dataset.category || "";
    const marca = tarjeta.dataset.brand || "";
    const precioProd = parseFloat(tarjeta.dataset.price) || 0;
    const nombre = (tarjeta.dataset.name || "").toLowerCase();
    let mostrar = true;

    if (estadoCatalogo.categorias.length > 0 &&
        !estadoCatalogo.categorias.includes(categoria)) {
      mostrar = false;
    }
    if (mostrar && estadoCatalogo.marca && marca !== "Molitalia") mostrar = false;
    if (mostrar && estadoCatalogo.precio === "low" && precioProd >= PRECIO_BAJO) mostrar = false;
    if (mostrar && estadoCatalogo.precio === "mid" &&
        (precioProd < PRECIO_BAJO || precioProd > PRECIO_ALTO)) mostrar = false;
    if (mostrar && estadoCatalogo.precio === "high" && precioProd <= PRECIO_ALTO) mostrar = false;
    if (mostrar && estadoCatalogo.texto && !nombre.includes(estadoCatalogo.texto)) mostrar = false;

    tarjeta.style.display = mostrar ? "block" : "none";
    if (mostrar) contador++;
  });

  const contadorEl = document.getElementById("product-count");
  if (contadorEl) contadorEl.textContent = `${contador} productos encontrados`;
}

// Botón "Aplicar Filtros" (también lo llama el catálogo al cargar la página)
function aplicarFiltros() {
  leerFiltros();
  actualizarVisibilidad();
}

function ordenarProductos() {
  const select = document.getElementById("sort-select");
  const contenedor = document.getElementById("products-container");
  if (!select || !contenedor) return;

  const tarjetas = Array.from(contenedor.querySelectorAll(".product-column"));
  tarjetas.sort((a, b) => {
    const pa = parseFloat(a.dataset.price) || 0;
    const pb = parseFloat(b.dataset.price) || 0;
    if (select.value === "price-asc") return pa - pb;
    if (select.value === "price-desc") return pb - pa;
    return 0;
  });
  tarjetas.forEach(t => contenedor.appendChild(t));
}

// ============================================================
// INICIALIZACIÓN AL CARGAR LA PÁGINA
// ============================================================

document.addEventListener("DOMContentLoaded", () => {
  updateCount();

  const btnAplicar = document.getElementById("btn-aplicar");
  if (btnAplicar) btnAplicar.addEventListener("click", aplicarFiltros);

  const selectOrden = document.getElementById("sort-select");
  if (selectOrden) selectOrden.addEventListener("change", ordenarProductos);

  if (document.getElementById("cart-items")) renderCart();

  const searchInput = document.getElementById("searchInput");
  if (searchInput) {
    searchInput.addEventListener("input", () => {
      estadoCatalogo.texto = searchInput.value.trim().toLowerCase();
      actualizarVisibilidad();
    });
  }
});