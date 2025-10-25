/**
 * API Configuration
 * Central configuration for all API endpoints and settings
 */
const API_CONFIG = {
    // Base URLs
    BASE_URL: window.location.origin,
    API_BASE: '/api',
    ADMIN_API_BASE: '/api/v1/admin',
    
    // Authentication endpoints
    AUTH: {
        SIGNIN: '/api/v1/auth/signin',
        SIGNUP: '/auth/signup',
        ME: '/api/v1/auth/me',
        REFRESH: '/api/v1/auth/refresh'
    },
    
    // Dashboard endpoints
    DASHBOARD: {
        OVERVIEW: '/api/v1/dashboard/overview',
        STATISTICS: '/api/v1/dashboard/statistics',
        ACTIVITY: '/api/v1/dashboard/activity',
        USERS: '/api/v1/dashboard/users',
        USER_DETAIL: '/api/v1/dashboard/users/{id}',
        USER_SESSIONS: '/api/v1/dashboard/users/{id}/sessions'
    },
    
    // User Management endpoints
    USERS: {
        LIST: '/api/v1/admin/users',
        CREATE: '/api/v1/admin/users',
        GET: '/api/v1/admin/users/{id}',
        UPDATE: '/api/v1/admin/users/{id}',
        DELETE: '/api/v1/admin/users/{id}',
        TOGGLE_STATUS: '/api/v1/admin/users/{id}/toggle-status',
        RESET_PASSWORD: '/api/v1/admin/users/{id}/reset-password',
        UPDATE_CREDENTIALS: '/api/v1/admin/users/{id}/credentials',
        SESSIONS: '/api/v1/admin/users/{id}/sessions',
        ACTIVITY: '/api/v1/admin/users/{id}/activity',
        STATISTICS: '/api/v1/admin/users/statistics'
    },
    
    // Certificate Management endpoints
    CERTIFICATES: {
        LIST_ALL: '/certificates/all',
        LIST_BY_TYPE: '/certificates/{type}',
        UPLOAD: '/certificates/{type}/upload',
        DETAILS: '/certificates/{type}/{filename}/details',
        VALIDATE: '/certificates/{type}/{filename}/validate',
        VALIDATE_ADVANCED: '/certificates/validate-advanced',
        VALIDATION_REPORT: '/certificates/{type}/{filename}/validation-report',
        DELETE: '/certificates/{type}/{filename}',
        RENAME: '/certificates/{type}/{filename}/rename',
        COPY: '/certificates/{type}/{filename}/copy',
        USERS: '/certificates/users',
        USER_CERT_INFO: '/certificates/users/{userId}',
        UPDATE_USER_CERT_PATH: '/certificates/users/{userId}/certificate-path',
        USERS_BY_STATUS: '/certificates/users/status',
        STATISTICS: '/certificates/statistics',
        HEALTH: '/certificates/health'
    },
    
    // Workflow endpoints
    WORKFLOW: {
        PROCESS_INVOICES: '/workflow/process-invoices',
        DOWNLOAD: '/workflow/download/{filename}',
        STATUS: '/workflow/status/{requestId}',
        HEALTH: '/workflow/health',
        INFO: '/workflow/info',
        CLEANUP: '/workflow/cleanup'
    },
    
    // TTN Operations endpoints
    TTN: {
        SAVE_EFACT: '/ttn/save-efact',
        CONSULT: '/ttn/consult',
        CONSULT_EFACT: '/ttn/consult-efact',
        GET_EFACT: '/ttn/efact/{id}',
        HEALTH: '/ttn/health'
    },
    
    // Operation Logs endpoints
    LOGS: {
        LIST: '/api/admin/logs',
        RECENT: '/api/admin/logs/recent',
        STATISTICS: '/api/admin/logs/statistics',
        BY_USER: '/api/admin/logs/by-user/{userId}',
        BY_TYPE: '/api/admin/logs/by-type/{type}',
        BY_STATUS: '/api/admin/logs/by-status/{status}',
        ANALYTICS: '/api/admin/logs/analytics',
        EXPORT: '/api/admin/logs/export'
    },
    
    // System Health endpoints
    HEALTH: {
        OVERALL: '/actuator/health',
        SERVICES: '/health/services',
        METRICS: '/actuator/metrics'
    }
};

// Request configuration
const REQUEST_CONFIG = {
    TIMEOUT: 30000, // 30 seconds
    RETRY_ATTEMPTS: 3,
    RETRY_DELAY: 1000, // 1 second
    
    // Default headers
    HEADERS: {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
    },
    
    // Pagination defaults
    PAGINATION: {
        DEFAULT_PAGE: 0,
        DEFAULT_SIZE: 20,
        MAX_SIZE: 100
    },
    
    // File upload limits
    UPLOAD: {
        MAX_FILE_SIZE: 16 * 1024 * 1024, // 16MB
        ALLOWED_EXTENSIONS: {
            CERTIFICATES: ['.p12', '.pfx', '.cer', '.crt', '.jks'],
            INVOICES: ['.xml'],
            EXPORTS: ['.csv', '.xlsx', '.pdf']
        }
    }
};

// UI Configuration
const UI_CONFIG = {
    // Auto-refresh intervals (in milliseconds)
    REFRESH_INTERVALS: {
        DASHBOARD: 30000,      // 30 seconds
        ACTIVITY_FEED: 10000,  // 10 seconds
        SYSTEM_HEALTH: 5000,   // 5 seconds
        PROGRESS: 2000         // 2 seconds
    },
    
    // Animation durations
    ANIMATIONS: {
        FADE: 300,
        SLIDE: 400,
        MODAL: 250
    },
    
    // Toast notification settings
    TOAST: {
        SUCCESS_DURATION: 3000,
        ERROR_DURATION: 5000,
        WARNING_DURATION: 4000,
        INFO_DURATION: 3000
    },
    
    // Table settings
    TABLE: {
        DEFAULT_PAGE_SIZE: 20,
        PAGE_SIZE_OPTIONS: [10, 20, 50, 100]
    }
};

// Utility function to build URLs with parameters
function buildUrl(endpoint, params = {}) {
    let url = API_CONFIG.BASE_URL + endpoint;
    
    // Replace path parameters
    Object.keys(params).forEach(key => {
        url = url.replace(`{${key}}`, params[key]);
    });
    
    return url;
}

// Utility function to build query string
function buildQueryString(params) {
    const searchParams = new URLSearchParams();
    
    Object.keys(params).forEach(key => {
        if (params[key] !== null && params[key] !== undefined && params[key] !== '') {
            searchParams.append(key, params[key]);
        }
    });
    
    return searchParams.toString();
}

// Export for use in other modules
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { API_CONFIG, REQUEST_CONFIG, UI_CONFIG, buildUrl, buildQueryString };
}
