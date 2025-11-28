document.addEventListener('DOMContentLoaded', function () {

    // -----------------------
    // Helpers para mostrar modales de éxito / error
    // -----------------------
    function showSuccessModal(message) {
        const msg = message || 'Operación realizada correctamente.';
        const successMsgEl = document.getElementById('successModalMsg');
        if (successMsgEl) successMsgEl.textContent = msg;

        // preferimos mostrar confirmacionModal si existe (compatibilidad con tu markup)
        const preferEl = document.getElementById('confirmacionModal') || document.getElementById('successModal');
        if (!preferEl) {
            // fallback simple
            alert(msg);
            return;
        }
        const bs = bootstrap.Modal.getOrCreateInstance(preferEl);
        bs.show();
    }

    function showErrorModal(message) {
        const msg = message || 'Ocurrió un error.';
        const errMsgEl = document.getElementById('errorModalMsg');
        if (errMsgEl) errMsgEl.textContent = msg;

        const errEl = document.getElementById('errorModal');
        if (!errEl) {
            // fallback simple
            alert(msg);
            return;
        }
        const bs = bootstrap.Modal.getOrCreateInstance(errEl);
        bs.show();
    }

    // -----------------------
    // Abrir modal de justificación
    // -----------------------
    function abrirModalParaHecho(hechoId) {
        const inputId = document.getElementById('hechoId');
        if (inputId) {
            inputId.value = hechoId;
            const modalEl = document.getElementById('eliminarModal');
            if (!modalEl) return;
            const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
            modal.show();
        }
    }

    // -----------------------
    // Delegación para botones "Solicitar eliminación"
    // -----------------------
    document.body.addEventListener('click', function(event) {
        const btn = event.target.closest && event.target.closest('.btn-eliminar');
        if (!btn) return;
        // prevenir que el click abra otros modales o navegue
        event.stopPropagation();
        const hechoId = btn.getAttribute('data-id');
        abrirModalParaHecho(hechoId);
    });

    // -----------------------
    // Envío de la solicitud (con validación de minlength 500)
    // -----------------------
    const enviarBtn = document.getElementById('enviarSolicitud');

    if (enviarBtn) {
        enviarBtn.addEventListener('click', function() {
            const justificacionEl = document.getElementById('justificacion');
            const hechoIdEl = document.getElementById('hechoId');

            const justificacion = justificacionEl ? justificacionEl.value : '';
            const hechoId = hechoIdEl ? hechoIdEl.value : '';

            // Validaciones en JS: required + minlength
            if (!justificacion || justificacion.trim().length === 0) {
                showErrorModal('Por favor escribí un motivo para la eliminación.');
                // poner foco en el textarea
                if (justificacionEl) justificacionEl.focus();
                return;
            }

            const textoTrim = justificacion.trim();
            const minLen = parseInt(justificacionEl && justificacionEl.getAttribute('minlength')) || 500;
            if (textoTrim.length < minLen) {
                showErrorModal(`La justificación debe tener al menos ${minLen} caracteres. Actualmente tiene ${textoTrim.length}.`);
                if (justificacionEl) justificacionEl.focus();
                return;
            }

            if (!hechoId) {
                showErrorModal('Error: no se pudo identificar el hecho.');
                return;
            }

            // --- CSRF headers si existen (Spring Security) ---
            const csrfTokenMeta = document.querySelector('meta[name="_csrf"]');
            const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');
            const headers = {
                "Content-Type": "application/json"
            };

            if (csrfTokenMeta && csrfHeaderMeta) {
                headers[csrfHeaderMeta.content] = csrfTokenMeta.content;
            }
            // --------------------------------------------------

            // Deshabilitar botón para evitar reenvíos múltiples
            enviarBtn.disabled = true;
            enviarBtn.classList.add('disabled');

            fetch(`/contribuyente/solicitarEliminacion/${encodeURIComponent(hechoId)}`, {
                method: "POST",
                headers: headers,
                credentials: "include",
                body: JSON.stringify({ fundamento: textoTrim })
            })
                .then(response => {
                    if (!response.ok) {
                        // intentamos extraer mensaje JSON legible, si no sale usamos status
                        return response.json()
                            .then(j => { throw new Error(j.message || ('Error: ' + response.status)); })
                            .catch(() => { throw new Error('Error en la respuesta: ' + response.status); });
                    }
                    // la API puede devolver texto o JSON; aceptamos texto
                    return response.text();
                })
                .then(msg => {
                    // Ocultar el modal de eliminación (si existe) y mostrar confirmación en su lugar
                    const eliminarModalEl = document.getElementById('eliminarModal');
                    if (eliminarModalEl) {
                        const eliminarModal = bootstrap.Modal.getOrCreateInstance(eliminarModalEl);
                        // Al cerrarse, mostramos el modal de confirmación/éxito
                        const handler = function () {
                            // limpieza del campo de texto
                            if (justificacionEl) justificacionEl.value = '';
                            // mostrar confirmación preferida
                            const confirmEl = document.getElementById('confirmacionModal') || document.getElementById('successModal');
                            if (confirmEl) {
                                const confirmModal = bootstrap.Modal.getOrCreateInstance(confirmEl);
                                // Si la API devolvió mensaje, lo mostramos si hay elemento para eso
                                const successMsgEl = document.getElementById('successModalMsg');
                                if (successMsgEl && msg) successMsgEl.textContent = String(msg);
                                confirmModal.show();
                            } else {
                                // fallback
                                showSuccessModal(msg || 'Solicitud de eliminación enviada.');
                            }
                            // remover listener para evitar múltiples ejecuciones
                            eliminarModalEl.removeEventListener('hidden.bs.modal', handler);
                        };
                        eliminarModalEl.addEventListener('hidden.bs.modal', handler);
                        // Hide the eliminar modal
                        eliminarModal.hide();

                        // Safety: limpiar backdrops si Bootstrap se queda colgado
                        setTimeout(() => {
                            document.querySelectorAll('.modal-backdrop').forEach(b => b.remove());
                            document.body.classList.remove('modal-open');
                            document.body.style.overflow = '';
                            document.body.style.paddingRight = '';
                        }, 350);
                    } else {
                        // si no hay modal, mostramos directamente la confirmación
                        showSuccessModal(msg || 'Solicitud de eliminación enviada.');
                        if (justificacionEl) justificacionEl.value = '';
                    }
                })
                .catch(err => {
                    console.error(err);
                    showErrorModal(err.message || 'Error al enviar la solicitud.');
                })
                .finally(() => {
                    // re-habilitar el botón
                    enviarBtn.disabled = false;
                    enviarBtn.classList.remove('disabled');
                });
        });
    }

});
