const API_BASE_URL = "http://localhost:8080";
const TOKEN_KEY = "logitrack_jwt_token";

let seccionActual = "productos";
let tokenJWT = localStorage.getItem(TOKEN_KEY) || "";

const datosLocales = {
  productos: [
    { id: 1, nombre: "CAMISA EN DEMIN", categoria: "ACCESORIOS", precio: 220, stockMinimo: 10 },
    { id: 2, nombre: "BAGGY REGULAR JEAN", categoria: "LOGISTICA", precio: 300, stockMinimo: 8 },
    { id: 3, nombre: "BLUSA CUT-OUT", categoria: "EDICION", precio: 250, stockMinimo: 5 }
  ],
  bodegas: [
    { id: 1, nombre: "Bodega Central", ubicacion: "Zona Franca", capacidad: 5000 },
    { id: 2, nombre: "Bodega Norte", ubicacion: "Parque Industrial", capacidad: 3200 },
    { id: 3, nombre: "Hub Express", ubicacion: "Centro", capacidad: 1500 }
  ],
  movimientos: [
    { id: 101, tipoMovimiento: "ENTRADA", fecha: "2026-12-14", observacion: "Ingreso de mercancía" },
    { id: 102, tipoMovimiento: "SALIDA", fecha: "2026-12-14", observacion: "Despacho a cliente" },
    { id: 103, tipoMovimiento: "TRANSFERENCIA", fecha: "2026-12-14", observacion: "Traslado entre bodegas" }
  ]
};

function headersAPI() {
  const h = { "Content-Type": "application/json" };
  if (tokenJWT) h["Authorization"] = `Bearer ${tokenJWT}`;
  return h;
}

async function llamarAPI(endpoint, opciones = {}) {
  const res = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...opciones,
    headers: { ...headersAPI(), ...(opciones.headers || {}) }
  });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  const txt = await res.text();
  return txt ? JSON.parse(txt) : null;
}

/* ================= MINI PANTALLA (MODAL) ================= */
function abrirMiniPantalla({ kicker, titulo, html }) {
  document.getElementById("modalKicker").textContent = kicker || "LOGITRACK";
  document.getElementById("modalTitle").textContent = titulo || "Funciones";
  document.getElementById("modalBody").innerHTML = html;

  const backdrop = document.getElementById("miniModal");
  backdrop.classList.add("open");
  backdrop.setAttribute("aria-hidden", "false");
}

function cerrarMiniPantalla() {
  const backdrop = document.getElementById("miniModal");
  backdrop.classList.remove("open");
  backdrop.setAttribute("aria-hidden", "true");
}

function abrirModalLogin() {
  if (tokenJWT) {
    abrirMiniPantalla({
      kicker: "SESIÓN ACTIVA",
      titulo: "Cuenta LogiTrack",
      html: `
        <p style="font-size:13px; margin-bottom:14px;">Tienes una sesión JWT activa en este navegador.</p>
        <button type="button" class="btn-pill full-width" id="btnCerrarSesionModal">Cerrar sesión</button>
      `
    });
    document.getElementById("btnCerrarSesionModal").addEventListener("click", () => {
      tokenJWT = "";
      localStorage.removeItem(TOKEN_KEY);
      actualizarEstadoLogin();
      cerrarMiniPantalla();
      cargarSeccion(seccionActual);
    });
    return;
  }

  abrirMiniPantalla({
    kicker: "AUTENTICACIÓN JWT",
    titulo: "Iniciar sesión",
    html: `
      <form id="formLoginModal">
        <div class="form-group">
          <label for="loginEmail">Correo o usuario</label>
          <input type="text" id="loginEmail" required placeholder="admin@logitrack.com" />
        </div>
        <div class="form-group">
          <label for="loginPass">Contraseña</label>
          <input type="password" id="loginPass" required placeholder="••••••••" />
        </div>
        <button type="submit" class="btn-pill full-width">Entrar al sistema →</button>
        <div class="modal-info-box" id="loginFeedback">Conecta con <strong>/auth/login</strong> de tu backend Spring Boot.</div>
      </form>
    `
  });

  document.getElementById("formLoginModal").addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = document.getElementById("loginEmail").value.trim();
    const password = document.getElementById("loginPass").value;
    const fb = document.getElementById("loginFeedback");

    try {
      const data = await llamarAPI("/auth/login", {
        method: "POST",
        body: JSON.stringify({ email, username: email, password })
      });
      tokenJWT = data?.token || data?.jwt || data?.accessToken || "";
      if (!tokenJWT) throw new Error("Sin token");
      localStorage.setItem(TOKEN_KEY, tokenJWT);
      actualizarEstadoLogin();
      fb.textContent = "Sesión iniciada correctamente.";
      setTimeout(() => {
        cerrarMiniPantalla();
        cargarSeccion(seccionActual);
      }, 600);
    } catch (err) {
      fb.textContent = "No se pudo iniciar sesión. Verifica credenciales, servidor o CORS.";
    }
  });
}

