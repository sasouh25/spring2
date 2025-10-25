# AdminTemplate - Unified API Admin Panel

A comprehensive admin panel for managing the Unified API system with user management, certificate management, workflow monitoring, and system health tracking.

## 🚀 Features

### Core Modules
- **Dashboard**: Real-time statistics and activity monitoring
- **User Management**: Complete CRUD operations for users
- **Certificate Management**: Upload, validate, and manage digital certificates
- **Workflow Processing**: Monitor invoice processing workflows
- **TTN Operations**: E-facturation system integration
- **System Logs**: Operation logging and analytics
- **System Health**: Service monitoring and alerts

### Key Capabilities
- **Real-time Updates**: Live data refresh and notifications
- **Advanced Filtering**: Search and filter across all modules
- **Responsive Design**: Mobile-first responsive interface
- **Role-based Access**: Admin and user role permissions
- **Secure Authentication**: JWT-based authentication system
- **File Management**: Upload and download capabilities
- **Progress Tracking**: Real-time workflow progress monitoring

## 📁 File Structure

```
admin/
├── index.html                 # Main admin dashboard
├── login.html                 # Authentication page
├── css/
│   ├── admin-layout.css       # Main layout styles
│   ├── dashboard.css          # Dashboard-specific styles
│   ├── login.css              # Login page styles
│   └── components.css         # Reusable component styles
├── js/
│   ├── config/
│   │   └── api-config.js      # API endpoints and configuration
│   ├── utils/
│   │   ├── http-client.js     # HTTP request handling
│   │   ├── auth-manager.js    # Authentication management
│   │   └── ui-utils.js        # UI utility functions
│   ├── components/
│   │   └── layout-manager.js  # Layout and navigation management
│   ├── modules/
│   │   ├── dashboard.js       # Dashboard functionality
│   │   ├── login.js           # Login functionality
│   │   └── user-management.js # User management module
│   └── app.js                 # Main application entry point
```

## 🛠️ Setup Instructions

### 1. Prerequisites
- Spring Boot backend running on port 8080
- Modern web browser with JavaScript enabled

### 2. Configuration
Update the API configuration in `js/config/api-config.js`:
```javascript
const API_CONFIG = {
    BASE_URL: 'http://localhost:8080', // Update to your backend URL
    // ... other configurations
};
```

### 3. Authentication
Default admin credentials:
- **Email**: admin@iconeSign.com
- **Password**: admin123

### 4. Access
- **Admin Panel**: http://localhost:8080/admin/index.html
- **Login Page**: http://localhost:8080/admin/login.html

## 🎯 Module Specifications

### Dashboard Module
**API Endpoints:**
- `GET /dashboard/overview` - Main statistics
- `GET /dashboard/statistics` - Detailed metrics
- `GET /dashboard/activity` - Recent activity feed

**Features:**
- Real-time stats cards (Users, Sessions, Operations, Success Rate)
- User statistics breakdown
- Operation statistics (TTN, ANCE SEAL)
- Workflow statistics
- Live activity feed with auto-refresh

### User Management Module
**API Endpoints:**
- `GET /api/admin/users` - List users with pagination/filtering
- `POST /api/admin/users` - Create new user
- `GET /api/admin/users/{id}` - Get user details
- `PUT /api/admin/users/{id}` - Update user
- `PUT /api/admin/users/{id}/toggle-status` - Toggle user status
- `PUT /api/admin/users/{id}/reset-password` - Reset password
- `DELETE /api/admin/users/{id}` - Delete user

**Features:**
- Paginated user table with sorting
- Advanced search and filtering
- User creation with role assignment
- User profile editing
- Status management (activate/deactivate)
- Password reset functionality
- User deletion with confirmation

### Certificate Management Module
**API Endpoints:**
- `GET /certificates/all` - List all certificates
- `POST /certificates/{type}/upload` - Upload certificates
- `GET /certificates/{type}/{filename}/details` - Certificate details
- `GET /certificates/{type}/{filename}/validate` - Advanced validation
- `DELETE /certificates/{type}/{filename}` - Delete certificate

**Features:**
- Certificate upload with drag & drop
- Certificate validation (OCSP/CRL checking)
- Certificate details viewer
- User certificate mapping
- Certificate statistics

### Workflow Module
**API Endpoints:**
- `POST /workflow/process-invoices` - Start workflow
- `GET /workflow/status/{requestId}` - Progress tracking
- `GET /workflow/download/{filename}` - Download results

