document.addEventListener("DOMContentLoaded", () => {
  const validationMessage = (body, fallback) => {
    const messages = body?.errores && typeof body.errores === "object"
      ? Object.values(body.errores).filter((message) => typeof message === "string")
      : [];
    return messages.length ? [...new Set(messages)].join(" ") : body?.error || body?.detail || body?.message || fallback;
  };
  const reservationModal = document.getElementById("serviceReservationModal");
  const confirmationModal = document.getElementById("confirmServiceReservationModal");
  const successModal = document.getElementById("serviceReservationSuccessModal");
  const reservationForm = document.getElementById("reservationDetailsForm");
  const confirmationForm = document.getElementById("confirmServiceReservationForm");
  if (!reservationModal || !confirmationModal || !successModal ||
      !reservationForm || !confirmationForm) return;

  const reservation = {};
  const reservationDate = document.getElementById("reservationDate");
  const today = new Date();
  reservationDate.min = new Date(today.getTime() - today.getTimezoneOffset() * 60000)
    .toISOString().slice(0, 10);

  function clearValidation(form) {
    form.querySelectorAll(".is-invalid, .is-valid").forEach((field) => {
      field.classList.remove("is-invalid", "is-valid");
      field.removeAttribute("aria-invalid");
    });
    form.querySelectorAll("[data-validation-for]").forEach((feedback) => {
      feedback.textContent = feedback.dataset.defaultMessage || "";
    });
    const summary = form.querySelector("[data-validation-summary]");
    if (summary) summary.hidden = true;
  }

  function showServerErrors(form, errors) {
    if (!errors || typeof errors !== "object") return false;
    let found = false;
    for (const [name, message] of Object.entries(errors)) {
      const field = Array.from(form.querySelectorAll("input, select, textarea"))
        .find((candidate) => candidate.name === name);
      if (!field || typeof message !== "string") continue;
      field.classList.remove("is-valid");
      field.classList.add("is-invalid");
      field.setAttribute("aria-invalid", "true");
      const feedback = Array.from(form.querySelectorAll("[data-validation-for]"))
        .find((element) => element.dataset.validationFor === name);
      if (feedback) feedback.textContent = message;
      found = true;
    }
    const summary = form.querySelector("[data-validation-summary]");
    if (summary && found) summary.hidden = false;
    return found;
  }

  reservationModal.addEventListener("show.bs.modal", (event) => {
    const button = event.relatedTarget;
    if (!button) return;
    reservation.serviceName = button.dataset.serviceName;
    reservation.category = button.dataset.categoryLabel;
    document.getElementById("serviceReservationTitle").textContent = reservation.serviceName;
    document.getElementById("serviceReservationCategory").textContent = reservation.category;
    reservationForm.reset();
    confirmationForm.reset();
    clearValidation(reservationForm);
    clearValidation(confirmationForm);
    document.getElementById("serviceReservationError").hidden = true;
  });

  reservationForm.addEventListener("submit", (event) => {
    event.preventDefault();
    if (!window.alivioValidateForm(reservationForm)) return;

    reservation.shift = reservationForm.querySelector('input[name="turno"]:checked').value;
    reservation.frequency = reservationForm.elements.namedItem("frecuencia").value;
    reservation.district = reservationForm.elements.namedItem("distrito").value.trim();
    reservation.date = reservationDate.value;
    reservation.professional = reservationForm.elements.namedItem("profesionalPreferido").value;

    document.getElementById("confirmServiceName").textContent = reservation.serviceName;
    document.getElementById("confirmProfessional").textContent =
      reservation.professional === "AUTOMATICA"
        ? "Asignación automática"
        : "Contactarme antes de asignar";
    document.getElementById("confirmShift").textContent =
      reservation.shift === "DIA" ? "Día (7:00 am - 7:00 pm)" : "Noche (7:00 pm - 7:00 am)";
    const frequencyLabels = {
      DIARIA: "Todos los días",
      LUNES_A_VIERNES: "De lunes a viernes",
      FINES_DE_SEMANA: "Fines de semana",
      UNA_VEZ: "Una vez"
    };
    document.getElementById("confirmFrequency").textContent = frequencyLabels[reservation.frequency];
    document.getElementById("confirmDistrict").textContent = reservation.district;
    document.getElementById("confirmDate").textContent =
      new Date(`${reservation.date}T00:00:00`).toLocaleDateString("es-PE");
    document.getElementById("serviceReservationError").hidden = true;

    reservationModal.addEventListener("hidden.bs.modal", function openConfirmation() {
      reservationModal.removeEventListener("hidden.bs.modal", openConfirmation);
      bootstrap.Modal.getOrCreateInstance(confirmationModal).show();
    }, { once: true });
    bootstrap.Modal.getOrCreateInstance(reservationModal).hide();
  });

  document.getElementById("editReservation").addEventListener("click", () => {
    confirmationModal.addEventListener("hidden.bs.modal", function reopenReservation() {
      confirmationModal.removeEventListener("hidden.bs.modal", reopenReservation);
      bootstrap.Modal.getOrCreateInstance(reservationModal).show();
    }, { once: true });
    bootstrap.Modal.getOrCreateInstance(confirmationModal).hide();
  });

  confirmationForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!window.alivioValidateForm(confirmationForm)) return;

    const confirmButton = document.getElementById("confirmReservationButton");
    const error = document.getElementById("serviceReservationError");
    confirmButton.disabled = true;
    error.hidden = true;
    const payload = {
      servicioNombre: reservation.serviceName,
      turno: reservation.shift,
      frecuencia: reservation.frequency,
      distrito: reservation.district,
      fechaInicio: reservation.date,
      profesionalPreferido: reservation.professional,
      nombreCompleto: document.getElementById("reservationFullName").value.trim(),
      telefono: document.getElementById("reservationPhone").value,
      observaciones: document.getElementById("reservationObservations").value.trim()
    };

    try {
      const headers = { "Content-Type": "application/json" };
      const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
      const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
      if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

      const response = await fetch("/api/reservas-servicios", {
        method: "POST",
        headers,
        body: JSON.stringify(payload)
      });
      const responseText = await response.text();
      let responseBody = {};
      if (responseText) {
        try {
          responseBody = JSON.parse(responseText);
        } catch {
          throw new Error("No pudimos interpretar la respuesta. Inténtalo nuevamente.");
        }
      }
      if (!response.ok) {
        const message = validationMessage(responseBody,
          "No se pudo registrar la solicitud. Revisa los datos e inténtalo nuevamente.");
        const reservationErrors = showServerErrors(reservationForm, responseBody.errores);
        const contactErrors = showServerErrors(confirmationForm, responseBody.errores);
        if (reservationErrors) {
          confirmationModal.addEventListener("hidden.bs.modal", function reopenReservation() {
            bootstrap.Modal.getOrCreateInstance(reservationModal).show();
          }, { once: true });
          bootstrap.Modal.getOrCreateInstance(confirmationModal).hide();
        } else if (!contactErrors) {
          error.textContent = message;
          error.hidden = false;
        }
        return;
      }

      document.getElementById("serviceReservationSuccessMessage").textContent = responseBody.mensaje;
      document.getElementById("serviceReservationSuccessCode").textContent = responseBody.codigo;
      const trackingLink = document.getElementById("serviceReservationTrackingLink");
      trackingLink.href = responseBody.seguimientoUrl;
      trackingLink.hidden = !responseBody.seguimientoUrl;
      confirmationModal.addEventListener("hidden.bs.modal", function openSuccess() {
        confirmationModal.removeEventListener("hidden.bs.modal", openSuccess);
        bootstrap.Modal.getOrCreateInstance(successModal).show();
      }, { once: true });
      bootstrap.Modal.getOrCreateInstance(confirmationModal).hide();
      confirmationForm.reset();
    } catch (requestError) {
      error.textContent = requestError.message || "Ocurrió un error de conexión. Inténtalo nuevamente.";
      error.hidden = false;
    } finally {
      confirmButton.disabled = false;
    }
  });
});
