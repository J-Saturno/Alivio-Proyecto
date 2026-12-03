document.addEventListener("DOMContentLoaded", () => {
  const modal = document.getElementById("modalProfesional");
  const form = modal?.querySelector("form");
  if (!modal || !form) return;

  form.addEventListener("submit", (event) => {
    const valid = typeof window.alivioValidateForm === "function"
      ? window.alivioValidateForm(form)
      : form.checkValidity();
    if (!valid) event.preventDefault();
  });

  modal.addEventListener("hidden.bs.modal", () => {
    form.reset();
    form.querySelectorAll('input:not([type="hidden"]):not([type="checkbox"]), textarea')
      .forEach((field) => { field.value = ""; });
    form.querySelectorAll("select").forEach((field) => { field.selectedIndex = 0; });
    form.querySelectorAll('input[type="checkbox"]').forEach((field) => { field.checked = false; });
    form.querySelectorAll(".is-invalid, .is-valid").forEach((field) => {
      field.classList.remove("is-invalid", "is-valid");
      field.removeAttribute("aria-invalid");
    });
    form.querySelectorAll("[data-validation-for]").forEach((feedback) => {
      feedback.textContent = "";
    });
    const summary = form.querySelector("[data-validation-summary]");
    if (summary) {
      summary.hidden = true;
      summary.textContent = summary.dataset.defaultMessage;
    }
    modal.removeAttribute("data-error-modal");
  });
});
