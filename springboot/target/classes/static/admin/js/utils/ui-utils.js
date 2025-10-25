/**
 * UI Utilities
 * Common UI functions for modals, toasts, loading states, etc.
 */
class UIUtils {
    constructor() {
        this.activeModals = [];
        this.toastContainer = null;
    }

    /**
     * Show loading overlay
     */
    showLoading(message = 'Loading...') {
        const overlay = document.getElementById('loading-overlay');
        if (overlay) {
            overlay.classList.remove('hidden');
            const messageEl = overlay.querySelector('.loading-message');
            if (messageEl) {
                messageEl.textContent = message;
            }
        }
    }

    /**
     * Hide loading overlay
     */
    hideLoading() {
        const overlay = document.getElementById('loading-overlay');
        if (overlay) {
            overlay.classList.add('hidden');
        }
    }

    /**
     * Show toast notification
     */
    showToast(message, type = 'info', duration = null) {
        if (!this.toastContainer) {
            this.toastContainer = document.getElementById('toast-container');
        }

        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        
        const icon = this.getToastIcon(type);
        toast.innerHTML = `
            <div class="toast-content">
                <i class="${icon}"></i>
                <span class="toast-message">${message}</span>
                <button class="toast-close" onclick="this.parentElement.parentElement.remove()">
                    <i class="fas fa-times"></i>
                </button>
            </div>
        `;

        this.toastContainer.appendChild(toast);

        // Auto-remove toast
        const autoRemoveDuration = duration || UI_CONFIG.TOAST[`${type.toUpperCase()}_DURATION`] || 3000;
        setTimeout(() => {
            if (toast.parentElement) {
                toast.remove();
            }
        }, autoRemoveDuration);

        // Animate in
        setTimeout(() => {
            toast.classList.add('show');
        }, 10);
    }

    /**
     * Get icon for toast type
     */
    getToastIcon(type) {
        const icons = {
            success: 'fas fa-check-circle',
            error: 'fas fa-exclamation-circle',
            warning: 'fas fa-exclamation-triangle',
            info: 'fas fa-info-circle'
        };
        return icons[type] || icons.info;
    }

    /**
     * Show success toast
     */
    showSuccess(message, duration = null) {
        this.showToast(message, 'success', duration);
    }

    /**
     * Show error toast
     */
    showError(message, duration = null) {
        this.showToast(message, 'error', duration);
    }

    /**
     * Show warning toast
     */
    showWarning(message, duration = null) {
        this.showToast(message, 'warning', duration);
    }

    /**
     * Show info toast
     */
    showInfo(message, duration = null) {
        this.showToast(message, 'info', duration);
    }

    /**
     * Create and show modal
     */
    showModal(title, content, options = {}) {
        const modal = document.createElement('div');
        modal.className = 'modal fade';
        modal.setAttribute('tabindex', '-1');
        
        const modalId = 'modal-' + Date.now();
        modal.id = modalId;

        const size = options.size || 'modal-lg';
        const backdrop = options.backdrop !== false ? 'data-bs-backdrop="static"' : '';
        
        modal.innerHTML = `
            <div class="modal-dialog ${size}">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">${title}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        ${content}
                    </div>
                    ${options.footer ? `<div class="modal-footer">${options.footer}</div>` : ''}
                </div>
            </div>
        `;

        document.getElementById('modals-container').appendChild(modal);
        
        const bsModal = new bootstrap.Modal(modal, {
            backdrop: options.backdrop !== false,
            keyboard: options.keyboard !== false
        });

        // Track active modals
        this.activeModals.push({ id: modalId, instance: bsModal });

        // Clean up when modal is hidden
        modal.addEventListener('hidden.bs.modal', () => {
            modal.remove();
            this.activeModals = this.activeModals.filter(m => m.id !== modalId);
        });

        bsModal.show();
        return bsModal;
    }

    /**
     * Show confirmation dialog
     */
    showConfirmDialog(title, message, onConfirm, options = {}) {
        const confirmText = options.confirmText || 'Confirm';
        const cancelText = options.cancelText || 'Cancel';
        const type = options.type || 'primary';
        
        const content = `
            <div class="confirm-dialog">
                <p>${message}</p>
                ${options.input ? `
                    <div class="mt-3">
                        <label class="form-label">${options.input.label}</label>
                        <input type="${options.input.type || 'text'}" 
                               class="form-control" 
                               id="confirm-input"
                               placeholder="${options.input.placeholder || ''}"
                               ${options.input.required ? 'required' : ''}>
                    </div>
                ` : ''}
            </div>
        `;

        const footer = `
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">${cancelText}</button>
            <button type="button" class="btn btn-${type}" id="confirm-btn">${confirmText}</button>
        `;

        const modal = this.showModal(title, content, { footer, size: 'modal-md' });

        // Handle confirm button
        document.getElementById('confirm-btn').addEventListener('click', () => {
            let inputValue = null;
            if (options.input) {
                const input = document.getElementById('confirm-input');
                inputValue = input.value;
                
                if (options.input.required && !inputValue.trim()) {
                    input.classList.add('is-invalid');
                    return;
                }
            }
            
            modal.hide();
            if (onConfirm) {
                onConfirm(inputValue);
            }
        });
    }