function abrirModalProducto(itemPreseleccionado = null) {
  abrirMiniPantalla({
    kicker: "MÓDULO PRODUCTOS",
    titulo: itemPreseleccionado ? `Gestionar: ${itemPreseleccionado.nombre}` : "Nuevo Producto",
    html: `
      <form id="formProductoModal">
        <div class="form-group">
          <label for="mProdNombre">Nombre</label>
          <input type="text" id="mProdNombre" required value="${itemPreseleccionado?.nombre || ""}" placeholder="Ej. Contenedor M" />
        </div>
        <div class="form-group">
        <label for="mProdCategoria">Categoría</label>
        <select id="mProdCategoria">
            <option value="CAMISAS">CAMISAS</option>
            <option value="PANTALONES">PANTALONES</option>
            <option value="VESTIDOS">VESTIDOS</option>
            <option value="CHAQUETAS">CHAQUETAS</option>
            <option value="CALZADO">CALZADO</option>
            <option value="ACCESORIOS">ACCESORIOS</option>
        </select>
        </div>
        <div class="form-group">
          <label for="mProdPrecio">Precio</label>
          <input type="number" step="0.01" id="mProdPrecio" required value="${itemPreseleccionado?.precio ?? ""}" placeholder="150.00" />
        </div>
        <div class="form-group">
          <label for="mProdStock">Stock mínimo</label>
          <input type="number" id="mProdStock" required value="${itemPreseleccionado?.stockMinimo ?? 5}" />
        </div>
        <button type="submit" class="btn-pill full-width">Guardar en /productos →</button>
        <div class="modal-info-box" id="prodFeedback">Envía los datos al controlador de productos.</div>
      </form>
    `
  });

  if (itemPreseleccionado?.categoria) {
    const sel = document.getElementById("mProdCategoria");
    if ([...sel.options].some((o) => o.value === itemPreseleccionado.categoria)) {
      sel.value = itemPreseleccionado.categoria;
    }
  }

  document.getElementById("formProductoModal").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
      nombre: document.getElementById("mProdNombre").value.trim(),
      categoria: document.getElementById("mProdCategoria").value,
      precio: parseFloat(document.getElementById("mProdPrecio").value),
      stockMinimo: parseInt(document.getElementById("mProdStock").value, 10)
    };
    const fb = document.getElementById("prodFeedback");

    try {
      await llamarAPI("/productos", {
        method: "POST",
        body: JSON.stringify(payload)
      });
      fb.textContent = "Producto guardado en la base de datos.";
      cargarSeccion("productos");
    } catch (err) {
      datosLocales.productos.unshift({ id: Date.now(), ...payload });
      fb.textContent = "Backend no disponible o sin token: agregado en vista local.";
      cargarSeccion("productos");
    }
  });
}

function abrirModalBodegas() {
  abrirMiniPantalla({
    kicker: "MÓDULO BODEGAS",
    titulo: "Funciones de Bodega",
    html: `
      <form id="formBodegaModal">
        <div class="form-group">
          <label for="mBodNombre">Nombre de bodega</label>
          <input type="text" id="mBodNombre" required placeholder="Bodega Principal" />
        </div>
        <div class="form-group">
          <label for="mBodUbicacion">Ubicación</label>
          <input type="text" id="mBodUbicacion" required placeholder="Zona Industrial" />
        </div>
        <div class="form-group">
          <label for="mBodCapacidad">Capacidad</label>
          <input type="number" id="mBodCapacidad" required placeholder="2000" />
        </div>
        <button type="submit" class="btn-pill full-width">Registrar en /bodegas →</button>
        <div class="modal-info-box" id="bodFeedback">Crea o consulta bodegas del inventario.</div>
      </form>
    `
  });

  document.getElementById("formBodegaModal").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
      nombre: document.getElementById("mBodNombre").value.trim(),
      ubicacion: document.getElementById("mBodUbicacion").value.trim(),
      capacidad: parseInt(document.getElementById("mBodCapacidad").value, 10)
    };
    const fb = document.getElementById("bodFeedback");

    try {
      await llamarAPI("/bodegas", {
        method: "POST",
        body: JSON.stringify(payload)
      });
      fb.textContent = "Bodega registrada en LogiTrack.";
      cargarSeccion("bodegas");
    } catch (err) {
      datosLocales.bodegas.unshift({ id: Date.now(), ...payload });
      fb.textContent = "Agregada en vista local (verifica conexión/JWT con /bodegas).";
      cargarSeccion("bodegas");
    }
  });
}

