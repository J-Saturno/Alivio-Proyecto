document.addEventListener("DOMContentLoaded", () => {
  const detailModal = document.getElementById("modalVerPedido");
  detailModal?.addEventListener("show.bs.modal", (event) => {
    const button = event.relatedTarget;
    if (!button) return;

    const setText = (selector, value, fallback = "No indicado") => {
      detailModal.querySelector(selector).textContent = value || fallback;
    };
    setText("[data-order-code]", button.dataset.pedidoCode);
    setText("[data-order-contact]", button.dataset.pedidoContacto);
    setText("[data-order-district]", button.dataset.pedidoDistrito);
    setText("[data-order-address]", button.dataset.pedidoDireccion);
    setText("[data-order-notes]", button.dataset.pedidoIndicaciones);
    setText("[data-order-date]", button.dataset.pedidoFecha);
    setText("[data-order-status]", button.dataset.pedidoEstado);
    setText("[data-order-total]", button.dataset.pedidoTotal, "0.00");

    const email = detailModal.querySelector("[data-order-email]");
    email.textContent = button.dataset.pedidoCorreo || "No indicado";
    if (button.dataset.pedidoCorreo) {
      email.href = `mailto:${button.dataset.pedidoCorreo}`;
    } else {
      email.removeAttribute("href");
    }

    const phone = detailModal.querySelector("[data-order-phone]");
    phone.textContent = button.dataset.pedidoTelefono || "No indicado";
    if (button.dataset.pedidoTelefono) {
      phone.href = `tel:${button.dataset.pedidoTelefono}`;
    } else {
      phone.removeAttribute("href");
    }

    const template = document.querySelector(button.dataset.itemsTemplate);
    if (!(template instanceof HTMLTemplateElement)) {
      throw new Error("No se encontró el detalle de productos de este pedido.");
    }
    detailModal.querySelector("[data-order-items]")
      .replaceChildren(template.content.cloneNode(true));
  });

  const statusModal = document.getElementById("modalEstadoPedido");
  statusModal?.addEventListener("show.bs.modal", (event) => {
    const button = event.relatedTarget;
    if (!button) return;
    const form = statusModal.querySelector("[data-order-status-form]");
    form.action = `/admin/pedidos/${encodeURIComponent(button.dataset.pedidoId)}/estado`;
    form.elements.namedItem("estado").value = button.dataset.pedidoState;
    statusModal.querySelector("[data-order-state-code]").textContent =
      button.dataset.pedidoCode;
  });
});
