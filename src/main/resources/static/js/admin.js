document
  .querySelector("#modalEditarProfesional")
  ?.addEventListener("show.bs.modal", (event) => {
    const button = event.relatedTarget;
    const form = event.currentTarget.querySelector("form");
    if (!button) {
      if (event.currentTarget.dataset.codigoEdicion) {
        form.action = `/admin/profesionales/${encodeURIComponent(event.currentTarget.dataset.codigoEdicion)}`;
      }
      return;
    }
    form.action = `/admin/profesionales/${encodeURIComponent(button.dataset.codigo)}`;
    form.elements.nombreCompleto.value = button.dataset.nombreCompleto;
    form.elements.telefono.value = button.dataset.telefono;
    form.elements.zonaCobertura.value = button.dataset.zonaCobertura;
    form.elements.tipoProfesional.value = button.dataset.tipo;
    form.elements.especialidad.value = button.dataset.especialidad;
    if (form.elements.disponible.type === "checkbox") {
      form.elements.disponible.checked = button.dataset.disponible === "true";
    } else {
      form.elements.disponible.value = button.dataset.disponible;
    }
  });

const modalVerificacionProfesional = document.querySelector(
  "#modalVerificacionProfesional",
);
if (modalVerificacionProfesional) {
  const form = modalVerificacionProfesional.querySelector(
    "#formVerificacionProfesional",
  );
  const resultado = form.elements.namedItem("resultado");
  const evidencia = form.elements.namedItem("notaEvidencia");

  const actualizarRequisitos = () => {
    const aprobada = resultado.value === "APROBADA";
    evidencia.required = aprobada;
    for (const field of form.querySelectorAll(
      'input[type="checkbox"][name="identidadComprobada"], input[type="checkbox"][name="credencialComprobada"], input[type="checkbox"][name="referenciasComprobadas"]',
    )) {
      field.required = aprobada;
    }
  };

  resultado.addEventListener("change", actualizarRequisitos);
  modalVerificacionProfesional.addEventListener("show.bs.modal", (event) => {
    const source = event.relatedTarget;
    if (source) {
      form.reset();
      for (const field of form.querySelectorAll(
        'input[type="checkbox"][name="identidadComprobada"], input[type="checkbox"][name="credencialComprobada"], input[type="checkbox"][name="referenciasComprobadas"]',
      )) {
        field.checked = false;
      }
      resultado.value = "";
      evidencia.value = "";
      form.elements.namedItem("aniosExperiencia").value = "";
      form.elements.namedItem("referenciaCredencial").value = "";
      for (const message of form.querySelectorAll("[data-verification-error]")) {
        message.hidden = true;
      }
      const summaryError = form.querySelector("[data-verification-summary-error]");
      if (summaryError) summaryError.hidden = true;
      modalVerificacionProfesional.dataset.codigo = source.dataset.codigo;
      modalVerificacionProfesional.querySelector("[data-verification-name]").textContent =
        source.dataset.nombre;
      modalVerificacionProfesional.querySelector("[data-verification-code]").textContent =
        source.dataset.codigo;
    }
    const codigo = modalVerificacionProfesional.dataset.codigo;
    if (!codigo) return;
    form.action = `/admin/profesionales/${encodeURIComponent(codigo)}/verificaciones`;
    actualizarRequisitos();
  });
}

