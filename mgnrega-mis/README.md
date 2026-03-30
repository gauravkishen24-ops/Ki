# MGNREGA Grievance MIS

**Management Information System for MGNREGA Grievance Redressal**
Ministry of Rural Development | Government of India

---

## Architecture

```
mgnrega-mis/
├── backend/          → Spring Boot 3.2 / Java 17 REST API + WebSocket
└── frontend/         → HTML5 / Bootstrap 5 / Chart.js SaaS UI
```

## Features

### Live Dashboard
- **Real-time WebSocket** updates — grievances appear instantly without page refresh
- KPI cards: Total, Pending, Resolved, Escalated, SLA Breached, Resolution Rate
- **30-day trend chart** (submitted vs resolved)
- Category donut chart (20 grievance categories)
- District-wise bar chart (top 10 districts)
- Status pipeline funnel
- Live grievance feed & SLA breach alerts panel
- District summary table with resolution % progress bars

### Grievance Management
- **Scheme-related** categories: Job Card, Wage Delay, Unemployment Allowance, Discrimination, Bank Account, Maternity Benefit, Social Audit, etc.
- **Work-related** categories: Work Allocation, Site Conditions, Measurement Dispute, Muster Roll, Attendance, Material Procurement, Safety Violation, Contractor Misconduct
- Auto-generated grievance number format: `MG-STATEDIST26-XXXXXX`
- SLA: 30 days normal, 7 days critical
- Automatic SLA breach detection (runs every 60 seconds)
- Escalation workflow with count tracking
- Activity timeline for each grievance

### User Roles
| Role           | Access Level          |
|----------------|-----------------------|
| ADMIN          | Full system access    |
| STATE_OFFICER  | All districts in state|
| DISTRICT_OFFICER | District-level     |
| BLOCK_OFFICER  | Block-level           |
| FIELD_OFFICER  | Field operations      |
| CITIZEN        | Public portal         |

### Public Portal (No login required)
- Submit grievance form
- Track grievance by grievance number

---

## Quick Start

### Backend
```bash
cd backend
mvn spring-boot:run
```
Server starts at `http://localhost:8080`

### Frontend
Open `frontend/index.html` in browser, or serve with any static file server:
```bash
cd frontend
python3 -m http.server 3000
# Visit http://localhost:3000
```

### Demo Credentials
| Username      | Password    | Role             |
|---------------|-------------|------------------|
| admin         | Admin@123   | System Admin     |
| state_raj     | State@123   | State Officer    |
| dist_jaipur   | Dist@123    | District Officer |
| field_jaipur  | Field@123   | Field Officer    |
| block_sanganer| Block@123   | Block Officer    |

---

## API Endpoints

| Method | Endpoint                          | Auth     | Description               |
|--------|-----------------------------------|----------|---------------------------|
| POST   | /api/auth/login                   | Public   | Login                     |
| POST   | /api/grievances/submit            | Public   | Submit grievance           |
| GET    | /api/grievances/track/{num}       | Public   | Track by grievance number  |
| GET    | /api/grievances                   | Required | List all grievances        |
| PUT    | /api/grievances/{id}/update       | Required | Update grievance status    |
| GET    | /api/dashboard/stats              | Required | Dashboard statistics       |

### WebSocket Topics
| Topic                    | Description                    |
|--------------------------|--------------------------------|
| /topic/dashboard-stats   | Live stats pushed every 30s    |
| /topic/grievance-updates | New/updated grievance events   |
| /topic/sla-alerts        | SLA breach notifications       |

---

## Tech Stack

**Backend**
- Java 17 + Spring Boot 3.2
- Spring Security (JWT)
- Spring Data JPA + H2 (dev) / PostgreSQL (prod)
- Spring WebSocket (STOMP)
- Lombok

**Frontend**
- HTML5 + Bootstrap 5.3
- Chart.js 4.4
- SockJS + STOMP.js (WebSocket client)
- Bootstrap Icons

---

## Seed Data
120 sample grievances across 5 states (Rajasthan, UP, MP, Bihar, Jharkhand) are auto-loaded on startup for demo purposes.
