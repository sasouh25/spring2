/**
 * Main Application Entry Point
 * Initializes the admin application and manages global state
 */
class AdminApp {
    constructor() {
        this.initialized = false;
        this.BASE_PATH = '/api/v1';
    }

    /**
     * Show loading overlay
     */
    showLoading() {
        const loadingOverlay = document.getElementById('loading-overlay');
        if (loadingOverlay) {
            loadingOverlay.classList.remove('hidden');
        }
    }

    /**
     * Hide loading overlay
     */
    hideLoading() {
        const loadingOverlay = document.getElementById('loading-overlay');
        if (loadingOverlay) {
            loadingOverlay.classList.add('hidden');
        }
    }

    /**
     * Show error message
     */
    showError(message) {
        const errorContainer = document.getElementById('error-container');
        const errorMessage = document.getElementById('error-message');
        if (errorContainer && errorMessage) {
            errorMessage.textContent = message;
            errorContainer.classList.remove('hidden');
        }
        // Also use uiUtils for toast message
        if (typeof uiUtils !== 'undefined') {
            uiUtils.showError(message);
        }
    }

    /**
     * Initialize the application
     */
    async initialize() {
        if (this.initialized) return;

        try {
            // Show loading overlay at start
            this.showLoading();

            // Simple authentication check - just verify token and user exist in storage
            console.log('App: Checking authentication...');
            const token = authManager.getToken();
            const user = authManager.getUser();
            console.log('App: Token exists:', !!token);
            console.log('App: User exists:', !!user);
            
            if (!token || !user) {
                // No token or user in storage - redirect to login
                console.log('App: No authentication data found, redirecting to login...');
                window.location.href = '/api/v1/admin/login.html';
                return;
            }
            
            console.log('App: Authentication data found, proceeding with app initialization...');
            // No need to verify with server - if login was successful, trust the stored data

            // Initialize layout manager
            await layoutManager.initialize();

            // Initialize from URL hash or default to dashboard
            layoutManager.initializeFromHash();

            // Setup global error handling
            this.setupGlobalErrorHandling();

            // Setup global keyboard shortcuts
            this.setupKeyboardShortcuts();

            // Mark as initialized
            this.initialized = true;

            console.log('Admin application initialized successfully');

        } catch (error) {
            console.error('Failed to initialize admin application:', error);
            this.showError('Failed to initialize application: ' + (error.message || 'Unknown error'));
        } finally {
            // Hide loading overlay
            this.hideLoading();
        }
    }

    /**
     * Setup global error handling
     */
    setupGlobalErrorHandling() {
        // Handle unhandled promise rejections
        window.addEventListener('unhandledrejection', (event) => {
            console.error('Unhandled promise rejection:', event.reason);
            
            // Don't automatically handle 401 errors - let individual components handle them
            if (event.reason?.status === 401) {
                console.warn('Global 401 error detected, but not auto-handling:', event.reason);
                return;
            }

            // Handle other API errors
            if (event.reason?.status) {
                uiUtils.showError(event.reason.message || 'An API error occurred');
                return;
            }

            // Handle other unhandled rejections
            uiUtils.showError('An unexpected error occurred. Please try again.');
        });

        // Handle JavaScript errors
        window.addEventListener('error', (event) => {
            console.error('JavaScript error:', event.error);
            
            // Don't show errors for network resource loading failures
            if (event.target && (event.target.tagName === 'SCRIPT' || event.target.tagName === 'LINK')) {
                console.warn('Resource loading error:', event);
                return;
            }

            uiUtils.showError('A system error occurred. Please refresh the page.');
        });
    }

    /**
     * Setup keyboard shortcuts
     */
    setupKeyboardShortcuts() {
        document.addEventListener('keydown', (e) => {
            // Ctrl/Cmd + R: Refresh current page
            if ((e.ctrlKey || e.metaKey) && e.key === 'r') {
                e.preventDefault();
                layoutManager.refreshCurrentPage();
            }

            // Ctrl/Cmd + /: Toggle sidebar
            if ((e.ctrlKey || e.metaKey) && e.key === '/') {
                e.preventDefault();
                layoutManager.toggleSidebar();
            }

            // Escape: Close modals
            if (e.key === 'Escape') {
                uiUtils.closeAllModals();
            }
        });
    }

    /**
     * Cleanup application state and resources
     */
    cleanup() {
        try {
            // Stop any running intervals or timers
            if (typeof DashboardModule !== 'undefined' && DashboardModule.cleanup) {
                DashboardModule.cleanup();
            }

            // Clear authentication
            authManager.stopTokenRefresh();
            
            // Clear any open modals
            const modals = document.querySelectorAll('.modal');
            modals.forEach(modal => {
                const bsModal = bootstrap.Modal.getInstance(modal);
                if (bsModal) {
                    bsModal.hide();
                }
            });

            // Clear any open toasts
            const toasts = document.querySelectorAll('.toast');
            toasts.forEach(toast => toast.remove());

            this.initialized = false;
        } catch (error) {
            console.error('Error during cleanup:', error);
        }
    }
}

// Create global app instance
const adminApp = new AdminApp();

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    adminApp.initialize();
});

// Cleanup when page is unloaded
window.addEventListener('beforeunload', () => {
    adminApp.cleanup();
});
