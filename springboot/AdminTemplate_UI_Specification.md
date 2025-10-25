# AdminTemplate UI Specification Document

## Table of Contents
1. [Overview](#overview)
2. [System Architecture](#system-architecture)
3. [Admin Dashboard](#admin-dashboard)
4. [User Management](#user-management)
5. [Certificate Management](#certificate-management)
6. [Workflow Management](#workflow-management)
7. [TTN Operations](#ttn-operations)
8. [System Monitoring](#system-monitoring)
9. [Authentication & Authorization](#authentication--authorization)
10. [API Endpoints](#api-endpoints)
11. [UI Components](#ui-components)
12. [Technical Requirements](#technical-requirements)

---

## Overview

The AdminTemplate is a comprehensive administrative interface for the Unified API system that manages electronic invoice processing, digital signatures, and certificate management. The system integrates with TTN (e-facturation) and ANCE SEAL services to provide a complete workflow for invoice processing.

### Key Features
- **Dashboard Analytics**: Real-time statistics and monitoring
- **User Management**: Complete CRUD operations for users
- **Certificate Management**: Upload, validate, and manage digital certificates
- **Workflow Orchestration**: Monitor and manage invoice processing workflows
- **TTN Integration**: Save and consult e-invoices
- **ANCE SEAL Integration**: Digital signature operations
- **System Monitoring**: Operation logs and performance metrics

---

## System Architecture

### Core Services
- **AuthService**: Authentication and authorization
- **UserManagementService**: User CRUD operations and statistics
- **CertificateManagementService**: Certificate lifecycle management
- **InvoiceWorkflowOrchestrator**: Complete invoice processing pipeline
- **TtnOperationsService**: TTN e-facturation integration
- **OperationLogService**: System activity logging
- **ProgressTrackingService**: Real-time workflow progress

### Data Models
- **User**: Username, email, role, credentials, certificate paths
- **WorkflowSession**: Processing sessions with status tracking
- **OperationLog**: System operation audit trail
- **InvoiceProcessingRecord**: Workflow execution records

---

## Admin Dashboard

### Main Dashboard (`/dashboard`)

#### Overview Cards
```
┌─────────────────┬─────────────────┬─────────────────┬─────────────────┐
│   Total Users   │ Active Sessions │ Total Operations│  Success Rate   │
│      {count}    │     {count}     │     {count}     │    {percent}    │
└─────────────────┴─────────────────┴─────────────────┴─────────────────┘
```

#### Statistics Sections

**User Statistics**
- Total Users
- Active Users  
- Verified Users
- Inactive Users

**Operation Statistics**
- TTN Operations (Save/Consult)
- ANCE SEAL Operations (Sign/Validate/Batch)
- Overall Success Rate
- Failed Operations Count

**Workflow Statistics**
- Completed Workflows
- Failed Workflows
- Processing Workflows
- Stage Completion Rates (Sign/Save/Validate/Transform)

#### Recent Activity Feed
- Recent Operations (last 10)
- Recent Workflows (last 5)
- Real-time updates

#### API Endpoints
- `GET /dashboard/overview` - Main dashboard statistics
- `GET /dashboard/statistics` - Detailed system metrics
- `GET /dashboard/activity` - Recent activity feed

---

## User Management

### User List View (`/dashboard/users`)

#### Features
- **Pagination**: Configurable page size (default 20)
- **Sorting**: By creation date, username, email, role
- **Filtering**: By role, active status, search term
- **Search**: Across username, email, first name, last name, company

#### User Table Columns
| Column | Type | Description |
|--------|------|-------------|
| ID | Number | Unique identifier |
| Username | String | Login username |
| Email | String | Email address |
| Full Name | String | First + Last name |
| Company | String | Company name |
| Role | Enum | USER/ADMIN |
| Status | Boolean | Active/Inactive |
| Created | DateTime | Registration date |
| Actions | Buttons | Edit/Delete/Toggle |

#### User Actions
- **Create User**: Modal form with validation
- **Edit User**: Update profile information
- **Toggle Status**: Activate/Deactivate user
- **Reset Password**: Generate new password
- **Delete User**: Soft delete with confirmation
- **View Details**: Full user profile with statistics

### User Detail View (`/dashboard/users/{id}`)

#### User Information
- Personal Details (Name, Email, Company)
- Account Status (Active, Verified, Role)
- Credentials Status (TTN, ANCE SEAL)
- Certificate Information
- Registration Date

#### User Statistics
- Total Sessions
- Successful Operations
- Failed Operations
- Last Activity

#### User Sessions (`/dashboard/users/{id}/sessions`)
- Paginated session history
- Session status and duration
- Files processed per session

#### User Activity (`/dashboard/users/{id}/activity`)
- Operation logs for the user
- Chronological activity timeline

#### API Endpoints
- `GET /api/admin/users` - List users with filtering
- `GET /api/admin/users/{id}` - User details
- `POST /api/admin/users` - Create user
- `PUT /api/admin/users/{id}` - Update user
- `PUT /api/admin/users/{id}/credentials` - Update credentials
- `PUT /api/admin/users/{id}/toggle-status` - Toggle active status
- `PUT /api/admin/users/{id}/reset-password` - Reset password
- `DELETE /api/admin/users/{id}` - Delete user
- `GET /api/admin/users/{id}/sessions` - User sessions
- `GET /api/admin/users/{id}/activity` - User activity

---

## Certificate Management

### Certificate Overview (`/certificates`)

#### Supported Operations
- **Upload Certificates**: Multi-file upload with validation
- **List Certificates**: All certificates in directory
- **Certificate Details**: X.509 certificate information
- **Validate Certificates**: Advanced certificate validation with revocation checks
- **Delete Certificates**: Remove certificate files
- **Rename Certificates**: Update certificate names
- **Copy Certificates**: Duplicate certificates

#### Advanced Certificate Validation (`CertificateValidationService`)

**Validation Features**
- **Basic Validation**: Expiry, signature, key usage checks
- **Chain Validation**: Certificate chain verification up to trusted root
- **Revocation Checks**: OCSP and CRL revocation status
- **Expiry Warnings**: Configurable warning period for expiring certificates
- **Caching**: Validation result caching for performance

**Validation Results Display**
- **Overall Status**: VALID/INVALID/REVOKED/ERROR
- **Certificate Details**: Subject, issuer, serial number, validity period
- **Key Usage**: Digital signature, non-repudiation, key encipherment, etc.
- **Chain Information**: Chain length, trusted root, chain validity
- **Revocation Status**: OCSP/CRL check results with URLs
- **Warnings**: Expiry warnings, chain depth warnings
- **Errors**: Detailed validation error messages

**Revocation Checking**
- **OCSP Support**: Online Certificate Status Protocol checks
- **CRL Support**: Certificate Revocation List validation
- **Configurable Timeouts**: OCSP/CRL request timeouts
- **Fallback Strategy**: OCSP first, CRL fallback
- **Status Indicators**: GOOD/REVOKED/UNKNOWN status

#### Certificate Information Display
- **Filename**: Original certificate filename
- **Subject**: Certificate subject DN
- **Issuer**: Certificate issuer DN
- **Valid From/To**: Certificate validity period
- **Serial Number**: Certificate serial number
- **Signature Algorithm**: Signing algorithm used
- **Key Usage**: Certificate key usage extensions
- **Validation Status**: Real-time validation results
- **Revocation Status**: OCSP/CRL check results
- **Chain Details**: Certificate chain information

#### User Certificate Management
- **User Certificate Mapping**: Link users to certificates
- **Certificate Status**: Valid/Invalid/Missing
- **Certificate Path Updates**: Update user certificate paths
- **Certificate Statistics**: Usage and validation stats

#### API Endpoints
- `GET /certificates/all` - List all certificates
- `GET /certificates/types` - Supported certificate types
- `GET /certificates/{type}` - List certificates by type
- `POST /certificates/{type}/upload` - Upload certificate
- `GET /certificates/{type}/{filename}/details` - Certificate details
- `GET /certificates/{type}/{filename}/validate` - Validate certificate
- `DELETE /certificates/{type}/{filename}` - Delete certificate
- `PUT /certificates/{type}/{filename}/rename` - Rename certificate
- `POST /certificates/{type}/{filename}/copy` - Copy certificate
- `GET /certificates/users` - Users with certificates
- `GET /certificates/users/{userId}` - User certificate info
- `PUT /certificates/users/{userId}/certificate-path` - Update user cert path
- `GET /certificates/users/status` - Users by certificate status
- `GET /certificates/statistics` - Certificate statistics

---

## Workflow Management

### Workflow Processing (`/workflow`)

#### Complete Invoice Processing Pipeline
1. **Digital Signature** (ANCE SEAL)
2. **Save to TTN** (e-facturation system)
3. **XML Signature Validation**
4. **Transform to HTML Preview**
5. **Package into ZIP**

#### Workflow Features
- **Async Processing**: Non-blocking workflow execution
- **Progress Tracking**: Real-time status updates
- **Session Management**: Unique session IDs for tracking
- **File Validation**: XML format and size validation
- **Download Management**: Processed file downloads

#### Workflow Status Tracking
- **PROCESSING**: Workflow in progress
- **COMPLETED**: Successfully finished
- **FAILED**: Error occurred
- **CANCELLED**: User cancelled

#### File Requirements
- **Format**: XML files only
- **Size Limit**: 16MB per file
- **Quantity**: No limit on number of files

#### API Endpoints
- `POST /workflow/process-invoices` - Start workflow processing
- `GET /workflow/download/{filename}` - Download processed ZIP
- `GET /workflow/status/{requestId}` - Get processing status
- `GET /workflow/health` - Workflow service health
- `GET /workflow/info` - Workflow information
- `POST /workflow/cleanup` - Clean old files

---

## TTN Operations

### TTN Integration (`/ttn`)

#### Save E-Invoices (`/ttn/save-efact`)
- **Multi-file Upload**: Process multiple XML invoices
- **Credential Validation**: TTN username, password, matricule fiscal
- **File Validation**: XML format validation
- **Batch Processing**: Handle multiple invoices simultaneously

#### Consult E-Invoices
- **Stored Credentials**: Use authenticated user credentials
- **Custom Criteria**: Flexible search parameters
- **Invoice Lookup**: Find specific invoices by ID
- **Response Handling**: Success/failure status management

#### TTN Credentials Required
- **Username**: TTN system username
- **Password**: TTN system password  
- **Matricule Fiscal**: Tax identification number

#### API Endpoints
- `POST /ttn/save-efact` - Save e-invoices to TTN
- `POST /ttn/consult` - Consult with stored credentials
- `POST /ttn/consult-efact` - Consult with provided credentials
- `GET /ttn/efact/{id}` - Get specific e-invoice
- `GET /ttn/health` - TTN service health

---

## System Monitoring

### Operation Logs (`OperationLogService`)

#### Operation Logging Features
- **Comprehensive Logging**: All system operations tracked
- **User Attribution**: Operations linked to specific users
- **File Tracking**: File size and filename logging
- **Error Details**: Detailed error messages and stack traces
- **Status Tracking**: SUCCESS, FAILURE, PROCESSING states
- **Timestamp Precision**: Exact operation timing

#### Operation Types Tracked
- **TTN Operations**: TTN_SAVE, TTN_CONSULT
- **ANCE SEAL Operations**: ANCE_SIGN, ANCE_VALIDATE, ANCE_BATCH_SIGN
- **Certificate Operations**: CERT_UPLOAD, CERT_VALIDATE, CERT_DELETE
- **User Operations**: USER_CREATE, USER_UPDATE, USER_DELETE
- **Workflow Operations**: WORKFLOW_START, WORKFLOW_COMPLETE, WORKFLOW_FAIL

#### Operation Log Display (`/admin/logs`)

**Log Table Columns**
| Column | Type | Description |
|--------|------|-------------|
| Timestamp | DateTime | Operation execution time |
| User | String | User who performed operation |
| Operation Type | Enum | Type of operation performed |
| Status | Enum | SUCCESS/FAILURE/PROCESSING |
| Filename | String | Associated file (if applicable) |
| File Size | Number | File size in bytes |
| Details | Text | Additional operation details |
| Error Message | Text | Error details (if failed) |
| Duration | Number | Operation execution time |

**Filtering Options**
- **Date Range**: Filter by operation date/time
- **User Filter**: Show operations by specific user
- **Operation Type**: Filter by operation category
- **Status Filter**: Show only success/failure/processing
- **Search**: Text search across details and filenames

**Log Analytics**
- **Operation Statistics**: Count by type and status
- **User Activity**: Operations per user metrics
- **Error Analysis**: Most common errors and patterns
- **Performance Metrics**: Average operation duration
- **Trend Analysis**: Operations over time graphs

#### Recent Activity Feed
- **Real-time Updates**: Live operation feed
- **Configurable Limit**: Show last N operations
- **User Context**: Filter by current user or show all
- **Operation Details**: Expandable operation information
- **Quick Actions**: Jump to related records

#### System Health Dashboard

**Service Health Monitoring**
- **Database Connectivity**: Connection pool status
- **External Services**: TTN and ANCE SEAL availability
- **Certificate Validation**: Validation service status
- **File System**: Storage space and permissions
- **Memory Usage**: JVM heap and non-heap memory
- **Thread Pool**: Active and queued tasks

**Performance Metrics**
- **Response Times**: Average API response times
- **Throughput**: Operations per minute/hour
- **Error Rates**: Percentage of failed operations
- **Resource Utilization**: CPU, memory, disk usage
- **Queue Lengths**: Pending operations in queues

**Alerting System**
- **Error Thresholds**: Alert on high error rates
- **Performance Degradation**: Slow response time alerts
- **Resource Limits**: Memory/disk space warnings
- **Service Outages**: External service unavailability
- **Certificate Expiry**: Upcoming certificate expirations

### Progress Tracking
- **Real-time Updates**: Live workflow progress
- **File-level Progress**: Individual file processing status
- **Workflow Progress**: Overall session completion
- **Error Handling**: Detailed error reporting
- **Progress Persistence**: Resume interrupted workflows

### Audit Trail
- **Complete Audit Log**: All administrative actions
- **User Session Tracking**: Login/logout events
- **Configuration Changes**: System setting modifications
- **Data Modifications**: User and certificate changes
- **Security Events**: Failed login attempts, permission changes

---

## Authentication & Authorization

### Authentication Flow
1. **Sign In**: Username/email + password
2. **JWT Token**: Secure token generation
3. **Session Management**: Token-based sessions
4. **Auto-refresh**: Token renewal mechanism

### Authorization Levels
- **ADMIN**: Full system access
- **USER**: Limited to own data and operations

### Security Features
- **Password Encryption**: BCrypt hashing
- **Credential Encryption**: Sensitive data encryption
- **CORS Configuration**: Cross-origin request handling
- **Input Validation**: Request validation and sanitization

### API Endpoints
- `POST /auth/signin` - User authentication
- `POST /auth/signup` - User registration
- `GET /auth/me` - Current user information

---

## API Endpoints

### Dashboard APIs
```
GET    /dashboard/overview           - Dashboard statistics
GET    /dashboard/users             - User list with pagination
GET    /dashboard/users/{id}        - User details
GET    /dashboard/users/{id}/sessions - User sessions
GET    /dashboard/statistics        - System statistics
GET    /dashboard/activity          - Recent activity
POST   /dashboard/users             - Create user
PUT    /dashboard/users/{id}        - Update user
PUT    /dashboard/users/{id}/credentials - Update credentials
PUT    /dashboard/users/{id}/toggle-status - Toggle user status
PUT    /dashboard/users/{id}/reset-password - Reset password
DELETE /dashboard/users/{id}        - Delete user
```

### User Management APIs
```
GET    /api/admin/users             - List users
GET    /api/admin/users/{id}        - Get user
POST   /api/admin/users             - Create user
PUT    /api/admin/users/{id}        - Update user
PUT    /api/admin/users/{id}/credentials - Update credentials
PUT    /api/admin/users/{id}/toggle-status - Toggle status
PUT    /api/admin/users/{id}/reset-password - Reset password
DELETE /api/admin/users/{id}        - Delete user
GET    /api/admin/users/statistics  - User statistics
GET    /api/admin/users/{id}/sessions - User sessions
GET    /api/admin/users/{id}/activity - User activity
```

### Certificate Management APIs
```
GET    /certificates/all            - List all certificates
GET    /certificates/types          - Supported types
GET    /certificates/{type}         - List by type
POST   /certificates/{type}/upload  - Upload certificate
GET    /certificates/{type}/{filename}/details - Certificate details
GET    /certificates/{type}/{filename}/validate - Validate certificate
DELETE /certificates/{type}/{filename} - Delete certificate
PUT    /certificates/{type}/{filename}/rename - Rename certificate
POST   /certificates/{type}/{filename}/copy - Copy certificate
GET    /certificates/users          - Users with certificates
GET    /certificates/users/{userId} - User certificate info
PUT    /certificates/users/{userId}/certificate-path - Update cert path
GET    /certificates/users/status   - Users by cert status
GET    /certificates/statistics     - Certificate statistics
GET    /certificates/health         - Service health
POST   /certificates/validate-advanced - Advanced certificate validation
GET    /certificates/{type}/{filename}/validation-report - Detailed validation report
```

### Workflow APIs
```
POST   /workflow/process-invoices   - Process invoices
GET    /workflow/download/{filename} - Download ZIP
GET    /workflow/status/{requestId} - Processing status
GET    /workflow/health             - Service health
GET    /workflow/info               - Workflow info
POST   /workflow/cleanup            - Cleanup old files
```

### TTN APIs
```
POST   /ttn/save-efact              - Save e-invoices
POST   /ttn/consult                 - Consult with stored credentials
POST   /ttn/consult-efact           - Consult with credentials
GET    /ttn/efact/{id}              - Get e-invoice by ID
GET    /ttn/health                  - Service health
```

### Operation Log APIs
```
GET    /api/admin/logs              - List operation logs with filtering
GET    /api/admin/logs/recent       - Recent operations
GET    /api/admin/logs/statistics   - Operation statistics
GET    /api/admin/logs/by-user/{userId} - User-specific operations
GET    /api/admin/logs/by-type/{type} - Operations by type
GET    /api/admin/logs/by-status/{status} - Operations by status
GET    /api/admin/logs/analytics    - Log analytics and trends
GET    /api/admin/logs/export       - Export logs to CSV/Excel
```

---

## UI Components

### Layout Components
- **AdminLayout**: Main admin template layout
- **Sidebar**: Navigation menu with role-based items
- **Header**: User info, notifications, logout
- **Breadcrumbs**: Navigation path indicator

### Data Display Components
- **DataTable**: Sortable, filterable, paginated tables
- **StatCard**: Dashboard statistic cards
- **ProgressBar**: Workflow progress indicators
- **StatusBadge**: Status indicators (Active/Inactive, Success/Failed)
- **ActivityFeed**: Real-time activity updates

### Form Components
- **UserForm**: User creation/editing form
- **CredentialsForm**: User credentials management
- **FileUpload**: Multi-file upload with validation
- **SearchBar**: Global search functionality
- **FilterPanel**: Advanced filtering options

### Modal Components
- **ConfirmDialog**: Confirmation dialogs for destructive actions
- **UserDetailModal**: User information popup
- **CertificateDetailModal**: Certificate information display
- **CertificateValidationModal**: Advanced certificate validation results
- **OperationLogModal**: Detailed operation log information
- **ProgressModal**: Workflow progress tracking
- **ValidationReportModal**: Certificate validation report viewer

### Navigation Components
- **Pagination**: Table pagination controls
- **TabNavigation**: Tabbed content organization
- **ActionMenu**: Dropdown action menus
- **QuickActions**: Floating action buttons

---

## Technical Requirements

### Frontend Framework
- **React 18+**: Modern React with hooks
- **TypeScript**: Type-safe development
- **Tailwind CSS**: Utility-first styling
- **shadcn/ui**: Component library
- **Lucide Icons**: Icon system

### State Management
- **React Query**: Server state management
- **Zustand**: Client state management
- **React Hook Form**: Form state management

### HTTP Client
- **Axios**: HTTP requests with interceptors
- **JWT Handling**: Automatic token management
- **Error Handling**: Global error boundaries

### Build Tools
- **Vite**: Fast build tool
- **ESLint**: Code linting
- **Prettier**: Code formatting
- **TypeScript**: Type checking

### Testing
- **Jest**: Unit testing
- **React Testing Library**: Component testing
- **MSW**: API mocking

### Performance
- **Code Splitting**: Route-based splitting
- **Lazy Loading**: Component lazy loading
- **Memoization**: React.memo and useMemo
- **Virtual Scrolling**: Large list optimization

### Security
- **JWT Authentication**: Secure token-based auth
- **RBAC**: Role-based access control
- **Input Sanitization**: XSS prevention
- **CSRF Protection**: Cross-site request forgery protection

### Responsive Design
- **Mobile First**: Mobile-first responsive design
- **Breakpoints**: Tailwind CSS breakpoints
- **Touch Friendly**: Touch-optimized interactions
- **Accessibility**: WCAG 2.1 compliance

---

## Implementation Notes

### Development Phases
1. **Phase 1**: Core layout and authentication
2. **Phase 2**: User management functionality
3. **Phase 3**: Certificate management
4. **Phase 4**: Workflow monitoring
5. **Phase 5**: Advanced features and optimization

### API Integration
- All endpoints return consistent JSON responses
- Error handling with proper HTTP status codes
- Pagination using standard parameters (page, size, sort)
- Search and filtering with query parameters

### Data Validation
- Frontend validation using React Hook Form + Zod
- Backend validation using Jakarta Validation
- File upload validation (type, size, format)
- Real-time validation feedback

### Error Handling
- Global error boundary for React errors
- API error interceptors for HTTP errors
- User-friendly error messages
- Retry mechanisms for failed requests

### Performance Optimization
- Debounced search inputs
- Optimistic updates for better UX
- Caching strategies for frequently accessed data
- Progressive loading for large datasets

---

## Advanced Features Implementation

### Certificate Validation Dashboard (`/admin/certificates/validation`)

#### Validation Interface
- **Bulk Validation**: Validate multiple certificates simultaneously
- **Validation Scheduler**: Automated periodic validation checks
- **Validation History**: Track validation results over time
- **Revocation Monitoring**: Real-time OCSP/CRL status monitoring
- **Expiry Alerts**: Proactive certificate expiry notifications

#### Validation Configuration
- **OCSP Settings**: Configure OCSP responder URLs and timeouts
- **CRL Settings**: Configure CRL distribution points and refresh intervals
- **Trust Store Management**: Manage trusted root certificates
- **Validation Policies**: Define validation rules and requirements
- **Cache Settings**: Configure validation result caching

### Operation Analytics Dashboard (`/admin/analytics`)

#### Analytics Features
- **Operation Trends**: Time-series analysis of operations
- **User Activity Patterns**: User behavior analysis
- **Error Pattern Analysis**: Identify common failure patterns
- **Performance Metrics**: Response time and throughput analysis
- **Resource Usage**: System resource consumption tracking

#### Reporting Features
- **Custom Reports**: Build custom operation reports
- **Scheduled Reports**: Automated report generation and delivery
- **Export Options**: CSV, Excel, PDF export formats
- **Dashboard Widgets**: Configurable dashboard components
- **Real-time Alerts**: Configurable alert thresholds

### System Configuration (`/admin/config`)

#### Configuration Management
- **Certificate Validation Config**: OCSP/CRL settings
- **Operation Log Config**: Log retention and archival settings
- **Performance Tuning**: Cache sizes, timeouts, thread pools
- **Security Settings**: Authentication and authorization policies
- **Integration Settings**: TTN and ANCE SEAL configuration

---

## Implementation Priority

### Phase 1: Core Infrastructure
1. **Basic Dashboard**: User statistics and operation counts
2. **User Management**: CRUD operations with basic filtering
3. **Certificate Management**: Upload, list, delete operations
4. **Authentication**: JWT-based login system

### Phase 2: Advanced Features
1. **Operation Logging**: Complete audit trail implementation
2. **Certificate Validation**: Advanced validation with OCSP/CRL
3. **Workflow Monitoring**: Real-time progress tracking
4. **System Health**: Service monitoring dashboard

### Phase 3: Analytics & Optimization
1. **Advanced Analytics**: Trend analysis and reporting
2. **Performance Optimization**: Caching and lazy loading
3. **Real-time Features**: WebSocket-based live updates
4. **Mobile Responsiveness**: Touch-optimized interface

### Phase 4: Enterprise Features
1. **Role-based Access Control**: Granular permissions
2. **Multi-tenant Support**: Organization-based isolation
3. **API Rate Limiting**: Request throttling and quotas
4. **Advanced Security**: 2FA, audit logging, compliance

---

