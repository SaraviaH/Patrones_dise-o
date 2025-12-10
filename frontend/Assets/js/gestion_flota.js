// frontend/Assets/js/gestion_flota.js
// URLs de las APIs
const API_BASE_URL = 'http://localhost:8080/api';
const TIPOS_VEHICULO_URL = `${API_BASE_URL}/tipos-vehiculo`;
const VEHICULOS_URL = `${API_BASE_URL}/vehiculos`;
const USUARIOS_URL = `${API_BASE_URL}/admin/usuarios`;
const CONDUCTORES_URL = `${API_BASE_URL}/conductores`;

// ========== SECCIÓN TIPOS DE VEHÍCULOS ==========

// Elementos DOM para Tipos de Vehículos
const resultsElementTipos = document.getElementById('resultsTipos');
const alertContainerTipos = document.getElementById('alertContainerTipos');

// Mostrar alerta para Tipos de Vehículos
function showAlertTipos(message, type = 'success') {
    if (!alertContainerTipos) return;
    
    const alert = document.createElement('div');
    alert.className = `alert alert-${type === 'error' ? 'danger' : type}`;
    alert.textContent = message;
    alertContainerTipos.appendChild(alert);
    
    setTimeout(() => {
        alert.remove();
    }, 5000);
}

// Mostrar resultados para Tipos de Vehículos
function showResultsTipos(data) {
    if (!resultsElementTipos) return;
    resultsElementTipos.textContent = JSON.stringify(data, null, 2);
}

// Manejar errores para Tipos de Vehículos
function handleErrorTipos(error) {
    console.error('Error:', error);
    showAlertTipos(error.message || 'Error en la solicitud', 'error');
}

// Crear tipo de vehículo - CORREGIDO
document.getElementById('createForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    // Validar campos obligatorios
    const nombre = document.getElementById('nombre').value;
    const capacidadMaxKg = document.getElementById('capacidadMaxKg').value;
    const consumoLitrosKm = document.getElementById('consumoLitrosKm').value;
    
    if (!nombre || !capacidadMaxKg || !consumoLitrosKm) {
        showAlertTipos('Por favor, complete todos los campos obligatorios', 'error');
        return;
    }
    
    // Usar camelCase como espera el backend (TipoVehiculoDTO)
    const formData = {
        nombre: nombre.trim(),
        capacidadMaxKg: parseFloat(capacidadMaxKg),
        consumoLitrosKm: parseFloat(consumoLitrosKm),
        velocidadPromedioKmh: document.getElementById('velocidadPromedioKmh').value ? 
            parseFloat(document.getElementById('velocidadPromedioKmh').value) : null,
        activo: document.getElementById('activo')?.value === 'true'
    };
    
    try {
        const response = await fetch(TIPOS_VEHICULO_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(formData)
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showAlertTipos('Tipo de vehículo creado exitosamente');
            showResultsTipos(data);
            if (document.getElementById('createForm')) {
                document.getElementById('createForm').reset();
            }
            // Recargar tipos de vehículo para actualizar selects
            cargarTiposVehiculo();
        } else {
            throw new Error(data.message || `Error al crear tipo de vehículo: ${response.status}`);
        }
    } catch (error) {
        handleErrorTipos(error);
    }
});

// Obtener por ID
document.getElementById('getByIdForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const id = document.getElementById('vehicleId').value;
    
    if (!id) {
        showAlertTipos('Por favor, ingrese un ID', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${TIPOS_VEHICULO_URL}/${id}`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || `Error: ${response.status}`);
        }
        
        const data = await response.json();
        showResultsTipos(data);
    } catch (error) {
        handleErrorTipos(error);
    }
});

// Actualizar tipo de vehículo - CORREGIDO
document.getElementById('updateForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const id = document.getElementById('updateId').value;
    
    if (!id) {
        showAlertTipos('Por favor, ingrese un ID', 'error');
        return;
    }
    
    const formData = {};
    
    // Solo incluir campos que tengan valor - usar camelCase
    const nombre = document.getElementById('updateNombre').value;
    const capacidad = document.getElementById('updateCapacidad').value;
    const consumo = document.getElementById('updateConsumo').value;
    const velocidad = document.getElementById('updateVelocidad').value;
    
    if (nombre) formData.nombre = nombre.trim();
    if (capacidad) formData.capacidadMaxKg = parseFloat(capacidad);
    if (consumo) formData.consumoLitrosKm = parseFloat(consumo);
    if (velocidad) formData.velocidadPromedioKmh = parseFloat(velocidad);
    
    // Validar que al menos un campo tenga valor
    if (Object.keys(formData).length === 0) {
        showAlertTipos('Por favor, complete al menos un campo para actualizar', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${TIPOS_VEHICULO_URL}/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(formData)
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showAlertTipos('Tipo de vehículo actualizado exitosamente');
            showResultsTipos(data);
            if (document.getElementById('updateForm')) {
                document.getElementById('updateForm').reset();
            }
            cargarTiposVehiculo();
        } else {
            throw new Error(data.message || 'Error al actualizar tipo de vehículo');
        }
    } catch (error) {
        handleErrorTipos(error);
    }
});

// Cambiar estado
document.getElementById('changeStatusForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const id = document.getElementById('statusId').value;
    const activo = document.getElementById('status').value === 'true';
    
    if (!id) {
        showAlertTipos('Por favor, ingrese un ID', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${TIPOS_VEHICULO_URL}/${id}/estado?activo=${activo}`, {
            method: 'PATCH',
            headers: {
                'Accept': 'application/json'
            }
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showAlertTipos(`Estado del tipo de vehículo ${activo ? 'activado' : 'desactivado'} exitosamente`);
            showResultsTipos(data);
            if (document.getElementById('changeStatusForm')) {
                document.getElementById('changeStatusForm').reset();
            }
            cargarTiposVehiculo();
        } else {
            throw new Error(data.message || 'Error al cambiar estado');
        }
    } catch (error) {
        handleErrorTipos(error);
    }
});

