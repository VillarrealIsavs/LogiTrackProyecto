// La URL del backend se toma de config.js (si no existe, usa localhost:8080)
const API_BASE_URL = (typeof CONFIG !== "undefined" && CONFIG.API_BASE_URL) || "http://localhost:8080";
const TOKEN_KEY = "logitrack_jwt_token";
const SESION_KEY = "logitrack_sesion";

// Categorías: deben ser las mismas del enum Categoria del backend
const CATEGORIAS = [
  "CAMISETAS", "PANTALONES", "CHAQUETAS", "VESTIDOS", "FALDAS",
  "SUDADERAS", "ZAPATOS", "GORRAS", "BOLSOS", "ACCESORIOS"
];

// Rutas reales del backend
const RUTAS = {
  login: "/auth/login",
  productos: "/api/producto",
  bodegas: "/api/bodega",
  movimientos: "/api/movimiento",
  ventas: "/api/venta",
  reporte: "/api/reportes/general",
  auditoria: "/api/auditoria"
};

let seccionActual = "productos";
let tokenJWT = localStorage.getItem(TOKEN_KEY) || "";
let sesion = JSON.parse(localStorage.getItem(SESION_KEY) || "null");

// Datos de muestra: solo se ven cuando no hay sesión o el servidor no responde
const datosLocales = {
  productos: [
    { id: 1, preview: true, nombre: "Camiseta básica", categoria: "CAMISETAS", precio: 45000, marca: "LogiWear" },
    { id: 2, preview: true, nombre: "Jean clásico", categoria: "PANTALONES", precio: 120000, marca: "LogiWear" },
    { id: 3, preview: true, nombre: "Gorra negra", categoria: "GORRAS", precio: 35000, marca: "LogiWear" }
  ],
  bodegas: [
    { id: 1, preview: true, nombre: "Bodega Central", ubicacion: "Zona Franca", ciudad: "Bogotá", capacidad: 5000 },
    { id: 2, preview: true, nombre: "Bodega Norte", ubicacion: "Parque Industrial", ciudad: "Medellín", capacidad: 3200 },
    { id: 3, preview: true, nombre: "Hub Express", ubicacion: "Centro", ciudad: "Cali", capacidad: 1500 }
  ],
  movimientos: [
    { id: 101, preview: true, tipoMovimiento: "ENTRADA", fecha: "2026-12-14T09:00:00", personaNombre: "Demo" },
    { id: 102, preview: true, tipoMovimiento: "SALIDA", fecha: "2026-12-14T10:00:00", personaNombre: "Demo" },
    { id: 103, preview: true, tipoMovimiento: "TRANSFERENCIA", fecha: "2026-12-14T11:00:00", personaNombre: "Demo" }
  ]
};

/* ================= UTILIDADES ================= */

// Evita que un texto de la base de datos se interprete como HTML
function esc(valor) {
  return String(valor ?? "").replace(/[&<>"']/g, (c) => (
    { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]
  ));
}

function dinero(n) {
  return "$" + Number(n ?? 0).toLocaleString("es-CO");
}

function fechaCorta(f) {
  return f ? String(f).slice(0, 16).replace("T", " ") : "";
}

function headersAPI() {
  const h = { "Content-Type": "application/json" };
  if (tokenJWT) h["Authorization"] = `Bearer ${tokenJWT}`;
  return h;
}

// Llama a la API. Si falla, lanza un Error con el mensaje que mandó el backend
async function llamarAPI(endpoint, opciones = {}) {
  let res;
  try {
    res = await fetch(`${API_BASE_URL}${endpoint}`, {
      ...opciones,
      headers: { ...headersAPI(), ...(opciones.headers || {}) }
    });
  } catch (e) {
    const err = new Error("No se pudo conectar con el servidor. ¿Está encendido el backend?");
    err.sinConexion = true;
    throw err;
  }

  const txt = await res.text();

  if (!res.ok) {
    let mensaje = `Error ${res.status}`;
    try {
      const body = JSON.parse(txt);
      if (body.errors) mensaje = Object.values(body.errors).join(" · ");
      else if (body.message) mensaje = body.message;
    } catch (e) { /* la respuesta no era JSON */ }

    // Token vencido o inválido: se limpia la sesión
    if (res.status === 401 && tokenJWT && endpoint !== RUTAS.login) cerrarSesion();

    const err = new Error(mensaje);
    err.status = res.status;
    throw err;
  }
  return txt ? JSON.parse(txt) : null;
}

