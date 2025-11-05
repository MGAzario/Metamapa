document.addEventListener('DOMContentLoaded', function () {

    function abrirModalParaHecho(hechoId) {
        document.getElementById('hechoId').value = hechoId;
        const modal = bootstrap.Modal.getOrCreateInstance(document.getElementById('eliminarModal'));
        modal.show();
    }

    document.querySelectorAll('.btn-eliminar').forEach(btn => {
        btn.addEventListener('click', () => {
            const hechoId = btn.dataset.id;
            abrirModalParaHecho(hechoId);
        });
    });

    const enviarBtn = document.getElementById('enviarSolicitud');
    if (enviarBtn) {
        enviarBtn.addEventListener('click', function() {
            const justificacion = document.getElementById('justificacion').value.trim();
            const hechoId = document.getElementById('hechoId').value;

            if (!justificacion) {
                alert('Por favor escribí un motivo para la eliminación.');
                return;
            }
            if (!hechoId) {
                alert('Error: no se pudo identificar el hecho.');
                return;
            }

            fetch(`/contribuyente/solicitarEliminacion/${hechoId}`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                credentials: "include",
                body: JSON.stringify({ fundamento: justificacion })
            })
                .then(response => {
                    if (!response.ok) throw new Error("Error al enviar la solicitud");
                    return response.text();
                })
                .then(msg => {
                    const eliminarModalEl = document.getElementById('eliminarModal');
                    const eliminarModal = bootstrap.Modal.getOrCreateInstance(eliminarModalEl);

                    eliminarModalEl.addEventListener('hidden.bs.modal', function handler() {
                        document.getElementById('justificacion').value = '';

                        const confirmModalEl = document.getElementById('confirmacionModal');
                        const confirmModal = bootstrap.Modal.getOrCreateInstance(confirmModalEl);
                        confirmModal.show();

                        eliminarModalEl.removeEventListener('hidden.bs.modal', handler);
                    });

                    eliminarModal.hide();
                })
                .catch(err => {
                    console.error(err);
                    alert("Error al enviar la solicitud.");
                });
        });
    }

});