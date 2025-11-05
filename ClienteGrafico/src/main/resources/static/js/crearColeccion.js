/*<![CDATA[*/
document.addEventListener('DOMContentLoaded', function () {
    const modalEditar = new bootstrap.Modal(document.getElementById("editarColeccionModal"));
    const botonesEditar = document.querySelectorAll(".btn-editar");

    botonesEditar.forEach(boton => {
        boton.addEventListener("click", () => {
            // Leer los atributos data
            const id = boton.dataset.id;
            const nombre = boton.dataset.nombre;
            const descripcion = boton.dataset.descripcion;
            const fuentes = boton.dataset.fuentes ? JSON.parse(boton.dataset.fuentes) : [];
            const algoritmo = boton.dataset.algoritmo;

            // Llenar los campos del modal
            document.getElementById("coleccionId").value = id;
            document.getElementById("tituloColeccion").value = nombre;
            document.getElementById("descripcionColeccion").value = descripcion;

            // Marcar los checkboxes de fuentes
            const checkboxes = document.querySelectorAll('#editarColeccionModal input[type="checkbox"][th\\:field="*{fuentes}"]');
            checkboxes.forEach(checkbox => {
                checkbox.checked = fuentes.includes(parseInt(checkbox.value));
            });

            // Seleccionar algoritmo de consenso
            if (algoritmo) {
                document.getElementById("algoritmoConsenso").value = algoritmo;
            }

            // Mostrar el modal
            modalEditar.show();
        });
    });



// LO NUEVO


        const modal = document.getElementById('confirmarEliminarModal');
        modal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            const handle = button.getAttribute('data-handle');
            document.getElementById('handleEliminar').value = handle;
        });
    // ===== CRITERIOS =====
    const btnAgregarCriterio = document.getElementById('btnAgregarCriterio');
    const criteriosList = document.getElementById('criteriosList');
    const criteriosHidden = document.getElementById('criteriosHidden');
    const selectTipoCriterio = document.getElementById('selectTipoCriterio');
    const criterioDetalle = document.getElementById('criterioDetalle');
    const btnAgregarCriterioModal = document.getElementById('btnAgregarCriterioModal');

    let criterioSeleccionado = null;
    let index = 0;

    const modalCriterio = new bootstrap.Modal(document.getElementById('criterioModal'));

    btnAgregarCriterio.addEventListener('click', () => modalCriterio.show());

    selectTipoCriterio.addEventListener('change', () => {
        criterioSeleccionado = selectTipoCriterio.value;
        criterioDetalle.innerHTML = '';

        if (criterioSeleccionado === 'Fecha del Hecho') {
            criterioDetalle.innerHTML = `
                <label>Fecha Desde</label>
                <input type="date" class="form-control mb-2" id="fechaDesde">
                <label>Fecha Hasta</label>
                <input type="date" class="form-control" id="fechaHasta">
            `;
        } else if (criterioSeleccionado === 'Categoría') {
            // Generar select dinámicamente
            criterioDetalle.innerHTML = `
                <label>Selecciona Categoría</label>
                <select class="form-select" id="categoriaSelect">
                    <option value="" disabled selected>Seleccione</option>
                    ${categorias.map(cat => `<option value="${cat}">${cat}</option>`).join('')}
                </select>
            `;
            // Inicializar Select2
            $('#categoriaSelect').select2({
                dropdownParent: $('#criterioModal'),
                width: '100%',
                theme: 'bootstrap-5',
                placeholder: 'Seleccione categoría'
            });
        } else if (criterioSeleccionado === 'Ubicacion') {
            criterioDetalle.innerHTML = `
                <label>Selecciona Ubicación</label>
                <select class="form-select" id="ubicacionSelect">
                    <option value="" disabled selected>Seleccione</option>
                    ${ubicaciones.map(ubi => `<option value="${ubi}">${ubi}</option>`).join('')}
                </select>
            `;
            // Inicializar Select2
            $('#ubicacionSelect').select2({
                dropdownParent: $('#criterioModal'),
                width: '100%',
                theme: 'bootstrap-5',
                placeholder: 'Seleccione ubicación'
            });
        }
    });

    btnAgregarCriterioModal.addEventListener('click', () => {
        if (!criterioSeleccionado) return;

        let texto = criterioSeleccionado;
        let desde = '';
        let hasta = '';
        let cat = '';
        let ubi = '';

        if (criterioSeleccionado === 'Fecha del Hecho') {
            desde = document.getElementById('fechaDesde').value;
            hasta = document.getElementById('fechaHasta').value;
            texto += `: ${desde} → ${hasta}`;
        } else if (criterioSeleccionado === 'Categoría') {
            cat = document.getElementById('categoriaSelect').value;
            texto += `: ${cat}`;
        } else if (criterioSeleccionado === 'Ubicacion') {
            ubi = document.getElementById('ubicacionSelect').value;
            texto += `: ${ubi}`;
        }

        // Badge visual
        const div = document.createElement('div');
        div.classList.add('badge', 'bg-primary', 'text-white', 'me-2', 'mb-1', 'p-2', 'd-inline-flex', 'align-items-center');
        div.innerHTML = `<span>${texto}</span>
                         <button type="button" class="btn-close btn-close-white btn-sm ms-2" aria-label="Cerrar"></button>`;
        criteriosList.appendChild(div);

        // Hidden inputs
        const hiddenGroup = document.createElement('div');
        if (criterioSeleccionado === 'Fecha del Hecho') {
            hiddenGroup.innerHTML = `
                <input type="hidden" name="criteriosSeleccionados[${index}].tipo" value="${criterioSeleccionado}">
                <input type="hidden" name="criteriosSeleccionados[${index}].fechaDesde" value="${desde}">
                <input type="hidden" name="criteriosSeleccionados[${index}].fechaHasta" value="${hasta}">
            `;
        } else if (criterioSeleccionado === 'Categoría') {
            hiddenGroup.innerHTML = `
                <input type="hidden" name="criteriosSeleccionados[${index}].tipo" value="${criterioSeleccionado}">
                <input type="hidden" name="criteriosSeleccionados[${index}].categoria" value="${cat}">
            `;
        } else if (criterioSeleccionado === 'Ubicacion') {
            hiddenGroup.innerHTML = `
                <input type="hidden" name="criteriosSeleccionados[${index}].tipo" value="${criterioSeleccionado}">
                <input type="hidden" name="criteriosSeleccionados[${index}].ubicacion" value="${ubi}">
            `;
        }
        criteriosHidden.appendChild(hiddenGroup);

        // Función para eliminar badge e input oculto
        div.querySelector('button').addEventListener('click', () => {
            div.remove();
            hiddenGroup.remove();
        });

        index++;
        modalCriterio.hide();
    });

    // ===== FUENTES =====
    const fuentesList = document.getElementById('fuentesList');
    const fuentesHidden = document.getElementById('fuentesHidden');
    const nuevaFuenteBtn = document.getElementById('nuevaFuente');
    const fuenteModal = new bootstrap.Modal(document.getElementById('fuenteModal'));
    const selectFuente = document.getElementById('selectFuente');
    const btnAgregarFuenteModal = document.getElementById('btnAgregarFuenteModal');

    let fuentesSeleccionadas = [];

    nuevaFuenteBtn.addEventListener('click', () => {
        selectFuente.value = '';
        fuenteModal.show();
    });

    btnAgregarFuenteModal.addEventListener('click', () => {
        const selectedOption = selectFuente.options[selectFuente.selectedIndex];
        if (!selectedOption) return;

        const fuenteId = selectedOption.value;
        const fuenteNombre = selectedOption.text;

        // Evitar duplicados
        if (fuentesSeleccionadas.some(f => f.id === fuenteId)) return;

        fuentesSeleccionadas.push({id: fuenteId, nombre: fuenteNombre});
        actualizarFuentesUI();
        fuenteModal.hide();
    });

    function actualizarFuentesUI() {
        fuentesList.innerHTML = '';
        fuentesHidden.innerHTML = '';

        fuentesSeleccionadas.forEach((f, index) => {
            // Visual igual que los criterios (badge azul con botón de cierre)
            const badge = document.createElement('div');
            badge.classList.add(
                'badge',
                'bg-primary',
                'text-white',
                'me-2',
                'mb-1',
                'p-2',
                'd-inline-flex',
                'align-items-center'
            );
            badge.innerHTML = `
                <span>${f.nombre}</span>
                <button type="button" class="btn-close btn-close-white btn-sm ms-2" aria-label="Cerrar"></button>
            `;

            // Botón de eliminar
            badge.querySelector('button').addEventListener('click', () => {
                fuentesSeleccionadas = fuentesSeleccionadas.filter(fs => fs.id !== f.id);
                actualizarFuentesUI();
            });

            fuentesList.appendChild(badge);

            // Input oculto para enviar los IDs al backend
            const input = document.createElement('input');
            input.type = 'hidden';
            input.name = 'fuentes';
            input.value = f.id;
            fuentesHidden.appendChild(input);
        });
    }

    // ===== ALGORITMO =====
    const algoritmoList = document.getElementById('algoritmoList');
    const algoritmoHidden = document.getElementById('algoritmoHidden');
    const btnAgregarAlgoritmo = document.getElementById('btnAgregarAlgoritmo');
    const algoritmoModal = new bootstrap.Modal(document.getElementById('algoritmoModal'));
    const selectAlgoritmo = document.getElementById('selectAlgoritmo');
    const btnAgregarAlgoritmoModal = document.getElementById('btnAgregarAlgoritmoModal');

    let algoritmoSeleccionado = null;