    /**
     * Show danger confirmation dialog
     */
    showDangerConfirmDialog(title, message, confirmText, onConfirm) {
        const content = `
            <div class="danger-confirm-dialog">
                <div class="alert alert-danger">
                    <i class="fas fa-exclamation-triangle"></i>
                    <strong>Warning:</strong> This action cannot be undone.
                </div>
                <p>${message}</p>
                <div class="mt-3">
                    <label class="form-label">Type <strong>DELETE</strong> to confirm:</label>
                    <input type="text" class="form-control" id="danger-confirm-input" placeholder="DELETE">
                </div>
            </div>
        `;

        const footer = `
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
            <button type="button" class="btn btn-danger" id="danger-confirm-btn" disabled>${confirmText}</button>
        `;

        const modal = this.showModal(title, content, { footer, size: 'modal-md' });

        const input = document.getElementById('danger-confirm-input');
        const confirmBtn = document.getElementById('danger-confirm-btn');

        // Enable/disable confirm button based on input
        input.addEventListener('input', () => {
            confirmBtn.disabled = input.value !== 'DELETE';
        });

        // Handle confirm button
        confirmBtn.addEventListener('click', () => {
            modal.hide();
            if (onConfirm) {
                onConfirm();
            }
        });
    }

    /**
     * Format date for display
     */
    formatDate(date, format = 'datetime') {
        if (!date) return '-';
        
        const d = new Date(date);
        const options = {
            date: { year: 'numeric', month: 'short', day: 'numeric' },
            time: { hour: '2-digit', minute: '2-digit' },
            datetime: { 
                year: 'numeric', month: 'short', day: 'numeric',
                hour: '2-digit', minute: '2-digit'
            }
        };

        return d.toLocaleDateString('en-US', options[format] || options.datetime);
    }

    /**
     * Format file size
     */
    formatFileSize(bytes) {
        if (bytes === 0) return '0 Bytes';
        
        const k = 1024;
        const sizes = ['Bytes', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(k));
        
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    }

    /**
     * Format number with commas
     */
    formatNumber(num) {
        return num.toLocaleString();
    }

    /**
     * Debounce function
     */
    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }

    /**
     * Throttle function
     */
    throttle(func, limit) {
        let inThrottle;
        return function() {
            const args = arguments;
            const context = this;
            if (!inThrottle) {
                func.apply(context, args);
                inThrottle = true;
                setTimeout(() => inThrottle = false, limit);
            }
        };
    }

    /**
     * Copy text to clipboard
     */
    async copyToClipboard(text) {
        try {
            await navigator.clipboard.writeText(text);
            this.showSuccess('Copied to clipboard');
            return true;
        } catch (err) {
            console.error('Failed to copy text: ', err);
            this.showError('Failed to copy to clipboard');
            return false;
        }
    }

    /**
     * Validate form
     */
    validateForm(form) {
        const inputs = form.querySelectorAll('input[required], select[required], textarea[required]');
        let isValid = true;

        inputs.forEach(input => {
            if (!input.value.trim()) {
                input.classList.add('is-invalid');
                isValid = false;
            } else {
                input.classList.remove('is-invalid');
            }
        });

        return isValid;
    }

    /**
     * Clear form validation
     */
    clearFormValidation(form) {
        const inputs = form.querySelectorAll('.is-invalid');
        inputs.forEach(input => {
            input.classList.remove('is-invalid');
        });
    }

    /**
     * Close all modals
     */
    closeAllModals() {
        this.activeModals.forEach(modal => {
            modal.instance.hide();
        });
    }

    /**
     * Animate element
     */
    animate(element, animation, duration = 300) {
        return new Promise(resolve => {
            element.style.animationDuration = `${duration}ms`;
            element.classList.add('animate__animated', `animate__${animation}`);
            
            element.addEventListener('animationend', () => {
                element.classList.remove('animate__animated', `animate__${animation}`);
                resolve();
            }, { once: true });
        });
    }
}

// Create global instance
const uiUtils = new UIUtils();