function abrirModalMovimientos() {
  abrirMiniPantalla({
    kicker: "MOVIMIENTOS & VENTAS",
    titulo: "Registrar Operación",
    html: `
      <form id="formMovModal">
        <div class="form-group">
          <label for="mMovTipo">Tipo de movimiento</label>
          <select id="mMovTipo">
            <option value="ENTRADA">ENTRADA</option>
            <option value="SALIDA">SALIDA</option>
            <option value="TRANSFERENCIA">TRANSFERENCIA</option>
          </select>
        </div>
        <div class="form-group">
          <label for="mMovObs">Observación</label>
          <input type="text" id="mMovObs" required placeholder="Detalle del movimiento o venta" />
        </div>
        <button type="submit" class="btn-pill full-width">Enviar a /movimientos →</button>
        <div class="modal-info-box" id="movFeedback">Registra entradas, salidas o transferencias.</div>
      </form>
    `
  });

  document.getElementById("formMovModal").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
      tipoMovimiento: document.getElementById("mMovTipo").value,
      observacion: document.getElementById("mMovObs").value.trim(),
      fecha: new Date().toISOString().slice(0, 10)
    };
    const fb = document.getElementById("movFeedback");

    try {
      await llamarAPI("/movimientos", {
        method: "POST",
        body: JSON.stringify(payload)
      });
      fb.textContent = "Movimiento registrado.";
      cargarSeccion("movimientos");
    } catch (err) {
      datosLocales.movimientos.unshift({ id: Date.now(), ...payload });
      fb.textContent = "Registrado en vista local.";
      cargarSeccion("movimientos");
    }
  });
}

function abrirModalCentroFunciones() {
  abrirMiniPantalla({
    kicker: "CENTRO DE CONTROL",
    titulo: "Funciones LogiTrack",
    html: `
      <div class="modal-action-list">
        <button type="button" class="btn-pill full-width" id="optProd">+ Crear o editar Producto</button>
        <button type="button" class="btn-pill full-width" id="optBod">+ Gestionar Bodegas</button>
        <button type="button" class="btn-pill full-width" id="optMov">+ Registrar Movimiento</button>
      </div>
      <div class="modal-info-box">Selecciona una acción para abrir su formulario específico.</div>
    `
  });

  document.getElementById("optProd").addEventListener("click", () => abrirModalProducto());
  document.getElementById("optBod").addEventListener("click", () => abrirModalBodegas());
  document.getElementById("optMov").addEventListener("click", () => abrirModalMovimientos());
}

async function abrirModalReportes() {
  abrirMiniPantalla({
    kicker: "AUDITORÍA & REPORTES",
    titulo: "Resumen del Sistema",
    html: `<div class="modal-info-box" id="repBox">Consultando estado de la API...</div>`
  });

  const box = document.getElementById("repBox");
  try {
    const reporte = await llamarAPI("/reportes");
    box.innerHTML = `<pre style="white-space:pre-wrap; font-family:inherit;">${JSON.stringify(reporte, null, 2)}</pre>`;
  } catch (err) {
    box.innerHTML = `
      <strong>Vista previa de métricas:</strong><br/>
      • Productos en lista: ${datosLocales.productos.length}<br/>
      • Bodegas registradas: ${datosLocales.bodegas.length}<br/>
      • Movimientos recientes: ${datosLocales.movimientos.length}
    `;
  }
}