// Abrir modal
    btnAgregarAlgoritmo.addEventListener('click', () => {
        selectAlgoritmo.value = algoritmoSeleccionado || '';
        algoritmoModal.show();
    });

// Guardar algoritmo seleccionado
    btnAgregarAlgoritmoModal.addEventListener('click', () => {
        const valor = selectAlgoritmo.value;
        if (!valor) return;

        algoritmoSeleccionado = valor;
        actualizarAlgoritmoUI();
        algoritmoModal.hide();
    });

    function actualizarAlgoritmoUI() {
        algoritmoList.innerHTML = '';
        algoritmoHidden.innerHTML = '';

        if (!algoritmoSeleccionado) return;

        // Badge visual
        const div = document.createElement('div');
        div.classList.add('badge', 'bg-primary', 'text-white', 'me-2', 'mb-1', 'p-2', 'd-inline-flex', 'align-items-center');
        div.innerHTML = `<span>${algoritmoSeleccionado}</span>
                     <button type="button" class="btn-close btn-close-white btn-sm ms-2" aria-label="Cerrar"></button>`;
        algoritmoList.appendChild(div);

        // Input hidden
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = 'algoritmoConsenso';
        input.value = algoritmoSeleccionado;
        algoritmoHidden.appendChild(input);

        // Función para eliminar
        div.querySelector('button').addEventListener('click', () => {
            algoritmoSeleccionado = null;
            actualizarAlgoritmoUI();
        });
    }

