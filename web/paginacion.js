
function activarPaginacion(tablaId, filasPorPagina)
{

    filasPorPagina = filasPorPagina || 10;

    const tabla = document.getElementById(tablaId);
    if (!tabla) 
    {
        return;
    }

    const tbody = tabla.querySelector('tbody');
    if (!tbody) 
    {
        return;
    }

    const filas = Array.from(tbody.querySelectorAll('tr'));
    const totalPaginas = Math.max(1, Math.ceil(filas.length / filasPorPagina));
    let paginaActual = 1;

    const controles = document.createElement('div');
    controles.className = 'paginacion-controles';
    tabla.insertAdjacentElement('afterend', controles);

    function mostrarPagina(pagina) 
    {

        paginaActual = pagina;

        const inicio = (pagina - 1) * filasPorPagina;
        const fin = inicio + filasPorPagina;

        filas.forEach(function (fila, i) {
            fila.style.display = (i >= inicio && i < fin) ? '' : 'none';
        });

        dibujarControles();
    }

    function dibujarControles()
    {

        controles.innerHTML = '';

        if (totalPaginas <= 1) 
        {
            return;
        }

        const btnAnterior = document.createElement('button');
        btnAnterior.type = 'button';
        btnAnterior.className = 'paginacion-btn';
        btnAnterior.textContent = '‹ Anterior';
        btnAnterior.disabled = (paginaActual === 1);
        btnAnterior.onclick = function () 
        {
            mostrarPagina(paginaActual - 1);
        };
        controles.appendChild(btnAnterior);

        const info = document.createElement('span');
        info.className = 'paginacion-info';
        info.textContent = 'Página ' + paginaActual + ' de ' + totalPaginas;
        controles.appendChild(info);

        const btnSiguiente = document.createElement('button');
        btnSiguiente.type = 'button';
        btnSiguiente.className = 'paginacion-btn';
        btnSiguiente.textContent = 'Siguiente ›';
        btnSiguiente.disabled = (paginaActual === totalPaginas);
        btnSiguiente.onclick = function () 
        {
            mostrarPagina(paginaActual + 1);
        };
        controles.appendChild(btnSiguiente);
    }

    mostrarPagina(1);
}
