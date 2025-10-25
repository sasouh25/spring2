/**
 * Dashboard Module
 * Handles the main dashboard functionality with stats cards, activity feed, and charts
 */
const DashboardModule = {
    // Module state
    refreshInterval: null,
    activityRefreshInterval: null,
    
    /**
     * Initialize dashboard module
     */
    async initialize() {
        try {
            console.log('Dashboard: Starting initialization...');
            await this.render();
            console.log('Dashboard: Render completed');
            await this.loadData();
            console.log('Dashboard: Data loading completed');
            this.setupEventListeners();
            console.log('Dashboard: Event listeners setup completed');
            this.startAutoRefresh();
            console.log('Dashboard: Auto-refresh started');
            console.log('Dashboard: Initialization completed successfully');
        } catch (error) {
            console.error('Dashboard initialization failed:', error);
            throw error;
        }
    },

    /**
     * Render dashboard HTML structure
     */
    async render() {
        const pageContent = document.getElementById('page-content');
        pageContent.innerHTML = `
            <div class="dashboard-container">
                <!-- Stats Cards Row -->
                <div class="row mb-4">
                    <div class="col-xl-3 col-md-6 mb-4">
                        <div class="stats-card stats-card-primary">
                            <div class="stats-card-body">
                                <div class="stats-icon">
                                    <i class="fas fa-users"></i>
                                </div>
                                <div class="stats-content">
                                    <div class="stats-value" id="total-users">-</div>
                                    <div class="stats-label">Total Users</div>
                                </div>
                            </div>
                        </div>
                    </div>
                    
                    <div class="col-xl-3 col-md-6 mb-4">
                        <div class="stats-card stats-card-success">
                            <div class="stats-card-body">
                                <div class="stats-icon">
                                    <i class="fas fa-play-circle"></i>
                                </div>
                                <div class="stats-content">
                                    <div class="stats-value" id="active-sessions">-</div>
                                    <div class="stats-label">Active Sessions</div>
                                </div>
                            </div>
                        </div>
                    </div>
                    
                    <div class="col-xl-3 col-md-6 mb-4">
                        <div class="stats-card stats-card-info">
                            <div class="stats-card-body">
                                <div class="stats-icon">
                                    <i class="fas fa-cogs"></i>
                                </div>
                                <div class="stats-content">
                                    <div class="stats-value" id="total-operations">-</div>
                                    <div class="stats-label">Total Operations</div>
                                </div>
                            </div>
                        </div>
                    </div>
                    
                    <div class="col-xl-3 col-md-6 mb-4">
                        <div class="stats-card stats-card-warning">
                            <div class="stats-card-body">
                                <div class="stats-icon">
                                    <i class="fas fa-chart-line"></i>
                                </div>
                                <div class="stats-content">
                                    <div class="stats-value" id="success-rate">-</div>
                                    <div class="stats-label">Success Rate</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Main Content Row -->
                <div class="row">
                    <!-- Left Column - Statistics -->
                    <div class="col-xl-8 col-lg-7">
                        <!-- User Statistics -->
                        <div class="card mb-4">
                            <div class="card-header">
                                <h5 class="card-title mb-0">
                                    <i class="fas fa-users me-2"></i>User Statistics
                                </h5>
                            </div>
                            <div class="card-body">
                                <div class="row" id="user-stats">
                                    <div class="col-md-3 col-sm-6 mb-3">
                                        <div class="stat-item">
                                            <div class="stat-value text-primary" id="user-total">-</div>
                                            <div class="stat-label">Total Users</div>
                                        </div>
                                    </div>
                                    <div class="col-md-3 col-sm-6 mb-3">
                                        <div class="stat-item">
                                            <div class="stat-value text-success" id="user-active">-</div>
                                            <div class="stat-label">Active</div>
                                        </div>
                                    </div>
                                    <div class="col-md-3 col-sm-6 mb-3">
                                        <div class="stat-item">
                                            <div class="stat-value text-info" id="user-verified">-</div>
                                            <div class="stat-label">Verified</div>
                                        </div>
                                    </div>
                                    <div class="col-md-3 col-sm-6 mb-3">
                                        <div class="stat-item">
                                            <div class="stat-value text-muted" id="user-inactive">-</div>
                                            <div class="stat-label">Inactive</div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Operation Statistics -->
                        <div class="card mb-4">
                            <div class="card-header">
                                <h5 class="card-title mb-0">
                                    <i class="fas fa-chart-bar me-2"></i>Operation Statistics
                                </h5>
                            </div>
                            <div class="card-body">
                                <div class="row" id="operation-stats">
                                    <!-- TTN Operations -->
                                    <div class="col-md-6 mb-4">
                                        <h6 class="text-muted mb-3">TTN Operations</h6>
                                        <div class="row">
                                            <div class="col-6">
                                                <div class="stat-item">
                                                    <div class="stat-value text-primary" id="ttn-save">-</div>
                                                    <div class="stat-label">Save</div>
                                                </div>
                                            </div>
                                            <div class="col-6">
                                                <div class="stat-item">
                                                    <div class="stat-value text-info" id="ttn-consult">-</div>
                                                    <div class="stat-label">Consult</div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                    
                                    <!-- ANCE SEAL Operations -->
                                    <div class="col-md-6 mb-4">
                                        <h6 class="text-muted mb-3">ANCE SEAL Operations</h6>
                                        <div class="row">
                                            <div class="col-4">
                                                <div class="stat-item">
                                                    <div class="stat-value text-success" id="ance-sign">-</div>
                                                    <div class="stat-label">Sign</div>
                                                </div>
                                            </div>
                                            <div class="col-4">
                                                <div class="stat-item">
                                                    <div class="stat-value text-warning" id="ance-validate">-</div>
                                                    <div class="stat-label">Validate</div>
                                                </div>
                                            </div>
                                            <div class="col-4">
                                                <div class="stat-item">
                                                    <div class="stat-value text-danger" id="ance-batch">-</div>
                                                    <div class="stat-label">Batch</div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                                
                                <!-- Overall Stats -->
                                <div class="row mt-3 pt-3 border-top">
                                    <div class="col-md-4">
                                        <div class="stat-item">
                                            <div class="stat-value text-success" id="operations-success">-</div>
                                            <div class="stat-label">Successful</div>
                                        </div>
                                    </div>
                                    <div class="col-md-4">
                                        <div class="stat-item">
                                            <div class="stat-value text-danger" id="operations-failed">-</div>
                                            <div class="stat-label">Failed</div>
                                        </div>
                                    </div>
                                    <div class="col-md-4">
                                        <div class="stat-item">
                                            <div class="stat-value text-primary" id="operations-rate">-</div>
                                            <div class="stat-label">Success Rate</div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Workflow Statistics -->
                        <div class="card mb-4">
                            <div class="card-header">
                                <h5 class="card-title mb-0">
                                    <i class="fas fa-project-diagram me-2"></i>Workflow Statistics
                                </h5>
                            </div>
                            <div class="card-body">
                                <div class="row" id="workflow-stats">
                                    <div class="col-md-3 col-sm-6 mb-3">
                                        <div class="stat-item">
                                            <div class="stat-value text-success" id="workflow-completed">-</div>
                                            <div class="stat-label">Completed</div>
                                        </div>
                                    </div>
                                    <div class="col-md-3 col-sm-6 mb-3">
                                        <div class="stat-item">
                                            <div class="stat-value text-danger" id="workflow-failed">-</div>
                                            <div class="stat-label">Failed</div>
                                        </div>
                                    </div>
                                    <div class="col-md-3 col-sm-6 mb-3">
                                        <div class="stat-item">
                                            <div class="stat-value text-warning" id="workflow-processing">-</div>
                                            <div class="stat-label">Processing</div>
                                        </div>
                                    </div>
                                    <div class="col-md-3 col-sm-6 mb-3">
                                        <div class="stat-item">
                                            <div class="stat-value text-info" id="workflow-total">-</div>
                                            <div class="stat-label">Total</div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Right Column - Activity Feed -->
                    <div class="col-xl-4 col-lg-5">
                        <div class="card">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <h5 class="card-title mb-0">
                                    <i class="fas fa-clock me-2"></i>Recent Activity
                                </h5>
                                <button class="btn btn-sm btn-outline-primary" id="refresh-activity">
                                    <i class="fas fa-sync-alt"></i>
                                </button>
                            </div>
                            <div class="card-body p-0">
                                <div class="activity-feed" id="activity-feed">
                                    <div class="activity-loading text-center py-4">
                                        <div class="spinner-border spinner-border-sm" role="status">
                                            <span class="visually-hidden">Loading...</span>
                                        </div>
                                        <div class="mt-2">Loading activity...</div>
                                    </div>
                                </div>
                            </div>
                            <div class="card-footer">
                                <a href="#logs" class="btn btn-sm btn-primary w-100">
                                    View All Logs <i class="fas fa-arrow-right ms-1"></i>
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        `;
    },

    /**
     * Load dashboard data
     */
    async loadData() {
        console.log('Dashboard: Loading all data...');
        
        // Load each data section independently - don't fail if one fails
        try {
            await this.loadOverviewData();
        } catch (error) {
            console.error('Failed to load overview data:', error);
        }
        
        try {
            await this.loadStatisticsData();
        } catch (error) {
            console.error('Failed to load statistics data:', error);
        }
        
        try {
            await this.loadActivityData();
        } catch (error) {
            console.error('Failed to load activity data:', error);
        }
        
        console.log('Dashboard: Data loading completed');
    },

    /**
     * Load overview data for stats cards
     */
    async loadOverviewData() {
        try {
            console.log('Dashboard: Loading overview data...');
            const response = await httpClient.get(buildUrl(API_CONFIG.DASHBOARD.OVERVIEW));
            
            if (response.success && response.data) {
                const data = response.data;
                console.log('Dashboard: Overview data received:', data);
                
                // Update stats cards
                document.getElementById('total-users').textContent = 
                    uiUtils.formatNumber(data.users?.total || 0);
                document.getElementById('active-sessions').textContent = 
                    uiUtils.formatNumber(data.sessions?.processing || 0);
                document.getElementById('total-operations').textContent = 
                    uiUtils.formatNumber(data.operations?.total || 0);
                document.getElementById('success-rate').textContent = 
                    data.operations?.successRate || '0%';
            } else {
                console.warn('Dashboard: Invalid overview response:', response);
                // Set default values
                document.getElementById('total-users').textContent = '0';
                document.getElementById('active-sessions').textContent = '0';
                document.getElementById('total-operations').textContent = '0';
                document.getElementById('success-rate').textContent = '0%';
            }
        } catch (error) {
            console.error('Error loading overview data:', error);
            // Set default values on error
            document.getElementById('total-users').textContent = '0';
            document.getElementById('active-sessions').textContent = '0';
            document.getElementById('total-operations').textContent = '0';
            document.getElementById('success-rate').textContent = '0%';
        }
    },

    /**
     * Load detailed statistics
     */
    async loadStatisticsData() {
        try {
            console.log('Dashboard: Loading statistics data...');
            const response = await httpClient.get(buildUrl(API_CONFIG.DASHBOARD.STATISTICS));
            
            if (response.success && response.data) {
                console.log('Dashboard: Statistics data received:', response.data);
                const data = response.data;
                
                // Update user statistics
                if (data.userStatistics) {
                    const userStats = data.userStatistics;
                    document.getElementById('user-total').textContent = 
                        uiUtils.formatNumber(userStats.totalUsers || 0);
                    document.getElementById('user-active').textContent = 
                        uiUtils.formatNumber(userStats.activeUsers || 0);
                    document.getElementById('user-verified').textContent = 
                        uiUtils.formatNumber(userStats.verifiedUsers || 0);
                    document.getElementById('user-inactive').textContent = 
                        uiUtils.formatNumber(userStats.inactiveUsers || 0);
                }
                
                // Update TTN operations
                if (data.ttnOperations) {
                    document.getElementById('ttn-save').textContent = 
                        uiUtils.formatNumber(data.ttnOperations.saveCount || 0);
                    document.getElementById('ttn-consult').textContent = 
                        uiUtils.formatNumber(data.ttnOperations.consultCount || 0);
                }
                
                // Update ANCE SEAL operations
                if (data.anceSealOperations) {
                    document.getElementById('ance-sign').textContent = 
                        uiUtils.formatNumber(data.anceSealOperations.signCount || 0);
                    document.getElementById('ance-validate').textContent = 
                        uiUtils.formatNumber(data.anceSealOperations.validateCount || 0);
                    document.getElementById('ance-batch').textContent = 
                        uiUtils.formatNumber(data.anceSealOperations.batchSignCount || 0);
                }
                
                // Update overall operation stats
                document.getElementById('operations-success').textContent = 
                    uiUtils.formatNumber(data.operations?.successful || 0);
                document.getElementById('operations-failed').textContent = 
                    uiUtils.formatNumber(data.operations?.failed || 0);
                document.getElementById('operations-rate').textContent = 
                    data.operations?.successRate || '0%';
                
                // Update workflow statistics
                if (data.workflowStatistics) {
                    const workflowStats = data.workflowStatistics;
                    document.getElementById('workflow-completed').textContent = 
                        uiUtils.formatNumber(workflowStats.completed || 0);
                    document.getElementById('workflow-failed').textContent = 
                        uiUtils.formatNumber(workflowStats.failed || 0);
                    document.getElementById('workflow-processing').textContent = 
                        uiUtils.formatNumber(workflowStats.processing || 0);
                    
                    const total = (workflowStats.completed || 0) + 
                                 (workflowStats.failed || 0) + 
                                 (workflowStats.processing || 0);
                    document.getElementById('workflow-total').textContent = 
                        uiUtils.formatNumber(total);
                }
            }
        } catch (error) {
            console.error('Error loading statistics data:', error);
            // Continue without failing - set default values if needed
        }
    },

    /**
     * Load recent activity data
     */
    async loadActivityData() {
        try {
            console.log('Dashboard: Loading activity data...');
            const response = await httpClient.get(buildUrl(API_CONFIG.DASHBOARD.ACTIVITY), {
                limit: 10
            });
            
            if (response.success && response.data) {
                console.log('Dashboard: Activity data received:', response.data);
                this.renderActivityFeed(response.data);
            } else {
                console.warn('Dashboard: Invalid activity response:', response);
                this.renderActivityError();
            }
        } catch (error) {
            console.error('Error loading activity data:', error);
            this.renderActivityError();
        }
    },

    /**
     * Render activity feed
     */
    renderActivityFeed(data) {
        const activityFeed = document.getElementById('activity-feed');
        
        if (!data.recentOperations || data.recentOperations.length === 0) {
            activityFeed.innerHTML = `
                <div class="activity-empty text-center py-4">
                    <i class="fas fa-inbox text-muted mb-2" style="font-size: 2rem;"></i>
                    <div class="text-muted">No recent activity</div>
                </div>
            `;
            return;
        }

        const activitiesHtml = data.recentOperations.map(operation => {
            const icon = this.getOperationIcon(operation.type);
            const statusClass = this.getStatusClass(operation.status);
            const timeAgo = this.getTimeAgo(operation.timestamp);
            
            return `
                <div class="activity-item">
                    <div class="activity-icon ${statusClass}">
                        <i class="${icon}"></i>
                    </div>
                    <div class="activity-content">
                        <div class="activity-title">
                            ${this.getOperationDescription(operation)}
                        </div>
                        <div class="activity-meta">
                            <span class="activity-user">
                                <i class="fas fa-user"></i> ${operation.user || 'System'}
                            </span>
                            <span class="activity-time">
                                <i class="fas fa-clock"></i> ${timeAgo}
                            </span>
                        </div>
                    </div>
                    <div class="activity-status">
                        <span class="badge bg-${statusClass}">${operation.status}</span>
                    </div>
                </div>
            `;
        }).join('');

        activityFeed.innerHTML = activitiesHtml;
    },

    /**
     * Render activity error
     */
    renderActivityError() {
        const activityFeed = document.getElementById('activity-feed');
        activityFeed.innerHTML = `
            <div class="activity-error text-center py-4">
                <i class="fas fa-exclamation-triangle text-warning mb-2" style="font-size: 2rem;"></i>
                <div class="text-muted">Failed to load activity</div>
                <button class="btn btn-sm btn-outline-primary mt-2" onclick="DashboardModule.loadActivityData()">
                    <i class="fas fa-retry"></i> Retry
                </button>
            </div>
        `;
    },

    /**
     * Get operation icon
     */
    getOperationIcon(type) {
        const icons = {
            'TTN_SAVE': 'fas fa-save',
            'TTN_CONSULT': 'fas fa-search',
            'ANCE_SIGN': 'fas fa-signature',
            'ANCE_VALIDATE': 'fas fa-check-circle',
            'ANCE_BATCH_SIGN': 'fas fa-layer-group',
            'CERT_UPLOAD': 'fas fa-upload',
            'CERT_VALIDATE': 'fas fa-certificate',
            'USER_CREATE': 'fas fa-user-plus',
            'USER_UPDATE': 'fas fa-user-edit',
            'USER_DELETE': 'fas fa-user-minus',
            'WORKFLOW_START': 'fas fa-play',
            'WORKFLOW_COMPLETE': 'fas fa-check',
            'WORKFLOW_FAIL': 'fas fa-times'
        };
        return icons[type] || 'fas fa-cog';
    },

    /**
     * Get status CSS class
     */
    getStatusClass(status) {
        const classes = {
            'SUCCESS': 'success',
            'FAILED': 'danger',
            'PROCESSING': 'warning',
            'PENDING': 'info'
        };
        return classes[status] || 'secondary';
    },

    /**
     * Get operation description
     */
    getOperationDescription(operation) {
        const descriptions = {
            'TTN_SAVE': 'Saved invoice to TTN',
            'TTN_CONSULT': 'Consulted TTN records',
            'ANCE_SIGN': 'Signed document',
            'ANCE_VALIDATE': 'Validated signature',
            'ANCE_BATCH_SIGN': 'Batch signed documents',
            'CERT_UPLOAD': 'Uploaded certificate',
            'CERT_VALIDATE': 'Validated certificate',
            'USER_CREATE': 'Created user account',
            'USER_UPDATE': 'Updated user account',
            'USER_DELETE': 'Deleted user account',
            'WORKFLOW_START': 'Started workflow',
            'WORKFLOW_COMPLETE': 'Completed workflow',
            'WORKFLOW_FAIL': 'Workflow failed'
        };
        
        let description = descriptions[operation.type] || 'Unknown operation';
        
        if (operation.filename) {
            description += ` (${operation.filename})`;
        }
        
        return description;
    },

    /**
     * Get time ago string
     */
    getTimeAgo(timestamp) {
        const now = new Date();
        const time = new Date(timestamp);
        const diffInSeconds = Math.floor((now - time) / 1000);
        
        if (diffInSeconds < 60) {
            return `${diffInSeconds} seconds ago`;
        } else if (diffInSeconds < 3600) {
            const minutes = Math.floor(diffInSeconds / 60);
            return `${minutes} minute${minutes > 1 ? 's' : ''} ago`;
        } else if (diffInSeconds < 86400) {
            const hours = Math.floor(diffInSeconds / 3600);
            return `${hours} hour${hours > 1 ? 's' : ''} ago`;
        } else {
            const days = Math.floor(diffInSeconds / 86400);
            return `${days} day${days > 1 ? 's' : ''} ago`;
        }
    },

    /**
     * Setup event listeners
     */
    setupEventListeners() {
        // Refresh activity button
        const refreshActivityBtn = document.getElementById('refresh-activity');
        if (refreshActivityBtn) {
            refreshActivityBtn.addEventListener('click', () => {
                this.loadActivityData();
            });
        }

        // Stats card click handlers (navigate to relevant pages)
        document.getElementById('total-users')?.closest('.stats-card')
            ?.addEventListener('click', () => {
                layoutManager.navigateToPage('users');
            });
    },

    /**
     * Start auto-refresh
     */
    startAutoRefresh() {
        // Refresh main data every 30 seconds
        this.refreshInterval = setInterval(() => {
            this.loadOverviewData();
            this.loadStatisticsData();
        }, UI_CONFIG.REFRESH_INTERVALS.DASHBOARD);

        // Refresh activity feed every 10 seconds
        this.activityRefreshInterval = setInterval(() => {
            this.loadActivityData();
        }, UI_CONFIG.REFRESH_INTERVALS.ACTIVITY_FEED);
    },

    /**
     * Stop auto-refresh
     */
    stopAutoRefresh() {
        if (this.refreshInterval) {
            clearInterval(this.refreshInterval);
            this.refreshInterval = null;
        }
        
        if (this.activityRefreshInterval) {
            clearInterval(this.activityRefreshInterval);
            this.activityRefreshInterval = null;
        }
    },

    /**
     * Cleanup when leaving dashboard
     */
    cleanup() {
        this.stopAutoRefresh();
    }
};
