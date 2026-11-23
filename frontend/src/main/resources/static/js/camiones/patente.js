function formatPatente(val) {
    if (!val) return '';
    const raw = val.toUpperCase().replace(/[^A-Z0-9]/g, '');
    if (!raw) return '';

    // Los primeros caracteres deben ser letras
    let letters = '';
    let i = 0;
    while (i < raw.length && i < 2 && /[A-Z]/.test(raw[i])) {
        letters += raw[i];
        i += 1;
    }
    if (letters.length === 0) return '';
    if (i < raw.length && letters.length < 2) return letters;
    if (i >= raw.length) return letters;

    // El tercer caracter define el formato:
    const third = raw[i];
    if (/[A-Z]/.test(third)) {
        // FORMATO VIEJO: 3 letras + 3 dígitos (ej. ABC 123)
        letters += third;
        i += 1;
        let digits = '';
        while (i < raw.length && digits.length < 3) {
            if (/[0-9]/.test(raw[i])) {
                digits += raw[i];
            }
            i += 1;
        }
        return digits ? `${letters} ${digits}` : letters;
    } else if (/[0-9]/.test(third)) {
        // FORMATO NUEVO (MERCOSUR): 2 letras + 3 dígitos + 2 letras (ej. AB 123 CD)
        let digits = '';
        while (i < raw.length && digits.length < 3) {
            if (/[0-9]/.test(raw[i])) {
                digits += raw[i];
            }
            i += 1;
        }
        let endLetters = '';
        while (i < raw.length && endLetters.length < 2) {
            if (/[A-Z]/.test(raw[i])) {
                endLetters += raw[i];
            }
            i += 1;
        }
        let res = letters;
        if (digits) res += ` ${digits}`;
        if (endLetters) res += ` ${endLetters}`;
        return res;
    }

    return letters;
}

function esPatenteValida(val) {
    const regexVieja = /^[A-Z]{3} [0-9]{3}$/;
    const regexNueva = /^[A-Z]{2} [0-9]{3} [A-Z]{2}$/;
    const regexViejaSinEspacio = /^[A-Z]{3}[0-9]{3}$/;
    const regexNuevaSinEspacio = /^[A-Z]{2}[0-9]{3}[A-Z]{2}$/;
    const clean = (val || '').trim().toUpperCase();
    return regexVieja.test(clean) || regexNueva.test(clean) || regexViejaSinEspacio.test(clean) || regexNuevaSinEspacio.test(clean);
}

document.addEventListener('DOMContentLoaded', () => {
    const patenteInput = document.getElementById('patente');
    const patenteError = document.getElementById('patenteError');
    if (!patenteInput) return;

    const form = patenteInput.closest('form');

    function marcarErrorVisible(mostrar) {
        if (patenteError) {
            patenteError.classList.toggle('hidden', !mostrar);
        }
        patenteInput.setAttribute('aria-invalid', mostrar ? 'true' : 'false');
        patenteInput.classList.toggle('border-rose-500', mostrar);
        patenteInput.classList.toggle('focus:ring-rose-500', mostrar);
        patenteInput.classList.toggle('focus:border-rose-500', mostrar);
        patenteInput.classList.toggle('border-slate-300', !mostrar);
        patenteInput.classList.toggle('focus:ring-primary', !mostrar);
        patenteInput.classList.toggle('focus:border-primary', !mostrar);
    }

    function calcularCursorTrasFormateo(valorPrevio, cursorPrevio, valorNuevo) {
        const hastaCursor = valorPrevio.slice(0, cursorPrevio).replace(/[^A-Za-z0-9]/g, '').length;
        let contados = 0;
        for (let idx = 0; idx < valorNuevo.length; idx += 1) {
            if (contados >= hastaCursor) {
                return idx;
            }
            if (/[A-Za-z0-9]/.test(valorNuevo[idx])) {
                contados += 1;
            }
        }
        return valorNuevo.length;
    }

    // Formatear valor inicial si ya viene cargado (ej. en edición)
    if (patenteInput.value) {
        patenteInput.value = formatPatente(patenteInput.value);
    }

    patenteInput.addEventListener('input', () => {
        const valorPrevio = patenteInput.value;
        const cursorPrevio = typeof patenteInput.selectionStart === 'number'
            ? patenteInput.selectionStart
            : valorPrevio.length;
        const formatted = formatPatente(valorPrevio);
        if (formatted !== valorPrevio) {
            patenteInput.value = formatted;
            if (typeof patenteInput.setSelectionRange === 'function') {
                const nuevoCursor = calcularCursorTrasFormateo(valorPrevio, cursorPrevio, formatted);
                patenteInput.setSelectionRange(nuevoCursor, nuevoCursor);
            }
        }

        if (!formatted || esPatenteValida(formatted)) {
            marcarErrorVisible(false);
        }
    });

    patenteInput.addEventListener('blur', () => {
        const formatted = formatPatente(patenteInput.value);
        patenteInput.value = formatted;
        marcarErrorVisible(Boolean(formatted) && !esPatenteValida(formatted));
    });

    if (form) {
        form.addEventListener('submit', (e) => {
            const formatted = formatPatente(patenteInput.value);
            patenteInput.value = formatted;
            if (!esPatenteValida(formatted)) {
                e.preventDefault();
                marcarErrorVisible(true);
                patenteInput.focus();
            } else {
                marcarErrorVisible(false);
            }
        });
    }
});