document
  .querySelector("#modalSolicitudDetalle")
  ?.addEventListener("show.bs.modal", (event) => {
    const source = event.relatedTarget;
    const modal = event.currentTarget;
    if (!source) return;
    for (const field of [
      "codigo",
      "contacto",
      "telefono",
      "paciente",
      "edad",
      "servicio",
      "distrito",
      "fecha",
      "turno",
      "descripcion",
      "estado",
      "profesional",
    ]) {
      modal.querySelector(`[data-detail="${field}"]`).textContent =
        source.dataset[field] || "No indicado";
    }
    const codigo = encodeURIComponent(source.dataset.codigo);
    modal.querySelector('[data-form="asignar"]').action =
      `/admin/solicitudes/${codigo}/asignar`;
    modal.querySelector('[data-form="estado"]').action =
      `/admin/solicitudes/${codigo}/estado`;

    const asignacion = modal.querySelector('[data-form="asignar"]');
    asignacion.hidden = source.dataset.estado !== "EN_EVALUACION";
    const seleccion = asignacion.querySelector("select");
    const botonAsignar = asignacion.querySelector('button[type="submit"]');
    const ayuda = asignacion.querySelector("#asignacionAyuda");
    seleccion.length = 1;
    seleccion.value = "";
    botonAsignar.disabled = true;
    modal.dataset.codigoActual = source.dataset.codigo;
    if (!asignacion.hidden) {
      ayuda.textContent = "Buscando profesionales compatibles…";
      fetch(`/admin/solicitudes/${codigo}/candidatas`, { credentials: "same-origin" })
        .then((respuesta) => {
          if (!respuesta.ok) throw new Error("No se pudo cargar la lista");
          return respuesta.json();
        })
        .then((candidatas) => {
          if (modal.dataset.codigoActual !== source.dataset.codigo) return;
          for (const candidata of candidatas) {
            const opcion = document.createElement("option");
            opcion.value = candidata.codigo;
            opcion.textContent = `${candidata.nombre} · ${candidata.zonaCobertura}`;
            seleccion.appendChild(opcion);
          }
          botonAsignar.disabled = candidatas.length === 0;
          ayuda.textContent = candidatas.length
            ? `${candidatas.length} profesional(es) compatible(s) por especialidad, distrito y turno.`
            : "No hay profesionales compatibles. Revisa la especialidad, la zona y las atenciones del día.";
        })
        .catch(() => {
          if (modal.dataset.codigoActual === source.dataset.codigo) {
            ayuda.textContent = "No pudimos cargar candidatas. Cierra y vuelve a abrir la solicitud.";
          }
        });
    }
    const transiciones = {
      PENDIENTE: ["EN_EVALUACION", "CANCELADA"],
      EN_EVALUACION: ["CANCELADA"],
      ASIGNADA: ["EN_ATENCION", "CANCELADA"],
      EN_ATENCION: ["FINALIZADA", "CANCELADA"],
      FINALIZADA: [],
      CANCELADA: [],
    };
    const estadoForm = modal.querySelector('[data-form="estado"]');
    const permitidos = transiciones[source.dataset.estado] || [];
    estadoForm.hidden = permitidos.length === 0;
    const selector = estadoForm.querySelector("select");
    selector.value = "";
    for (const option of selector.options) {
      if (option.value) {
        option.hidden = !permitidos.includes(option.value);
        option.disabled = !permitidos.includes(option.value);
      }
    }
  });

document
  .querySelector("#modalEditarSolicitud")
  ?.addEventListener("show.bs.modal", (event) => {
    const row = event.relatedTarget?.closest("tr");
    if (!row) return;
    const data = row.dataset;
    const form = event.currentTarget.querySelector("[data-edit-solicitud-form]");
    form.action = `/admin/solicitudes/${encodeURIComponent(data.editCodigo)}/editar`;
    form.elements.namedItem("nombreContacto").value = data.editContacto;
    form.elements.namedItem("telefonoContacto").value = data.editTelefono;
    form.elements.namedItem("nombrePaciente").value = data.editPaciente;
    form.elements.namedItem("edadPaciente").value = data.editEdad || "";
    form.elements.namedItem("tipoServicio").value = data.editTipo;
    form.elements.namedItem("distrito").value = data.editDistrito;
    form.elements.namedItem("fechaRequerida").value = data.editFecha;
    form.elements.namedItem("turno").value = data.editTurno;
    form.elements.namedItem("descripcion").value = data.editDescripcion;
    event.currentTarget.querySelector("[data-edit-solicitud-code]").textContent =
      data.editCodigo;
  });

