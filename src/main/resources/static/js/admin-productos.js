document.addEventListener("DOMContentLoaded", () => {
  const modal = document.getElementById("modalNuevoProducto");
  const form = modal?.querySelector("form");
  if (!modal || !form) return;

  form.addEventListener("submit", (event) => {
    const valid = typeof window.alivioValidateForm === "function"
      ? window.alivioValidateForm(form)
      : form.checkValidity();
    if (valid) return;

    event.preventDefault();
    const feedbackMessages = Array.from(form.querySelectorAll("[data-validation-for]"));
    for (const field of form.querySelectorAll("input[required], select[required], textarea[required]")) {
      if (field.checkValidity()) continue;
      const feedback = feedbackMessages.find((message) =>
        message.dataset.validationFor === field.name);
      if (!feedback) continue;
      feedback.textContent = feedback.dataset.defaultMessage || field.validationMessage;
      feedback.classList.add("d-block");
    }
  });

  modal.addEventListener("hidden.bs.modal", () => {
    form.reset();
    form.querySelectorAll('input:not([type="hidden"]), textarea')
      .forEach((field) => { field.value = ""; });
    form.querySelectorAll("select").forEach((field) => { field.selectedIndex = 0; });
    form.querySelectorAll(".is-invalid, .is-valid").forEach((field) => {
      field.classList.remove("is-invalid", "is-valid");
      field.removeAttribute("aria-invalid");
    });
    form.querySelectorAll("[data-validation-for]").forEach((feedback) => {
      feedback.textContent = "";
    });
    const summary = form.querySelector("[data-validation-summary]");
    if (summary) summary.hidden = true;
    modal.removeAttribute("data-error-modal");
  });
});
