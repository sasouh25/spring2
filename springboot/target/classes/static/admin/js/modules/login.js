/**
 * Login Module
 * Handles user authentication and login form
 */
const LoginModule = {
    /**
     * Initialize login module
     */
    initialize() {
        // Check if already authenticated - but don't verify token with server
        // Just check if token and user exist in storage
        const token = authManager.getToken();
        const user = authManager.getUser();
        
        if (token && user) {
            console.log('Login page: User appears authenticated, redirecting to dashboard...');
            window.location.replace('/api/v1/admin/index.html');
            return;
        }

        console.log('Login page: User not authenticated, setting up login form...');
        this.setupEventListeners();
        this.setupFormValidation();
    },

    /**
     * Setup event listeners
     */
    setupEventListeners() {
        const loginForm = document.getElementById('login-form');
        if (loginForm) {
            loginForm.addEventListener('submit', this.handleLogin.bind(this));
        }

        // Enter key handling
        document.addEventListener('keypress', (e) => {
            if (e.key === 'Enter' && document.activeElement.tagName !== 'BUTTON') {
                this.handleLogin(e);
            }
        });
    },

    /**
     * Setup form validation
     */
    setupFormValidation() {
        const inputs = document.querySelectorAll('#login-form input');
        inputs.forEach(input => {
            input.addEventListener('input', () => {
                this.clearFieldError(input);
            });

            input.addEventListener('blur', () => {
                this.validateField(input);
            });
        });
    },

    /**
     * Handle login form submission
     */
    async handleLogin(e) {
        e.preventDefault();

        const form = document.getElementById('login-form');
        const loginBtn = document.getElementById('login-btn');
        const errorDiv = document.getElementById('login-error');

        // Clear previous errors
        this.hideError();
        this.clearFormErrors();

        // Validate form
        if (!this.validateForm()) {
            return;
        }

        // Get form data
        const formData = new FormData(form);
        const credentials = {
            usernameOrEmail: formData.get('usernameOrEmail').trim(),
            password: formData.get('password'),
          //  rememberMe: formData.get('rememberMe') === 'on'
        };

        try {
            // Show loading state
            this.setLoadingState(true);

            console.log('Attempting login with credentials:', credentials);

            // Attempt login
            const result = await authManager.signIn(credentials);

            console.log('Login successful, user data:', result);

            // Success - show message and redirect after toast is shown
            const toast = document.createElement('div');
            toast.className = 'toast toast-success';
            toast.innerHTML = `
                <div class="toast-content">
                    <i class="fas fa-check-circle"></i>
                    <span class="toast-message">Login successful! Redirecting...</span>
                </div>
            `;
            document.getElementById('toast-container').appendChild(toast);
            
            // Brief delay to show toast, then redirect
            setTimeout(() => {
                console.log('Redirecting to dashboard...');
                // Use replace instead of href to avoid triggering login page checks
                window.location.replace('/api/v1/admin/index.html');
            }, 500);

        } catch (error) {
            console.error('Login error:', error);
            
            let errorMessage = 'Login failed. Please try again.';
            
            if (error.status === 401) {
                errorMessage = 'Invalid username or password.';
            } else if (error.status === 403) {
                errorMessage = 'Account is disabled. Please contact administrator.';
            } else if (error.message) {
                errorMessage = error.message;
            }

            this.showError(errorMessage);
        } finally {
            this.setLoadingState(false);
        }
    },

    /**
     * Validate entire form
     */
    validateForm() {
        const usernameInput = document.getElementById('usernameOrEmail');
        const passwordInput = document.getElementById('password');

        let isValid = true;

        // Validate username/email
        if (!this.validateField(usernameInput)) {
            isValid = false;
        }

        // Validate password
        if (!this.validateField(passwordInput)) {
            isValid = false;
        }

        return isValid;
    },

    /**
     * Validate individual field
     */
    validateField(field) {
        const value = field.value.trim();
        let isValid = true;
        let errorMessage = '';

        switch (field.id) {
            case 'usernameOrEmail':
                if (!value) {
                    errorMessage = 'Username or email is required';
                    isValid = false;
                } else if (value.length < 3) {
                    errorMessage = 'Username must be at least 3 characters';
                    isValid = false;
                }
                break;

            case 'password':
                if (!value) {
                    errorMessage = 'Password is required';
                    isValid = false;
                } else if (value.length < 6) {
                    errorMessage = 'Password must be at least 6 characters';
                    isValid = false;
                }
                break;
        }

        if (!isValid) {
            this.setFieldError(field, errorMessage);
        } else {
            this.clearFieldError(field);
        }

        return isValid;
    },

    /**
     * Set field error state
     */
    setFieldError(field, message) {
        field.classList.add('is-invalid');
        
        // Remove existing error message
        const existingError = field.parentNode.querySelector('.invalid-feedback');
        if (existingError) {
            existingError.remove();
        }

        // Add new error message
        const errorDiv = document.createElement('div');
        errorDiv.className = 'invalid-feedback';
        errorDiv.textContent = message;
        field.parentNode.appendChild(errorDiv);
    },

    /**
     * Clear field error state
     */
    clearFieldError(field) {
        field.classList.remove('is-invalid');
        
        const errorDiv = field.parentNode.querySelector('.invalid-feedback');
        if (errorDiv) {
            errorDiv.remove();
        }
    },

    /**
     * Clear all form errors
     */
    clearFormErrors() {
        const form = document.getElementById('login-form');
        const invalidFields = form.querySelectorAll('.is-invalid');
        const errorMessages = form.querySelectorAll('.invalid-feedback');

        invalidFields.forEach(field => {
            field.classList.remove('is-invalid');
        });

        errorMessages.forEach(error => {
            error.remove();
        });
    },

    /**
     * Show login error
     */
    showError(message) {
        const errorDiv = document.getElementById('login-error');
        const messageSpan = document.getElementById('error-message');
        
        if (errorDiv && messageSpan) {
            messageSpan.textContent = message;
            errorDiv.classList.remove('hidden');
        }
    },

    /**
     * Hide login error
     */
    hideError() {
        const errorDiv = document.getElementById('login-error');
        if (errorDiv) {
            errorDiv.classList.add('hidden');
        }
    },

    /**
     * Set loading state
     */
    setLoadingState(loading) {
        const loginBtn = document.getElementById('login-btn');
        const btnText = loginBtn.querySelector('.btn-text');
        const btnSpinner = loginBtn.querySelector('.btn-spinner');
        const form = document.getElementById('login-form');

        if (loading) {
            loginBtn.disabled = true;
            btnText.classList.add('hidden');
            btnSpinner.classList.remove('hidden');
            form.classList.add('loading');
        } else {
            loginBtn.disabled = false;
            btnText.classList.remove('hidden');
            btnSpinner.classList.add('hidden');
            form.classList.remove('loading');
        }
    }
};