const modalVerAlquiler = document.querySelector("#modalVerAlquiler");
modalVerAlquiler?.addEventListener("show.bs.modal", (event) => {
  const row = event.relatedTarget?.closest("tr");
  if (!row) return;
  const data = row.dataset;
  modalVerAlquiler.querySelector("[data-rental-view-code]").textContent = data.codigo;
  modalVerAlquiler.querySelector("[data-rental-view-product]").textContent = data.producto;
  modalVerAlquiler.querySelector("[data-rental-view-contact]").textContent = data.contacto;
  const phone = modalVerAlquiler.querySelector("[data-rental-view-phone]");
  phone.href = `tel:${data.telefono}`;
  phone.textContent = data.telefono;
  modalVerAlquiler.querySelector("[data-rental-view-address]").textContent = data.direccion;
  modalVerAlquiler.querySelector("[data-rental-view-term]").textContent = `${data.plazo} meses`;
  modalVerAlquiler.querySelector("[data-rental-view-date]").textContent = data.fecha
    ? new Date(`${data.fecha}T00:00:00`).toLocaleDateString("es-PE")
    : "No indicada";
  modalVerAlquiler.querySelector("[data-rental-view-installation]").textContent =
    data.instalacion === "true" ? "Sí" : "No";
  modalVerAlquiler.querySelector("[data-rental-view-total]").textContent = `S/ ${data.total}`;
  modalVerAlquiler.querySelector("[data-rental-view-status]").textContent = data.estado;
  modalVerAlquiler.querySelector("[data-rental-view-created]").textContent = data.fechaSolicitud;
});

const modalVerReservaServicio = document.querySelector("#modalVerReservaServicio");
modalVerReservaServicio?.addEventListener("show.bs.modal", (event) => {
const row = event.relatedTarget?.closest("tr");
if (!row) return;
const data = row.dataset;
const put = (field, value) => {
  modalVerReservaServicio.querySelector(`[data-service-view-${field}]`).textContent =
    value || "No indicado";
};
put("code", data.codigo);
put("service", data.servicio);
put("patient", data.paciente);
put("age", data.edad ? `${data.edad} años` : "No indicada");
put("contact", data.contacto);
const phone = modalVerReservaServicio.querySelector("[data-service-view-phone]");
phone.href = `tel:${data.telefono}`;
phone.textContent = data.telefono;
put("district", data.distrito);
put("date", data.fecha
  ? new Date(`${data.fecha}T00:00:00`).toLocaleDateString("es-PE")
  : "");
const turns = {
  DOCE_HORAS: "Día (7:00 am - 7:00 pm)",
  NOCHE: "Noche (7:00 pm - 7:00 am)",
};
put("turn", turns[data.turno] || data.turno);
put("status", data.estado);
put("description", data.descripcion);
});

document
.querySelector("#modalEditarReservaServicio")
?.addEventListener("show.bs.modal", (event) => {
  const row = event.relatedTarget?.closest("tr");
  if (!row) return;
  const form = event.currentTarget.querySelector("[data-service-edit-form]");
  const data = row.dataset;
  form.action = `/admin/servicios/${encodeURIComponent(data.codigo)}/editar`;
  form.elements.namedItem("nombreContacto").value = data.contacto;
  form.elements.namedItem("telefonoContacto").value = data.telefono;
  form.elements.namedItem("nombrePaciente").value = data.paciente;
  form.elements.namedItem("edadPaciente").value = data.edad || "";
  form.elements.namedItem("tipoServicio").value = data.tipo;
  form.elements.namedItem("distrito").value = data.distrito;
  form.elements.namedItem("fechaRequerida").value = data.fecha;
  form.elements.namedItem("turno").value = data.turno;
  form.elements.namedItem("descripcion").value = data.descripcion;
  event.currentTarget.querySelector("[data-service-edit-code]").textContent = data.codigo;
});

document
  .querySelector("#modalEditarAlquiler")
  ?.addEventListener("show.bs.modal", (event) => {
    const row = event.relatedTarget?.closest("tr");
    if (!row) return;
    const form = event.currentTarget.querySelector("[data-rental-edit-form]");
    const statusForm = event.currentTarget.querySelector("[data-rental-status-form]");
    const data = row.dataset;
    form.action = `/admin/alquileres/${encodeURIComponent(data.id)}/editar`;
    statusForm.action = `/admin/alquileres/${encodeURIComponent(data.id)}/estado`;
    statusForm.elements.namedItem("estado").value = data.estado;
    form.elements.namedItem("productoCodigo").value = data.productoCodigo;
    form.elements.namedItem("nombreContacto").value = data.contacto;
    form.elements.namedItem("telefonoContacto").value = data.telefono;
    form.elements.namedItem("direccionEntrega").value = data.direccion;
    form.elements.namedItem("plazoMeses").value = data.plazo;
    form.elements.namedItem("fechaEntrega").value = data.fecha;
    form.querySelector('[name="requiereInstalacion"][type="checkbox"]').checked =
      data.instalacion === "true";
    event.currentTarget.querySelector("[data-rental-edit-code]").textContent = data.codigo;
  });

