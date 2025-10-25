/**
 * Authentication Manager
 * Handles user authentication, token management, and session control
 */
class AuthManager {
    constructor() {
        this.TOKEN_KEY = 'admin_token';
        this.USER_KEY = 'admin_user';
        this.REFRESH_TOKEN_KEY = 'admin_refresh_token';
        this.tokenRefreshTimer = null;
    }

    /**
     * Sign in user
     */
    async signIn(credentials) {
        try {
            const response = await httpClient.post(
                buildUrl(API_CONFIG.AUTH.SIGNIN), 
                credentials
            );

            if (response.success && response.data) {
                console.log('AuthManager: Login successful, storing token and user data');
                console.log('AuthManager: Full response.data:', response.data);
                console.log('AuthManager: Token:', response.data.token ? 'Present' : 'Missing');
                console.log('AuthManager: User data:', response.data.user);
                console.log('AuthManager: User data type:', typeof response.data.user);
                console.log('AuthManager: User data is null?', response.data.user === null);
                console.log('AuthManager: User data is undefined?', response.data.user === undefined);
                
                this.setToken(response.data.token);
                
                // Handle missing user data from server
                let userData = response.data.user;
                if (!userData) {
                    console.warn('AuthManager: Server did not return user data, creating basic user object');
                    userData = {
                        id: 'unknown',
                        username: credentials.usernameOrEmail || 'user',
                        email: credentials.usernameOrEmail || '',
                        role: 'USER',
                        isActive: true
                    };
                    console.log('AuthManager: Created user data:', userData);
                }
                
                console.log('AuthManager: About to call setUser with:', userData);
                this.setUser(userData);
                console.log('AuthManager: setUser completed');
                
                if (response.data.refreshToken) {
                    this.setRefreshToken(response.data.refreshToken);
                }

                // Verify storage worked
                console.log('AuthManager: After storage - Token exists:', !!this.getToken());
                console.log('AuthManager: After storage - User exists:', !!this.getUser());
                console.log('AuthManager: After storage - Actual user data:', this.getUser());
                console.log('AuthManager: After storage - isAuthenticated():', this.isAuthenticated());

                // Start token refresh timer
                this.startTokenRefresh();

                return response.data;
            } else {
                throw new Error(response.message || 'Login failed');
            }
        } catch (error) {
            console.error('Sign in error:', error);
            throw error;
        }
    }

    /**
     * Sign out user
     */
    signOut() {
        this.clearToken();
        this.clearUser();
        this.clearRefreshToken();
        this.stopTokenRefresh();
        
        // Redirect to login page
        window.location.href = '/api/v1/admin/login.html';
    }

    /**
     * Get current user info
     */
    async getCurrentUser() {
        try {
            const response = await httpClient.get(buildUrl(API_CONFIG.AUTH.ME));
            
            if (response.success && response.data) {
                this.setUser(response.data);
                return response.data;
            } else {
                throw new Error('Failed to get user info');
            }
        } catch (error) {
            console.error('Get current user error:', error);
            this.handleAuthError();
            throw error;
        }
    }

    /**
     * Check if user is authenticated
     */
    isAuthenticated() {
        const token = this.getToken();
        const user = this.getUser();
        return !!(token && user);
    }

    /**
     * Check if user has specific role
     */
    hasRole(role) {
        const user = this.getUser();
        return user && user.role === role;
    }

    /**
     * Check if user is admin
     */
    isAdmin() {
        return this.hasRole('ADMIN');
    }

    /**
     * Token management
     */
    getToken() {
    const local = localStorage.getItem(this.TOKEN_KEY);
    const session = sessionStorage.getItem(this.TOKEN_KEY);
    // prefer session storage token if present (login without remember)
    const token = session || local;
    // guard against literal strings like 'undefined' or 'null'
    if (!token || token === 'undefined' || token === 'null') return null;
    return token;
    }

    setToken(token, remember = false) {
        if (remember) {
            localStorage.setItem(this.TOKEN_KEY, token);
            sessionStorage.removeItem(this.TOKEN_KEY);
        } else {
            sessionStorage.setItem(this.TOKEN_KEY, token);
            localStorage.removeItem(this.TOKEN_KEY);
        }
    }

    clearToken() {
        localStorage.removeItem(this.TOKEN_KEY);
        sessionStorage.removeItem(this.TOKEN_KEY);
    }

    /**
     * User management
     */
    getUser() {
        const local = localStorage.getItem(this.USER_KEY);
        const session = sessionStorage.getItem(this.USER_KEY);
        const userStr = session || local;

        if (!userStr || userStr === 'undefined' || userStr === 'null') return null;

        try {
            return JSON.parse(userStr);
        } catch (err) {
            console.error('Failed to parse stored user JSON:', err, userStr);
            // clear invalid storage to avoid repeated errors
            localStorage.removeItem(this.USER_KEY);
            sessionStorage.removeItem(this.USER_KEY);
            return null;
        }
    }