/**
 * Toggle password visibility
 */
function togglePassword() {
    const passwordInput = document.getElementById('password');
    const toggleBtn = document.querySelector('.password-toggle i');
    
    if (passwordInput.type === 'password') {
        passwordInput.type = 'text';
        toggleBtn.classList.remove('fa-eye');
        toggleBtn.classList.add('fa-eye-slash');
    } else {
        passwordInput.type = 'password';
        toggleBtn.classList.remove('fa-eye-slash');
        toggleBtn.classList.add('fa-eye');
    }
}

/**
 * Show forgot password modal
 */
function showForgotPassword() {
    uiUtils.showModal(
        'Forgot Password',
        `
        <div class="forgot-password-form">
            <p class="text-muted mb-3">
                Enter your email address and we'll send you instructions to reset your password.
            </p>
            <div class="mb-3">
                <label for="forgot-email" class="form-label">Email Address</label>
                <input type="email" class="form-control" id="forgot-email" required>
            </div>
        </div>
        `,
        {
            footer: `
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <button type="button" class="btn btn-primary" onclick="handleForgotPassword()">Send Reset Link</button>
            `,
            size: 'modal-md'
        }
    );
}

/**
 * Handle forgot password submission
 */
function handleForgotPassword() {
    const emailInput = document.getElementById('forgot-email');
    const email = emailInput.value.trim();

    if (!email) {
        emailInput.classList.add('is-invalid');
        return;
    }

    // TODO: Implement forgot password API call
    uiUtils.showInfo('Password reset functionality will be implemented soon.');
    
    // Close modal
    const modal = bootstrap.Modal.getInstance(document.querySelector('.modal.show'));
    if (modal) {
        modal.hide();
    }
}

// Initialize login module when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    LoginModule.initialize();
});
