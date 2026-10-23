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

    // Formatear valor inicial si ya viene cargado (ej. en edición)
    if (patenteInput.value) {
        patenteInput.value = formatPatente(patenteInput.value);
    }

    patenteInput.addEventListener('input', () => {
        const formatted = formatPatente(patenteInput.value);
        patenteInput.value = formatted;

        if (esPatenteValida(formatted)) {
            if (patenteError) patenteError.classList.add('hidden');
            patenteInput.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
            patenteInput.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
        } else if (formatted.length >= 6) {
            // Ya tiene longitud suficiente pero aún no es válida
            if (patenteError) patenteError.classList.remove('hidden');
            patenteInput.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
            patenteInput.classList.remove('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
        } else {
            if (patenteError) patenteError.classList.add('hidden');
            patenteInput.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
            patenteInput.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
        }
    });

    patenteInput.addEventListener('blur', () => {
        const formatted = formatPatente(patenteInput.value);
        patenteInput.value = formatted;
        if (formatted && !esPatenteValida(formatted)) {
            if (patenteError) patenteError.classList.remove('hidden');
            patenteInput.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
            patenteInput.classList.remove('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
        }
    });

    if (form) {
        form.addEventListener('submit', (e) => {
            const formatted = formatPatente(patenteInput.value);
            patenteInput.value = formatted;
            if (!esPatenteValida(formatted)) {
                e.preventDefault();
                if (patenteError) patenteError.classList.remove('hidden');
                patenteInput.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
                patenteInput.classList.remove('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
                patenteInput.focus();
            }
        });
    }
});
