(() => {
    const input = document.getElementById('direccion');
    const suggestionsBox = document.getElementById('direccion-suggestions');
    const latField = document.getElementById('latitud');
    const lonField = document.getElementById('longitud');
    let timer = null;

    const GEOREF_PROXY = '/api/georef/autocomplete';

    function hideSuggestions() {
        suggestionsBox.style.display = 'none';
        suggestionsBox.innerHTML = '';
    }

    function showSuggestions(items) {
        if (!items || items.length === 0) {
            hideSuggestions();
            return;
        }
        suggestionsBox.innerHTML = '';
        items.forEach(item => {
            const el = document.createElement('a');
            el.className = 'dropdown-item';
            const label = item.direccion && item.direccion.trim() !== '' ? item.direccion : (item.localidad || item.provincia || '');
            el.textContent = label;
            el.href = '#';

            el.addEventListener('click', (e) => {
                e.preventDefault();
                input.value = label;
                if (item.lat != null && item.lon != null) {
                    latField.value = item.lat;
                    lonField.value = item.lon;
                } else {
                    latField.value = '';
                    lonField.value = '';
                }
                hideSuggestions();
            });

            suggestionsBox.appendChild(el);
        });
        suggestionsBox.style.display = 'block';
    }

    function dedupeByLocalidadProvincia(items) {
        const map = new Map();
        items.forEach(it => {
            const key = (it.localidad || '').trim().toUpperCase() + '|' + (it.provincia || '').trim().toUpperCase();
            if (!map.has(key)) {
                map.set(key, Object.assign({}, it, { _count: 1 }));
            } else {
                map.get(key)._count++;
            }
        });
        return Array.from(map.values());
    }

    async function fetchSuggestions(query) {
        if (!query || query.length < 2) return [];
        try {
            const res = await fetch(`${GEOREF_PROXY}?texto=${encodeURIComponent(query)}&max=8`);
            if (!res.ok) {
                console.warn('proxy fetch failed', res.status);
                return [];
            }
            const json = await res.json();
            return json;
        } catch (err) {
            console.error('Error fetching georef proxy', err);
            return [];
        }
    }


    input.addEventListener('blur', async (e) => {

        if (latField.value && lonField.value) return;

        const q = input.value && input.value.trim();
        if (!q || q.length < 2) return;


        try {
            const res = await fetch(`${GEOREF_PROXY}?texto=${encodeURIComponent(q)}&max=1`);
            if (!res.ok) return;
            const arr = await res.json();
            if (Array.isArray(arr) && arr.length > 0) {
                const first = arr[0];
                if (first.lat != null && first.lon != null) {
                    latField.value = first.lat;
                    lonField.value = first.lon;
                    if (first.direccion) input.value = first.direccion;
                }
            }
        } catch (err) {
            console.warn('failed to resolve location on blur', err);
        }
    });

    input.addEventListener('input', (e) => {
        clearTimeout(timer);
        const q = e.target.value;
        timer = setTimeout(async () => {

            latField.value = '';
            lonField.value = '';
            const items = await fetchSuggestions(q);
            const deduped = dedupeByLocalidadProvincia(items);
            showSuggestions(deduped);
        }, 250);
    });

    document.addEventListener('click', (e) => {
        if (!suggestionsBox.contains(e.target) && e.target !== input) hideSuggestions();
    });
})();