document
  .querySelector("#modalDetalleProducto")
  ?.addEventListener("show.bs.modal", (event) => {
    const source = event.relatedTarget?.closest("tr");
    const modal = event.currentTarget;
    if (!source) return;

    modal.querySelector("[data-product-code]").textContent = source.dataset.codigo;
    modal.querySelector("[data-product-name]").textContent = source.dataset.nombre;
    for (const field of [
      "codigo",
      "nombre",
      "descripcion",
      "imagenUrl",
      "precio",
      "stock",
      "estado",
      "categoriaCodigo",
      "fechaVencimiento",
    ]) {
      modal.dataset[field] = source.dataset[field] || "";
    }
    const image = modal.querySelector("[data-product-image]");
    image.src = source.dataset.imagenUrl;
    image.alt = `Imagen de ${source.dataset.nombre}`;
    modal.querySelector("[data-product-category]").textContent =
      source.dataset.categoria;
    modal.querySelector("[data-product-price]").textContent =
      `S/ ${source.dataset.precio}`;
    modal.querySelector("[data-product-stock]").textContent = source.dataset.stock;
    modal.querySelector("[data-product-expiry]").textContent =
      source.dataset.vencimiento;
    modal.querySelector("[data-product-description]").textContent =
      source.dataset.descripcion || "Sin descripción";

    const status = modal.querySelector("[data-product-status]");
    const statusClasses = {
      Disponible: "text-bg-success",
      Bajo: "text-bg-danger",
      Agotado: "text-bg-secondary",
    };
    status.className = `badge ${statusClasses[source.dataset.estado] || "text-bg-secondary"}`;
    status.textContent = source.dataset.estado;
  });

const modalDetalleProducto = document.querySelector("#modalDetalleProducto");
const modalEditarProducto = document.querySelector("#modalEditarProducto");
function cargarFormularioProducto(producto) {
  const form = modalEditarProducto.querySelector("form");
  form.action = `/admin/productos/${encodeURIComponent(producto.codigo)}`;
  form.elements.namedItem("nombre").value = producto.nombre || "";
  form.elements.namedItem("descripcion").value = producto.descripcion || "";
  form.elements.namedItem("categoria").value = producto.categoriaCodigo || "";
  form.elements.namedItem("imagenUrl").value = producto.imagenUrl || "";
  form.elements.namedItem("precio").value = producto.precio || "";
  form.elements.namedItem("stock").value = producto.stock || "";
  form.elements.namedItem("fechaVencimiento").value =
    producto.fechaVencimiento || "";
}

modalEditarProducto?.addEventListener("show.bs.modal", (event) => {
  const source = event.relatedTarget?.closest("tr");
  if (source) cargarFormularioProducto(source.dataset);
});

modalDetalleProducto
  ?.querySelector("[data-edit-product]")
  ?.addEventListener("click", () => {
    if (!modalEditarProducto) return;
    cargarFormularioProducto(modalDetalleProducto.dataset);

    modalDetalleProducto.addEventListener(
      "hidden.bs.modal",
      () => bootstrap.Modal.getOrCreateInstance(modalEditarProducto).show(),
      { once: true },
    );
    bootstrap.Modal.getOrCreateInstance(modalDetalleProducto).hide();
  });

const modalVerPostulacion = document.querySelector("#modalVerPostulacion");
const modalEditarPostulacion = document.querySelector("#modalEditarPostulacion");
const modalRevisionPostulacion = document.querySelector("#modalRevisionPostulacion");

modalVerPostulacion?.addEventListener("show.bs.modal", (event) => {
  const row = event.relatedTarget?.closest("tr");
  if (!row) return;
  const modal = event.currentTarget;
  const data = row.dataset;
  modal.querySelector("[data-postulation-name]").textContent = data.nombre;
  for (const field of [
    "fecha",
    "tipo",
    "zona",
    "telefono",
    "estado",
  ]) {
    modal.querySelector(`[data-postulation-detail="${field}"]`).textContent =
      data[field] || "No indicado";
  }
  modal.querySelector('[data-postulation-detail="especialidad"]').textContent =
    data.especialidad.replaceAll("_", " ");
  modal.querySelector('[data-postulation-detail="nota"]').textContent =
    data.nota || "Sin nota de revisión registrada.";
  modal.querySelector("[data-postulation-cv]").href =
    `/admin/postulaciones/${encodeURIComponent(data.postulacionId)}/cv`;

  const reviewButton = modal.querySelector("[data-open-postulation-review]");
  reviewButton.hidden = data.estado !== "PENDIENTE";
  reviewButton.dataset.id = data.postulacionId;
  reviewButton.dataset.nombre = data.nombre;
});

