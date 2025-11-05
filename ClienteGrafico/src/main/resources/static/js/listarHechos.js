document.addEventListener("DOMContentLoaded", function () {
    const hechoModal = document.getElementById('hechoModal');
    const toggleCheckbox = document.getElementById("toggleCheckbox");
    const handle = new URLSearchParams(window.location.search).get("handle");


    if (hechoModal) {
        // Escucha el evento 'show.bs.modal' de Bootstrap
        hechoModal.addEventListener('show.bs.modal', function (event) {
            // Elemento que disparó el modal (la tarjeta 'hecho-card')
            const cardElement = event.relatedTarget;

            // Extraer los datos de los atributos 'data-'
            const id = cardElement.getAttribute('data-id');
            const titulo = cardElement.getAttribute('data-titulo');
            const descripcion = cardElement.getAttribute('data-descripcion');

            // Actualizar el contenido del modal
            const modalTitleElement = hechoModal.querySelector('#modalTitle');
            const modalDescElement = hechoModal.querySelector('#modalDesc');

            if (modalTitleElement) {
                modalTitleElement.textContent = titulo;
            }

            if (modalDescElement) {
                modalDescElement.textContent = descripcion;
            }

            // (Opcional) Guardar el ID en el modal si se necesita para otras acciones
            hechoModal.setAttribute('data-current-id', id);
        });
    }

    toggleCheckbox.addEventListener("change", function () {
        const nuevoModo = this.checked ? "curado" : "irrestricto";

        fetch(`/public/listarHechos`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                handle: handle,
                page: 0,
                pageSize: 10,
                modoNavegacion: nuevoModo
            })
        })
            .then(res => res.json())
            .then(data => {
                const contenedor = document.querySelector(".container .mb-3");
                if (!contenedor) return;

                // limpiar el listado actual
                contenedor.innerHTML = "";

                // agregar cada hecho recibido
                data.hechos.forEach(hecho => {
                    const card = document.createElement("div");
                    card.className = "card mb-3 hecho-card";
                    card.setAttribute("data-bs-toggle", "modal");
                    card.setAttribute("data-bs-target", "#hechoModal");
                    card.setAttribute("data-id", hecho.id);
                    card.setAttribute("data-titulo", hecho.titulo);
                    card.setAttribute("data-descripcion", hecho.descripcion);

                    card.innerHTML = `
            <div class="card-body">
                <h5>${hecho.titulo}</h5>
                <p>${hecho.descripcion}</p>
                <button type="button" class="button btn-eliminar"
                        data-bs-toggle="modal"
                        data-bs-target="#eliminarModal"
                        data-id="${hecho.id}">
                    Solicitar eliminación
                </button>
            </div>
        `;
                    contenedor.appendChild(card);
                });

                // Reasociar eventos para los botones de eliminación y modales
                asociarEventosHechos();
            })
            .catch(err => console.error(err));
    });
});

function asociarEventosHechos() {
    document.querySelectorAll('.hecho-card').forEach(card => {
        card.addEventListener('click', (event) => {
            const titulo = card.dataset.titulo;
            const descripcion = card.dataset.descripcion;
            document.getElementById('modalTitle').textContent = titulo;
            document.getElementById('modalDesc').textContent = descripcion;
        });
    });
}