function mensajeError(err) {
  if (err.status === 401) return "Debes iniciar sesión (tu sesión pudo haber vencido).";
  if (err.status === 403) return "Tu rol no tiene permiso para esta acción.";
  return err.message || "Ocurrió un error inesperado.";
}

function cerrarSesion() {
  tokenJWT = "";
  sesion = null;
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(SESION_KEY);
  actualizarEstadoLogin();
}

function esAdmin() {
  return sesion?.rol === "ADMIN";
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

// Muestra el mensaje de éxito y cierra la mini pantalla después de un momento
function exito(fb, mensaje) {
  fb.textContent = mensaje;
  setTimeout(cerrarMiniPantalla, 800);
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
        <p style="font-size:13px; margin-bottom:14px;">
          Sesión iniciada como <strong>${esc(sesion?.nombre || "usuario")}</strong> (${esc(sesion?.rol || "")}).
        </p>
        <button type="button" class="btn-pill full-width" id="btnCerrarSesionModal">Cerrar sesión</button>
      `
    });
    document.getElementById("btnCerrarSesionModal").addEventListener("click", () => {
      cerrarSesion();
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
          <label for="loginRol">Tipo de usuario</label>
          <select id="loginRol">
            <option value="ADMIN">ADMIN</option>
            <option value="EMPLEADO">EMPLEADO</option>
          </select>
        </div>
        <div class="form-group">
          <label for="loginUser">Usuario</label>
          <input type="text" id="loginUser" required placeholder="admin_isabella" />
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
    const fb = document.getElementById("loginFeedback");

    try {
      const data = await llamarAPI(RUTAS.login, {
        method: "POST",
        body: JSON.stringify({
          username: document.getElementById("loginUser").value.trim(),
          password: document.getElementById("loginPass").value,
          rol: document.getElementById("loginRol").value
        })
      });
      if (!data?.token) throw new Error("El servidor no devolvió un token");

      tokenJWT = data.token;
      sesion = { rol: data.rol, nombre: data.nombre, personaId: data.personaId };
      localStorage.setItem(TOKEN_KEY, tokenJWT);
      localStorage.setItem(SESION_KEY, JSON.stringify(sesion));

      actualizarEstadoLogin();
      fb.textContent = "Sesión iniciada correctamente.";
      setTimeout(() => {
        cerrarMiniPantalla();
        cargarSeccion(seccionActual);
      }, 600);
    } catch (err) {
      fb.textContent = err.status === 401 ? "Usuario, contraseña o tipo de usuario incorrectos." : mensajeError(err);
    }
  });
}

/* ================= PRODUCTOS ================= */
function abrirModalProducto(item = null) {
  const editando = !!item && !item.preview;
  const opcionesCategoria = CATEGORIAS
    .map((c) => `<option value="${c}" ${item?.categoria === c ? "selected" : ""}>${c}</option>`)
    .join("");

  abrirMiniPantalla({
    kicker: "MÓDULO PRODUCTOS",
    titulo: editando ? `Gestionar: ${item.nombre}` : "Nuevo producto",
    html: `
      <form id="formProductoModal">
        <div class="form-group">
          <label for="mProdNombre">Nombre</label>
          <input type="text" id="mProdNombre" required maxlength="50" value="${esc(item?.nombre)}" placeholder="Ej. Camiseta básica" />
        </div>
        <div class="form-group">
          <label for="mProdDescripcion">Descripción</label>
          <input type="text" id="mProdDescripcion" maxlength="100" value="${esc(item?.descripcion)}" placeholder="Opcional" />
        </div>
        <div class="form-group">
          <label for="mProdCategoria">Categoría</label>
          <select id="mProdCategoria">${opcionesCategoria}</select>
        </div>
        <div class="form-group">
          <label for="mProdPrecio">Precio</label>
          <input type="number" step="0.01" min="0.01" id="mProdPrecio" required value="${esc(item?.precio)}" placeholder="45000" />
        </div>
        <div class="form-group">
          <label for="mProdMarca">Marca</label>
          <input type="text" id="mProdMarca" maxlength="50" value="${esc(item?.marca)}" placeholder="Opcional" />
        </div>
        <div class="form-group">
          <label for="mProdTalla">Talla</label>
          <input type="text" id="mProdTalla" maxlength="20" value="${esc(item?.talla)}" placeholder="Opcional" />
        </div>
        <div class="form-group">
          <label for="mProdColor">Color</label>
          <input type="text" id="mProdColor" maxlength="30" value="${esc(item?.color)}" placeholder="Opcional" />
        </div>
        <button type="submit" class="btn-pill full-width">${editando ? "Actualizar producto" : "Guardar producto"} →</button>
        ${editando ? `<button type="button" class="btn-pill outline-pink full-width" id="btnEliminarProducto" style="margin-top:8px;">Eliminar producto</button>` : ""}
        <div class="modal-info-box" id="prodFeedback">${editando ? "Modifica los datos y pulsa actualizar." : "Envía los datos a " + RUTAS.productos + "."}</div>
      </form>
    `
  });

  const fb = document.getElementById("prodFeedback");

  document.getElementById("formProductoModal").addEventListener("submit", async (e) => {
    e.preventDefault();
    const vacioANull = (id) => document.getElementById(id).value.trim() || null;
    const payload = {
      nombre: document.getElementById("mProdNombre").value.trim(),
      descripcion: vacioANull("mProdDescripcion"),
      categoria: document.getElementById("mProdCategoria").value,
      precio: parseFloat(document.getElementById("mProdPrecio").value),
      marca: vacioANull("mProdMarca"),
      talla: vacioANull("mProdTalla"),
      color: vacioANull("mProdColor")
    };

    try {
      await llamarAPI(editando ? `${RUTAS.productos}/${item.id}` : RUTAS.productos, {
        method: editando ? "PUT" : "POST",
        body: JSON.stringify(payload)
      });
      exito(fb, editando ? "Producto actualizado." : "Producto guardado en la base de datos.");
      cargarSeccion("productos");
    } catch (err) {
      fb.textContent = mensajeError(err);
    }
  });

  if (editando) {
    document.getElementById("btnEliminarProducto").addEventListener("click", async () => {
      if (!confirm(`¿Eliminar el producto "${item.nombre}"?`)) return;
      try {
        await llamarAPI(`${RUTAS.productos}/${item.id}`, { method: "DELETE" });
        cerrarMiniPantalla();
        cargarSeccion("productos");
      } catch (err) {
        fb.textContent = mensajeError(err);
      }
    });
  }
}

/* ================= BODEGAS ================= */
function abrirModalBodegas(item = null) {
  const editando = !!item && !item.preview;

  abrirMiniPantalla({
    kicker: "MÓDULO BODEGAS",
    titulo: editando ? `Gestionar: ${item.nombre}` : "Nueva bodega",
    html: `
      <form id="formBodegaModal">
        <div class="form-group">
          <label for="mBodNombre">Nombre de bodega</label>
          <input type="text" id="mBodNombre" required maxlength="100" value="${esc(item?.nombre)}" placeholder="Bodega Principal" />
        </div>
        <div class="form-group">
          <label for="mBodUbicacion">Ubicación</label>
          <input type="text" id="mBodUbicacion" required maxlength="150" value="${esc(item?.ubicacion)}" placeholder="Zona Industrial" />
        </div>
        <div class="form-group">
          <label for="mBodCiudad">Ciudad</label>
          <input type="text" id="mBodCiudad" required maxlength="80" value="${esc(item?.ciudad)}" placeholder="Bogotá" />
        </div>
        <div class="form-group">
          <label for="mBodCapacidad">Capacidad</label>
          <input type="number" min="1" id="mBodCapacidad" required value="${esc(item?.capacidad)}" placeholder="2000" />
        </div>
        <button type="submit" class="btn-pill full-width">${editando ? "Actualizar bodega" : "Registrar bodega"} →</button>
        ${editando ? `<button type="button" class="btn-pill outline-pink full-width" id="btnEliminarBodega" style="margin-top:8px;">Eliminar bodega</button>` : ""}
        <div class="modal-info-box" id="bodFeedback">${editando ? "Modifica los datos y pulsa actualizar." : "Crea una bodega del inventario."}</div>
      </form>
    `
  });

  const fb = document.getElementById("bodFeedback");

  document.getElementById("formBodegaModal").addEventListener("submit", async (e) => {
    e.preventDefault();
    const payload = {
      nombre: document.getElementById("mBodNombre").value.trim(),
      ubicacion: document.getElementById("mBodUbicacion").value.trim(),
      ciudad: document.getElementById("mBodCiudad").value.trim(),
      capacidad: parseInt(document.getElementById("mBodCapacidad").value, 10),
      // Al editar se conserva el encargado actual
      encargadoId: editando ? (item.encargadoId ?? null) : null
    };

    try {
      await llamarAPI(editando ? `${RUTAS.bodegas}/${item.id}` : RUTAS.bodegas, {
        method: editando ? "PUT" : "POST",
        body: JSON.stringify(payload)
      });
      exito(fb, editando ? "Bodega actualizada." : "Bodega registrada en LogiTrack.");
      cargarSeccion("bodegas");
    } catch (err) {
      fb.textContent = mensajeError(err);
    }
  });

  if (editando) {
    document.getElementById("btnEliminarBodega").addEventListener("click", async () => {
      if (!confirm(`¿Eliminar la bodega "${item.nombre}"?`)) return;
      try {
        await llamarAPI(`${RUTAS.bodegas}/${item.id}`, { method: "DELETE" });
        cerrarMiniPantalla();
        cargarSeccion("bodegas");
      } catch (err) {
        fb.textContent = mensajeError(err);
      }
    });
  }
}

/* ================= MOVIMIENTOS ================= */
async function abrirModalMovimientos() {
  abrirMiniPantalla({
    kicker: "MOVIMIENTOS",
    titulo: "Registrar movimiento",
    html: `<div class="modal-info-box" id="movCarga">Cargando bodegas y productos...</div>`
  });

  let bodegas, productos;
  try {
    [bodegas, productos] = await Promise.all([
      llamarAPI(RUTAS.bodegas),
      llamarAPI(RUTAS.productos)
    ]);
  } catch (err) {
    document.getElementById("movCarga").textContent = mensajeError(err);
    return;
  }

  if (!bodegas.length || !productos.length) {
    document.getElementById("movCarga").textContent =
      "Para registrar un movimiento primero debe existir al menos una bodega y un producto.";
    return;
  }

  const opBodegas = bodegas.map((b) => `<option value="${b.id}">${esc(b.nombre)} (${esc(b.ciudad)})</option>`).join("");
  const opProductos = productos.map((p) => `<option value="${p.id}">${esc(p.nombre)}</option>`).join("");

  document.getElementById("modalBody").innerHTML = `
    <form id="formMovModal">
      <div class="form-group">
        <label for="mMovTipo">Tipo de movimiento</label>
        <select id="mMovTipo">
          <option value="ENTRADA">ENTRADA</option>
          <option value="SALIDA">SALIDA</option>
          <option value="TRANSFERENCIA">TRANSFERENCIA</option>
        </select>
      </div>
      <div class="form-group" id="grupoOrigen">
        <label for="mMovOrigen">Bodega de origen</label>
        <select id="mMovOrigen">${opBodegas}</select>
      </div>
      <div class="form-group" id="grupoDestino">
        <label for="mMovDestino">Bodega de destino</label>
        <select id="mMovDestino">${opBodegas}</select>
      </div>
      <div class="form-group">
        <label for="mMovProducto">Producto</label>
        <select id="mMovProducto">${opProductos}</select>
      </div>
      <div class="form-group">
        <label for="mMovCantidad">Cantidad</label>
        <input type="number" min="1" id="mMovCantidad" required value="1" />
      </div>
      <button type="submit" class="btn-pill full-width">Registrar movimiento →</button>
      <div class="modal-info-box" id="movFeedback">ENTRADA usa solo destino, SALIDA solo origen y TRANSFERENCIA ambos.</div>
    </form>
  `;

  const tipo = document.getElementById("mMovTipo");
  function ajustarBodegas() {
    // ENTRADA: solo destino | SALIDA: solo origen | TRANSFERENCIA: las dos
    document.getElementById("grupoOrigen").style.display = tipo.value === "ENTRADA" ? "none" : "";
    document.getElementById("grupoDestino").style.display = tipo.value === "SALIDA" ? "none" : "";
  }
  tipo.addEventListener("change", ajustarBodegas);
  ajustarBodegas();

  document.getElementById("formMovModal").addEventListener("submit", async (e) => {
    e.preventDefault();
    const fb = document.getElementById("movFeedback");
    const t = tipo.value;

    const payload = {
      tipoMovimiento: t,
      bodegaOrigenId: t === "ENTRADA" ? null : Number(document.getElementById("mMovOrigen").value),
      bodegaDestinoId: t === "SALIDA" ? null : Number(document.getElementById("mMovDestino").value),
      detalles: [{
        productoId: Number(document.getElementById("mMovProducto").value),
        cantidad: parseInt(document.getElementById("mMovCantidad").value, 10)
      }]
    };

    try {
      await llamarAPI(RUTAS.movimientos, { method: "POST", body: JSON.stringify(payload) });
      exito(fb, "Movimiento registrado.");
      cargarSeccion("movimientos");
    } catch (err) {
      fb.textContent = mensajeError(err);
    }
  });
}

/* ================= VENTAS (solo lectura, ADMIN) ================= */
async function abrirModalVentas() {
  abrirMiniPantalla({
    kicker: "VENTAS",
    titulo: "Ventas registradas",
    html: `<div class="modal-info-box" id="ventasBox">Consultando ventas...</div>`
  });

  const box = document.getElementById("ventasBox");
  try {
    const ventas = await llamarAPI(RUTAS.ventas);
    if (!ventas.length) { box.textContent = "Todavía no hay ventas registradas."; return; }
    box.innerHTML = ventas.slice(0, 10).map((v) =>
      `• #${esc(v.id)} · ${esc(fechaCorta(v.fecha))} · ${esc(v.clienteNombre)} · <strong>${dinero(v.total)}</strong>`
    ).join("<br/>");
  } catch (err) {
    box.textContent = mensajeError(err);
  }
}

