// frontend/Assets/js/panel_ADMINISTRADOR.js
// Mapeo de módulos a sus archivos HTML
const MODULE_PATHS = {
    'gestion-usuarios': 'gestion_usuarios.html',
    'gestion-envios': 'gestion_envios.html',
    'gestion-flota': 'gestion_flota.html',
    'gestion-logistica': 'gestion_logistica.html',
    'gestion-tarifas': 'gestion_tarifas.html',
    'reportes': 'reportes.html'
};

document.addEventListener('DOMContentLoaded', function() {
    // Función para navegar a un módulo específico
    const navigateToModule = (moduleId) => {
        const path = MODULE_PATHS[moduleId];
        if (path) {
            // Redirigir directamente a la página
            window.location.href = path;
        } else {
            // Solo mostrar error si no existe la ruta
            Swal.fire({
                title: 'Error',
                text: 'Módulo no encontrado',
                icon: 'error',
                confirmButtonText: 'Aceptar'
            });
        }
    };

    const usuario = JSON.parse(localStorage.getItem('usuario'));
    
    // 1. SEGURIDAD
    if (!usuario || !localStorage.getItem('token')) {
        window.location.href = 'index.html';
        return;
    }
    
    // 2. ESTADO
    const esActivo = usuario.activo === true || usuario.activo === 'true' || usuario.activo === undefined; 

    if (!esActivo) {
        document.querySelector('.dashboard-container').style.display = 'none';
        document.getElementById('inactivo-message').style.display = 'block';
        localStorage.removeItem('usuario');
        localStorage.removeItem('token');
        return;
    }

    // 3. MOSTRAR INFO - CORREGIDO
    const nombreCompleto = `${usuario.nombre || 'N/A'} ${usuario.apellido || ''}`;
    const rolCapitalizado = usuario.rol ? usuario.rol.toUpperCase() : 'USUARIO';
    
    // CORRECCIÓN: Usar foto_perfil (de la API) en lugar de fotoPerfil
    const fotoPerfil = usuario.foto_perfil || usuario.fotoPerfil || 'default-profile.png';
    const iniciales = usuario.iniciales || 
                     (usuario.nombre ? usuario.nombre.charAt(0) + (usuario.apellido ? usuario.apellido.charAt(0) : '') : '??');
    
    const profileImg = document.getElementById('profile-img');
    const profileContainer = document.querySelector('.text-center.pb-3');
    
    // Función para crear avatar con iniciales
    const crearAvatarIniciales = () => {
        // Ocultar imagen
        profileImg.style.display = 'none';
        
        // Crear elemento de iniciales
        const initialsAvatar = document.createElement('div');
        initialsAvatar.className = 'initials-avatar rounded-circle d-inline-flex align-items-center justify-content-center bg-primary text-white fw-bold';
        initialsAvatar.textContent = iniciales;
        initialsAvatar.style.width = '80px';
        initialsAvatar.style.height = '80px';
        initialsAvatar.style.fontSize = '24px';
        initialsAvatar.style.margin = '0 auto';
        initialsAvatar.style.cursor = 'pointer';
        
        // Insertar después de la imagen
        profileContainer.insertBefore(initialsAvatar, profileImg.nextSibling);
    };
    
    // Manejar la carga de la imagen de perfil
    if (fotoPerfil && fotoPerfil !== 'default-profile.png') {
        profileImg.src = fotoPerfil;
        profileImg.alt = `Foto de ${nombreCompleto}`;
        
        // Manejar error de carga de imagen
        profileImg.onerror = function() {
            console.warn('Error cargando imagen de perfil, mostrando iniciales');
            crearAvatarIniciales();
        };
        
        // Verificar si la imagen se carga correctamente
        profileImg.onload = function() {
            console.log('Imagen de perfil cargada correctamente');
        };
    } else {
        // No hay foto de perfil, usar iniciales
        console.log('No hay foto de perfil, usando iniciales');
        crearAvatarIniciales();
    }
    
    document.getElementById('user-name').textContent = nombreCompleto;
    document.getElementById('user-role').textContent = rolCapitalizado;
    
    document.getElementById('user-role-text-detail').textContent = rolCapitalizado;
    document.getElementById('user-email-text').textContent = usuario.email || 'N/A';
    document.getElementById('user-phone-text').textContent = usuario.telefono || 'N/A';
    
    const statusElement = document.getElementById('user-status-text');
    statusElement.textContent = esActivo ? 'ACTIVO' : 'INACTIVO';
    statusElement.classList.add(esActivo ? 'status-active' : 'status-inactive');

    document.getElementById('welcome-message').textContent = `👋 Bienvenido, ${usuario.nombre || 'Admin'}`;
    
    // 4. EVENTOS

    // Botones de la barra lateral
    document.getElementById('main-nav-list').addEventListener('click', function(e) {
        if (e.target.tagName === 'BUTTON') {
            const targetView = e.target.getAttribute('data-target');
            navigateToModule(targetView);
        }
    });
    
    // Tarjetas de módulos
    document.querySelectorAll('.card-module').forEach(card => {
        card.addEventListener('click', function() {
            const targetView = this.getAttribute('data-target');
            navigateToModule(targetView);
        });
    });
    
    // Botón de cerrar sesión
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