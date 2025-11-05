function mostrarLoader(event) {
    event.preventDefault();

    var loaderModal = new bootstrap.Modal(document.getElementById('loaderModal'), {
        backdrop: 'static',
        keyboard: false
    });
    loaderModal.show();

    setTimeout(() => {
        event.target.submit();
    }, 100);
}
