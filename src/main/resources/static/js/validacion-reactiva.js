(() => {
  const nombrePattern =
    /^\p{L}[\p{L}\p{M}]*(?:\.?[ ’'\-]\p{L}[\p{L}\p{M}]*)*\.?$/u;
  const distritoPattern =
    /^(?=[\p{L}\p{M}\p{N} .’'\-]*\p{L})[\p{L}\p{M}\p{N}]+(?:[ .’'\-][\p{L}\p{M}\p{N}]+)*\.?$/u;

  function matchesServerRule(field) {
    const value = field.value.replace(/\s+/gu, " ").trim();
    if (field.required && !value) return false;
    if (["nombreCompleto", "nombreContacto", "nombrePaciente"].includes(field.name)) {
      return nombrePattern.test(value);
    }
    if (field.name === "distrito") return distritoPattern.test(value);
    if (field.name === "direccionEntrega") return Boolean(value) && value.length <= 250;
    if (field.name === "zonaCobertura") {
      const normalized = value.replace(/ +[-–—] +/gu, ",").replace(/ *[,;] */gu, ", ");
      return normalized.length <= 80 &&
        normalized.split(", ").every((district) => distritoPattern.test(district));
    }
    if (field.type === "date" && field.required && !field.min) {
      const today = new Date();
      const todayValue = [
        today.getFullYear(),
        String(today.getMonth() + 1).padStart(2, "0"),
        String(today.getDate()).padStart(2, "0"),
      ].join("-");
      return Boolean(value) && value >= todayValue;
    }
    return true;
  }

  function hasValue(field) {
    if (field.type === "checkbox" || field.type === "radio") return field.checked;
    return field.value.trim() !== "";
  }

  function updateField(field) {
    const form = field.closest("form");
    const feedback = Array.from(form?.querySelectorAll("[data-validation-for]") || [])
      .find((element) => element.dataset.validationFor === field.name);
    if (!field.required && !hasValue(field)) {
      field.classList.remove("is-invalid", "is-valid");
      field.removeAttribute("aria-invalid");
      if (feedback) feedback.textContent = "";
      return true;
    }

    const valid = field.checkValidity() && matchesServerRule(field);
    field.classList.toggle("is-invalid", !valid);
    field.classList.toggle("is-valid", valid);
    field.setAttribute("aria-invalid", String(!valid));
    if (feedback) {
      if (valid) feedback.textContent = "";
      else if (!feedback.textContent.trim()) {
        feedback.textContent = feedback.dataset.defaultMessage || "";
      }
    }
    return valid;
  }

  window.alivioValidateForm = (form) => {
    const fields = Array.from(form.querySelectorAll("input, select, textarea"))
      .filter((field) => !field.disabled && !field.readOnly &&
        (field.required || hasValue(field) || field.matches(".is-invalid, .is-valid")));
    fields.forEach(updateField);
    const valid = form.querySelector(".is-invalid") === null;
    const summary = form.querySelector("[data-validation-summary]");
    if (summary) summary.hidden = valid;
    return valid;
  };

  function handleChange(event) {
    const field = event.target;
    if (
      !(field instanceof HTMLInputElement ||
        field instanceof HTMLSelectElement ||
        field instanceof HTMLTextAreaElement) ||
      field.disabled ||
      field.readOnly
    ) {
      return;
    }
    const form = field.closest("form");
    const summary = form?.querySelector("[data-validation-summary]");
    if (form && summary && !summary.hidden) {
      window.alivioValidateForm(form);
    } else if (field.matches(".is-invalid, .is-valid")) {
      updateField(field);
    }
  }

  document.addEventListener("input", handleChange);
  document.addEventListener("change", handleChange);
  document.addEventListener("focusout", handleChange);
})();
