/**
 * User Management Module
 * Handles user CRUD operations, filtering, and pagination
 */
const UserManagementModule = {
    // Module state
    currentPage: 0,
    pageSize: 20,
    sortBy: 'createdAt',
    sortDir: 'desc',
    searchTerm: '',
    roleFilter: '',
    statusFilter: '',
    users: [],
    totalPages: 0,
    totalElements: 0,

    /**
     * Initialize user management module
     */
    async initialize() {
        await this.render();
        await this.loadUsers();
        this.setupEventListeners();
    },

    /**
     * Render user management HTML
     */
    async render() {
        const pageContent = document.getElementById('page-content');
        pageContent.innerHTML = `
            <div class="user-management-container">
                <!-- Header -->
                <div class="data-table">
                    <div class="table-header">
                        <h4 class="table-title">
                            <i class="fas fa-users"></i>
                            User Management
                        </h4>
                        <div class="table-actions">
                            <button class="btn btn-primary" id="add-user-btn">
                                <i class="fas fa-plus"></i> Add User
                            </button>
                        </div>
                    </div>

                    <!-- Search and Filter Bar -->
                    <div class="p-3 border-bottom">
                        <div class="search-filter-bar">
                            <div class="search-input">
                                <i class="fas fa-search"></i>
                                <input type="text" class="form-control" id="search-input" 
                                       placeholder="Search users...">
                            </div>
                            <div class="filter-select">
                                <select class="form-select" id="role-filter">
                                    <option value="">All Roles</option>
                                    <option value="ADMIN">Admin</option>
                                    <option value="USER">User</option>
                                </select>
                            </div>
                            <div class="filter-select">
                                <select class="form-select" id="status-filter">
                                    <option value="">All Status</option>
                                    <option value="true">Active</option>
                                    <option value="false">Inactive</option>
                                </select>
                            </div>
                            <button class="btn btn-outline-secondary" id="clear-filters">
                                <i class="fas fa-times"></i> Clear
                            </button>
                        </div>
                    </div>

                    <!-- Users Table -->
                    <div class="table-responsive">
                        <table class="table table-hover">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Username</th>
                                    <th>Email</th>
                                    <th>Full Name</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                    <th>Created</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody id="users-table-body">
                                <!-- Users will be loaded here -->
                            </tbody>
                        </table>
                    </div>

                    <!-- Pagination -->
                    <div class="pagination-container">
                        <div class="pagination-info" id="pagination-info">
                            <!-- Pagination info will be loaded here -->
                        </div>
                        <nav>
                            <ul class="pagination" id="pagination">
                                <!-- Pagination will be loaded here -->
                            </ul>
                        </nav>
                    </div>
                </div>
            </div>
        `;
    },

    /**
     * Load users with current filters
     */
    async loadUsers() {
        try {
            uiUtils.showLoading();

            const params = {
                page: this.currentPage,
                size: this.pageSize,
                sort: `${this.sortBy},${this.sortDir}`
            };

            if (this.searchTerm) params.search = this.searchTerm;
            if (this.roleFilter) params.role = this.roleFilter;
            if (this.statusFilter) params.isActive = this.statusFilter;

            const response = await httpClient.get(buildUrl(API_CONFIG.USERS.LIST), params);

            if (response.success && response.data) {
                this.users = response.data;
                this.totalPages = response.pagination.totalPages;
                this.totalElements = response.pagination.totalElements;
                
                this.renderUsersTable();
                this.renderPagination();
            }
        } catch (error) {
            console.error('Error loading users:', error);
            uiUtils.showError('Failed to load users');
        } finally {
            uiUtils.hideLoading();
        }
    },

    /**
     * Render users table
     */
    renderUsersTable() {
        const tbody = document.getElementById('users-table-body');
        
        if (this.users.length === 0) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="8" class="text-center py-4">
                        <div class="empty-state">
                            <i class="fas fa-users empty-state-icon"></i>
                            <div class="empty-state-title">No users found</div>
                            <div class="empty-state-text">Try adjusting your search or filters</div>
                        </div>
                    </td>
                </tr>
            `;
            return;
        }

        const usersHtml = this.users.map(user => `
            <tr>
                <td>${user.id}</td>
                <td>
                    <strong>${user.username}</strong>
                </td>
                <td>${user.email}</td>
                <td>${user.firstName || ''} ${user.lastName || ''}</td>
                <td>
                    <span class="badge bg-${user.role === 'ADMIN' ? 'danger' : 'primary'}">
                        ${user.role}
                    </span>
                </td>
                <td>
                    <span class="status-badge ${user.active ? 'status-active' : 'status-inactive'}">
                        ${user.active ? 'Active' : 'Inactive'}
                    </span>
                </td>
                <td>${uiUtils.formatDate(user.createdAt, 'date')}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn-action btn-view" onclick="UserManagementModule.viewUser(${user.id})" 
                                title="View Details">
                            <i class="fas fa-eye"></i>
                        </button>
                        <button class="btn-action btn-edit" onclick="UserManagementModule.editUser(${user.id})" 
                                title="Edit User">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="btn-action ${user.active ? 'btn-warning' : 'btn-success'}" 
                                onclick="UserManagementModule.toggleUserStatus(${user.id})"
                                title="${user.active ? 'Deactivate' : 'Activate'} User">
                            <i class="fas fa-${user.active ? 'pause' : 'play'}"></i>
                        </button>
                        <button class="btn-action btn-secondary" 
                                onclick="UserManagementModule.resetPassword(${user.id})" 
                                title="Reset Password">
                            <i class="fas fa-key"></i>
                        </button>
                        <button class="btn-action btn-delete" onclick="UserManagementModule.deleteUser(${user.id})" 
                                title="Delete User">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                </td>
            </tr>
        `).join('');

        tbody.innerHTML = usersHtml;
    },

    /**
     * Render pagination
     */
    renderPagination() {
        const paginationInfo = document.getElementById('pagination-info');
        const pagination = document.getElementById('pagination');

        // Update pagination info
        const startItem = this.currentPage * this.pageSize + 1;
        const endItem = Math.min((this.currentPage + 1) * this.pageSize, this.totalElements);
        
        paginationInfo.textContent = `Showing ${startItem}-${endItem} of ${this.totalElements} users`;

        // Generate pagination buttons
        let paginationHtml = '';
        
        // Previous button
        paginationHtml += `
            <li class="page-item ${this.currentPage === 0 ? 'disabled' : ''}">
                <a class="page-link" href="#" onclick="UserManagementModule.goToPage(${this.currentPage - 1})">
                    <i class="fas fa-chevron-left"></i>
                </a>
            </li>
        `;

        // Page numbers
        const startPage = Math.max(0, this.currentPage - 2);
        const endPage = Math.min(this.totalPages - 1, this.currentPage + 2);

        for (let i = startPage; i <= endPage; i++) {
            paginationHtml += `
                <li class="page-item ${i === this.currentPage ? 'active' : ''}">
                    <a class="page-link" href="#" onclick="UserManagementModule.goToPage(${i})">
                        ${i + 1}
                    </a>
                </li>
            `;
        }

        // Next button
        paginationHtml += `
            <li class="page-item ${this.currentPage >= this.totalPages - 1 ? 'disabled' : ''}">
                <a class="page-link" href="#" onclick="UserManagementModule.goToPage(${this.currentPage + 1})">
                    <i class="fas fa-chevron-right"></i>
                </a>
            </li>
        `;

        pagination.innerHTML = paginationHtml;
    },

    /**
     * Setup event listeners
     */
    setupEventListeners() {
        // Add user button
        document.getElementById('add-user-btn')?.addEventListener('click', () => {
            this.showCreateUserModal();
        });

        // Search input
        const searchInput = document.getElementById('search-input');
        if (searchInput) {
            searchInput.addEventListener('input', uiUtils.debounce((e) => {
                this.searchTerm = e.target.value;
                this.currentPage = 0;
                this.loadUsers();
            }, 500));
        }

        // Role filter
        document.getElementById('role-filter')?.addEventListener('change', (e) => {
            this.roleFilter = e.target.value;
            this.currentPage = 0;
            this.loadUsers();
        });

        // Status filter
        document.getElementById('status-filter')?.addEventListener('change', (e) => {
            this.statusFilter = e.target.value;
            this.currentPage = 0;
            this.loadUsers();
        });

        // Clear filters
        document.getElementById('clear-filters')?.addEventListener('click', () => {
            this.clearFilters();
        });
    },

    /**
     * Go to specific page
     */
    async goToPage(page) {
        if (page >= 0 && page < this.totalPages && page !== this.currentPage) {
            this.currentPage = page;
            await this.loadUsers();
        }
    },

    /**
     * Clear all filters
     */
    clearFilters() {
        this.searchTerm = '';
        this.roleFilter = '';
        this.statusFilter = '';
        this.currentPage = 0;

        document.getElementById('search-input').value = '';
        document.getElementById('role-filter').value = '';
        document.getElementById('status-filter').value = '';

        this.loadUsers();
    },

    /**
     * Show create user modal
     */
    showCreateUserModal() {
        const modalContent = `
            <form id="create-user-form">
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Username *</label>
                        <input type="text" class="form-control" name="username" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Email *</label>
                        <input type="email" class="form-control" name="email" required>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">First Name</label>
                        <input type="text" class="form-control" name="firstName">
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Last Name</label>
                        <input type="text" class="form-control" name="lastName">
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label">Company</label>
                    <input type="text" class="form-control" name="companyName">
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Role *</label>
                        <select class="form-select" name="role" required>
                            <option value="USER">User</option>
                            <option value="ADMIN">Admin</option>
                        </select>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Password *</label>
                        <input type="password" class="form-control" name="password" required>
                    </div>
                </div>
            </form>
        `;

        const modal = uiUtils.showModal('Create New User', modalContent, {
            footer: `
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <button type="button" class="btn btn-primary" onclick="UserManagementModule.createUser()">Create User</button>
            `
        });
    },

    /**
     * Create new user
     */
    async createUser() {
        const form = document.getElementById('create-user-form');
        
        if (!uiUtils.validateForm(form)) {
            return;
        }

        const formData = new FormData(form);
        const userData = Object.fromEntries(formData.entries());

        try {
            const response = await httpClient.post(buildUrl(API_CONFIG.USERS.CREATE), userData);
            
            if (response.success) {
                uiUtils.showSuccess('User created successfully');
                
                // Close modal
                const modal = bootstrap.Modal.getInstance(document.querySelector('.modal.show'));
                modal?.hide();
                
                // Reload users
                await this.loadUsers();
            }
        } catch (error) {
            console.error('Error creating user:', error);
            uiUtils.showError(error.message || 'Failed to create user');
        }
    },

    /**
     * View user details
     */
    async viewUser(userId) {
        try {
            const response = await httpClient.get(buildUrl(API_CONFIG.USERS.GET, { id: userId }));
            
            if (response.success && response.data) {
                this.showUserDetailsModal(response.data);
            }
        } catch (error) {
            console.error('Error loading user details:', error);
            uiUtils.showError('Failed to load user details');
        }
    },

    /**
     * Show user details modal
     */
    showUserDetailsModal(user) {
        const modalContent = `
            <div class="user-details">
                <div class="row">
                    <div class="col-md-6">
                        <h6>Personal Information</h6>
                        <p><strong>Username:</strong> ${user.username}</p>
                        <p><strong>Email:</strong> ${user.email}</p>
                        <p><strong>Full Name:</strong> ${user.firstName || ''} ${user.lastName || ''}</p>
                        <p><strong>Company:</strong> ${user.companyName || 'N/A'}</p>
                    </div>
                    <div class="col-md-6">
                        <h6>Account Status</h6>
                        <p><strong>Role:</strong> <span class="badge bg-${user.role === 'ADMIN' ? 'danger' : 'primary'}">${user.role}</span></p>
                        <p><strong>Status:</strong> <span class="status-badge ${user.active ? 'status-active' : 'status-inactive'}">${user.active ? 'Active' : 'Inactive'}</span></p>
                        <p><strong>Verified:</strong> ${user.verified ? 'Yes' : 'No'}</p>
                        <p><strong>Created:</strong> ${uiUtils.formatDate(user.createdAt)}</p>
                    </div>
                </div>
                
                <div class="mt-3">
                    <h6>Statistics</h6>
                    <div class="row">
                        <div class="col-md-3">
                            <div class="stat-item">
                                <div class="stat-value">${user.totalSessions || 0}</div>
                                <div class="stat-label">Sessions</div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-item">
                                <div class="stat-value">${user.successfulOperations || 0}</div>
                                <div class="stat-label">Success Ops</div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-item">
                                <div class="stat-value">${user.failedOperations || 0}</div>
                                <div class="stat-label">Failed Ops</div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-item">
                                <div class="stat-value">${user.lastActivity ? uiUtils.formatDate(user.lastActivity) : 'Never'}</div>
                                <div class="stat-label">Last Activity</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        `;

        uiUtils.showModal(`User Details: ${user.username}`, modalContent, {
            footer: `
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                <button type="button" class="btn btn-primary" onclick="UserManagementModule.editUser(${user.id})">Edit User</button>
            `
        });
    },

    /**
     * Edit user
     */
    async editUser(userId) {
        try {
            const response = await httpClient.get(buildUrl(API_CONFIG.USERS.GET, { id: userId }));
            
            if (response.success && response.data) {
                this.showEditUserModal(response.data);
            }
        } catch (error) {
            console.error('Error loading user for edit:', error);
            uiUtils.showError('Failed to load user details');
        }
    },

    /**
     * Show edit user modal
     */
    showEditUserModal(user) {
        const modalContent = `
            <form id="edit-user-form">
                <input type="hidden" name="id" value="${user.id}">
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Username *</label>
                        <input type="text" class="form-control" name="username" value="${user.username}" required>
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Email *</label>
                        <input type="email" class="form-control" name="email" value="${user.email}" required>
                    </div>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">First Name</label>
                        <input type="text" class="form-control" name="firstName" value="${user.firstName || ''}">
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Last Name</label>
                        <input type="text" class="form-control" name="lastName" value="${user.lastName || ''}">
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label">Company</label>
                    <input type="text" class="form-control" name="companyName" value="${user.companyName || ''}">
                </div>
                <div class="mb-3">
                    <label class="form-label">Role *</label>
                    <select class="form-select" name="role" required>
                        <option value="USER" ${user.role === 'USER' ? 'selected' : ''}>User</option>
                        <option value="ADMIN" ${user.role === 'ADMIN' ? 'selected' : ''}>Admin</option>
                    </select>
                </div>
            </form>
        `;

        const modal = uiUtils.showModal(`Edit User: ${user.username}`, modalContent, {
            footer: `
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <button type="button" class="btn btn-primary" onclick="UserManagementModule.updateUser()">Update User</button>
            `
        });
    },

    /**
     * Update user
     */
    async updateUser() {
        const form = document.getElementById('edit-user-form');
        
        if (!uiUtils.validateForm(form)) {
            return;
        }

        const formData = new FormData(form);
        const userData = Object.fromEntries(formData.entries());
        const userId = userData.id;
        delete userData.id;

        try {
            const response = await httpClient.put(buildUrl(API_CONFIG.USERS.UPDATE, { id: userId }), userData);
            
            if (response.success) {
                uiUtils.showSuccess('User updated successfully');
                
                // Close modal
                const modal = bootstrap.Modal.getInstance(document.querySelector('.modal.show'));
                modal?.hide();
                
                // Reload users
                await this.loadUsers();
            }
        } catch (error) {
            console.error('Error updating user:', error);
            uiUtils.showError(error.message || 'Failed to update user');
        }
    },

    /**
     * Toggle user status
     */
    async toggleUserStatus(userId) {
        try {
            const response = await httpClient.put(buildUrl(API_CONFIG.USERS.TOGGLE_STATUS, { id: userId }));
            
            if (response.success) {
                const user = response.data;
                uiUtils.showSuccess(`User ${user.active ? 'activated' : 'deactivated'} successfully`);
                await this.loadUsers();
            }
        } catch (error) {
            console.error('Error toggling user status:', error);
            uiUtils.showError('Failed to update user status');
        }
    },

    /**
     * Reset user password
     */
    async resetPassword(userId) {
        uiUtils.showConfirmDialog(
            'Reset Password',
            'Are you sure you want to reset this user\'s password? A new password will be generated.',
            async () => {
                try {
                    const response = await httpClient.put(buildUrl(API_CONFIG.USERS.RESET_PASSWORD, { id: userId }));
                    
                    if (response.success) {
                        // Show new password modal
                        uiUtils.showModal('Password Reset Successful', `
                            <div class="text-center">
                                <div class="alert alert-success">
                                    <i class="fas fa-check-circle"></i>
                                    Password has been reset successfully!
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">New Password:</label>
                                    <div class="input-group">
                                        <input type="text" class="form-control" value="${response.newPassword}" readonly id="new-password">
                                        <button class="btn btn-outline-secondary" onclick="uiUtils.copyToClipboard('${response.newPassword}')">
                                            <i class="fas fa-copy"></i>
                                        </button>
                                    </div>
                                </div>
                                <p class="text-muted">Please send this password to the user securely.</p>
                            </div>
                        `, {
                            footer: '<button type="button" class="btn btn-primary" data-bs-dismiss="modal">Close</button>'
                        });
                    }
                } catch (error) {
                    console.error('Error resetting password:', error);
                    uiUtils.showError('Failed to reset password');
                }
            },
            { confirmText: 'Reset Password', type: 'warning' }
        );
    },

    /**
     * Delete user
     */
    async deleteUser(userId) {
        const user = this.users.find(u => u.id === userId);
        if (!user) return;

        uiUtils.showDangerConfirmDialog(
            'Delete User',
            `This will permanently delete the user "${user.username}" and all associated data including sessions and operation history.`,
            'Delete User',
            async () => {
                try {
                    const response = await httpClient.delete(buildUrl(API_CONFIG.USERS.DELETE, { id: userId }));
                    
                    if (response.success) {
                        uiUtils.showSuccess('User deleted successfully');
                        await this.loadUsers();
                    }
                } catch (error) {
                    console.error('Error deleting user:', error);
                    uiUtils.showError('Failed to delete user');
                }
            }
        );
    }
};
