// Mapeo de módulos a sus archivos HTML
const MODULE_PATHS = {
    'gestion-usuarios': 'gestion_usuarios.html',
    'gestion-envios': 'gestion_envios.html',
    'gestion-flota': 'gestion_flota.html',
    'gestion-logistica': 'gestion_logistica.html',
    'gestion-tarifas': 'gestion_tarifas.html',
    'reportes': 'reportes.html'
};

const API_URL_ADMIN = 'http://localhost:8080/api/admin/usuarios';

// Función para formatear fecha desde array [año, mes, día, ...]
function formatDateFromArray(dateArray) {
    if (!dateArray || dateArray.length < 3) return 'Fecha inválida';
    
    try {
        // El array viene como [año, mes, día, ...]
        // Nota: en JavaScript los meses van de 0 a 11, por eso restamos 1 al mes
        const date = new Date(dateArray[0], dateArray[1] - 1, dateArray[2]);
        return date.toLocaleDateString();
    } catch (error) {
        console.error('Error formateando fecha:', error);
        return 'Fecha inválida';
    }
}

document.addEventListener('DOMContentLoaded', function() {
    // Función para navegar a un módulo específico
    const navigateToModule = (moduleId) => {
        const path = MODULE_PATHS[moduleId];
        if (path) {
            window.location.href = path;
        } else {
            Swal.fire({
                title: 'Error',
                text: 'Módulo no encontrado',
                icon: 'error',
                confirmButtonText: 'Aceptar'
            });
        }
    };

    // Verificar si existe sesión
    if (!localStorage.getItem('usuario') || JSON.parse(localStorage.getItem('usuario')).rol !== 'ADMIN') {
        window.location.href = 'index.html';
        return;
    }

    // Cargar datos del usuario administrador
    loadAdminProfile();
    
    // Cargar todos los usuarios al iniciar la página
    loadUsers();

    // ------------------ EVENTOS DE FORMULARIOS ------------------
    
    // 1. Crear Usuario
    document.getElementById('create-user-form').addEventListener('submit', handleCreateUser);
    
    // 2. Editar Usuario (Datos Básicos y Foto - PUT)
    document.getElementById('edit-user-form').addEventListener('submit', handleUpdateUser);
    
    // 3. Cambiar Rol (PATCH)
    document.getElementById('btn-change-rol').addEventListener('click', handleChangeRol);
    
    // 4. Cambiar Estado (Activo/Inactivo - PATCH)
    document.getElementById('btn-toggle-status').addEventListener('click', handleToggleStatus);
    
    // 5. Navegación
    document.getElementById('main-nav-list').addEventListener('click', function(e) {
        if (e.target.tagName === 'BUTTON') {
            const targetView = e.target.getAttribute('data-target');
            
            if (targetView === 'gestion-usuarios') {
                return;
            } else {
                navigateToModule(targetView);
            }
        }
    });
    
    // 6. Cerrar sesión
    document.getElementById('logout-btn').addEventListener('click', function() {
        Swal.fire({
            title: '¿Seguro que quieres cerrar sesión?',
            icon: 'warning',
            showCancelButton: true,
            confirmButtonColor: '#3085d6',
            cancelButtonColor: '#d33',
            confirmButtonText: 'Sí, cerrar sesión',
            cancelButtonText: 'Cancelar'
        }).then((result) => {
            if (result.isConfirmed) {
                localStorage.removeItem('usuario');
                localStorage.removeItem('token');
                window.location.href = 'index.html';
            }
        });
    });
});

/**
 * Carga y muestra el perfil del administrador en el panel lateral
 */
