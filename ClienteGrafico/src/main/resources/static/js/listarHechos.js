document.addEventListener("DOMContentLoaded", function () {

    // =========================================================
    // 1. INICIALIZACIÓN DE SELECT2
    // =========================================================
    if (typeof $ !== 'undefined' && $('.select2-simple').length > 0) {
        $('.select2-simple').select2({
            theme: 'bootstrap-5',
            width: '100%',
            placeholder: 'Seleccione una opción',
            allowClear: true
        });
    }

    // =========================================================
    // 2. GEOLOCALIZACIÓN ("CERCA DE MÍ")
    // =========================================================
    const btnGeo = document.getElementById('btnGeo');
    const inputLat = document.getElementById('inputLat');
    const inputLon = document.getElementById('inputLon');
    const inputRadio = document.getElementById('inputRadio');
    const geoStatus = document.getElementById('geoStatus');

    if (btnGeo) {
        btnGeo.addEventListener('click', function() {
            if (!navigator.geolocation) {
                alert("Tu navegador no soporta geolocalización.");
                return;
            }
            btnGeo.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Buscando...';
            btnGeo.disabled = true;

            navigator.geolocation.getCurrentPosition(
                (position) => {
                    inputLat.value = position.coords.latitude.toFixed(6);
                    inputLon.value = position.coords.longitude.toFixed(6);
                    if (!inputRadio.value) inputRadio.value = 10;

                    btnGeo.innerHTML = '<i class="fas fa-check"></i> Ubicación fijada';
                    btnGeo.classList.remove('btn-outline-primary');
                    btnGeo.classList.add('btn-success');
                    btnGeo.disabled = false;
                    if(geoStatus) geoStatus.innerText = "Coordenadas detectadas correctamente.";
                },
                (error) => {
                    console.error(error);
                    btnGeo.innerHTML = '<i class="fas fa-times"></i> Error';
                    btnGeo.classList.remove('btn-outline-primary');
                    btnGeo.classList.add('btn-danger');
                    btnGeo.disabled = false;
                    let msg = "No se pudo obtener ubicación.";
                    if (error.code === 1) msg = "Permiso denegado.";
                    if(geoStatus) geoStatus.innerText = msg;
                }
            );
        });
    }

    // =========================================================
    // 3. LIMPIEZA DEL FORMULARIO (NUEVO: Agregado para URL limpia)
    // =========================================================
    const filtrosForm = document.getElementById('filtrosForm');
    if(filtrosForm){
        filtrosForm.addEventListener('submit', function(e){
            Array.from(filtrosForm.elements).forEach(el => {
                if (!el.name) return;
                if (el.type === 'hidden' && el.name === 'page') return;
                // Deshabilita inputs vacíos para que no viajen en la URL
                if (el.value === '' || el.value === null) el.disabled = true;
            });
        });
    }

    // =========================================================
    // 4. LÓGICA DEL MODAL DE DETALLE
    // =========================================================
    const hechoModal = document.getElementById('hechoModal');
    if (hechoModal) {
        hechoModal.addEventListener('show.bs.modal', function (event) {
            const cardElement = event.relatedTarget;
            const id = cardElement.getAttribute('data-id');
            const titulo = cardElement.getAttribute('data-titulo');
            const descripcion = cardElement.getAttribute('data-descripcion');
            const imagenUrl = cardElement.getAttribute('data-imagen');

            hechoModal.querySelector('#modalTitle').textContent = titulo;
            hechoModal.querySelector('#modalDesc').textContent = descripcion;

            const img = hechoModal.querySelector('#modalImg');
            const imgCont = hechoModal.querySelector('#modalImgContainer');

            if (img && imgCont) {
                if (imagenUrl && imagenUrl !== 'null' && imagenUrl.trim() !== '') {
                    img.src = imagenUrl; imgCont.style.display = 'block';
                } else {
                    img.src = ''; imgCont.style.display = 'none';
                }
            }
            hechoModal.setAttribute('data-current-id', id);
        });
    }

    // =========================================================
    // 5. LÓGICA DEL TOGGLE / AJAX
    // =========================================================
    const toggleCheckbox = document.getElementById("toggleCheckbox");
    const handle = new URLSearchParams(window.location.search).get("handle");

    if (toggleCheckbox) {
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
                    let contenedor = document.getElementById("contenedorHechos");
                    if (!contenedor) contenedor = document.querySelector(".hecho-card").parentElement;
                    if (!contenedor) return;

                    contenedor.innerHTML = "";

                    data.hechos.forEach(hecho => {
                        const card = document.createElement("div");
                        card.className = "card mb-3 hecho-card";
                        card.setAttribute("data-bs-toggle", "modal");
                        card.setAttribute("data-bs-target", "#hechoModal");
                        card.setAttribute("data-id", hecho.id);
                        card.setAttribute("data-titulo", hecho.titulo);
                        card.setAttribute("data-descripcion", hecho.descripcion);
                        card.setAttribute("data-imagen", hecho.imagenUrl);

                        let imagenHtml = '';
                        if (hecho.imagenUrl && hecho.imagenUrl !== 'null' && hecho.imagenUrl !== '') {
                            imagenHtml = `<div class="mb-2"><img src="${hecho.imagenUrl}" alt="${hecho.titulo}" loading="lazy" style="max-width:100%; height:auto; border-radius:6px;"></div>`;
                        }

                        const fecha = new Date(hecho.fechaCreacion).toLocaleDateString();

                        card.innerHTML = `
                        <div class="card-body">
                            <h5>${hecho.titulo}</h5>
                            <p>${hecho.descripcion}</p>
                            ${imagenHtml}
                            <div class="d-flex justify-content-between align-items-center mt-2">
                                <small>Creado: ${fecha}</small>
                                <button type="button" class="button btn-eliminar"
                                        data-bs-toggle="modal"
                                        data-bs-target="#eliminarModal"
                                        data-id="${hecho.id}">
                                    Solicitar eliminación
                                </button>
                            </div>
                        </div>
                    `;
                        contenedor.appendChild(card);
                    });
                })
                .catch(err => console.error(err));
        });
    }
});