/* ================= RENDERIZADO DE TARJETAS ================= */
function renderizarTarjetas(items) {
  const grid = document.querySelector(".cards-grid");
  if (!grid) return;
  grid.innerHTML = "";

  items.slice(0, 3).forEach((item, idx) => {
    let titulo = item.nombre || `Item #${item.id ?? idx + 1}`;
    let subtitulo = "";
    let badge = "LOGITRACK";
    let codigo = `#0${item.id ?? idx + 1}`;

    if (seccionActual === "productos") {
      subtitulo = `$${item.precio ?? 0} · Mín: ${item.stockMinimo ?? 0}`;
      badge = item.categoria || "STOCK";
    } else if (seccionActual === "bodegas") {
      subtitulo = `${item.ubicacion || "Bodega"} · Cap: ${item.capacidad ?? 0}`;
      badge = "BODEGA";
    } else if (seccionActual === "movimientos") {
      titulo = item.tipoMovimiento || "MOVIMIENTO";
      subtitulo = item.fecha || "";
      badge = "AUDITORÍA";
    }

    const art = document.createElement("article");
    art.className = "showcase-item";
    art.innerHTML = `
      <div class="card-arch">
        <span class="badge-eco">✦ ${badge}</span>
        <div class="card-graphic">${codigo}</div>
      </div>
      <div class="card-footer-info">
        <div>
          <h4>${titulo}</h4>
          <span>${subtitulo}</span>
        </div>
        <button type="button" class="btn-pill white btn-gestionar-item">Gestionar</button>
      </div>
    `;

    art.querySelector(".btn-gestionar-item").addEventListener("click", () => {
      if (seccionActual === "productos") abrirModalProducto(item);
      else if (seccionActual === "bodegas") abrirModalBodegas();
      else abrirModalMovimientos();
    });

    grid.appendChild(art);
  });
}

async function cargarSeccion(seccion = seccionActual) {
  seccionActual = seccion;

  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.tab === seccion);
  });

  const endpoints = {
    productos: "/productos",
    bodegas: "/bodegas",
    movimientos: "/movimientos"
  };

  const tag = document.querySelector(".status-tag");
  const h2 = document.querySelector(".hero-visual-box h2");

  try {
    const data = await llamarAPI(endpoints[seccion] || "/productos");
    const lista = Array.isArray(data) ? data : [];
    if (tag) tag.textContent = "API CONECTADA";
    if (h2) h2.textContent = `${lista.length} ${seccion.toUpperCase()}`;
    renderizarTarjetas(lista.length ? lista : datosLocales[seccion]);
  } catch (err) {
    const respaldo = datosLocales[seccion] || datosLocales.productos;
    if (tag) tag.textContent = "MODO VISTA PREVIA";
    if (h2) h2.textContent = `${respaldo.length} ${seccion.toUpperCase()}`;
    renderizarTarjetas(respaldo);
  }
}

function actualizarEstadoLogin() {
  const btn = document.getElementById("btnLogin");
  if (!btn) return;
  btn.innerHTML = tokenJWT
    ? `Sesión activa <span class="circle-icon">✓</span>`
    : `Iniciar sesión <span class="circle-icon">→</span>`;
}

document.addEventListener("DOMContentLoaded", () => {
  actualizarEstadoLogin();
  cargarSeccion("productos");

  document.getElementById("btnLogin").addEventListener("click", abrirModalLogin);
  document.getElementById("closeModalBtn").addEventListener("click", cerrarMiniPantalla);
  document.getElementById("btnAbrirOperaciones").addEventListener("click", abrirModalCentroFunciones);
  document.getElementById("btnAbrirReportes").addEventListener("click", abrirModalReportes);
  document.getElementById("btnNuevoProducto").addEventListener("click", () => abrirModalProducto());

  document.getElementById("miniModal").addEventListener("click", (e) => {
    if (e.target.id === "miniModal") cerrarMiniPantalla();
  });

  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => cargarSeccion(btn.dataset.tab));
  });

  document.querySelectorAll("[data-open-modal]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const mod = btn.dataset.openModal;
      if (mod === "bodegas") abrirModalBodegas();
      else abrirModalMovimientos();
    });
  });

  document.querySelectorAll(".nav-links a").forEach((link) => {
    link.addEventListener("click", (e) => {
      const mod = link.dataset.modulo;
      if (mod === "ventas") {
        e.preventDefault();
        abrirModalMovimientos();
      } else if (mod === "bodegas" || mod === "productos" || mod === "movimientos") {
        cargarSeccion(mod);
      }
    });
  });
});

async function apiRequest(endpoint, options = {}) {
  const token = localStorage.getItem(CONFIG.TOKEN_KEY);
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {})
  };

  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const response = await fetch(`${CONFIG.API_BASE_URL}${endpoint}`, {
    ...options,
    headers
  });

  if (!response.ok) {
    throw new Error(`Error ${response.status}`);
  }

  const text = await response.text();
  return text ? JSON.parse(text) : null;
}