    setUser(user, remember = false) {
        console.log('setUser called with:', user);
        console.log('setUser - user type:', typeof user);
        console.log('setUser - user is null?', user === null);
        console.log('setUser - user is undefined?', user === undefined);
        console.log('setUser - remember flag:', remember);
        
        // prevent storing undefined/null
        if (!user) {
            console.log('setUser - user is falsy, calling clearUser');
            this.clearUser();
            return;
        }

        console.log('setUser - proceeding to store user data');
        const userStr = JSON.stringify(user);
        console.log('setUser - serialized user:', userStr);
        
        if (remember) {
            localStorage.setItem(this.USER_KEY, userStr);
            sessionStorage.removeItem(this.USER_KEY);
            console.log('setUser - stored in localStorage');
        } else {
            sessionStorage.setItem(this.USER_KEY, userStr);
            localStorage.removeItem(this.USER_KEY);
            console.log('setUser - stored in sessionStorage');
        }
        
        // Verify storage immediately
        const stored = remember ? localStorage.getItem(this.USER_KEY) : sessionStorage.getItem(this.USER_KEY);
        console.log('setUser - verification - stored value:', stored);
    }

    clearUser() {
        localStorage.removeItem(this.USER_KEY);
        sessionStorage.removeItem(this.USER_KEY);
    }

    /**
     * Refresh token management
     */
    getRefreshToken() {
        return localStorage.getItem(this.REFRESH_TOKEN_KEY);
    }

    setRefreshToken(token) {
        localStorage.setItem(this.REFRESH_TOKEN_KEY, token);
    }

    clearRefreshToken() {
        localStorage.removeItem(this.REFRESH_TOKEN_KEY);
    }

    /**
     * Token refresh functionality
     */
    async refreshToken() {
        try {
            const refreshToken = this.getRefreshToken();
            if (!refreshToken) {
                throw new Error('No refresh token available');
            }

            const response = await httpClient.post(buildUrl(API_CONFIG.AUTH.REFRESH), {
                refreshToken: refreshToken
            });

            if (response.success && response.data) {
                this.setToken(response.data.token);
                if (response.data.refreshToken) {
                    this.setRefreshToken(response.data.refreshToken);
                }
                return response.data.token;
            } else {
                throw new Error('Token refresh failed');
            }
        } catch (error) {
            console.error('Token refresh error:', error);
            this.handleAuthError();
            throw error;
        }
    }

    /**
     * Start automatic token refresh
     */
    startTokenRefresh() {
        // Refresh token every 50 minutes (assuming 1 hour expiry)
        this.tokenRefreshTimer = setInterval(() => {
            this.refreshToken().catch(() => {
                // If refresh fails, sign out user
                this.signOut();
            });
        }, 50 * 60 * 1000);
    }

    /**
     * Stop automatic token refresh
     */
    stopTokenRefresh() {
        if (this.tokenRefreshTimer) {
            clearInterval(this.tokenRefreshTimer);
            this.tokenRefreshTimer = null;
        }
    }

    /**
     * Handle authentication errors
     */
    handleAuthError() {
        console.warn('Authentication error detected, but not signing out automatically');
        // Don't automatically sign out - let the calling code decide
        // This prevents dashboard API failures from causing logout
    }

    /**
     * Initialize authentication on page load
     */
    async initialize() {
        console.log('AuthManager: Starting initialization...');
        const token = this.getToken();
        const user = this.getUser();
        console.log('AuthManager: Token exists:', !!token);
        console.log('AuthManager: User exists:', !!user);
        console.log('AuthManager: isAuthenticated():', this.isAuthenticated());
        
        if (this.isAuthenticated()) {
            console.log('AuthManager: User appears authenticated, verifying token...');
            try {
                // Verify token is still valid
                await this.getCurrentUser();
                console.log('AuthManager: Token verification successful');
                this.startTokenRefresh();
                return true;
            } catch (error) {
                console.warn('AuthManager: Token verification failed:', error);
                // Don't immediately sign out - the token might still be valid
                // Just clear the stored user data and try to continue
                if (error.status === 401 || error.status === 403) {
                    // Only sign out for clear authentication failures
                    console.log('AuthManager: Clear auth failure, clearing tokens');
                    this.clearToken();
                    this.clearUser();
                    this.clearRefreshToken();
                    return false;
                } else {
                    // For network errors or other issues, assume token is still valid
                    console.log('AuthManager: Assuming token is still valid due to network/server error');
                    this.startTokenRefresh();
                    return true;
                }
            }
        }
        console.log('AuthManager: User not authenticated');
        return false;
    }

    /**
     * Redirect to login if not authenticated
     */
    requireAuth() {
        if (!this.isAuthenticated()) {
            window.location.href = '/api/v1/admin/login.html';
            return false;
        }
        return true;
    }

    /**
     * Redirect to dashboard if already authenticated
     */
    redirectIfAuthenticated() {
        if (this.isAuthenticated()) {
            window.location.href = '/api/v1/admin/index.html';
            return true;
        }
        return false;
    }

    /**
     * Get authorization header
     */
    getAuthHeader() {
        const token = this.getToken();
        return token ? { 'Authorization': `Bearer ${token}` } : {};
    }
}

// Create global instance
const authManager = new AuthManager();