function loadAdminProfile() {
    const usuario = JSON.parse(localStorage.getItem('usuario'));
    
    if (usuario) {
        const nombreCompleto = `${usuario.nombre || 'N/A'} ${usuario.apellido || ''}`;
        const rolCapitalizado = usuario.rol ? usuario.rol.toUpperCase() : 'ADMIN';
        
        // CORRECCIÓN: Usar foto_perfil en lugar de fotoPerfil
        const fotoPerfil = usuario.foto_perfil || usuario.fotoPerfil || 'default-profile.png';
        const iniciales = usuario.iniciales || 
                         (usuario.nombre ? usuario.nombre.charAt(0) + (usuario.apellido ? usuario.apellido.charAt(0) : '') : '??');
        
        const profileImg = document.getElementById('profile-img');
        const profileContainer = document.querySelector('.text-center.pb-3');
        
        // Función para crear avatar con iniciales
        const crearAvatarIniciales = () => {
            profileImg.style.display = 'none';
            const initialsAvatar = document.createElement('div');
            initialsAvatar.className = 'initials-avatar rounded-circle d-inline-flex align-items-center justify-content-center bg-primary text-white fw-bold';
            initialsAvatar.textContent = iniciales;
            initialsAvatar.style.width = '80px';
            initialsAvatar.style.height = '80px';
            initialsAvatar.style.fontSize = '24px';
            initialsAvatar.style.margin = '0 auto';
            profileContainer.insertBefore(initialsAvatar, profileImg.nextSibling);
        };
        
        // Manejar la carga de la imagen de perfil
        if (fotoPerfil && fotoPerfil !== 'default-profile.png') {
            profileImg.src = fotoPerfil;
            profileImg.alt = `Foto de ${nombreCompleto}`;
            
            profileImg.onerror = function() {
                crearAvatarIniciales();
            };
        } else {
            crearAvatarIniciales();
        }
        
        document.getElementById('user-name').textContent = nombreCompleto;
        document.getElementById('user-role').textContent = rolCapitalizado;
        document.getElementById('welcome-message').textContent = `👋 Gestión de Usuarios del Sistema`;
    }
}

// ------------------ FUNCIONES CRUD ------------------

/**
 * Carga y muestra todos los usuarios en la tabla.
 */
