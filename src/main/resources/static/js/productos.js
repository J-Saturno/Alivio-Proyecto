(() => {
  const currency = new Intl.NumberFormat("es-PE", {
    style: "currency",
    currency: "PEN",
    minimumFractionDigits: 2
  });
  const cartKey = "alivio-productos-carrito";
  let cart = [];
  let cartStorageAvailable = true;
  let activeRental = null;
  let purchaseConfirmation = null;

  const byId = (id) => document.getElementById(id);
  const formatPrice = (value) => currency.format(Number(value) || 0);
  const validationMessage = (body, fallback) => {
    const messages = body?.errores && typeof body.errores === "object"
      ? Object.values(body.errores).filter((message) => typeof message === "string")
      : [];
    return messages.length ? [...new Set(messages)].join(" ") : body?.error || body?.message || fallback;
  };
  const showServerErrors = (form, errors) => {
    if (!errors || typeof errors !== "object") return false;
    let found = false;
    for (const [name, message] of Object.entries(errors)) {
      const fieldName = name === "plazoValido" ? "plazoMeses" : name;
      const field = Array.from(form.querySelectorAll("input, select, textarea"))
        .find((candidate) => candidate.name === fieldName);
      if (!field || typeof message !== "string") continue;
      field.classList.remove("is-valid");
      field.classList.add("is-invalid");
      field.setAttribute("aria-invalid", "true");
      const feedback = Array.from(form.querySelectorAll("[data-validation-for]"))
        .find((element) => element.dataset.validationFor === fieldName);
      if (feedback) feedback.textContent = message;
      found = true;
    }
    const summary = form.querySelector("[data-validation-summary]");
    if (summary && found) {
      summary.textContent = summary.dataset.defaultMessage || "Revisa los campos señalados.";
      summary.hidden = false;
    }
    return found;
  };
  const clearFormValidation = (form) => {
    form.querySelectorAll(".is-invalid, .is-valid").forEach((field) => {
      field.classList.remove("is-invalid", "is-valid");
      field.removeAttribute("aria-invalid");
    });
    form.querySelectorAll("[data-validation-for]").forEach((feedback) => {
      feedback.textContent = "";
    });
    const summary = form.querySelector("[data-validation-summary]");
    if (summary) {
      summary.textContent = summary.dataset.defaultMessage || "Revisa los campos señalados.";
      summary.hidden = true;
    }
  };

  function showStorageWarning(message) {
    const warning = byId("cartStorageWarning");
    if (!warning) return;
    warning.textContent = message;
    warning.hidden = false;
  }

  function loadCart() {
    try {
      const saved = sessionStorage.getItem(cartKey);
      if (!saved) return [];
      const parsed = JSON.parse(saved);
      if (!Array.isArray(parsed)) throw new Error("El contenido guardado no es una lista.");
      return parsed.filter((item) =>
        item && typeof item.code === "string" &&
        typeof item.name === "string" &&
        Number.isFinite(Number(item.price)) &&
        Number.isInteger(Number(item.quantity)) &&
        Number(item.quantity) > 0
      );
    } catch (error) {
      showStorageWarning("No se pudo recuperar el carrito guardado. Puedes continuar agregando productos en esta sesión.");
      return [];
    }
  }

  function saveCart() {
    if (!cartStorageAvailable) return;
    try {
      sessionStorage.setItem(cartKey, JSON.stringify(cart));
    } catch (error) {
      cartStorageAvailable = false;
      showStorageWarning("El navegador no permitió guardar el carrito. Tu selección estará disponible solo mientras esta página permanezca abierta.");
    }
  }

  function clearCart() {
    cart = [];
    try {
      sessionStorage.removeItem(cartKey);
    } catch (error) {
      cartStorageAvailable = false;
      showStorageWarning("No se pudo limpiar el carrito guardado en este navegador.");
    }
    renderCart();
  }

  function renderCart() {
    const itemsContainer = byId("cartItems");
    const emptyMessage = byId("cartEmpty");
    if (!itemsContainer || !emptyMessage) return;

    itemsContainer.replaceChildren();
    const count = cart.reduce((total, item) => total + Number(item.quantity), 0);
    const total = cart.reduce((sum, item) => sum + Number(item.price) * Number(item.quantity), 0);
    byId("cartCount").textContent = String(count);
    byId("cartTotal").textContent = formatPrice(total);
    emptyMessage.hidden = cart.length > 0;
    byId("checkoutButton").disabled = cart.length === 0;
    byId("cartError").hidden = true;

    cart.forEach((item) => {
      const row = document.createElement("div");
      row.className = "catalog-cart-item";

      const details = document.createElement("div");
      const name = document.createElement("strong");
      name.textContent = item.name;
      const summary = document.createElement("p");
      summary.className = "mb-0 text-secondary small";
      summary.textContent = `${item.quantity} × ${formatPrice(item.price)}`;
      details.append(name, summary);

      const actions = document.createElement("div");
      actions.className = "d-flex align-items-center gap-3";
      const subtotal = document.createElement("strong");
      subtotal.textContent = formatPrice(Number(item.price) * Number(item.quantity));
      const remove = document.createElement("button");
      remove.type = "button";
      remove.className = "btn btn-sm btn-outline-danger";
      remove.textContent = "Quitar";
      remove.setAttribute("aria-label", `Quitar ${item.name} del carrito`);
      remove.addEventListener("click", () => {
        cart = cart.filter((entry) => entry.code !== item.code);
        saveCart();
        renderCart();
      });

      actions.append(subtotal, remove);
      row.append(details, actions);
      itemsContainer.append(row);
    });
  }

  function renderCheckoutSummary() {
    const items = byId("checkoutItems");
    items.replaceChildren();
    cart.forEach((item) => {
      const row = document.createElement("li");
      row.className = "d-flex flex-wrap justify-content-between gap-2 py-2";
      const label = document.createElement("span");
      label.textContent = `${item.quantity} × ${item.name}`;
      const subtotal = document.createElement("strong");
      subtotal.textContent = formatPrice(Number(item.price) * Number(item.quantity));
      row.append(label, subtotal);
      items.append(row);
    });
    const total = cart.reduce(
      (sum, item) => sum + Number(item.price) * Number(item.quantity),
      0
    );
    byId("checkoutTotal").textContent = formatPrice(total);
  }

  document.addEventListener("DOMContentLoaded", () => {
    cart = loadCart();
    renderCart();

    const purchaseModal = byId("purchaseModal");
    const cartDrawer = byId("cartDrawer");
    const checkoutModal = byId("checkoutModal");
    let openCheckoutAfterDrawer = false;
    let openCartAfterCheckout = false;
    let showPurchaseSuccessAfterCheckout = false;
    function updatePurchaseTotal() {
      const quantity = Number(byId("purchaseQuantity").value);
      const unitPrice = Number(purchaseModal.dataset.productPrice);
      byId("purchaseTotal").textContent = formatPrice(
        Number.isInteger(quantity) && quantity > 0 && quantity <= 20
          ? quantity * unitPrice
          : 0
      );
    }

    purchaseModal?.addEventListener("show.bs.modal", (event) => {
      const button = event.relatedTarget;
      if (!button) return;
      purchaseModal.dataset.productCode = button.dataset.productCode;
      purchaseModal.dataset.productName = button.dataset.productName;
      purchaseModal.dataset.productPrice = button.dataset.productPrice;
      byId("purchaseProductName").textContent = button.dataset.productName;
      byId("purchaseProductPrice").textContent = formatPrice(button.dataset.productPrice);
      byId("purchaseQuantity").value = "1";
      byId("purchaseError").hidden = true;
      updatePurchaseTotal();
    });

    byId("purchaseQuantity")?.addEventListener("input", () => {
      byId("purchaseError").hidden = true;
      updatePurchaseTotal();
    });

    byId("addToCartButton")?.addEventListener("click", () => {
      const modal = byId("purchaseModal");
      const quantity = Number(byId("purchaseQuantity").value);
      if (!Number.isInteger(quantity) || quantity < 1 || quantity > 20) {
        const error = byId("purchaseError");
        error.textContent = "Selecciona una cantidad entre 1 y 20.";
        error.hidden = false;
        return;
      }

      const item = cart.find((entry) => entry.code === modal.dataset.productCode);
      if (item) {
        item.quantity = Math.min(20, Number(item.quantity) + quantity);
      } else {
        cart.push({
          code: modal.dataset.productCode,
          name: modal.dataset.productName,
          price: Number(modal.dataset.productPrice),
          quantity
        });
      }
      saveCart();
      renderCart();
      purchaseModal.addEventListener("hidden.bs.modal", function openCartDrawer() {
        purchaseModal.removeEventListener("hidden.bs.modal", openCartDrawer);
        bootstrap.Offcanvas.getOrCreateInstance(cartDrawer).show();
      }, { once: true });
      bootstrap.Modal.getOrCreateInstance(modal).hide();
    });

    cartDrawer?.addEventListener("show.bs.offcanvas", renderCart);

    byId("checkoutButton")?.addEventListener("click", () => {
      if (cart.length === 0) return;
      const form = byId("checkoutForm");
      form.reset();
      clearFormValidation(form);
      byId("checkoutError").hidden = true;
      renderCheckoutSummary();
      openCheckoutAfterDrawer = true;
      bootstrap.Offcanvas.getOrCreateInstance(cartDrawer).hide();
    });

    cartDrawer?.addEventListener("hidden.bs.offcanvas", () => {
      if (!openCheckoutAfterDrawer) return;
      openCheckoutAfterDrawer = false;
      bootstrap.Modal.getOrCreateInstance(checkoutModal).show();
    });

    byId("returnToCartButton")?.addEventListener("click", () => {
      openCartAfterCheckout = true;
    });

    checkoutModal?.addEventListener("hidden.bs.modal", () => {
      if (showPurchaseSuccessAfterCheckout) {
        showPurchaseSuccessAfterCheckout = false;
        byId("purchaseSuccessCode").textContent = purchaseConfirmation.codigo;
        byId("purchaseSuccessMessage").textContent = purchaseConfirmation.mensaje;
        purchaseConfirmation = null;
        bootstrap.Modal.getOrCreateInstance(byId("purchaseSuccessModal")).show();
      } else if (openCartAfterCheckout) {
        openCartAfterCheckout = false;
        bootstrap.Offcanvas.getOrCreateInstance(cartDrawer).show();
      }
    });

    byId("checkoutForm")?.addEventListener("submit", async (event) => {
      event.preventDefault();
      const form = event.currentTarget;
      if (!window.alivioValidateForm(form)) return;

      const submitButton = byId("submitCheckoutButton");
      const errorMessage = byId("checkoutError");
      submitButton.disabled = true;
      errorMessage.hidden = true;
      const payload = {
        nombreContacto: byId("checkoutContactName").value,
        correoContacto: byId("checkoutEmail").value,
        telefonoContacto: byId("checkoutPhone").value,
        distrito: byId("checkoutDistrict").value,
        direccionEntrega: byId("checkoutAddress").value,
        indicaciones: byId("checkoutInstructions").value,
        items: cart.map((item) => ({
          codigo: item.code,
          cantidad: Number(item.quantity)
        }))
      };

      try {
        const headers = { "Content-Type": "application/json" };
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
        if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

        const response = await fetch("/api/compras", {
          method: "POST",
          headers,
          body: JSON.stringify(payload)
        });
        if (response.status === 401) {
          window.location.assign("/cuenta/ingresar?continuar=compra");
          return;
        }
        const responseBody = await response.json();
        if (!response.ok) {
          const message = validationMessage(
            responseBody,
            "No se pudo registrar el pedido. Revisa los datos e inténtalo nuevamente."
          );
          if (showServerErrors(form, responseBody.errores)) return;
          throw new Error(message);
        }

        purchaseConfirmation = byId("paymentDemo").checked
          ? {
              ...responseBody,
              mensaje: "Tu pedido quedó registrado. Seleccionaste el pago de demostración: no se realizó ningún cobro y el pedido sigue pendiente de confirmación."
            }
          : responseBody;
        clearCart();
        showPurchaseSuccessAfterCheckout = true;
        bootstrap.Modal.getOrCreateInstance(checkoutModal).hide();
      } catch (error) {
        errorMessage.textContent =
          error.message || "Ocurrió un error de conexión. Inténtalo nuevamente.";
        errorMessage.hidden = false;
      } finally {
        submitButton.disabled = false;
      }
    });

    const rentalModal = byId("rentalModal");
    rentalModal?.addEventListener("show.bs.modal", (event) => {
      const button = event.relatedTarget;
      if (!button) return;
      activeRental = {
        monthlyPrice: Number(button.dataset.monthlyPrice),
        deposit: Number(button.dataset.deposit),
        delivery: Number(button.dataset.delivery)
      };
      const form = byId("rentalForm");
      form.reset();
      clearFormValidation(form);
      byId("rentalProductCode").value = button.dataset.productCode;
      byId("rentalProductName").textContent = button.dataset.productName;
      byId("rentalMonthlyPrice").textContent = `${formatPrice(activeRental.monthlyPrice)} / mes`;
      byId("rentalDeposit").textContent = formatPrice(activeRental.deposit);
      byId("rentalDeliveryPrice").textContent = formatPrice(0);
      byId("rentalError").hidden = true;
      byId("rentalLoginLink").hidden = true;
      const dateInput = byId("rentalDate");
      const today = new Date();
      dateInput.min = new Date(today.getTime() - today.getTimezoneOffset() * 60000)
        .toISOString().slice(0, 10);
      updateRentalTotal();
    });

    function updateRentalTotal() {
      if (!activeRental) return;
      const needsDelivery = byId("rentalInstallation").checked;
      const deliveryCost = needsDelivery ? activeRental.delivery : 0;
      byId("rentalDeliveryPrice").textContent = formatPrice(deliveryCost);
      byId("rentalTotal").textContent = formatPrice(
        activeRental.monthlyPrice + activeRental.deposit + deliveryCost
      );
    }

    byId("rentalTerm")?.addEventListener("change", updateRentalTotal);
    byId("rentalInstallation")?.addEventListener("change", updateRentalTotal);

    byId("rentalForm")?.addEventListener("submit", async (event) => {
      event.preventDefault();
      const form = event.currentTarget;
      if (!window.alivioValidateForm(form)) return;

      const submitButton = byId("generateRentalButton");
      const errorMessage = byId("rentalError");
      submitButton.disabled = true;
      errorMessage.hidden = true;
      byId("rentalLoginLink").hidden = true;
      const payload = {
        productoCodigo: byId("rentalProductCode").value,
        nombreContacto: byId("rentalContactName").value,
        telefonoContacto: byId("rentalPhone").value,
        direccionEntrega: byId("rentalAddress").value,
        plazoMeses: Number(byId("rentalTerm").value),
        fechaEntrega: byId("rentalDate").value,
        requiereInstalacion: byId("rentalInstallation").checked
      };

      try {
        const headers = { "Content-Type": "application/json" };
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
        if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

        const response = await fetch("/api/solicitudes-alquiler", {
          method: "POST",
          headers,
          body: JSON.stringify(payload)
        });
        const responseBody = await response.json();
        if (!response.ok) {
          const message = validationMessage(
            responseBody,
            "No se pudo generar la solicitud. Revisa los datos e inténtalo nuevamente.",
          );
          const hasFieldErrors = showServerErrors(form, responseBody.errores);
          if (response.status === 401) {
            errorMessage.querySelector("[data-rental-error-message]").textContent = message;
            byId("rentalLoginLink").hidden = false;
            errorMessage.hidden = false;
            return;
          }
          if (hasFieldErrors) return;
          throw new Error(message);
        }

        bootstrap.Modal.getOrCreateInstance(rentalModal).hide();
        byId("rentalSuccessCode").textContent = responseBody.codigo;
        byId("rentalSuccessMessage").textContent = responseBody.mensaje;
        bootstrap.Modal.getOrCreateInstance(byId("rentalSuccessModal")).show();
        form.reset();
      } catch (error) {
        errorMessage.querySelector("[data-rental-error-message]").textContent =
          error.message || "Ocurrió un error de conexión. Inténtalo nuevamente.";
        errorMessage.hidden = false;
      } finally {
        submitButton.disabled = false;
      }
    });
  });
})();
