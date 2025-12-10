// frontend/Assets/js/login.js
// ==========================================================
// LÓGICA COMPLETA DE AUTENTICACIÓN Y REGISTRO
// ==========================================================

const API_BASE_URL = 'http://localhost:8080/api';
const loginView = document.getElementById('login-view');
const registerView = document.getElementById('register-view');

/**
 * Alterna la visibilidad entre la vista de Login y la de Registro.
 * @param {string} viewName - 'login' o 'register'
 */
function showView(viewName) {
    if (viewName === 'login') {
        loginView.style.display = 'block';
        registerView.style.display = 'none';
    } else {
        loginView.style.display = 'none';
        registerView.style.display = 'block';
    }
}

// Configura la previsualización de la imagen
document.addEventListener('DOMContentLoaded', () => {
    const input = document.getElementById('regFotoPerfil');
    const preview = document.getElementById('fotoPreview');
    
    if (input && preview) {
        input.addEventListener('change', (event) => {
            const file = event.target.files[0];
            if (file) {
                const reader = new FileReader();
                reader.onload = (e) => {
                    preview.src = e.target.result;
                    preview.style.display = 'block';
                };
                reader.readAsDataURL(file);
            } else {
                preview.src = "";
                preview.style.display = 'none';
            }
        });
    }

    // Manejar formulario de login
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', handleLogin);
    }

    // Manejar formulario de registro
    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', handleRegister);
    }

    // Verificar si ya está autenticado
    checkAuth();
});

/**
 * Maneja el envío del formulario de login
 */
async function handleLogin(event) {
    event.preventDefault();
    
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    // Mostrar loading
    const submitBtn = event.target.querySelector('button[type="submit"]');
    const originalText = submitBtn.innerHTML;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Entrando...';
    submitBtn.disabled = true;

    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ 
                email: email, 
                password: password 
            })
        });

        const data = await response.json();

        if (data.success) {
            // Guardar usuario en localStorage
            localStorage.setItem('usuario', JSON.stringify(data.usuario));
            localStorage.setItem('token', 'logged-in');
            
            Swal.fire({
                title: '¡Éxito!',
                text: data.message,
                icon: 'success',
                confirmButtonText: 'Continuar'
            }).then(() => {
                // Redirigir según el rol
                window.location.href = data.redirect;
            });
        } else {
            Swal.fire({
                title: 'Error',
                text: data.message,
                icon: 'error',
                confirmButtonText: 'Entendido'
            });
        }
    } catch (error) {
        console.error('Error en login:', error);
        Swal.fire({
            title: 'Error de conexión',
            text: 'No se pudo conectar con el servidor',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
    } finally {
        // Restaurar botón
        submitBtn.innerHTML = originalText;
        submitBtn.disabled = false;
    }
}

/**
 * Maneja el envío del formulario de registro
 */
async function handleRegister(event) {
    event.preventDefault();
    
    // Validar contraseñas
    const password = document.getElementById('regPassword').value;
    const confirmPassword = document.getElementById('regPasswordConfirm').value;
    
    if (password !== confirmPassword) {
        Swal.fire({
            title: 'Error',
            text: 'Las contraseñas no coinciden',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
        return;
    }

    if (password.length < 6) {
        Swal.fire({
            title: 'Error',
            text: 'La contraseña debe tener al menos 6 caracteres',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
        return;
    }

    // Mostrar loading
    const submitBtn = event.target.querySelector('button[type="submit"]');
    const originalText = submitBtn.innerHTML;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Registrando...';
    submitBtn.disabled = true;

    try {
        const formData = new FormData();
        formData.append('nombre', document.getElementById('regNombre').value);
        formData.append('apellido', document.getElementById('regApellido').value);
        formData.append('email', document.getElementById('regEmail').value);
        formData.append('telefono', document.getElementById('regTelefono').value);
        formData.append('password', password);
        formData.append('rol', 'CLIENTE'); // Siempre se registra como cliente

        // Agregar foto si existe
        const fotoPerfil = document.getElementById('regFotoPerfil').files[0];
        if (fotoPerfil) {
            formData.append('fotoPerfil', fotoPerfil);
        }

        const response = await fetch(`${API_BASE_URL}/auth/registro`, {
            method: 'POST',
            body: formData
        });

        const data = await response.json();

        if (data.success) {
            Swal.fire({
                title: '¡Registro Exitoso!',
                text: data.message,
                icon: 'success',
                confirmButtonText: 'Iniciar Sesión'
            }).then(() => {
                // Limpiar formulario y cambiar a vista de login
                document.getElementById('registerForm').reset();
                document.getElementById('fotoPreview').style.display = 'none';
                showView('login');
            });
        } else {
            Swal.fire({
                title: 'Error',
                text: data.message,
                icon: 'error',
                confirmButtonText: 'Entendido'
            });
        }
    } catch (error) {
        console.error('Error en registro:', error);
        Swal.fire({
            title: 'Error de conexión',
            text: 'No se pudo conectar con el servidor',
            icon: 'error',
            confirmButtonText: 'Entendido'
        });
    } finally {
        // Restaurar botón
        submitBtn.innerHTML = originalText;
        submitBtn.disabled = false;
    }
}

/**
 * Verifica si el usuario ya está autenticado y redirige
 */
function checkAuth() {
    const usuario = localStorage.getItem('usuario');
    if (usuario) {
        try {
            const userData = JSON.parse(usuario);
            const redirectUrl = determinarRedirectUrl(userData.rol);
            
            // Solo redirigir si no estamos ya en la página correcta
            const currentPage = window.location.pathname.split('/').pop();
            if (currentPage !== redirectUrl) {
                window.location.href = redirectUrl;
            }
        } catch (error) {
            console.error('Error parsing user data:', error);
            // Limpiar datos corruptos
            localStorage.removeItem('usuario');
            localStorage.removeItem('token');
        }
    }
}

/**
 * Determina la URL de redirección basada en el rol
 */
function determinarRedirectUrl(rol) {
    switch (rol.toUpperCase()) {
        case 'ADMIN':
            return 'panel_ADMINISTRADOR.html';
        case 'CONDUCTOR':
            return 'panel_CONDUCTOR.html';
        case 'CLIENTE':
        default:
            return 'panel_CLIENTE.html';
    }
}
/**
 * Valida el formato del email
 */
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

/**
 * Valida el formato del teléfono (opcional)
 */
function isValidPhone(phone) {
    if (!phone) return true; // Teléfono es opcional
    const phoneRegex = /^[0-9+\-\s()]{10,}$/;
    return phoneRegex.test(phone);
}