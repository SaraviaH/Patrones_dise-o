// Configuración
const API_BASE_URL = 'http://localhost:8080/api';
let marcasDisponibles = [];
let proveedoresData = [];
let modalProveedorInstance = null;
let modalMarcaInstance = null;

// Inicialización
document.addEventListener('DOMContentLoaded', function() {
    verificarAutenticacion();
    cargarMarcas();
    cargarProveedores();
    inicializarEventos();
    inicializarModales();
});

function verificarAutenticacion() {
    const usuario = JSON.parse(localStorage.getItem('usuario'));
    const token = localStorage.getItem('token');
    
    if (!usuario || !token) {
        Swal.fire({
            title: 'Sesión expirada',
            text: 'Por favor, inicie sesión nuevamente',
            icon: 'warning',
            confirmButtonText: 'Ir al login'
        }).then(() => {
            window.location.href = 'index.html';
        });
        return;
    }
    
    if (!usuario.activo) {
        Swal.fire({
            title: 'Cuenta inactiva',
            text: 'Su cuenta no está activa. Contacte al administrador.',
            icon: 'error',
            confirmButtonText: 'Aceptar'
        }).then(() => {
            window.location.href = 'index.html';
        });
    }
}

// Inicializar instancias de modales
function inicializarModales() {
    const modalProveedor = document.getElementById('modalProveedor');
    const modalMarca = document.getElementById('modalMarca');
    
    if (modalProveedor) {
        modalProveedorInstance = new bootstrap.Modal(modalProveedor);
    }
    if (modalMarca) {
        modalMarcaInstance = new bootstrap.Modal(modalMarca);
    }
}

// Cargar marcas disponibles
async function cargarMarcas() {
    try {
        const response = await fetch(`${API_BASE_URL}/admin/marcas/activas`);
        if (response.ok) {
            marcasDisponibles = await response.json();
            actualizarEstadisticas();
            renderizarMarcasEnFormulario();
            renderizarListaMarcas();
        } else {
            throw new Error(`Error ${response.status}: ${response.statusText}`);
        }
    } catch (error) {
        console.error('Error cargando marcas:', error);
        Swal.fire({
            title: 'Error',
            text: 'No se pudieron cargar las marcas. Verifique su conexión.',
            icon: 'error',
            confirmButtonText: 'Reintentar',
            showCancelButton: true,
            cancelButtonText: 'Cancelar'
        }).then((result) => {
            if (result.isConfirmed) {
                cargarMarcas();
            }
        });
    }
}

// Cargar proveedores
async function cargarProveedores(busqueda = '') {
    try {
        mostrarCargandoTabla();
        let url = `${API_BASE_URL}/admin/proveedores`;
        if (busqueda.trim()) {
            url = `${API_BASE_URL}/admin/proveedores/buscar?search=${encodeURIComponent(busqueda.trim())}`;
        }
        
        const response = await fetch(url);
        if (response.ok) {
            proveedoresData = await response.json();
            renderizarProveedores();
            actualizarEstadisticas();
        } else {
            throw new Error(`Error ${response.status}: ${response.statusText}`);
        }
    } catch (error) {
        console.error('Error cargando proveedores:', error);
        mostrarErrorTabla('No se pudieron cargar los proveedores. Verifique su conexión.');
        Swal.fire('Error', 'Error al cargar proveedores', 'error');
    }
}

function mostrarCargandoTabla() {
    const tbody = document.querySelector('#tablaProveedores tbody');
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-5">
                <div class="spinner-border text-primary" role="status">
                    <span class="visually-hidden">Cargando...</span>
                </div>
                <p class="mt-2 text-muted">Cargando proveedores...</p>
            </td>
        </tr>
    `;
}

function mostrarErrorTabla(mensaje) {
    const tbody = document.querySelector('#tablaProveedores tbody');
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-5">
                <i class="bi bi-exclamation-triangle text-danger" style="font-size: 2rem;"></i>
                <p class="mt-2 text-danger">${mensaje}</p>
                <button class="btn btn-sm btn-outline-primary mt-2" onclick="cargarProveedores()">
                    <i class="bi bi-arrow-clockwise"></i> Reintentar
                </button>
            </td>
        </tr>
    `;
}