// Inicializar con valor de backend (cuando editás una colección existente)
    document.addEventListener('DOMContentLoaded', () => {
        const valorInicial = document.getElementById('algoritmoConsenso')?.value;
        if (valorInicial) {
            algoritmoSeleccionado = valorInicial;
            actualizarAlgoritmoUI();
        }
    });


    /*
    const fuentesList = document.getElementById('fuentesList');
    const fuentesHidden = document.getElementById('fuentesHidden');
    const nuevaFuenteBtn = document.getElementById('nuevaFuente');
    const fuenteModal = new bootstrap.Modal(document.getElementById('fuenteModal'));
    const selectFuente = document.getElementById('selectFuente');
    const btnAgregarFuenteModal = document.getElementById('btnAgregarFuenteModal');

    let fuentesSeleccionadas = [];

    nuevaFuenteBtn.addEventListener('click', () => {
        selectFuente.value = '';
        fuenteModal.hide(); // opcional, depende de tu flujo
        fuenteModal.show();
    });

    btnAgregarFuenteModal.addEventListener('click', () => {
        const selectedOption = selectFuente.options[selectFuente.selectedIndex];
        if (!selectedOption) return;

        const fuenteId = selectedOption.value;
        const fuenteNombre = selectedOption.text;

        if (fuentesSeleccionadas.some(f => f.id === fuenteId)) return;

        fuentesSeleccionadas.push({id: fuenteId, nombre: fuenteNombre});
        actualizarFuentesUI();
        fuenteModal.hide();
    });

    function actualizarFuentesUI() {
        fuentesList.innerHTML = '';
        fuentesHidden.innerHTML = '';

        fuentesSeleccionadas.forEach(f => {
            const div = document.createElement('div');
            div.className = 'mb-2 d-flex justify-content-between align-items-center';
            div.innerHTML = `<span>${f.nombre}</span>
                             <button type="button" class="btn btn-sm btn-danger">❌</button>`;
            div.querySelector('button').addEventListener('click', () => {
                fuentesSeleccionadas = fuentesSeleccionadas.filter(fs => fs.id !== f.id);
                actualizarFuentesUI();
            });
            fuentesList.appendChild(div);

            const input = document.createElement('input');
            input.type = 'hidden';
            input.name = 'fuentes';
            input.value = f.id;
            fuentesHidden.appendChild(input);
        });
    }*/

});
/*]]>*/
