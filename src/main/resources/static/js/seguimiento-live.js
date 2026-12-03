(() => {
  const eventUrl = document.body.dataset.eventUrl;
  if (!eventUrl || !window.EventSource) return;

  const connection = document.getElementById("estadoConexion");
  const currentState = document.getElementById("estadoActual");
  const lastUpdated = document.getElementById("fechaActualizacion");
  const history = document.getElementById("historialEstados");
  const labels = {
    PENDIENTE: "Pendiente",
    EN_EVALUACION: "En evaluación",
    ASIGNADA: "Asignada",
    EN_ATENCION: "En atención",
    FINALIZADA: "Finalizada",
    CANCELADA: "Cancelada"
  };

  const stream = new EventSource(eventUrl);
  stream.addEventListener("conectado", () => {
    connection.textContent = "Seguimiento en vivo conectado.";
  });
  stream.addEventListener("estado", (event) => {
    const update = JSON.parse(event.data);
    const label = labels[update.estado] || "Estado actualizado";
    const date = new Date(update.actualizado);
    const formatted = new Intl.DateTimeFormat("es-PE", {
      dateStyle: "short",
      timeStyle: "short"
    }).format(date);

    currentState.textContent = label;
    lastUpdated.dateTime = update.actualizado;
    lastUpdated.textContent = formatted;

    const item = document.createElement("li");
    const title = document.createElement("strong");
    const time = document.createElement("time");
    title.textContent = label;
    time.dateTime = update.actualizado;
    time.textContent = formatted;
    item.append(title, time);
    history.append(item);
    connection.textContent = "El equipo actualizó el seguimiento.";

    if (update.estado === "FINALIZADA" || update.estado === "CANCELADA") {
      connection.textContent = "El seguimiento ha finalizado.";
      stream.close();
    }
  });
  stream.onerror = () => {
    connection.textContent = "Conexión interrumpida; intentando reconectar…";
  };
})();