// Renderizar proveedores en la tabla
function renderizarProveedores() {
    const tbody = document.querySelector('#tablaProveedores tbody');
    
    if (!proveedoresData || proveedoresData.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center text-muted py-5">
                    <i class="bi bi-inbox" style="font-size: 2rem;"></i>
                    <p class="mt-2">No hay proveedores registrados</p>
                    <button class="btn btn-primary mt-2" data-bs-toggle="modal" data-bs-target="#modalProveedor">
                        <i class="bi bi-plus-circle"></i> Agregar primer proveedor
                    </button>
                </td>
            </tr>
        `;
        document.getElementById('contadorProveedores').textContent = '0';
        return;
    }
    
    tbody.innerHTML = '';
    
    proveedoresData.forEach(proveedor => {
        const row = document.createElement('tr');
        const tiempoClass = getTiempoClass(proveedor.tiempoCoordinacion || proveedor.tiempo_coordinacion);
        const tiempo = proveedor.tiempoCoordinacion || proveedor.tiempo_coordinacion || 24;
        
        row.innerHTML = `
            <td class="fw-bold">#${proveedor.id || ''}</td>
            <td>
                <div class="fw-bold">${proveedor.nombre || 'Sin nombre'}</div>
                ${proveedor.direccion ? `<small class="text-muted d-block mt-1">${proveedor.direccion}</small>` : ''}
            </td>
            <td>
                ${proveedor.contactoNombre || proveedor.contacto_nombre ? `
                    <div class="fw-bold">${proveedor.contactoNombre || proveedor.contacto_nombre}</div>
                ` : ''}
                ${proveedor.contactoEmail || proveedor.contacto_email ? `
                    <small class="text-muted d-block">
                        <i class="bi bi-envelope me-1"></i>${proveedor.contactoEmail || proveedor.contacto_email}
                    </small>
                ` : ''}
                ${proveedor.contactoTelefono || proveedor.contacto_telefono ? `
                    <small class="text-muted d-block">
                        <i class="bi bi-telephone me-1"></i>${proveedor.contactoTelefono || proveedor.contacto_telefono}
                    </small>
                ` : ''}
            </td>
            <td>
                ${proveedor.marcas && proveedor.marcas.length > 0 
                    ? proveedor.marcas.map(m => 
                        `<span class="marca-tag">${m.nombre}</span>`
                      ).join('')
                    : '<span class="text-muted fst-italic">Sin marcas asignadas</span>'
                }
            </td>
            <td>
                <div class="d-flex align-items-center">
                    <span class="time-indicator ${tiempoClass}"></span>
                    <span class="fw-bold">${tiempo}h</span>
                </div>
                <small class="text-muted d-block mt-1">${getTiempoTexto(tiempo)}</small>
            </td>
            <td>
                <span class="badge ${proveedor.activo ? 'bg-success' : 'bg-secondary'} rounded-pill px-3 py-2">
                    ${proveedor.activo ? 'Activo' : 'Inactivo'}
                </span>
            </td>
            <td>
                <div class="btn-group btn-group-sm" role="group">
                    <button class="btn btn-outline-primary" onclick="editarProveedor(${proveedor.id})" 
                            title="Editar" data-bs-toggle="tooltip">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn btn-outline-${proveedor.activo ? 'warning' : 'success'}" 
                            onclick="cambiarEstadoProveedor(${proveedor.id}, ${!proveedor.activo})"
                            title="${proveedor.activo ? 'Desactivar' : 'Activar'}" data-bs-toggle="tooltip">
                        <i class="bi bi-${proveedor.activo ? 'pause' : 'play'}"></i>
                    </button>
                    <button class="btn btn-outline-danger" onclick="eliminarProveedor(${proveedor.id})"
                            title="Eliminar" data-bs-toggle="tooltip">
                        <i class="bi bi-trash"></i>
                    </button>
                </div>
            </td>
        `;
        tbody.appendChild(row);
    });
    
    document.getElementById('contadorProveedores').textContent = proveedoresData.length;
    
    // Inicializar tooltips
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}

function getTiempoClass(tiempo) {
    if (tiempo < 24) return 'time-fast';
    if (tiempo <= 48) return 'time-medium';
    return 'time-slow';
}

function getTiempoTexto(tiempo) {
    if (tiempo < 24) return 'Rápido';
    if (tiempo <= 48) return 'Moderado';
    return 'Lento';
}

// Renderizar marcas en el formulario
function renderizarMarcasEnFormulario() {
    const container = document.getElementById('marcasContainer');
    if (!container) return;
    
    container.innerHTML = '';
    
    if (!marcasDisponibles || marcasDisponibles.length === 0) {
        container.innerHTML = `
            <div class="text-center py-3">
                <i class="bi bi-tag text-muted" style="font-size: 2rem;"></i>
                <p class="mt-2 text-muted">No hay marcas registradas</p>
                <button class="btn btn-sm btn-outline-primary" data-bs-toggle="modal" data-bs-target="#modalMarca">
                    <i class="bi bi-plus"></i> Agregar primera marca
                </button>
            </div>
        `;
        return;
    }
    
    const rowSize = 2;
    for (let i = 0; i < marcasDisponibles.length; i += rowSize) {
        const row = document.createElement('div');
        row.className = 'row mb-2';
        
        for (let j = i; j < Math.min(i + rowSize, marcasDisponibles.length); j++) {
            const marca = marcasDisponibles[j];
            const col = document.createElement('div');
            col.className = 'col-md-6';
            col.innerHTML = `
                <div class="form-check">
                    <input class="form-check-input" type="checkbox" 
                           value="${marca.id}" id="marca-${marca.id}">
                    <label class="form-check-label w-100" for="marca-${marca.id}">
                        <span class="fw-bold">${marca.nombre}</span>
                        ${marca.descripcion ? `<br><small class="text-muted">${marca.descripcion}</small>` : ''}
                        <span class="badge ${marca.activo ? 'bg-success' : 'bg-secondary'} float-end">
                            ${marca.activo ? 'Activa' : 'Inactiva'}
                        </span>
                    </label>
                </div>
            `;
            row.appendChild(col);
        }
        container.appendChild(row);
    }
}

// Renderizar lista de marcas en el modal
function renderizarListaMarcas() {
    const container = document.getElementById('listaMarcas');
    if (!container) return;
    
    container.innerHTML = '';
    
    if (!marcasDisponibles || marcasDisponibles.length === 0) {
        container.innerHTML = `
            <div class="text-center py-4">
                <i class="bi bi-tag text-muted" style="font-size: 2rem;"></i>
                <p class="mt-2 text-muted">No hay marcas registradas</p>
            </div>
        `;
        document.getElementById('contadorMarcas').textContent = '0';
        return;
    }
    
    marcasDisponibles.forEach(marca => {
        const div = document.createElement('div');
        div.className = 'd-flex justify-content-between align-items-center border-bottom py-3 hover-bg';
        div.innerHTML = `
            <div class="flex-grow-1">
                <div class="fw-bold">${marca.nombre}</div>
                ${marca.descripcion ? `<small class="text-muted">${marca.descripcion}</small>` : ''}
            </div>
            <div class="d-flex align-items-center">
                <span class="badge ${marca.activo ? 'bg-success' : 'bg-secondary'} me-2">
                    ${marca.activo ? 'Activa' : 'Inactiva'}
                </span>
                <button class="btn btn-sm btn-outline-primary" onclick="editarMarcaModal(${marca.id})" 
                        title="Editar marca">
                    <i class="bi bi-pencil"></i>
                </button>
            </div>
        `;
        container.appendChild(div);
    });
    
    document.getElementById('contadorMarcas').textContent = marcasDisponibles.length;
}

// Guardar proveedor
async function guardarProveedor() {
    const proveedorId = document.getElementById('proveedorId').value;
    const nombre = document.getElementById('nombre').value;
    const contactoNombre = document.getElementById('contactoNombre').value;
    const contactoEmail = document.getElementById('contactoEmail').value;
    const contactoTelefono = document.getElementById('contactoTelefono').value;
    const direccion = document.getElementById('direccion').value;
    const tiempoCoordinacion = parseInt(document.getElementById('tiempoCoordinacion').value);
    const activo = document.getElementById('activo').checked;
    
    // Validaciones
    if (!nombre.trim()) {
        Swal.fire('Error', 'El nombre del proveedor es obligatorio', 'error');
        document.getElementById('nombre').focus();
        return;
    }
    
    if (!tiempoCoordinacion || tiempoCoordinacion <= 0) {
        Swal.fire('Error', 'El tiempo de coordinación debe ser mayor a 0 horas', 'error');
        document.getElementById('tiempoCoordinacion').focus();
        return;
    }
    
    if (tiempoCoordinacion > 720) {
        Swal.fire('Error', 'El tiempo de coordinación no puede ser mayor a 720 horas (30 días)', 'error');
        document.getElementById('tiempoCoordinacion').focus();
        return;
    }
    
    // Obtener marcas seleccionadas
    const marcaSeleccionadas = Array.from(document.querySelectorAll('#marcasContainer input:checked'))
        .map(input => parseInt(input.value));
    
    // Preparar DTO (compatible con backend snake_case o camelCase)
    const proveedorDTO = {
        nombre: nombre.trim(),
        contactoNombre: contactoNombre.trim(),
        contactoEmail: contactoEmail.trim(),
        contactoTelefono: contactoTelefono.trim(),
        direccion: direccion.trim(),
        tiempoCoordinacion: tiempoCoordinacion,
        activo: activo,
        marcaIds: marcaSeleccionadas
    };
    
    // También enviar en snake_case como fallback
    const proveedorDTOFallback = {
        nombre: nombre.trim(),
        contacto_nombre: contactoNombre.trim(),
        contacto_email: contactoEmail.trim(),
        contacto_telefono: contactoTelefono.trim(),
        direccion: direccion.trim(),
        tiempo_coordinacion: tiempoCoordinacion,
        activo: activo,
        marca_ids: marcaSeleccionadas
    };
    
    try {
        const url = proveedorId 
            ? `${API_BASE_URL}/admin/proveedores/${proveedorId}`
            : `${API_BASE_URL}/admin/proveedores`;
        
        const method = proveedorId ? 'PUT' : 'POST';
        
        // Intentar primero con camelCase
        let response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify(proveedorDTO)
        });
        
        // Si falla, intentar con snake_case
        if (!response.ok && response.status === 400) {
            response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${localStorage.getItem('token')}`
                },
                body: JSON.stringify(proveedorDTOFallback)
            });
        }
        
        const result = await response.json();
        
        if (response.ok) {
            Swal.fire({
                title: '¡Éxito!',
                text: proveedorId ? 'Proveedor actualizado correctamente' : 'Proveedor creado correctamente',
                icon: 'success',
                confirmButtonText: 'Aceptar',
                timer: 2000,
                timerProgressBar: true
            }).then(() => {
                if (modalProveedorInstance) {
                    modalProveedorInstance.hide();
                }
                limpiarFormularioProveedor();
                cargarProveedores();
                cargarMarcas(); // Recargar marcas por si hay cambios
            });
        } else {
            throw new Error(result.message || 'Error al guardar el proveedor');
        }
    } catch (error) {
        console.error('Error guardando proveedor:', error);
        Swal.fire({
            title: 'Error',
            text: error.message || 'Error al guardar el proveedor. Verifique los datos.',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
    }
}

// Editar proveedor
async function editarProveedor(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/admin/proveedores/${id}`, {
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        
        if (!response.ok) throw new Error('Proveedor no encontrado');
        
        const proveedor = await response.json();
        
        // Llenar formulario (manejar ambos formatos: snake_case y camelCase)
        document.getElementById('proveedorId').value = proveedor.id;
        document.getElementById('nombre').value = proveedor.nombre || '';
        document.getElementById('contactoNombre').value = proveedor.contactoNombre || proveedor.contacto_nombre || '';
        document.getElementById('contactoEmail').value = proveedor.contactoEmail || proveedor.contacto_email || '';
        document.getElementById('contactoTelefono').value = proveedor.contactoTelefono || proveedor.contacto_telefono || '';
        document.getElementById('direccion').value = proveedor.direccion || '';
        document.getElementById('tiempoCoordinacion').value = proveedor.tiempoCoordinacion || proveedor.tiempo_coordinacion || 24;
        document.getElementById('activo').checked = proveedor.activo !== false;
        
        // Actualizar título del modal
        document.getElementById('modalProveedorLabel').innerHTML = `
            <i class="bi bi-pencil me-2"></i>Editar Proveedor
            <span class="badge bg-info ms-2">ID: ${proveedor.id}</span>
        `;
        
        // Esperar a que se carguen las marcas antes de marcar las seleccionadas
        setTimeout(() => {
            document.querySelectorAll('#marcasContainer input').forEach(input => {
                const marcaId = parseInt(input.value);
                const isSelected = proveedor.marcas && proveedor.marcas.some(m => m.id == marcaId);
                input.checked = isSelected;
            });
        }, 100);
        
        // Mostrar modal
        if (modalProveedorInstance) {
            modalProveedorInstance.show();
        }
    } catch (error) {
        console.error('Error cargando proveedor:', error);
        Swal.fire({
            title: 'Error',
            text: 'No se pudo cargar el proveedor',
            icon: 'error',
            confirmButtonText: 'Aceptar'
        });
    }
}

// Cambiar estado del proveedor
async function cambiarEstadoProveedor(id, nuevoEstado) {
    const estadoTexto = nuevoEstado ? 'activar' : 'desactivar';
    const estadoAccion = nuevoEstado ? 'activado' : 'desactivado';
    
    const result = await Swal.fire({
        title: `¿${nuevoEstado ? 'Activar' : 'Desactivar'} proveedor?`,
        text: `El proveedor será ${estadoAccion} en el sistema.`,
        icon: 'question',
        showCancelButton: true,
        confirmButtonColor: nuevoEstado ? '#28a745' : '#6c757d',
        cancelButtonColor: '#dc3545',
        confirmButtonText: `Sí, ${estadoTexto}`,
        cancelButtonText: 'Cancelar',
        reverseButtons: true
    });
    
    if (result.isConfirmed) {
        try {
            const response = await fetch(`${API_BASE_URL}/admin/proveedores/${id}/estado?activo=${nuevoEstado}`, {
                method: 'PATCH',
                headers: {
                    'Authorization': `Bearer ${localStorage.getItem('token')}`
                }
            });
            
            if (response.ok) {
                Swal.fire({
                    title: '¡Éxito!',
                    text: `Proveedor ${estadoAccion} correctamente`,
                    icon: 'success',
                    timer: 1500,
                    timerProgressBar: true,
                    showConfirmButton: false
                });
                cargarProveedores();
            } else {
                const data = await response.json();
                throw new Error(data.message || `Error ${response.status}`);
            }
        } catch (error) {
            Swal.fire({
                title: 'Error',
                text: error.message || 'Error al cambiar el estado del proveedor',
                icon: 'error',
                confirmButtonText: 'Aceptar'
            });
        }
    }
}

// Eliminar proveedor
async function eliminarProveedor(id) {
    // Obtener nombre del proveedor primero
    const proveedor = proveedoresData.find(p => p.id === id);
    const nombreProveedor = proveedor ? proveedor.nombre : 'este proveedor';
    
    const result = await Swal.fire({
        title: '¿Eliminar proveedor?',
        html: `<div class="text-danger">
                  <i class="bi bi-exclamation-triangle fs-1 d-block mb-3"></i>
                  <p>Está a punto de eliminar a: <strong>${nombreProveedor}</strong></p>
                  <p class="text-muted">Esta acción no se puede deshacer y eliminará todas las referencias.</p>
               </div>`,
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#dc3545',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar',
        reverseButtons: true,
        focusCancel: true
    });
    
    if (result.isConfirmed) {
        try {
            const response = await fetch(`${API_BASE_URL}/admin/proveedores/${id}`, {
                method: 'DELETE',
                headers: {
                    'Authorization': `Bearer ${localStorage.getItem('token')}`
                }
            });
            
            if (response.ok) {
                Swal.fire({
                    title: '¡Eliminado!',
                    text: 'Proveedor eliminado correctamente',
                    icon: 'success',
                    timer: 1500,
                    timerProgressBar: true,
                    showConfirmButton: false
                });
                cargarProveedores();
            } else {
                const data = await response.json();
                throw new Error(data.message || `Error ${response.status}`);
            }
        } catch (error) {
            Swal.fire({
                title: 'Error',
                text: error.message || 'Error al eliminar el proveedor',
                icon: 'error',
                confirmButtonText: 'Aceptar'
            });
        }
    }
}

// Guardar marca
async function guardarMarca() {
    const marcaId = document.getElementById('marcaId').value;
    const nombre = document.getElementById('marcaNombre').value;
    const descripcion = document.getElementById('marcaDescripcion').value;
    const activa = document.getElementById('marcaActiva').checked;
    
    if (!nombre.trim()) {
        Swal.fire('Error', 'El nombre de la marca es obligatorio', 'error');
        document.getElementById('marcaNombre').focus();
        return;
    }
    
    if (nombre.trim().length > 100) {
        Swal.fire('Error', 'El nombre de la marca no puede exceder los 100 caracteres', 'error');
        document.getElementById('marcaNombre').focus();
        return;
    }
    
    const marcaDTO = {
        nombre: nombre.trim(),
        descripcion: descripcion.trim(),
        activo: activa
    };
    
    try {
        const url = marcaId 
            ? `${API_BASE_URL}/admin/marcas/${marcaId}`
            : `${API_BASE_URL}/admin/marcas`;
        
        const method = marcaId ? 'PUT' : 'POST';
        
        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify(marcaDTO)
        });
        
        const result = await response.json();
        
        if (response.ok) {
            Swal.fire({
                title: '¡Éxito!',
                text: marcaId ? 'Marca actualizada correctamente' : 'Marca creada correctamente',
                icon: 'success',
                timer: 1500,
                timerProgressBar: true,
                showConfirmButton: false
            }).then(() => {
                limpiarFormularioMarca();
                cargarMarcas();
                renderizarMarcasEnFormulario();
            });
        } else {
            throw new Error(result.message || 'Error al guardar la marca');
        }
    } catch (error) {
        console.error('Error guardando marca:', error);
        Swal.fire({
            title: 'Error',
            text: error.message || 'Error al guardar la marca. Verifique los datos.',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
    }
}

// Editar marca en modal
async function editarMarcaModal(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/admin/marcas/${id}`, {
            headers: {
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        
        if (!response.ok) throw new Error('Marca no encontrada');
        
        const marca = await response.json();
        
        document.getElementById('marcaId').value = marca.id;
        document.getElementById('marcaNombre').value = marca.nombre || '';
        document.getElementById('marcaDescripcion').value = marca.descripcion || '';
        document.getElementById('marcaActiva').checked = marca.activo !== false;
        
        // Enfocar en el campo de nombre
        document.getElementById('marcaNombre').focus();
    } catch (error) {
        Swal.fire({
            title: 'Error',
            text: 'No se pudo cargar la marca',
            icon: 'error',
            confirmButtonText: 'Aceptar'
        });
    }
}

// Actualizar estadísticas
function actualizarEstadisticas() {
    // Total proveedores activos
    const proveedoresActivos = proveedoresData.filter(p => p.activo !== false);
    document.getElementById('totalProveedores').textContent = proveedoresActivos.length;
    
    // Tiempo promedio
    if (proveedoresActivos.length > 0) {
        const tiempoTotal = proveedoresActivos.reduce((sum, p) => {
            const tiempo = p.tiempoCoordinacion || p.tiempo_coordinacion || 24;
            return sum + tiempo;
        }, 0);
        const tiempoPromedio = Math.round(tiempoTotal / proveedoresActivos.length);
        document.getElementById('tiempoPromedio').textContent = `${tiempoPromedio}h`;
    } else {
        document.getElementById('tiempoPromedio').textContent = '0h';
    }
    
    // Proveedores rápidos (<24h)
    const proveedoresRapidos = proveedoresActivos.filter(p => {
        const tiempo = p.tiempoCoordinacion || p.tiempo_coordinacion || 24;
        return tiempo < 24;
    });
    document.getElementById('proveedoresRapidos').textContent = proveedoresRapidos.length;
    
    // Total marcas
    document.getElementById('totalMarcas').textContent = marcasDisponibles.length;
}

// Limpiar formularios
function limpiarFormularioProveedor() {
    document.getElementById('formProveedor').reset();
    document.getElementById('proveedorId').value = '';
    document.getElementById('tiempoCoordinacion').value = '24';
    document.getElementById('activo').checked = true;
    document.getElementById('modalProveedorLabel').innerHTML = `
        <i class="bi bi-truck me-2"></i>Nuevo Proveedor
    `;
    
    // Desmarcar todas las marcas
    document.querySelectorAll('#marcasContainer input').forEach(input => {
        input.checked = false;
    });
}

function limpiarFormularioMarca() {
    document.getElementById('formMarca').reset();
    document.getElementById('marcaId').value = '';
    document.getElementById('marcaActiva').checked = true;
}

// Inicializar eventos
function inicializarEventos() {
    // Buscar proveedores con botón
    const searchBtn = document.getElementById('searchBtn');
    if (searchBtn) {
        searchBtn.addEventListener('click', () => {
            const searchTerm = document.getElementById('searchInput').value;
            cargarProveedores(searchTerm);
        });
    }
    
    // Buscar proveedores con Enter
    const searchInput = document.getElementById('searchInput');
    if (searchInput) {
        searchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                const searchTerm = e.target.value;
                cargarProveedores(searchTerm);
            }
        });
        
        // Limpiar búsqueda con Escape
        searchInput.addEventListener('keyup', (e) => {
            if (e.key === 'Escape') {
                searchInput.value = '';
                cargarProveedores();
            }
        });
    }
    
    // Limpiar formulario cuando se cierra el modal de proveedor
    const modalProveedor = document.getElementById('modalProveedor');
    if (modalProveedor) {
        modalProveedor.addEventListener('hidden.bs.modal', () => {
            limpiarFormularioProveedor();
        });
        
        // Cargar marcas cuando se abre el modal
        modalProveedor.addEventListener('shown.bs.modal', () => {
            if (marcasDisponibles.length === 0) {
                cargarMarcas();
            }
        });
    }
    
    // Limpiar formulario cuando se cierra el modal de marca
    const modalMarca = document.getElementById('modalMarca');
    if (modalMarca) {
        modalMarca.addEventListener('hidden.bs.modal', () => {
            limpiarFormularioMarca();
        });
    }
    
    // Exportar a Excel (función de ejemplo)
    window.exportarAExcel = function() {
        if (proveedoresData.length === 0) {
            Swal.fire({
                title: 'Sin datos',
                text: 'No hay proveedores para exportar',
                icon: 'info',
                confirmButtonText: 'Aceptar'
            });
            return;
        }
        
        Swal.fire({
            title: 'Exportar a Excel',
            text: '¿Desea exportar la lista de proveedores a Excel?',
            icon: 'question',
            showCancelButton: true,
            confirmButtonText: 'Exportar',
            cancelButtonText: 'Cancelar'
        }).then((result) => {
            if (result.isConfirmed) {
                // Aquí iría la lógica de exportación
                Swal.fire({
                    title: 'En desarrollo',
                    text: 'La función de exportación estará disponible próximamente',
                    icon: 'info',
                    confirmButtonText: 'Entendido'
                });
            }
        });
    };
}

// Función para recargar datos
window.recargarDatos = function() {
    cargarProveedores();
    cargarMarcas();
};

// Inicializar cuando se carga la página
window.onload = function() {
    console.log('Sistema de Gestión de Proveedores cargado');
    console.log('API Base URL:', API_BASE_URL);
};