/* ================= CENTRO DE FUNCIONES ================= */
function abrirModalCentroFunciones() {
  abrirMiniPantalla({
    kicker: "CENTRO DE CONTROL",
    titulo: "Funciones LogiTrack",
    html: `
      <div class="modal-action-list">
        <button type="button" class="btn-pill full-width" id="optProd">+ Crear producto</button>
        <button type="button" class="btn-pill full-width" id="optBod">+ Crear bodega</button>
        <button type="button" class="btn-pill full-width" id="optMov">+ Registrar movimiento</button>
      </div>
      <div class="modal-info-box">Selecciona una acción para abrir su formulario específico.</div>
    `
  });

  document.getElementById("optProd").addEventListener("click", () => abrirModalProducto());
  document.getElementById("optBod").addEventListener("click", () => abrirModalBodegas());
  document.getElementById("optMov").addEventListener("click", () => abrirModalMovimientos());
}

/* ================= REPORTES Y AUDITORÍA ================= */
async function abrirModalReportes() {
  abrirMiniPantalla({
    kicker: "AUDITORÍA & REPORTES",
    titulo: "Resumen del sistema",
    html: `<div class="modal-info-box" id="repBox">Consultando reportes...</div>`
  });

  const box = document.getElementById("repBox");
  try {
    const [reporte, auditoria] = await Promise.all([
      llamarAPI(RUTAS.reporte),
      llamarAPI(RUTAS.auditoria)
    ]);

    const stock = (reporte.stockPorBodega || [])
      .map((s) => `• ${esc(s.bodegaNombre)}: <strong>${esc(s.stockTotal)}</strong> unidades`).join("<br/>") || "Sin datos";
    const movidos = (reporte.productosMasMovidos || [])
      .map((p) => `• ${esc(p.productoNombre)}: <strong>${esc(p.cantidadMovida)}</strong> movidas`).join("<br/>") || "Sin datos";
    const cambios = auditoria.slice(-8).reverse()
      .map((a) => `• ${esc(fechaCorta(a.fechaHora))} · ${esc(a.tipoOperacion)} ${esc(a.entidad)} #${esc(a.entidadId)} · ${esc(a.personaNombre)}`)
      .join("<br/>") || "Sin cambios registrados";

    box.innerHTML = `
      <strong>Stock total por bodega</strong><br/>${stock}<br/><br/>
      <strong>Productos más movidos</strong><br/>${movidos}<br/><br/>
      <strong>Últimos cambios (auditoría)</strong><br/>${cambios}
    `;
  } catch (err) {
    box.textContent = err.status === 403
      ? "Los reportes y la auditoría son solo para administradores."
      : mensajeError(err);
  }
}
/* ================= RENDERIZADO DE TARJETAS ================= */
function renderizarTarjetas(items) {
  const grid = document.querySelector(".cards-grid");
  if (!grid) return;
  grid.innerHTML = "";

  if (!items.length) {
    grid.innerHTML = `<p style="padding:20px;">No hay registros todavía.</p>`;
    return;
  }

  items.slice(0, 6).forEach((item, idx) => {
    let titulo = item.nombre || `Item #${item.id ?? idx + 1}`;
    let subtitulo = "";
    let badge = "LOGITRACK";
    const codigo = `#${item.id ?? idx + 1}`;

    if (seccionActual === "productos") {
      subtitulo = `${dinero(item.precio)}${item.marca ? " · " + item.marca : ""}`;
      badge = item.categoria || "PRODUCTO";
    } else if (seccionActual === "bodegas") {
      subtitulo = `${item.ciudad || ""} · ${item.ubicacion || ""} · Cap: ${item.capacidad ?? 0}`;
      badge = "BODEGA";
    } else if (seccionActual === "movimientos") {
      titulo = item.tipoMovimiento || "MOVIMIENTO";
      subtitulo = `${fechaCorta(item.fecha)}${item.personaNombre ? " · " + item.personaNombre : ""}`;
      badge = "AUDITORÍA";
    }

    const art = document.createElement("article");
    art.className = "showcase-item";
    art.innerHTML = `
      <div class="card-arch">
        <span class="badge-eco">✦ ${esc(badge)}</span>
        <div class="card-graphic">${esc(codigo)}</div>
      </div>
      <div class="card-footer-info">
        <div>
          <h4>${esc(titulo)}</h4>
          <span>${esc(subtitulo)}</span>
        </div>
        ${seccionActual === "movimientos" ? "" : `<button type="button" class="btn-pill white btn-gestionar-item">Gestionar</button>`}
      </div>
    `;

    const btn = art.querySelector(".btn-gestionar-item");
    if (btn) {
      btn.addEventListener("click", () => {
        if (seccionActual === "productos") abrirModalProducto(item);
        else if (seccionActual === "bodegas") abrirModalBodegas(item);
      });
    }

    grid.appendChild(art);
  });
}