modalEditarPostulacion?.addEventListener("show.bs.modal", (event) => {
  const modal = event.currentTarget;
  const form = modal.querySelector("[data-postulation-edit-form]");
  const row = event.relatedTarget?.closest("tr");
  const id = row?.dataset.postulacionId || modal.dataset.postulacionId;
  if (!id) return;
  form.action = `/admin/postulaciones/${encodeURIComponent(id)}/editar`;
  if (!row) return;

  const data = row.dataset;
  form.elements.namedItem("nombreCompleto").value = data.nombre;
  form.elements.namedItem("tipoProfesional").value = data.tipo;
  form.elements.namedItem("telefono").value = data.telefono;
  form.elements.namedItem("zonaCobertura").value = data.zona;
  form.elements.namedItem("especialidad").value = data.especialidad;
  form.elements.namedItem("notaRevision").value = data.nota || "";
});

modalVerPostulacion
  ?.querySelector("[data-open-postulation-review]")
  ?.addEventListener("click", (event) => {
    if (!modalRevisionPostulacion) return;
    const reviewButton = event.currentTarget;
    modalVerPostulacion.addEventListener(
      "hidden.bs.modal",
      () => bootstrap.Modal.getOrCreateInstance(modalRevisionPostulacion).show(reviewButton),
      { once: true },
    );
    bootstrap.Modal.getOrCreateInstance(modalVerPostulacion).hide();
  });

modalRevisionPostulacion?.addEventListener("show.bs.modal", (event) => {
  const source = event.relatedTarget;
  if (!source) return;

  const id = encodeURIComponent(source.dataset.id);
  const form = modalRevisionPostulacion.querySelector("[data-review-form]");
  form.action = `/admin/postulaciones/${id}/aceptar`;
  form.querySelector("[data-review-reject]").formAction =
    `/admin/postulaciones/${id}/rechazar`;
  form.querySelector("textarea").value = "";
  modalRevisionPostulacion.querySelector("[data-review-name]").textContent =
    source.dataset.nombre || "";
});

document
  .querySelector("#modalConfirmarEliminacion")
  ?.addEventListener("show.bs.modal", (event) => {
    const source = event.relatedTarget;
    if (!source) return;
    const modal = event.currentTarget;
    modal.querySelector("[data-delete-title]").textContent =
      source.dataset.deleteTitle;
    modal.querySelector("[data-delete-detail]").textContent =
      source.dataset.deleteDetail;
    modal.querySelector("[data-delete-form]").action =
      source.dataset.deleteAction;
  });

const modalConError = document.querySelector("[data-error-modal]");
if (modalConError) bootstrap.Modal.getOrCreateInstance(modalConError).show();

const modalAlAbrir = document.querySelector('[data-open-on-load="true"]');
if (modalAlAbrir) bootstrap.Modal.getOrCreateInstance(modalAlAbrir).show();

for (const modal of document.querySelectorAll(
  "#modalProfesional, #modalEditarProfesional, #modalVerificacionProfesional, #modalSolicitudDetalle, #modalEnlaceSeguimiento, #modalEditarSolicitud, #modalVerPostulacion, #modalEditarPostulacion, #modalRevisionPostulacion, #modalNuevoProducto, #modalEditarProducto, #modalDetalleProducto, #modalConfirmarEliminacion, #modalVerAlquiler, #modalEditarAlquiler, #modalVerReservaServicio, #modalEditarReservaServicio",
)) {
  modal.addEventListener("shown.bs.modal", () => {
    (
      modal.querySelector('[aria-describedby$="Error"]') ||
      modal.querySelector("[data-focus-fallback]") ||
      modal.querySelector("input, select, textarea, button:not(.btn-close)")
    )?.focus();
  });
}
