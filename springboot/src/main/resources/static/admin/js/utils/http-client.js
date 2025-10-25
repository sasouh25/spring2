/**
 * HTTP Client Utility
 * Handles all HTTP requests with authentication, error handling, and retry logic
 */
class HttpClient {
    constructor() {
        this.baseURL = API_CONFIG.BASE_URL;
        this.timeout = REQUEST_CONFIG.TIMEOUT;
        this.retryAttempts = REQUEST_CONFIG.RETRY_ATTEMPTS;
        this.retryDelay = REQUEST_CONFIG.RETRY_DELAY;
    }

    /**
     * Make HTTP request with authentication and error handling
     */
    async request(url, options = {}) {
        const config = {
            method: 'GET',
            headers: { ...REQUEST_CONFIG.HEADERS },
            timeout: this.timeout,
            ...options
        };

        // Add authentication token if available
        const token = authManager.getToken();
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`;
        }

        // Handle different content types
        if (options.body && !(options.body instanceof FormData)) {
            config.body = JSON.stringify(options.body);
        } else if (options.body instanceof FormData) {
            // Remove Content-Type header for FormData (browser will set it)
            delete config.headers['Content-Type'];
        }

        let lastError;
        
        // Retry logic
        for (let attempt = 0; attempt <= this.retryAttempts; attempt++) {
            try {
                const controller = new AbortController();
                const timeoutId = setTimeout(() => controller.abort(), this.timeout);
                
                config.signal = controller.signal;
                
                const response = await fetch(url, config);
                clearTimeout(timeoutId);
                
                // Handle different response types
                if (response.ok) {
                    return await this.handleResponse(response);
                } else {
                    throw await this.handleError(response);
                }
                
            } catch (error) {
                lastError = error;
                
                // Don't retry on authentication errors or client errors
                if (error.status === 401 || error.status === 403 || 
                    (error.status >= 400 && error.status < 500)) {
                    break;
                }
                
                // Don't retry on last attempt
                if (attempt === this.retryAttempts) {
                    break;
                }
                
                // Wait before retry
                await this.delay(this.retryDelay * (attempt + 1));
            }
        }
        
        throw lastError;
    }

    /**
     * Handle successful response
     */
    async handleResponse(response) {
        const contentType = response.headers.get('content-type');
        
        if (contentType && contentType.includes('application/json')) {
            return await response.json();
        } else if (contentType && contentType.includes('text/')) {
            return await response.text();
        } else {
            return await response.blob();
        }
    }

    /**
     * Handle error response
     */
    async handleError(response) {
        let errorData;
        
        try {
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                errorData = await response.json();
            } else {
                errorData = { message: await response.text() };
            }
        } catch (e) {
            errorData = { message: 'Unknown error occurred' };
        }

        const error = new Error(errorData.message || `HTTP ${response.status}`);
        error.status = response.status;
        error.data = errorData;

        // Handle authentication errors - but don't automatically sign out
        if (response.status === 401) {
            console.warn('HTTP 401 error detected:', errorData);
            // Let the calling code handle the 401 error appropriately
            // Don't automatically trigger sign out for every 401
        }

        return error;
    }

    /**
     * Delay utility for retry logic
     */
    delay(ms) {
        return new Promise(resolve => setTimeout(resolve, ms));
    }

    // HTTP Methods
    async get(url, params = {}) {
        const queryString = buildQueryString(params);
        const fullUrl = queryString ? `${url}?${queryString}` : url;
        return this.request(fullUrl);
    }

    async post(url, data = null) {
        return this.request(url, {
            method: 'POST',
            body: data
        });
    }

    async put(url, data = null) {
        return this.request(url, {
            method: 'PUT',
            body: data
        });
    }

    async delete(url) {
        return this.request(url, {
            method: 'DELETE'
        });
    }

    async patch(url, data = null) {
        return this.request(url, {
            method: 'PATCH',
            body: data
        });
    }

    /**
     * Upload file with progress tracking
     */
    async uploadFile(url, formData, onProgress = null) {
        return new Promise((resolve, reject) => {
            const xhr = new XMLHttpRequest();
            
            // Add authentication token
            const token = authManager.getToken();
            if (token) {
                xhr.setRequestHeader('Authorization', `Bearer ${token}`);
            }

            // Track upload progress
            if (onProgress) {
                xhr.upload.addEventListener('progress', (e) => {
                    if (e.lengthComputable) {
                        const percentComplete = (e.loaded / e.total) * 100;
                        onProgress(percentComplete);
                    }
                });
            }

            xhr.addEventListener('load', () => {
                if (xhr.status >= 200 && xhr.status < 300) {
                    try {
                        const response = JSON.parse(xhr.responseText);
                        resolve(response);
                    } catch (e) {
                        resolve(xhr.responseText);
                    }
                } else {
                    try {
                        const error = JSON.parse(xhr.responseText);
                        reject(new Error(error.message || `HTTP ${xhr.status}`));
                    } catch (e) {
                        reject(new Error(`HTTP ${xhr.status}`));
                    }
                }
            });

            xhr.addEventListener('error', () => {
                reject(new Error('Network error'));
            });

            xhr.addEventListener('timeout', () => {
                reject(new Error('Request timeout'));
            });

            xhr.timeout = this.timeout;
            xhr.open('POST', url);
            xhr.send(formData);
        });
    }

    /**
     * Download file
     */
    async downloadFile(url, filename = null) {
        try {
            const response = await this.request(url);
            
            if (response instanceof Blob) {
                const blob = response;
                const downloadUrl = window.URL.createObjectURL(blob);
                const link = document.createElement('a');
                link.href = downloadUrl;
                link.download = filename || 'download';
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
                window.URL.revokeObjectURL(downloadUrl);
                return true;
            }
            
            return false;
        } catch (error) {
            console.error('Download failed:', error);
            throw error;
        }
    }
}

// Create global instance
const httpClient = new HttpClient();