/* ================= CARGAR DATOS DEL BACKEND ================= */
async function cargarSeccion(seccion = seccionActual) {
  seccionActual = seccion;

  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.tab === seccion);
  });

  const endpoints = {
    productos: RUTAS.productos,
    bodegas: RUTAS.bodegas,
    movimientos: RUTAS.movimientos
  };

  const tag = document.querySelector(".status-tag");
  const h2 = document.querySelector(".hero-visual-box h2");

  try {
    const data = await llamarAPI(endpoints[seccion] || RUTAS.productos);
    const lista = Array.isArray(data) ? data : [];
    if (tag) tag.textContent = "API CONECTADA";
    if (h2) h2.textContent = `${lista.length} ${seccion.toUpperCase()}`;
    renderizarTarjetas(lista);
  } catch (err) {
    // Sin sesión o sin servidor: se muestran datos de muestra
    const respaldo = datosLocales[seccion] || datosLocales.productos;
    if (tag) tag.textContent = err.status === 401 ? "INICIA SESIÓN" : err.sinConexion ? "SIN CONEXIÓN" : "MODO VISTA PREVIA";
    if (h2) h2.textContent = `${respaldo.length} ${seccion.toUpperCase()}`;
    renderizarTarjetas(respaldo);
  }
}

function actualizarEstadoLogin() {
  const btn = document.getElementById("btnLogin");
  if (!btn) return;
  btn.innerHTML = tokenJWT
    ? `${esc(sesion?.nombre || "Sesión activa")} <span class="circle-icon">✓</span>`
    : `Iniciar sesión <span class="circle-icon">→</span>`;
}

/* ================= ARRANQUE DE LA PÁGINA ================= */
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
      if (btn.dataset.openModal === "bodegas") abrirModalBodegas();
      else abrirModalMovimientos();
    });
  });

  document.querySelectorAll(".nav-links a").forEach((link) => {
    link.addEventListener("click", (e) => {
      const mod = link.dataset.modulo;
      if (mod === "ventas") {
        e.preventDefault();
        abrirModalVentas();
      } else if (mod === "bodegas" || mod === "productos" || mod === "movimientos") {
        cargarSeccion(mod);
      }
    });
  });
});