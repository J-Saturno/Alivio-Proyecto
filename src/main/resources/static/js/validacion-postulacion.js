(() => {
  const form = document.getElementById('formPostulacion');
  if (!(form instanceof HTMLFormElement)) return;

  const fields = Array.from(form.querySelectorAll('input[required], select[required]'));
  const messages = {
    nombreCompleto: 'Indica tu nombre completo',
    tipoProfesional: 'Selecciona tu tipo profesional',
    telefono: 'Indica tu celular',
    zonaCobertura: 'Indica tu zona de cobertura',
    especialidad: 'Selecciona tu especialidad',
    cv: 'Adjunta tu CV en formato PDF.'
  };
  const nombrePattern = /^\p{L}[\p{L}\p{M}]*(?:\.?[ ’'\-]\p{L}[\p{L}\p{M}]*)*\.?$/u;
  const distritoPattern = /^(?=[\p{L}\p{M}\p{N} .’'\-]*\p{L})[\p{L}\p{M}\p{N}]+(?:[ .’'\-][\p{L}\p{M}\p{N}]+)*\.?$/u;
  const serverInvalid = new WeakSet();
  let attemptedSubmit = fields.some(field => field.classList.contains('is-invalid'));

  fields.forEach(field => {
    if (field.classList.contains('is-invalid')) serverInvalid.add(field);
  });

  function getMessage(field) {
    if (field.type === 'file') {
      const file = field.files && field.files[0];
      if (!file) return messages.cv;
      if (!/\.pdf$/iu.test(file.name) || (file.type && file.type !== 'application/pdf')) {
        return 'El archivo debe estar en formato PDF.';
      }
      if (file.size > 5 * 1024 * 1024) return 'El archivo no debe superar los 5 MB.';
      return '';
    }

    const value = field.value.replace(/\s+/gu, ' ').trim();
    if (field.required && !value) return messages[field.id] || 'Completa este campo.';

    if (field.id === 'nombreCompleto') {
      if (value.length > 100) return 'El nombre debe tener como máximo 100 caracteres';
      if (!nombrePattern.test(value)) return 'Ingresa un nombre con letras, espacios, apóstrofes o guiones.';
    }
    if (field.id === 'telefono' && !/^9[0-9]{8}$/u.test(value)) {
      return 'Ingresa un celular de nueve dígitos que empiece con 9';
    }
    if (field.id === 'zonaCobertura') {
      const normalized = value.replace(/ +[-–—] +/gu, ',').replace(/ *[,;] */gu, ', ');
      if (normalized.length > 80) return 'La zona debe tener como máximo 80 caracteres';
      const districts = normalized.split(',').map(district => district.trim());
      if (!districts.every(district => districtPattern.test(district))) {
        return 'Ingresa distritos separados por comas, sin elementos vacíos. Ejemplo: Ate, La Molina.';
      }
    }
    return '';
  }

  function updateField(field) {
    const feedback = document.getElementById(`${field.id}Error`);
    const message = getMessage(field);
    field.classList.toggle('is-invalid', Boolean(message));
    field.classList.toggle('is-valid', !message);
    field.setAttribute('aria-invalid', String(Boolean(message)));
    if (feedback) feedback.textContent = message;
    return !message;
  }

  if (attemptedSubmit) {
    fields.forEach(field => {
      if (!serverInvalid.has(field)) updateField(field);
    });
  }

  fields.forEach(field => {
    field.addEventListener('blur', () => {
      field.dataset.touched = 'true';
      if (!serverInvalid.has(field)) updateField(field);
    });

    const revalidate = () => {
      if (!field.dataset.touched && !attemptedSubmit && !serverInvalid.has(field)) return;
      serverInvalid.delete(field);
      updateField(field);
    };
    field.addEventListener('input', revalidate);
    field.addEventListener('change', revalidate);
  });

  form.addEventListener('submit', event => {
    attemptedSubmit = true;
    const invalidFields = [];
    fields.forEach(field => {
      serverInvalid.delete(field);
      if (!updateField(field)) invalidFields.push(field);
    });
    if (invalidFields.length) {
      event.preventDefault();
      invalidFields[0].focus();
    }
  });
})();
