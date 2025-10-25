# Resources Directory Structure

This document describes the organized structure of the `src/main/resources` directory after cleanup and optimization.

## 📁 Directory Structure

```
src/main/resources/
├── application.properties          # Main Spring Boot configuration
├── certificates/                   # SSL/TLS certificates for digital signatures
│   ├── chain/                     # Certificate chain files
│   ├── intermediate/              # Intermediate certificates
│   ├── root/                      # Root certificates
│   └── signer/                    # Signing certificates
├── static/                        # Static web assets
│   ├── css/
│   │   └── admin/                 # Admin dashboard styles
│   │       ├── base.css           # Base admin styles
│   │       ├── components.css     # UI components
│   │       ├── dashboard.css      # Dashboard-specific styles
│   │       ├── responsive.css     # Responsive design
│   │       ├── variables.css      # CSS custom properties
│   │       └── certificates.css   # Certificate management styles
│   ├── js/
│   │   ├── admin/                 # Admin dashboard JavaScript
│   │   │   ├── core/              # Core admin functionality
│   │   │   │   ├── api.js         # API communication
│   │   │   │   ├── app.js         # Main application logic
│   │   │   │   └── utils.js       # Utility functions
│   │   │   ├── modules/           # Feature-specific modules
│   │   │   │   ├── auth.js        # Authentication
│   │   │   │   ├── users.js       # User management
│   │   │   │   ├── sessions.js    # Session management
│   │   │   │   ├── certificates.js # Certificate management
│   │   │   │   ├── activity.js    # Activity monitoring
│   │   │   │   ├── statistics.js  # Statistics and reporting
│   │   │   │   ├── settings.js    # System settings
│   │   │   │   ├── dashboard.js   # Dashboard functionality
│   │   │   │   ├── certificate-manager.js # Certificate operations
│   │   │   │   └── UserTable.js   # User table component
│   │   │   └── index.js           # Admin module entry point
│   │   └── core/                  # Core application JavaScript
│   │       ├── api.js             # API utilities
│   │       ├── notifications.js   # Notification system
│   │       └── globalFunctions.js # Global utility functions
│   ├── images/                    # Static images and assets
│   │   └── .gitkeep              # Placeholder for images directory
│   └── favicon.ico               # Application favicon
└── templates/                     # Thymeleaf templates
    ├── admin/                     # Admin dashboard templates
    │   └── dashboard.html         # Main admin dashboard
    ├── layouts/                   # Layout templates
    │   └── admin-base.html        # Base admin layout
    ├── fragments/                 # Reusable template fragments
    │   ├── auth/                  # Authentication fragments
    │   │   └── admin-login.html   # Admin login form
    │   ├── dashboard/             # Dashboard section fragments
    │   │   ├── overview.html      # Dashboard overview
    │   │   ├── users.html         # User management section
    │   │   ├── sessions.html      # Session management section
    │   │   ├── certificates.html  # Certificate management section
    │   │   ├── activity.html      # Activity monitoring section
    │   │   ├── statistics.html    # Statistics section
    │   │   └── settings.html      # Settings section
    │   ├── layout/                # Layout fragments
    │   │   ├── admin-header.html  # Admin header
    │   │   ├── admin-sidebar.html # Admin sidebar navigation
    │   │   ├── admin-footer.html  # Admin footer
    │   │   └── breadcrumb.html    # Breadcrumb navigation
    │   ├── modals/                # Modal dialog fragments
    │   │   ├── user-create.html   # Create user modal
    │   │   ├── user-edit.html     # Edit user modal
    │   │   ├── user-details.html  # User details modal
    │   │   └── credentials.html   # User credentials modal
    │   └── certificates/          # Certificate-specific fragments
    │       ├── certificate-statistics.html
    │       ├── certificates-header.html
    │       ├── certificates-main.html
    │       ├── certificates-modals.html
    │       ├── certificates-nav.html
    │       ├── system-certificates.html
    │       └── user-certificates.html
    └── dashboard.html             # Main operations dashboard
```

## 🧹 Cleanup Summary

### Files Removed:
- **Duplicate dashboard files**: `admin-dashboard.css`, `admin-dashboard.js`, `AdminDashboard.js`
- **Duplicate certificate files**: `certificates-fragment.css`, `certificates.css`, `certificates.js`
- **Redundant templates**: `api-dashboard.html`, `certificates-fragment.html`
- **Duplicate modals**: `create-user.html` (kept `user-create.html`)
- **Scattered directories**: Consolidated `app/`, `components/`, `utils/` into organized structure

### Structure Improvements:
- **Consolidated admin assets** under `static/css/admin/` and `static/js/admin/`
- **Organized JavaScript modules** by functionality
- **Centralized certificate management** files
- **Consistent naming conventions** across all files
- **Proper separation** of concerns between admin and public assets

## 🎯 Usage Guidelines

### CSS Organization:
- Use `admin/variables.css` for CSS custom properties
- Add component-specific styles to `admin/components.css`
- Keep responsive styles in `admin/responsive.css`

### JavaScript Organization:
- Core functionality goes in `admin/core/`
- Feature-specific code goes in `admin/modules/`
- Shared utilities in `core/`

### Template Organization:
- Use `layouts/admin-base.html` as the base layout for admin pages
- Create reusable fragments in appropriate subdirectories
- Follow the established naming conventions

## 🔧 Configuration

The main application configuration is in `application.properties`. Certificate files are organized in the `certificates/` directory with proper subdirectory structure for different certificate types.

## 📝 Notes

- All duplicate files have been removed to avoid confusion
- File structure follows Spring Boot best practices
- Templates use Thymeleaf layout dialect for better organization
- JavaScript modules are organized by functionality for better maintainability