**Features:**
- Multi-file invoice upload
- Real-time progress tracking
- Workflow stage monitoring
- Result download

### TTN Operations Module
**API Endpoints:**
- `POST /ttn/save-efact` - Save e-invoices
- `POST /ttn/consult` - Consult e-invoices
- `GET /ttn/efact/{id}` - Get invoice details

**Features:**
- E-invoice upload and processing
- TTN consultation with search criteria
- Invoice details viewer

## 🔧 Technical Details

### Authentication Flow
1. User submits credentials via login form
2. Backend validates and returns JWT token
3. Token stored in localStorage/sessionStorage
4. All API requests include Authorization header
5. Auto-refresh mechanism prevents token expiry

### Error Handling
- Global error boundary for unhandled errors
- HTTP error interceptors with retry logic
- User-friendly error messages
- Authentication error handling with auto-redirect

### Performance Optimizations
- Debounced search inputs
- Pagination for large datasets
- Auto-refresh intervals for real-time data
- Lazy loading for heavy components
- Caching for frequently accessed data

### Security Features
- JWT token-based authentication
- Role-based access control
- Input validation and sanitization
- CSRF protection
- Secure password handling

## 🎨 UI Components

### Layout Components
- **AdminLayout**: Main application layout
- **Sidebar**: Collapsible navigation menu
- **Header**: User menu and notifications
- **Breadcrumbs**: Navigation path indicator

### Data Components
- **DataTable**: Sortable, filterable tables
- **StatCard**: Dashboard statistic cards
- **ProgressBar**: Workflow progress indicators
- **StatusBadge**: Status indicators
- **ActivityFeed**: Real-time activity updates

### Form Components
- **UserForm**: User creation/editing
- **FileUpload**: Multi-file upload with validation
- **SearchBar**: Global search functionality
- **FilterPanel**: Advanced filtering options

### Modal Components
- **ConfirmDialog**: Confirmation dialogs
- **UserDetailModal**: User information display
- **CertificateDetailModal**: Certificate information
- **ProgressModal**: Workflow progress tracking

## 📱 Responsive Design

### Breakpoints
- **Desktop**: 1200px+
- **Tablet**: 768px - 1199px
- **Mobile**: < 768px

### Mobile Features
- Collapsible sidebar with overlay
- Touch-optimized interactions
- Responsive tables with horizontal scroll
- Mobile-friendly forms and modals

## 🔄 Auto-refresh Intervals

- **Dashboard**: 30 seconds
- **Activity Feed**: 10 seconds
- **System Health**: 5 seconds
- **Progress Tracking**: 2 seconds

## 🚨 Error States

### Network Errors
- Automatic retry with exponential backoff
- Offline detection and user notification
- Graceful degradation for failed requests

### Authentication Errors
- Automatic token refresh
- Redirect to login on authentication failure
- Session timeout warnings

### Validation Errors
- Real-time form validation
- Field-level error messages
- Form submission prevention on errors

## 🎯 Browser Support

- **Chrome**: 90+
- **Firefox**: 88+
- **Safari**: 14+
- **Edge**: 90+

## 📊 Performance Metrics

- **First Contentful Paint**: < 1.5s
- **Largest Contentful Paint**: < 2.5s
- **Time to Interactive**: < 3.5s
- **Cumulative Layout Shift**: < 0.1

## 🔐 Security Considerations

- All API calls use HTTPS in production
- JWT tokens have appropriate expiration times
- Sensitive data is not logged or cached
- Input sanitization prevents XSS attacks
- CSRF tokens for state-changing operations

## 🚀 Deployment

### Development
```bash
# Serve static files through Spring Boot
# Access at http://localhost:8080/admin/
```

### Production
```bash
# Build optimized assets
# Configure reverse proxy (nginx/Apache)
# Enable HTTPS and security headers
# Set up monitoring and logging
```

## 📝 API Response Format

All API responses follow this standard format:
```json
{
  "success": true,
  "data": { /* response data */ },
  "message": "Operation completed successfully",
  "pagination": { /* pagination info for lists */ }
}
```

Error responses:
```json
{
  "success": false,
  "message": "Error description",
  "errors": [ /* detailed error list */ ]
}
```

## 🤝 Contributing

1. Follow the established file structure
2. Use consistent naming conventions
3. Add proper error handling
4. Include responsive design considerations
5. Test across supported browsers
6. Document new features and APIs

## 📞 Support

For technical support or feature requests, please contact the development team or create an issue in the project repository.
