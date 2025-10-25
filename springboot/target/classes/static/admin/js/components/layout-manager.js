/**
 * Layout Manager
 * Manages the admin layout components (sidebar, header, breadcrumbs)
 */
class LayoutManager {
    constructor() {
        this.currentPage = '';
        this.sidebarCollapsed = false;
        this.breadcrumbs = [];
    }

    /**
     * Initialize layout
     */
    async initialize() {
        await this.loadSidebar();
        await this.loadHeader();
        this.initializeBreadcrumbs();
        this.setupEventListeners();
    }

    /**
     * Load sidebar component
     */
    async loadSidebar() {
        const sidebar = document.getElementById('sidebar');
        if (!sidebar) return;

        const user = authManager.getUser();
        const isAdmin = authManager.isAdmin();

        sidebar.innerHTML = `
            <div class="sidebar-header">
                <div class="sidebar-brand">
                    <i class="fas fa-shield-alt"></i>
                    <span class="brand-text">Admin Panel</span>
                </div>
                <button class="sidebar-toggle" id="sidebar-toggle">
                    <i class="fas fa-bars"></i>
                </button>
            </div>
            
            <div class="sidebar-content">
                <nav class="sidebar-nav">
                    <ul class="nav-list">
                        <li class="nav-item">
                            <a href="#dashboard" class="nav-link" data-page="dashboard">
                                <i class="fas fa-tachometer-alt"></i>
                                <span class="nav-text">Dashboard</span>
                            </a>
                        </li>
                        
                        ${isAdmin ? `
                        <li class="nav-item">
                            <a href="#users" class="nav-link" data-page="users">
                                <i class="fas fa-users"></i>
                                <span class="nav-text">User Management</span>
                            </a>
                        </li>
                        ` : ''}
                        
                        <li class="nav-item">
                            <a href="#certificates" class="nav-link" data-page="certificates">
                                <i class="fas fa-certificate"></i>
                                <span class="nav-text">Certificates</span>
                            </a>
                        </li>
                        
                        <li class="nav-item">
                            <a href="#workflow" class="nav-link" data-page="workflow">
                                <i class="fas fa-cogs"></i>
                                <span class="nav-text">Workflow</span>
                            </a>
                        </li>
                        
                        <li class="nav-item">
                            <a href="#ttn" class="nav-link" data-page="ttn">
                                <i class="fas fa-file-invoice"></i>
                                <span class="nav-text">TTN Operations</span>
                            </a>
                        </li>
                        
                        ${isAdmin ? `
                        <li class="nav-item">
                            <a href="#logs" class="nav-link" data-page="logs">
                                <i class="fas fa-list-alt"></i>
                                <span class="nav-text">System Logs</span>
                            </a>
                        </li>
                        
                        <li class="nav-item">
                            <a href="#health" class="nav-link" data-page="health">
                                <i class="fas fa-heartbeat"></i>
                                <span class="nav-text">System Health</span>
                            </a>
                        </li>
                        ` : ''}
                    </ul>
                </nav>
                
                <div class="sidebar-footer">
                    <div class="user-info">
                        <div class="user-avatar">
                            <i class="fas fa-user"></i>
                        </div>
                        <div class="user-details">
                            <div class="user-name">${user.firstName || user.username}</div>
                            <div class="user-role">${user.role}</div>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    /**
     * Load header component
     */
    async loadHeader() {
        const header = document.getElementById('header');
        if (!header) return;

        const user = authManager.getUser();

        header.innerHTML = `
            <div class="header-left">
                <button class="mobile-menu-toggle" id="mobile-menu-toggle">
                    <i class="fas fa-bars"></i>
                </button>
                <h1 class="page-title" id="page-title">Dashboard</h1>
            </div>
            
            <div class="header-right">
                <div class="header-actions">
                    <button class="header-btn refresh-btn" id="refresh-btn" title="Refresh">
                        <i class="fas fa-sync-alt"></i>
                    </button>
                    
                    <div class="dropdown">
                        <button class="header-btn notifications-btn" id="notifications-btn" 
                                data-bs-toggle="dropdown" title="Notifications">
                            <i class="fas fa-bell"></i>
                            <span class="notification-badge">3</span>
                        </button>
                        <div class="dropdown-menu dropdown-menu-end notifications-dropdown">
                            <div class="dropdown-header">
                                <h6>Notifications</h6>
                                <span class="badge bg-primary">3</span>
                            </div>
                            <div class="notifications-list">
                                <div class="notification-item">
                                    <i class="fas fa-exclamation-triangle text-warning"></i>
                                    <div class="notification-content">
                                        <div class="notification-title">Certificate Expiring</div>
                                        <div class="notification-text">cert1.p12 expires in 30 days</div>
                                        <div class="notification-time">2 hours ago</div>
                                    </div>
                                </div>
                                <div class="notification-item">
                                    <i class="fas fa-info-circle text-info"></i>
                                    <div class="notification-content">
                                        <div class="notification-title">System Update</div>
                                        <div class="notification-text">New version available</div>
                                        <div class="notification-time">1 day ago</div>
                                    </div>
                                </div>
                            </div>
                            <div class="dropdown-footer">
                                <a href="#notifications" class="btn btn-sm btn-outline-primary">View All</a>
                            </div>
                        </div>
                    </div>
                    
                    <div class="dropdown">
                        <button class="header-btn user-menu-btn" id="user-menu-btn" 
                                data-bs-toggle="dropdown" title="User Menu">
                            <i class="fas fa-user-circle"></i>
                            <span class="user-name">${user.firstName || user.username}</span>
                            <i class="fas fa-chevron-down"></i>
                        </button>
                        <div class="dropdown-menu dropdown-menu-end user-dropdown">
                            <div class="dropdown-header">
                                <div class="user-info">
                                    <div class="user-name">${user.firstName} ${user.lastName || ''}</div>
                                    <div class="user-email">${user.email}</div>
                                    <div class="user-role-badge">
                                        <span class="badge bg-${user.role === 'ADMIN' ? 'danger' : 'primary'}">${user.role}</span>
                                    </div>
                                </div>
                            </div>
                            <div class="dropdown-divider"></div>
                            <a class="dropdown-item" href="#profile">
                                <i class="fas fa-user"></i> Profile
                            </a>
                            <a class="dropdown-item" href="#settings">
                                <i class="fas fa-cog"></i> Settings
                            </a>
                            <div class="dropdown-divider"></div>
                            <a class="dropdown-item text-danger" href="#" id="logout-btn">
                                <i class="fas fa-sign-out-alt"></i> Sign Out
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    /**
     * Initialize breadcrumbs
     */
    initializeBreadcrumbs() {
        const breadcrumbsEl = document.getElementById('breadcrumbs');
        if (!breadcrumbsEl) return;

        this.updateBreadcrumbs([
            { text: 'Home', href: '#dashboard' },
            { text: 'Dashboard', active: true }
        ]);
    }

    /**
     * Update breadcrumbs
     */
    updateBreadcrumbs(breadcrumbs) {
        const breadcrumbsEl = document.getElementById('breadcrumbs');
        if (!breadcrumbsEl) return;

        this.breadcrumbs = breadcrumbs;

        const breadcrumbsHtml = breadcrumbs.map((item, index) => {
            if (item.active) {
                return `<li class="breadcrumb-item active">${item.text}</li>`;
            } else {
                return `<li class="breadcrumb-item"><a href="${item.href}">${item.text}</a></li>`;
            }
        }).join('');

        breadcrumbsEl.innerHTML = `
            <ol class="breadcrumb">
                ${breadcrumbsHtml}
            </ol>
        `;
    }

    /**
     * Setup event listeners
     */
    setupEventListeners() {
        // Sidebar toggle
        const sidebarToggle = document.getElementById('sidebar-toggle');
        if (sidebarToggle) {
            sidebarToggle.addEventListener('click', () => {
                this.toggleSidebar();
            });
        }

        // Mobile menu toggle
        const mobileMenuToggle = document.getElementById('mobile-menu-toggle');
        if (mobileMenuToggle) {
            mobileMenuToggle.addEventListener('click', () => {
                this.toggleMobileSidebar();
            });
        }

        // Navigation links
        const navLinks = document.querySelectorAll('.nav-link[data-page]');
        navLinks.forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                const page = link.getAttribute('data-page');
                this.navigateToPage(page);
            });
        });

        // Logout button
        const logoutBtn = document.getElementById('logout-btn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', (e) => {
                e.preventDefault();
                this.handleLogout();
            });
        }

        // Refresh button
        const refreshBtn = document.getElementById('refresh-btn');
        if (refreshBtn) {
            refreshBtn.addEventListener('click', () => {
                this.refreshCurrentPage();
            });
        }

        // Handle window resize
        window.addEventListener('resize', () => {
            this.handleResize();
        });

        // Handle hash changes
        window.addEventListener('hashchange', () => {
            this.handleHashChange();
        });
    }

    /**
     * Toggle sidebar
     */
    toggleSidebar() {
        const layout = document.getElementById('admin-layout');
        this.sidebarCollapsed = !this.sidebarCollapsed;
        
        if (this.sidebarCollapsed) {
            layout.classList.add('sidebar-collapsed');
        } else {
            layout.classList.remove('sidebar-collapsed');
        }

        // Save preference
        localStorage.setItem('sidebar-collapsed', this.sidebarCollapsed);
    }

    /**
     * Toggle mobile sidebar
     */
    toggleMobileSidebar() {
        const layout = document.getElementById('admin-layout');
        layout.classList.toggle('mobile-sidebar-open');
    }

    /**
     * Navigate to page
     */
    async navigateToPage(page) {
        // Update active nav item
        document.querySelectorAll('.nav-link').forEach(link => {
            link.classList.remove('active');
        });
        
        const activeLink = document.querySelector(`[data-page="${page}"]`);
        if (activeLink) {
            activeLink.classList.add('active');
        }

        // Update page title
        const pageTitle = document.getElementById('page-title');
        if (pageTitle) {
            pageTitle.textContent = this.getPageTitle(page);
        }

        // Update breadcrumbs
        this.updatePageBreadcrumbs(page);

        // Load page content
        await this.loadPageContent(page);

        // Update current page
        this.currentPage = page;

        // Update URL hash
        window.location.hash = page;

        // Close mobile sidebar
        const layout = document.getElementById('admin-layout');
        layout.classList.remove('mobile-sidebar-open');
    }

    /**
     * Get page title
     */
    getPageTitle(page) {
        const titles = {
            dashboard: 'Dashboard',
            users: 'User Management',
            certificates: 'Certificate Management',
            workflow: 'Workflow Processing',
            ttn: 'TTN Operations',
            logs: 'System Logs',
            health: 'System Health'
        };
        return titles[page] || 'Dashboard';
    }

    /**
     * Update page breadcrumbs
     */
    updatePageBreadcrumbs(page) {
        const breadcrumbsMap = {
            dashboard: [
                { text: 'Home', href: '#dashboard' },
                { text: 'Dashboard', active: true }
            ],
            users: [
                { text: 'Home', href: '#dashboard' },
                { text: 'User Management', active: true }
            ],
            certificates: [
                { text: 'Home', href: '#dashboard' },
                { text: 'Certificate Management', active: true }
            ],
            workflow: [
                { text: 'Home', href: '#dashboard' },
                { text: 'Workflow Processing', active: true }
            ],
            ttn: [
                { text: 'Home', href: '#dashboard' },
                { text: 'TTN Operations', active: true }
            ],
            logs: [
                { text: 'Home', href: '#dashboard' },
                { text: 'System Logs', active: true }
            ],
            health: [
                { text: 'Home', href: '#dashboard' },
                { text: 'System Health', active: true }
            ]
        };

        this.updateBreadcrumbs(breadcrumbsMap[page] || breadcrumbsMap.dashboard);
    }

    /**
     * Load page content
     */
    async loadPageContent(page) {
        const pageContent = document.getElementById('page-content');
        if (!pageContent) return;

        uiUtils.showLoading();

        try {
            // Load page-specific module
            switch (page) {
                case 'dashboard':
                    if (typeof DashboardModule !== 'undefined') {
                        console.log('Loading dashboard module...');
                        await DashboardModule.initialize();
                        console.log('Dashboard module loaded successfully');
                    } else {
                        console.error('DashboardModule is not defined');
                        throw new Error('Dashboard module not available');
                    }
                    break;
                case 'users':
                    if (typeof UserManagementModule !== 'undefined') {
                        await UserManagementModule.initialize();
                    }
                    break;
                case 'certificates':
                    if (typeof CertificateModule !== 'undefined') {
                        await CertificateModule.initialize();
                    }
                    break;
                case 'workflow':
                    if (typeof WorkflowModule !== 'undefined') {
                        await WorkflowModule.initialize();
                    }
                    break;
                case 'ttn':
                    if (typeof TtnModule !== 'undefined') {
                        await TtnModule.initialize();
                    }
                    break;
                case 'logs':
                    if (typeof LogsModule !== 'undefined') {
                        await LogsModule.initialize();
                    }
                    break;
                case 'health':
                    if (typeof HealthModule !== 'undefined') {
                        await HealthModule.initialize();
                    }
                    break;
                default:
                    pageContent.innerHTML = '<div class="alert alert-warning">Page not found</div>';
            }
        } catch (error) {
            console.error('Error loading page:', error);
            pageContent.innerHTML = '<div class="alert alert-danger">Error loading page content</div>';
        } finally {
            uiUtils.hideLoading();
        }
    }

    /**
     * Handle logout
     */
    handleLogout() {
        uiUtils.showConfirmDialog(
            'Sign Out',
            'Are you sure you want to sign out?',
            () => {
                authManager.signOut();
            },
            { confirmText: 'Sign Out', type: 'danger' }
        );
    }

    /**
     * Refresh current page
     */
    refreshCurrentPage() {
        if (this.currentPage) {
            this.loadPageContent(this.currentPage);
        }
    }

    /**
     * Handle window resize
     */
    handleResize() {
        const layout = document.getElementById('admin-layout');
        
        if (window.innerWidth < 768) {
            layout.classList.add('mobile-view');
        } else {
            layout.classList.remove('mobile-view', 'mobile-sidebar-open');
        }
    }

    /**
     * Handle hash change
     */
    handleHashChange() {
        const hash = window.location.hash.substring(1);
        if (hash && hash !== this.currentPage) {
            this.navigateToPage(hash);
        }
    }

    /**
     * Initialize from URL hash
     */
    initializeFromHash() {
        const hash = window.location.hash.substring(1);
        const page = hash || 'dashboard';
        this.navigateToPage(page);
    }
}

// Create global instance
const layoutManager = new LayoutManager();