// Listar todos
document.getElementById('listAllBtn')?.addEventListener('click', async () => {
    try {
        const response = await fetch(TIPOS_VEHICULO_URL, {
            headers: {
                'Accept': 'application/json'
            }
        });
        
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        
        const data = await response.json();
        showResultsTipos(data);
    } catch (error) {
        handleErrorTipos(error);
    }
});

// Listar activos
document.getElementById('listActiveBtn')?.addEventListener('click', async () => {
    try {
        const response = await fetch(`${TIPOS_VEHICULO_URL}/activos`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        
        const data = await response.json();
        showResultsTipos(data);
    } catch (error) {
        handleErrorTipos(error);
    }
});

// Listar nombres activos
document.getElementById('listNamesBtn')?.addEventListener('click', async () => {
    try {
        const response = await fetch(`${TIPOS_VEHICULO_URL}/nombres`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        
        const data = await response.json();
        showResultsTipos(data);
    } catch (error) {
        handleErrorTipos(error);
    }
});

// Listar todos los nombres
document.getElementById('listAllNamesBtn')?.addEventListener('click', async () => {
    try {
        const response = await fetch(`${TIPOS_VEHICULO_URL}/nombres/todos`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        
        const data = await response.json();
        showResultsTipos(data);
    } catch (error) {
        handleErrorTipos(error);
    }
});

// ========== SECCIÓN VEHÍCULOS ==========

// Elementos DOM para Vehículos
const resultsElementVehiculos = document.getElementById('resultsVehiculos');
const alertContainerVehiculos = document.getElementById('alertContainerVehiculos');
const vehicleListContainer = document.getElementById('vehicleListContainer');
let tiposVehiculoCache = [];

// Inicialización para Vehículos
document.addEventListener('DOMContentLoaded', function() {
    cargarTiposVehiculo();
    cargarEstadisticas();
    
    // Configurar event listeners para vehículos
    configurarEventListenersVehiculos();
});

// Configurar todos los event listeners para vehículos
function configurarEventListenersVehiculos() {
    // Crear vehículo
    const createFormVehiculo = document.getElementById('createFormVehiculo');
    if (createFormVehiculo) {
        createFormVehiculo.addEventListener('submit', crearVehiculo);
    }
    
    // Obtener por ID
    const getByIdFormVehiculo = document.getElementById('getByIdFormVehiculo');
    if (getByIdFormVehiculo) {
        getByIdFormVehiculo.addEventListener('submit', obtenerVehiculoPorId);
    }
    
    // Filtrar por tipo
    const filterByTypeForm = document.getElementById('filterByTypeForm');
    if (filterByTypeForm) {
        filterByTypeForm.addEventListener('submit', filtrarPorTipo);
    }
    
    // Filtrar por estado
    const filterByStatusForm = document.getElementById('filterByStatusForm');
    if (filterByStatusForm) {
        filterByStatusForm.addEventListener('submit', filtrarPorEstado);
    }
    
    // Actualizar vehículo
    const updateFormVehiculo = document.getElementById('updateFormVehiculo');
    if (updateFormVehiculo) {
        updateFormVehiculo.addEventListener('submit', actualizarVehiculo);
    }
    
    // Cambiar estado
    const changeStatusFormVehiculo = document.getElementById('changeStatusFormVehiculo');
    if (changeStatusFormVehiculo) {
        changeStatusFormVehiculo.addEventListener('submit', cambiarEstadoVehiculoForm);
    }
    
    // Cambiar estado operativo
    const changeOperativeStatusForm = document.getElementById('changeOperativeStatusForm');
    if (changeOperativeStatusForm) {
        changeOperativeStatusForm.addEventListener('submit', cambiarEstadoOperativo);
    }
    
    // Listar todos
    const listAllBtnVehiculo = document.getElementById('listAllBtnVehiculo');
    if (listAllBtnVehiculo) {
        listAllBtnVehiculo.addEventListener('click', listarTodosVehiculos);
    }
    
    // Listar activos
    const listActiveBtnVehiculo = document.getElementById('listActiveBtnVehiculo');
    if (listActiveBtnVehiculo) {
        listActiveBtnVehiculo.addEventListener('click', listarVehiculosActivos);
    }
    
    // Listar activos con tipo activo
    const listActiveWithTypeBtn = document.getElementById('listActiveWithTypeBtn');
    if (listActiveWithTypeBtn) {
        listActiveWithTypeBtn.addEventListener('click', listarVehiculosActivosConTipoActivo);
    }
    
    // Actualizar estadísticas
    const refreshStats = document.getElementById('refreshStats');
    if (refreshStats) {
        refreshStats.addEventListener('click', cargarEstadisticas);
    }
}

// Cargar tipos de vehículo
async function cargarTiposVehiculo() {
    try {
        const response = await fetch(`${TIPOS_VEHICULO_URL}/activos`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        if (response.ok) {
            tiposVehiculoCache = await response.json();
            
            // Actualizar selects
            actualizarSelectTiposVehiculo('tipoVehiculoId', tiposVehiculoCache);
            actualizarSelectTiposVehiculo('filterTipoVehiculoId', tiposVehiculoCache, true);
            actualizarSelectTiposVehiculo('updateTipoVehiculoId', tiposVehiculoCache, true);
        } else {
            throw new Error('Error al cargar tipos de vehículo');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos('Error al cargar tipos de vehículo', 'error');
    }
}

function actualizarSelectTiposVehiculo(selectId, tipos, includeAllOption = false) {
    const select = document.getElementById(selectId);
    if (!select) return;
    
    select.innerHTML = '';
    
    if (includeAllOption) {
        const option = document.createElement('option');
        option.value = '';
        option.textContent = 'Todos los tipos';
        select.appendChild(option);
    }
    
    tipos.forEach(tipo => {
        const option = document.createElement('option');
        option.value = tipo.id;
        option.textContent = `${tipo.nombre} (Cap: ${tipo.capacidadMaxKg}kg)`;
        select.appendChild(option);
    });
}

// Cargar estadísticas
async function cargarEstadisticas() {
    try {
        const [allResponse, activeResponse, disponibleResponse, enRutaResponse, mantenimientoResponse] = await Promise.all([
            fetch(VEHICULOS_URL, { headers: { 'Accept': 'application/json' } }),
            fetch(`${VEHICULOS_URL}/activos`, { headers: { 'Accept': 'application/json' } }),
            fetch(`${VEHICULOS_URL}/estado/DISPONIBLE`, { headers: { 'Accept': 'application/json' } }),
            fetch(`${VEHICULOS_URL}/estado/EN_RUTA`, { headers: { 'Accept': 'application/json' } }),
            fetch(`${VEHICULOS_URL}/estado/MANTENIMIENTO`, { headers: { 'Accept': 'application/json' } })
        ]);
        
        if (allResponse.ok && activeResponse.ok && disponibleResponse.ok && enRutaResponse.ok && mantenimientoResponse.ok) {
            const all = await allResponse.json();
            const active = await activeResponse.json();
            const disponibles = await disponibleResponse.json();
            const enRuta = await enRutaResponse.json();
            const mantenimiento = await mantenimientoResponse.json();
            
            // Actualizar estadísticas en la UI
            const totalVehiculos = document.getElementById('totalVehiculos');
            const vehiculosActivos = document.getElementById('vehiculosActivos');
            const vehiculosDisponibles = document.getElementById('vehiculosDisponibles');
            const vehiculosEnRuta = document.getElementById('vehiculosEnRuta');
            const vehiculosMantenimiento = document.getElementById('vehiculosMantenimiento');
            
            if (totalVehiculos) totalVehiculos.textContent = all.length;
            if (vehiculosActivos) vehiculosActivos.textContent = active.length;
            if (vehiculosDisponibles) vehiculosDisponibles.textContent = disponibles.length;
            if (vehiculosEnRuta) vehiculosEnRuta.textContent = enRuta.length;
            if (vehiculosMantenimiento) vehiculosMantenimiento.textContent = mantenimiento.length;
        } else {
            throw new Error('Error al cargar estadísticas');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos('Error al cargar estadísticas', 'error');
    }
}

// Mostrar alerta para Vehículos
function showAlertVehiculos(message, type = 'success') {
    if (!alertContainerVehiculos) return;
    
    const alert = document.createElement('div');
    alert.className = `alert alert-${type === 'error' ? 'danger' : type}`;
    
    const icon = type === 'success' ? 
        '✓' : '✗';
    
    alert.innerHTML = `${icon} ${message}`;
    alertContainerVehiculos.appendChild(alert);
    
    setTimeout(() => {
        alert.remove();
    }, 5000);
}

// Mostrar resultados para Vehículos
function showResultsVehiculos(data, showAsList = false) {
    if (!resultsElementVehiculos || !vehicleListContainer) return;
    
    if (showAsList && Array.isArray(data)) {
        mostrarVehículosEnLista(data);
        resultsElementVehiculos.textContent = '';
    } else {
        vehicleListContainer.innerHTML = '';
        resultsElementVehiculos.textContent = JSON.stringify(data, null, 2);
    }
}

// Mostrar vehículos en formato lista
function mostrarVehículosEnLista(vehiculos) {
    if (!vehicleListContainer) return;
    
    vehicleListContainer.innerHTML = '';
    
    if (!vehiculos || vehiculos.length === 0) {
        vehicleListContainer.innerHTML = '<p>No se encontraron vehículos</p>';
        return;
    }
    
    vehiculos.forEach(vehiculo => {
        const div = document.createElement('div');
        div.className = 'vehicle-item';
        
        const statusClass = vehiculo.activo ? 'status-active' : 'status-inactive';
        const statusText = vehiculo.activo ? 'ACTIVO' : 'INACTIVO';
        
        const estado = vehiculo.estado || 'DESCONOCIDO';
        const estadoClass = `status-${estado.toLowerCase().replace('_', '-')}`;
        
        div.innerHTML = `
            <div class="vehicle-info">
                <div class="vehicle-main">
                    <span class="vehicle-placa">${vehiculo.placa || 'N/A'}</span>
                    <span class="status ${statusClass}">${statusText}</span>
                    <span class="status ${estadoClass}">${estado}</span>
                </div>
                <div class="vehicle-details">
                    <span>${vehiculo.marca || ''} ${vehiculo.modelo || ''}</span>
                    <span>•</span>
                    <span>Tipo: ${vehiculo.tipoVehiculo ? vehiculo.tipoVehiculo.nombre : 'No asignado'}</span>
                    <span>•</span>
                    <span>ID: ${vehiculo.id || 'N/A'}</span>
                </div>
            </div>
            <div class="vehicle-actions">
                <button class="btn-small btn-info" onclick="cargarVehículoParaEdicion(${vehiculo.id})">Editar</button>
                <button class="btn-small ${vehiculo.activo ? 'btn-warning' : 'btn-success'}" 
                        onclick="cambiarEstadoVehiculo(${vehiculo.id}, ${!vehiculo.activo})">
                    ${vehiculo.activo ? 'Desactivar' : 'Activar'}
                </button>
            </div>
        `;
        vehicleListContainer.appendChild(div);
    });
}

// Cargar vehículo para edición
async function cargarVehículoParaEdicion(id) {
    try {
        const response = await fetch(`${VEHICULOS_URL}/${id}`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        if (response.ok) {
            const vehiculo = await response.json();
            
            // Cambiar a pestaña de vehículos
            const vehiculosTab = document.getElementById('vehiculos-tab');
            if (vehiculosTab) vehiculosTab.click();
            
            // Rellenar formulario de actualización
            document.getElementById('updateId').value = vehiculo.id || '';
            document.getElementById('updatePlaca').value = vehiculo.placa || '';
            document.getElementById('updateMarca').value = vehiculo.marca || '';
            document.getElementById('updateModelo').value = vehiculo.modelo || '';
            document.getElementById('updateEstado').value = vehiculo.estado || '';
            
            showAlertVehiculos(`Vehículo ${vehiculo.placa || ''} cargado para edición`);
        } else {
            throw new Error('Error al cargar vehículo');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos('Error al cargar vehículo', 'error');
    }
}

// Cambiar estado de vehículo
async function cambiarEstadoVehiculo(id, activo) {
    try {
        const response = await fetch(`${VEHICULOS_URL}/${id}/estado?activo=${activo}`, {
            method: 'PATCH',
            headers: {
                'Accept': 'application/json'
            }
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showAlertVehiculos(`Estado del vehículo ${activo ? 'activado' : 'desactivado'} exitosamente`);
            cargarEstadisticas();
            // Recargar la lista si estamos viendo vehículos
            if (vehicleListContainer && vehicleListContainer.children.length > 0) {
                listarTodosVehiculos();
            }
        } else {
            throw new Error(data.message || 'Error al cambiar estado');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos(error.message || 'Error al cambiar estado', 'error');
    }
}

// Funciones para manejar formularios de vehículos - CORREGIDAS
async function crearVehiculo(e) {
    e.preventDefault();
    
    // Validar campos obligatorios
    const tipoVehiculoId = document.getElementById('tipoVehiculoId').value;
    const placa = document.getElementById('placa').value;
    const estado = document.getElementById('estado').value;
    
    if (!tipoVehiculoId || !placa || !estado) {
        showAlertVehiculos('Por favor, complete todos los campos obligatorios', 'error');
        return;
    }
    
    const formData = {
        tipoVehiculoId: parseInt(tipoVehiculoId),
        placa: placa.toUpperCase(),
        marca: document.getElementById('marca').value || null,
        modelo: document.getElementById('modelo').value || null,
        estado: estado,
        activo: document.getElementById('activo')?.value === 'true'
    };
    
    try {
        const response = await fetch(VEHICULOS_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(formData)
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showAlertVehiculos('Vehículo creado exitosamente');
            showResultsVehiculos(data);
            document.getElementById('createFormVehiculo').reset();
            cargarEstadisticas();
            cargarTiposVehiculo(); // Recargar tipos para actualizar selects
        } else {
            throw new Error(data.message || 'Error al crear vehículo');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos(error.message || 'Error al crear vehículo', 'error');
    }
}

async function obtenerVehiculoPorId(e) {
    e.preventDefault();
    
    const id = document.getElementById('vehicleIdVehiculo').value;
    
    if (!id) {
        showAlertVehiculos('Por favor, ingrese un ID', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${VEHICULOS_URL}/${id}`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        const data = await response.json();
        
        if (response.ok) {
            showResultsVehiculos(data);
            mostrarVehículosEnLista([data]);
        } else {
            throw new Error(data.message || 'Error al obtener vehículo');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos(error.message || 'Error al obtener vehículo', 'error');
    }
}

async function filtrarPorTipo(e) {
    e.preventDefault();
    
    const tipoId = document.getElementById('filterTipoVehiculoId').value;
    
    if (!tipoId) {
        showAlertVehiculos('Seleccione un tipo de vehículo', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${VEHICULOS_URL}/tipo/${tipoId}`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        const data = await response.json();
        
        if (response.ok) {
            showResultsVehiculos(data, true);
        } else {
            throw new Error('Error al filtrar por tipo');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos('Error al filtrar por tipo', 'error');
    }
}

async function filtrarPorEstado(e) {
    e.preventDefault();
    
    const estado = document.getElementById('filterEstado').value;
    
    try {
        const response = await fetch(`${VEHICULOS_URL}/estado/${estado}`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        const data = await response.json();
        
        if (response.ok) {
            showResultsVehiculos(data, true);
        } else {
            throw new Error('Error al filtrar por estado');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos('Error al filtrar por estado', 'error');
    }
}

async function actualizarVehiculo(e) {
    e.preventDefault();
    
    const id = document.getElementById('updateId').value;
    
    if (!id) {
        showAlertVehiculos('Por favor, ingrese un ID', 'error');
        return;
    }
    
    const formData = {};
    
    // Solo incluir campos que tengan valor
    const tipoId = document.getElementById('updateTipoVehiculoId').value;
    const placa = document.getElementById('updatePlaca').value;
    const marca = document.getElementById('updateMarca').value;
    const modelo = document.getElementById('updateModelo').value;
    const estado = document.getElementById('updateEstado').value;
    
    if (tipoId) formData.tipoVehiculoId = parseInt(tipoId);
    if (placa) formData.placa = placa.toUpperCase();
    if (marca) formData.marca = marca;
    if (modelo) formData.modelo = modelo;
    if (estado) formData.estado = estado;
    
    // Validar que al menos un campo tenga valor
    if (Object.keys(formData).length === 0) {
        showAlertVehiculos('Por favor, complete al menos un campo para actualizar', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${VEHICULOS_URL}/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(formData)
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showAlertVehiculos('Vehículo actualizado exitosamente');
            showResultsVehiculos(data);
            document.getElementById('updateFormVehiculo').reset();
            cargarEstadisticas();
            cargarTiposVehiculo(); // Recargar tipos
        } else {
            throw new Error(data.message || 'Error al actualizar vehículo');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos(error.message || 'Error al actualizar vehículo', 'error');
    }
}

async function cambiarEstadoVehiculoForm(e) {
    e.preventDefault();
    
    const id = document.getElementById('statusIdVehiculo').value;
    const activo = document.getElementById('statusVehiculo').value === 'true';
    
    if (!id) {
        showAlertVehiculos('Por favor, ingrese un ID', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${VEHICULOS_URL}/${id}/estado?activo=${activo}`, {
            method: 'PATCH',
            headers: {
                'Accept': 'application/json'
            }
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showAlertVehiculos(`Estado del vehículo ${activo ? 'activado' : 'desactivado'} exitosamente`);
            showResultsVehiculos(data);
            document.getElementById('changeStatusFormVehiculo').reset();
            cargarEstadisticas();
        } else {
            throw new Error(data.message || 'Error al cambiar estado');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos(error.message || 'Error al cambiar estado', 'error');
    }
}

async function cambiarEstadoOperativo(e) {
    e.preventDefault();
    
    const id = document.getElementById('operativeStatusId').value;
    const estado = document.getElementById('operativeStatus').value;
    
    if (!id || !estado) {
        showAlertVehiculos('Por favor, complete todos los campos', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${VEHICULOS_URL}/${id}/estado-operativo?estado=${estado}`, {
            method: 'PATCH',
            headers: {
                'Accept': 'application/json'
            }
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showAlertVehiculos(`Estado operativo del vehículo actualizado a ${estado}`);
            showResultsVehiculos(data);
            document.getElementById('changeOperativeStatusForm').reset();
            cargarEstadisticas();
        } else {
            throw new Error(data.message || 'Error al cambiar estado operativo');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos(error.message || 'Error al cambiar estado operativo', 'error');
    }
}

async function listarTodosVehiculos() {
    try {
        const response = await fetch(VEHICULOS_URL, {
            headers: {
                'Accept': 'application/json'
            }
        });
        const data = await response.json();
        
        if (response.ok) {
            showResultsVehiculos(data, true);
        } else {
            throw new Error('Error al obtener los vehículos');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos('Error al obtener los vehículos', 'error');
    }
}

async function listarVehiculosActivos() {
    try {
        const response = await fetch(`${VEHICULOS_URL}/activos`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        const data = await response.json();
        
        if (response.ok) {
            showResultsVehiculos(data, true);
        } else {
            throw new Error('Error al obtener los vehículos activos');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos('Error al obtener los vehículos activos', 'error');
    }
}

async function listarVehiculosActivosConTipoActivo() {
    try {
        const response = await fetch(`${VEHICULOS_URL}/activos-con-tipo-activo`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        const data = await response.json();
        
        if (response.ok) {
            showResultsVehiculos(data, true);
        } else {
            throw new Error('Error al obtener los vehículos activos con tipo activo');
        }
    } catch (error) {
        console.error('Error:', error);
        showAlertVehiculos('Error al obtener los vehículos activos con tipo activo', 'error');
    }
}

// ========== SECCIÓN ASIGNACIÓN ==========

// Variables para almacenar las selecciones
let selectedVehicleId = null;
let selectedDriverId = null;
let assignedVehicles = new Set();
let assignedDrivers = new Set();

// Cargar datos al iniciar la página
document.addEventListener('DOMContentLoaded', function() {
    // Configurar evento para el formulario
    const assignmentForm = document.getElementById('assignmentForm');
    if (assignmentForm) {
        assignmentForm.addEventListener('submit', function(e) {
            e.preventDefault();
            saveAssignment();
        });
    }

    // Configurar validaciones en tiempo real
    configurarValidacionesAsignacion();
    
    // Cargar asignación cuando se muestre la pestaña
    const asignacionTab = document.getElementById('asignacion-tab');
    if (asignacionTab) {
        asignacionTab.addEventListener('click', function() {
            loadExistingAssignments();
            loadVehicles();
            loadDrivers();
        });
    }
});

// Configurar validaciones en tiempo real para el formulario de asignación
function configurarValidacionesAsignacion() {
    const licenciaInput = document.getElementById('licencia');
    const calificacionInput = document.getElementById('calificacion');
    const totalEntregasInput = document.getElementById('totalEntregas');
    
    if (licenciaInput) {
        licenciaInput.addEventListener('input', function(e) {
            this.value = this.value.toUpperCase();
        });
    }
    
    if (calificacionInput) {
        calificacionInput.addEventListener('input', function(e) {
            let value = parseFloat(this.value);
            if (value < 0) this.value = 0;
            if (value > 5) this.value = 5;
        });
    }
    
    if (totalEntregasInput) {
        totalEntregasInput.addEventListener('input', function(e) {
            let value = parseInt(this.value);
            if (value < 0) this.value = 0;
        });
    }
}

// Cargar asignaciones existentes para evitar duplicados
async function loadExistingAssignments() {
    try {
        console.log('Cargando asignaciones existentes...');
        const response = await fetch(CONDUCTORES_URL, {
            headers: {
                'Accept': 'application/json'
            }
        });
        if (response.ok) {
            const conductores = await response.json();
            console.log('Asignaciones encontradas:', conductores);
            
            assignedVehicles.clear();
            assignedDrivers.clear();
            
            conductores.forEach(conductor => {
                console.log('Procesando conductor:', conductor);
                if (conductor.vehiculo && conductor.vehiculo.id) {
                    assignedVehicles.add(conductor.vehiculo.id);
                    console.log('Vehículo asignado:', conductor.vehiculo.id);
                }
                if (conductor.usuario && conductor.usuario.id) {
                    assignedDrivers.add(conductor.usuario.id);
                    console.log('Conductor asignado:', conductor.usuario.id);
                }
            });
            
            console.log('Vehículos asignados:', Array.from(assignedVehicles));
            console.log('Conductores asignados:', Array.from(assignedDrivers));
            
            // Verificar que realmente se actualizó el Set
            if (assignedVehicles.size === 0) {
                console.log('No hay vehículos asignados actualmente');
            }
        } else {
            const error = await response.text();
            throw new Error(`Error al cargar asignaciones: ${error}`);
        }
    } catch (error) {
        console.error('Error cargando asignaciones existentes:', error);
        // No relanzar el error, simplemente mostrar en consola
    }
}

// Cargar vehículos
async function loadVehicles() {
    try {
        const response = await fetch(`${VEHICULOS_URL}/activos-con-tipo-activo`, {
            headers: {
                'Accept': 'application/json'
            }
        });
        if (response.ok) {
            const vehicles = await response.json();
            displayVehicles(vehicles);
        } else {
            throw new Error('Error al cargar vehículos');
        }
    } catch (error) {
        console.error('Error:', error);
        const vehiclesList = document.getElementById('vehiclesList');
        if (vehiclesList) {
            vehiclesList.innerHTML = 
                '<div class="text-center p-4 text-danger">Error al cargar los vehículos</div>';
        }
    }
}

// Mostrar vehículos en la lista
function displayVehicles(vehicles) {
    const vehiclesList = document.getElementById('vehiclesList');
    if (!vehiclesList) return;

    vehiclesList.innerHTML = '';

    if (!vehicles || vehicles.length === 0) {
        vehiclesList.innerHTML = '<div class="text-center p-4">No hay vehículos disponibles</div>';
        return;
    }

    vehicles.forEach(vehicle => {
        const isAssigned = assignedVehicles.has(vehicle.id);
        const listItem = document.createElement('div');
        listItem.className = `list-group-item list-group-item-action ${isAssigned ? 'already-assigned' : ''}`;
        listItem.setAttribute('data-id', vehicle.id);
        
        // Determinar clase de estado
        let statusClass = '';
        let statusText = '';
        switch(vehicle.estado) {
            case 'DISPONIBLE':
                statusClass = 'status-disponible';
                statusText = 'DISPONIBLE';
                break;
            case 'EN_RUTA':
                statusClass = 'status-en-ruta';
                statusText = 'EN RUTA';
                break;
            case 'MANTENIMIENTO':
                statusClass = 'status-mantenimiento';
                statusText = 'MANTENIMIENTO';
                break;
            default:
                statusClass = 'status-desconocido';
                statusText = 'DESCONOCIDO';
        }

        listItem.innerHTML = `
            <div class="d-flex align-items-center">
                <div class="vehicle-icon">
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" fill="currentColor" viewBox="0 0 16 16">
                        <path d="M0 3.5A1.5 1.5 0 0 1 1.5 2h9A1.5 1.5 0 0 1 12 3.5V5h1.02a1.5 1.5 0 0 1 1.17.563l1.481 1.85a1.5 1.5 0 0 1 .329.938V10.5a1.5 1.5 0 0 1-1.5 1.5H14a2 2 0 1 1-4 0H5a2 2 0 1 1-3.998-.085A1.5 1.5 0 0 1 0 10.5v-7zm1.294 7.456A1.999 1.999 0 0 1 4.732 11h5.536a2.01 2.01 0 0 1 .732-.732V3.5a.5.5 0 0 0-.5-.5h-9a.5.5 0 0 0-.5.5v7a.5.5 0 0 0 .294.456zM12 10a2 2 0 0 1 1.732 1h.768a.5.5 0 0 0 .5-.5V8.35a.5.5 0 0 0-.11-.312l-1.48-1.85A.5.5 0 0 0 13.02 6H12v4zm-9 1a1 1 0 1 0 0 2 1 1 0 0 0 0-2zm9 0a1 1 0 1 0 0 2 1 1 0 0 0 0-2z"/>
                    </svg>
                </div>
                <div class="flex-grow-1">
                    <div class="d-flex justify-content-between align-items-center">
                        <h6 class="mb-0">${vehicle.placa || 'N/A'}</h6>
                        <span class="status ${statusClass}">${statusText}</span>
                    </div>
                    <p class="mb-0 text-muted small">${vehicle.marca || ''} ${vehicle.modelo || ''} • ${vehicle.tipoVehiculo ? vehicle.tipoVehiculo.nombre : 'Sin tipo'}</p>
                </div>
            </div>
        `;

        // Agregar evento de clic solo si no está asignado
        if (!isAssigned) {
            listItem.style.cursor = 'pointer';
            listItem.addEventListener('click', function() {
                // Remover selección anterior
                document.querySelectorAll('#vehiclesList .list-group-item').forEach(item => {
                    item.classList.remove('selected');
                });
                
                // Marcar como seleccionado
                this.classList.add('selected');
                
                // Actualizar ID seleccionado
                selectedVehicleId = this.getAttribute('data-id');
                const selectedVehicleIdDisplay = document.getElementById('selectedVehicleId');
                if (selectedVehicleIdDisplay) {
                    selectedVehicleIdDisplay.textContent = selectedVehicleId;
                }
            });
        } else {
            listItem.style.cursor = 'not-allowed';
        }

        vehiclesList.appendChild(listItem);
    });
}

// Cargar conductores
async function loadDrivers() {
    try {
        const response = await fetch(USUARIOS_URL, {
            headers: {
                'Accept': 'application/json'
            }
        });
        if (response.ok) {
            const users = await response.json();
            // Filtrar solo conductores activos
            const drivers = users.filter(user => user.rol === 'CONDUCTOR' && user.activo);
            displayDrivers(drivers);
        } else {
            throw new Error('Error al cargar usuarios');
        }
    } catch (error) {
        console.error('Error:', error);
        const driversList = document.getElementById('driversList');
        if (driversList) {
            driversList.innerHTML = 
                '<div class="text-center p-4 text-danger">Error al cargar los conductores</div>';
        }
    }
}

// Mostrar conductores en la lista
function displayDrivers(drivers) {
    const driversList = document.getElementById('driversList');
    if (!driversList) return;

    driversList.innerHTML = '';

    if (!drivers || drivers.length === 0) {
        driversList.innerHTML = '<div class="text-center p-4">No hay conductores disponibles</div>';
        return;
    }

    drivers.forEach(driver => {
        const isAssigned = assignedDrivers.has(driver.id);
        const listItem = document.createElement('div');
        listItem.className = `list-group-item list-group-item-action ${isAssigned ? 'already-assigned' : ''}`;
        listItem.setAttribute('data-id', driver.id);
        
        // Determinar estado
        const statusClass = driver.activo ? 'status-active' : 'status-inactive';
        const statusText = driver.activo ? 'ACTIVO' : 'INACTIVO';

        listItem.innerHTML = `
            <div class="d-flex align-items-center">
                <div class="driver-icon">
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" fill="currentColor" viewBox="0 0 16 16">
                        <path d="M11 6a3 3 0 1 1-6 0 3 3 0 0 1 6 0z"/>
                        <path fill-rule="evenodd" d="M0 8a8 8 0 1 1 16 0A8 8 0 0 1 0 8zm8-7a7 7 0 0 0-5.468 11.37C3.242 11.226 4.805 10 8 10s4.757 1.225 5.468 2.37A7 7 0 0 0 8 1z"/>
                    </svg>
                </div>
                <div class="flex-grow-1">
                    <div class="d-flex justify-content-between align-items-center">
                        <h6 class="mb-0">${driver.nombre || ''} ${driver.apellido || ''}</h6>
                        <span class="status ${statusClass}">${statusText}</span>
                    </div>
                    <p class="mb-0 text-muted small">${driver.email || ''}</p>
                </div>
            </div>
        `;

        // Agregar evento de clic solo si no está asignado
        if (!isAssigned) {
            listItem.style.cursor = 'pointer';
            listItem.addEventListener('click', function() {
                // Remover selección anterior
                document.querySelectorAll('#driversList .list-group-item').forEach(item => {
                    item.classList.remove('selected');
                });
                
                // Marcar como seleccionado
                this.classList.add('selected');
                
                // Actualizar ID seleccionado
                selectedDriverId = this.getAttribute('data-id');
                const selectedDriverIdDisplay = document.getElementById('selectedDriverId');
                if (selectedDriverIdDisplay) {
                    selectedDriverIdDisplay.textContent = selectedDriverId;
                }
            });
        } else {
            listItem.style.cursor = 'not-allowed';
        }

        driversList.appendChild(listItem);
    });
}

// Guardar la asignación
async function saveAssignment() {
    // Validar selecciones
    if (!selectedVehicleId || !selectedDriverId) {
        Swal.fire({
            title: 'Selección incompleta',
            text: 'Por favor, selecciona un vehículo y un conductor antes de guardar.',
            icon: 'warning',
            confirmButtonText: 'Entendido'
        });
        return;
    }

    // Validar que el vehículo y conductor no estén ya asignados
    if (assignedVehicles.has(parseInt(selectedVehicleId))) {
        Swal.fire({
            title: 'Vehículo ya asignado',
            text: 'Este vehículo ya está asignado a otro conductor.',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
        return;
    }

    if (assignedDrivers.has(parseInt(selectedDriverId))) {
        Swal.fire({
            title: 'Conductor ya asignado',
            text: 'Este conductor ya tiene un vehículo asignado.',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
        return;
    }

    // Validar formulario
    const licencia = document.getElementById('licencia').value.trim();
    if (!licencia) {
        Swal.fire({
            title: 'Campo requerido',
            text: 'Por favor, ingresa el número de licencia.',
            icon: 'warning',
            confirmButtonText: 'Entendido'
        });
        return;
    }

    const saveBtn = document.getElementById('saveBtn');
    const originalText = saveBtn.innerHTML;
    
    // Deshabilitar botón y mostrar loading
    saveBtn.disabled = true;
    saveBtn.innerHTML = `
        <span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>
        Guardando...
    `;

    // Obtener datos del formulario - CORREGIDO para usar camelCase como espera el backend
    const formData = {
        usuarioId: parseInt(selectedDriverId),
        vehiculoId: parseInt(selectedVehicleId),
        licencia: licencia,
        estado: document.getElementById('estado')?.value || 'DISPONIBLE',
        calificacion: document.getElementById('calificacion').value ? 
            parseFloat(document.getElementById('calificacion').value) : 5.0,
        totalEntregas: document.getElementById('totalEntregas').value ? 
            parseInt(document.getElementById('totalEntregas').value) : 0
    };

    console.log('Enviando datos de asignación:', formData);

    try {
        // Enviar datos al servidor
        const response = await fetch(CONDUCTORES_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(formData)
        });

        const data = await response.json();
        
        if (response.ok) {
            console.log('Asignación exitosa:', data);
            
            // Actualizar la lista de asignados inmediatamente
            assignedVehicles.add(parseInt(selectedVehicleId));
            assignedDrivers.add(parseInt(selectedDriverId));
            
            Swal.fire({
                title: '¡Éxito!',
                text: data.message || 'La asignación se ha guardado correctamente.',
                icon: 'success',
                confirmButtonText: 'Aceptar'
            }).then(() => {
                // Limpiar formulario
                document.getElementById('assignmentForm').reset();
                document.getElementById('selectedVehicleId').textContent = '---';
                document.getElementById('selectedDriverId').textContent = '---';
                
                // Deseleccionar elementos
                document.querySelectorAll('.list-group-item.selected').forEach(item => {
                    item.classList.remove('selected');
                });
                
                // Actualizar visualmente las listas
                updateListStyles();
                
                // Recargar listas para reflejar cambios
                loadVehicles();
                loadDrivers();
                
                selectedVehicleId = null;
                selectedDriverId = null;
            });
        } else {
            console.error('Error del servidor:', data);
            throw new Error(data.message || 'Error al guardar la asignación');
        }
    } catch (error) {
        console.error('Error:', error);
        Swal.fire({
            title: 'Error',
            text: error.message || 'Error al guardar la asignación',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
    } finally {
        // Rehabilitar botón
        saveBtn.disabled = false;
        saveBtn.innerHTML = originalText;
    }
}

// Añade esta función para actualizar estilos de las listas
function updateListStyles() {
    // Actualizar estilos de vehículos
    document.querySelectorAll('#vehiclesList .list-group-item').forEach(item => {
        const vehicleId = parseInt(item.getAttribute('data-id'));
        if (assignedVehicles.has(vehicleId)) {
            item.classList.add('already-assigned');
            item.style.cursor = 'not-allowed';
        } else {
            item.classList.remove('already-assigned');
            item.style.cursor = 'pointer';
        }
    });
    
    // Actualizar estilos de conductores
    document.querySelectorAll('#driversList .list-group-item').forEach(item => {
        const driverId = parseInt(item.getAttribute('data-id'));
        if (assignedDrivers.has(driverId)) {
            item.classList.add('already-assigned');
            item.style.cursor = 'not-allowed';
        } else {
            item.classList.remove('already-assigned');
            item.style.cursor = 'pointer';
        }
    });
}

// Función para recargar datos de asignación
function reloadAssignmentData() {
    loadExistingAssignments().then(() => {
        loadVehicles();
        loadDrivers();
        Swal.fire({
            title: '¡Actualizado!',
            text: 'Las listas se han actualizado correctamente.',
            icon: 'success',
            timer: 1500,
            showConfirmButton: false
        });
    }).catch(error => {
        console.error('Error al refrescar:', error);
    });
}

// Añadir botón de refrescar si no existe en el HTML
function addRefreshButton() {
    const asignacionTabContent = document.getElementById('asignacion');
    if (asignacionTabContent) {
        // Verificar si ya existe el botón
        if (!document.getElementById('refreshButton')) {
            const refreshButton = document.createElement('button');
            refreshButton.id = 'refreshButton';
            refreshButton.className = 'btn btn-info mb-3';
            refreshButton.innerHTML = `
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-arrow-clockwise me-2" viewBox="0 0 16 16">
                    <path fill-rule="evenodd" d="M8 3a5 5 0 1 0 4.546 2.914.5.5 0 0 1 .908-.417A6 6 0 1 1 8 2v1z"/>
                    <path d="M8 4.466V.534a.25.25 0 0 1 .41-.192l2.36 1.966c.12.1.12.284 0 .384L8.41 4.658A.25.25 0 0 1 8 4.466z"/>
                </svg>
                Refrescar Listas
            `;
            refreshButton.onclick = reloadAssignmentData;
            
            // Insertar el botón al principio del contenedor
            asignacionTabContent.querySelector('.card-body').insertBefore(refreshButton, asignacionTabContent.querySelector('.card-body').firstChild);
        }
    }
}

// Llamar a addRefreshButton cuando se carga la página
document.addEventListener('DOMContentLoaded', function() {
    addRefreshButton();
});