async function loadUsers() {
    const tableBody = document.getElementById('users-table-body');
    const spinner = document.getElementById('loading-spinner');
    tableBody.innerHTML = '';
    spinner.style.display = 'block';

    try {
        const response = await fetch(API_URL_ADMIN, {
            headers: {
                // 'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });
        
        if (!response.ok) {
            throw new Error('Error al cargar los usuarios: ' + response.statusText);
        }

        const users = await response.json();
        
        if (users && users.length > 0) {
            users.forEach(user => {
                tableBody.appendChild(createUserRow(user));
            });
        } else {
            tableBody.innerHTML = '<tr><td colspan="7" class="text-center">No hay usuarios registrados.</td></tr>';
        }

    } catch (error) {
        Swal.fire('Error', 'No se pudieron cargar los datos de la API: ' + error.message, 'error');
        tableBody.innerHTML = '<tr><td colspan="7" class="text-center text-danger">Error de conexión.</td></tr>';
    } finally {
        spinner.style.display = 'none';
    }
}

/**
 * Crea una fila de tabla (<tr>) a partir de un objeto de usuario.
 * @param {Object} user - Objeto UsuarioResponseDTO
 * @returns {HTMLElement} - Elemento <tr>
 */
function createUserRow(user) {
    const row = document.createElement('tr');
    const statusClass = user.activo ? 'status-activo' : 'status-inactivo';
    const statusText = user.activo ? 'ACTIVO' : 'INACTIVO';
    
    // CORRECCIÓN: Usar fecha_registro y formatear desde el array
    const regDate = formatDateFromArray(user.fecha_registro);

    // CORRECCIÓN: Usar foto_perfil en lugar de fotoPerfil
    const fotoPerfil = user.foto_perfil || user.fotoPerfil;
    const iniciales = user.iniciales || (user.nombre ? user.nombre.charAt(0) + (user.apellido ? user.apellido.charAt(0) : '') : '');

    const fotoHtml = fotoPerfil 
        ? `<img src="${fotoPerfil}" alt="Foto" class="profile-icon" style="width: 30px; height: 30px; border-radius: 50%; object-fit: cover;">`
        : `<span class="initials-icon" style="background: #007bff; color: white; width: 30px; height: 30px; border-radius: 50%; display: inline-flex; align-items: center; justify-content: center; font-size: 12px; font-weight: bold;">${iniciales}</span>`;

    row.innerHTML = `
        <td>${user.id}</td>
        <td>
            ${fotoHtml}
            <span class="ms-2">${user.nombre} ${user.apellido}</span>
        </td>
        <td>
            ${user.email}<br>
            <small class="text-muted">${user.telefono || 'N/A'}</small>
        </td>
        <td><span class="badge bg-secondary">${user.rol}</span></td>
        <td><span class="user-status ${statusClass}">${statusText}</span></td>
        <td>${regDate}</td>
        <td>
            <button class="btn btn-sm btn-warning btn-edit" data-user='${JSON.stringify(user)}'>Editar</button>
        </td>
    `;

    // Añadir evento al botón de edición
    row.querySelector('.btn-edit').addEventListener('click', function() {
        openEditModal(user);
    });

    return row;
}

/**
 * Maneja el envío del formulario para crear un nuevo usuario.
 */
async function handleCreateUser(e) {
    e.preventDefault();
    
    const form = e.target;
    const formData = new FormData(form);
    const rol = formData.get('rol');

    formData.delete('rol');
    Swal.fire({
        title: 'Creando Usuario...',
        allowOutsideClick: false,
        didOpen: () => Swal.showLoading()
    });

    try {
        const response = await fetch(`${API_URL_ADMIN}?rol=${rol}`, {
            method: 'POST',
            body: formData,
            headers: {
                //'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        const result = await response.json();

        if (response.ok && result.success) {
            Swal.fire('Éxito', result.message, 'success');
            form.reset();
            loadUsers();
        } else {
            throw new Error(result.message || 'Error desconocido al crear usuario');
        }
    } catch (error) {
        Swal.fire('Error al crear', error.message, 'error');
    }
}

// ------------------ GESTIÓN DE EDICIÓN (MODAL) ------------------

let currentEditingUser = null;
const editModal = new bootstrap.Modal(document.getElementById('editUserModal'));

/**
 * Abre el modal de edición y precarga los datos del usuario.
 */
function openEditModal(user) {
    currentEditingUser = user;
    
    // Rellenar campos del formulario
    document.getElementById('edit-user-id').value = user.id;
    document.getElementById('edit-user-id-display').textContent = user.id;
    document.getElementById('edit-nombre').value = user.nombre;
    document.getElementById('edit-apellido').value = user.apellido;
    document.getElementById('edit-telefono').value = user.telefono || '';
    
    // Rellenar campos de gestión de estado/rol
    document.getElementById('current-rol-display').textContent = user.rol;
    document.getElementById('edit-rol').value = user.rol;

    const statusText = user.activo ? 'ACTIVO' : 'INACTIVO';
    const statusClass = user.activo ? 'status-activo' : 'status-inactivo';
    document.getElementById('current-status-display').innerHTML = `<span class="${statusClass} user-status">${statusText}</span>`;
    document.getElementById('btn-toggle-status').textContent = user.activo ? 'Desactivar Cuenta' : 'Activar Cuenta';
    document.getElementById('btn-toggle-status').classList.toggle('btn-danger', user.activo);
    document.getElementById('btn-toggle-status').classList.toggle('btn-success', !user.activo);
    
    // Mostrar fecha de registro formateada
    const regDate = formatDateFromArray(user.fecha_registro);
    document.getElementById('registration-date-display').textContent = regDate;
    
    editModal.show();
}

/**
 * Maneja la actualización de datos básicos y foto (PUT).
 */
async function handleUpdateUser(e) {
    e.preventDefault();
    
    if (!currentEditingUser) return;

    const userId = currentEditingUser.id;
    const form = e.target;
    const formData = new FormData(form);

    // Eliminar el campo 'id' y 'nuevoRol' de formData ya que PUT los maneja diferente
    formData.delete('id');
    formData.delete('nuevoRol');

    Swal.fire({
        title: 'Actualizando Usuario...',
        allowOutsideClick: false,
        didOpen: () => Swal.showLoading()
    });

    try {
        const response = await fetch(`${API_URL_ADMIN}/${userId}`, {
            method: 'PUT',
            body: formData,
            headers: {
                //'Authorization': `Bearer ${localStorage.getItem('token')}`
            }
        });

        const result = await response.json();

        if (response.ok && result.success) {
            Swal.fire('Éxito', result.message, 'success');
            editModal.hide();
            loadUsers();
        } else {
            throw new Error(result.message || 'Error desconocido al actualizar datos');
        }
    } catch (error) {
        Swal.fire('Error de Actualización', error.message, 'error');
    }
}

/**
 * Maneja el cambio de Rol del usuario (PATCH).
 */
async function handleChangeRol() {
    if (!currentEditingUser) return;
    const userId = currentEditingUser.id;
    const nuevoRol = document.getElementById('edit-rol').value;

    if (nuevoRol === currentEditingUser.rol) {
        Swal.fire('Atención', 'El rol seleccionado es el mismo que el actual.', 'info');
        return;
    }

    Swal.fire({
        title: `Confirmar cambio de Rol a ${nuevoRol}`,
        text: "¿Estás seguro de cambiar el rol de este usuario?",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: 'Sí, cambiar rol'
    }).then(async (result) => {
        if (result.isConfirmed) {
            Swal.fire({
                title: 'Cambiando Rol...',
                allowOutsideClick: false,
                didOpen: () => Swal.showLoading()
            });

            try {
                const response = await fetch(`${API_URL_ADMIN}/${userId}/rol?nuevoRol=${nuevoRol}`, {
                    method: 'PATCH',
                    headers: {
                        //'Authorization': `Bearer ${localStorage.getItem('token')}`
                    }
                });

                const result = await response.json();

                if (response.ok && result.success) {
                    Swal.fire('Éxito', result.message, 'success');
                    editModal.hide();
                    loadUsers();
                } else {
                    throw new Error(result.message || 'Error desconocido al cambiar rol');
                }
            } catch (error) {
                Swal.fire('Error de Rol', error.message, 'error');
            }
        }
    });
}

/**
 * Maneja el cambio de estado Activo/Inactivo (PATCH).
 */
async function handleToggleStatus() {
    if (!currentEditingUser) return;
    const userId = currentEditingUser.id;
    const nuevoEstado = !currentEditingUser.activo;

    const actionText = nuevoEstado ? 'Activar' : 'Desactivar';
    const icon = nuevoEstado ? 'success' : 'error';

    Swal.fire({
        title: `Confirmar ${actionText}`,
        text: `¿Estás seguro de ${actionText.toLowerCase()} esta cuenta?`,
        icon: icon,
        showCancelButton: true,
        confirmButtonColor: nuevoEstado ? '#28a745' : '#dc3545',
        cancelButtonColor: '#6c757d',
        confirmButtonText: `Sí, ${actionText.toLowerCase()}`
    }).then(async (result) => {
        if (result.isConfirmed) {
            Swal.fire({
                title: 'Actualizando Estado...',
                allowOutsideClick: false,
                didOpen: () => Swal.showLoading()
            });

            try {
                const response = await fetch(`${API_URL_ADMIN}/${userId}/estado?activo=${nuevoEstado}`, {
                    method: 'PATCH',
                    headers: {
                        //'Authorization': `Bearer ${localStorage.getItem('token')}`
                    }
                });

                const result = await response.json();

                if (response.ok && result.success) {
                    Swal.fire('Éxito', result.message, 'success');
                    editModal.hide();
                    loadUsers();
                } else {
                    throw new Error(result.message || 'Error desconocido al cambiar el estado');
                }
            } catch (error) {
                Swal.fire('Error de Estado', error.message, 'error');
            }
        }
    });
}