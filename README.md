# 💰 Expense Tracker Application

A full-stack Expense Tracker application built using **Spring Boot**, **Firebase Firestore**, **JWT Authentication**, and **Vue.js 3**.  
This application allows users to securely track daily expenses, categorize spending, and view analytics with interactive charts.

---

## 📌 Features

### 🔐 Authentication & Security
- User registration and login
- JWT-based authentication
- Password encryption using BCrypt
- Secure REST APIs
- Token refresh mechanism

### 💸 Expense Management
- Add, update, delete expenses with real-time data
- Categorize expenses (Food, Travel, Bills, Shopping, Entertainment, etc.)
- View expense history with search and filter
- Edit expenses with modal interface
- Today's expense tracking

### 📊 Analytics Dashboard
- Real-time expense statistics
- Weekly spending trends (Chart.js line chart)
- Category-wise breakdown (doughnut chart)
- Monthly comparison (bar chart)
- Recent expenses list
- Total expense calculations

### 🎨 Modern UI/UX
- Responsive design for mobile and desktop
- Attractive date display with card design
- User profile with initials avatar
- Sidebar navigation
- Interactive charts and visualizations
- Smooth animations and transitions

### 🛡️ Authorization
- Each user can access only their own expenses
- Token-based request validation
- Secure user data isolation in Firestore

---

## 🛠️ Tech Stack

### Backend
- **Java 17/21**
- **Spring Boot 4.0.2**
- **Spring Security** with JWT
- **Firebase Admin SDK 9.2.0** (Firestore NoSQL Database)
- **JJWT 0.11.5** for token management
- **Maven** for dependency management

### Frontend
- **Vue.js 3** with Composition API
- **Vite 7.3.1** for fast development
- **Vue Router** for navigation
- **Axios** for HTTP requests with interceptors
- **Chart.js** for data visualization
- **Modern CSS** with gradients and animations

### Database
- **Firebase Firestore** (NoSQL)
  - Real-time data synchronization
  - Scalable cloud storage
  - Automatic indexing

### Tools & Services
- **Firebase Console** for database management
- **Postman** for API testing
- **Git & GitHub** for version control
- **VS Code** with extensions

---

## 🗂️ Project Structure

```
expense-tracker/
├── backend/                          # Spring Boot application
│   ├── src/main/java/com/janith/expensetracker/
│   │   ├── controller/              # REST API endpoints
│   │   │   ├── AuthController.java  # Login/Register
│   │   │   ├── ExpenseController.java # CRUD operations
│   │   │   └── HealthController.java
│   │   ├── dto/                     # Data Transfer Objects
│   │   ├── entity/                  # User & Expense models
│   │   ├── service/                 # Business logic with Firebase
│   │   ├── security/                # JWT & Security config
│   │   └── config/                  # Firebase configuration
│   └── src/main/resources/
│       ├── application.properties   # App configuration
│       └── firebase-service-account.json # (local only, gitignored)
│
└── frontend/vite-project/           # Vue.js application
    ├── src/
    │   ├── components/
    │   │   ├── layout/
    │   │   │   ├── Sidebar.vue      # Navigation with user profile
    │   │   │   └── TopBar.vue       # Header with date & stats
    │   │   └── ChartCard.vue        # Reusable chart component
    │   ├── views/
    │   │   ├── Login.vue            # Authentication
    │   │   ├── Register.vue         # User registration
    │   │   ├── Dashboard.vue        # Analytics & charts
    │   │   ├── Expenses.vue         # Expense management
    │   │   └── AddExpense.vue       # Add new expense
    │   ├── composables/
    │   │   └── useAuth.js           # Authentication composable
    │   ├── services/
    │   │   └── api.js               # Axios instance with JWT
    │   └── router/
    │       └── index.js             # Route configuration
    └── package.json
```

---

## 🚀 Getting Started

### Prerequisites
- **Java 17 or 21**
- **Node.js 20+**
- **Firebase Account** with Firestore enabled
- **Maven** (included via wrapper)

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/expense-tracker.git
   cd expense-tracker/backend
   ```

2. **Configure Firebase**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com)
   - Enable Firestore Database
   - Generate a service account key (Project Settings → Service Accounts)
   - Save as `backend/src/main/resources/firebase-service-account.json`

3. **Update application.properties** (if needed)
   ```properties
   server.port=8080
   jwt.secret=your-secret-key
   jwt.expiration=86400000
   ```

4. **Run the backend**
   ```bash
   ./mvnw spring-boot:run
   ```
   Backend runs on `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend**
   ```bash
   cd ../frontend/vite-project
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Run development server**
   ```bash
   npm run dev
   ```
   Frontend runs on `http://localhost:5173`

---

## 📡 API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user (returns JWT)

### Expenses
- `GET /api/expenses` - Get all user expenses
- `GET /api/expenses/{id}` - Get single expense
- `POST /api/expenses` - Create new expense
- `PUT /api/expenses/{id}` - Update expense
- `DELETE /api/expenses/{id}` - Delete expense

### Health Check
- `GET /api/health` - Server health status

---

## 🔑 Environment Variables

Create `.gitignore` and ensure it includes:
```
firebase-service-account.json
application-local.properties
node_modules/
target/
.env
```

---

## 🎯 Future Enhancements
- Budget planning and alerts
- Recurring expense tracking
- Export data to CSV/PDF
- Multi-currency support
- Push notifications
- Expense sharing with family members
- Receipt upload and OCR

---

## 👨‍💻 Author
**Janith**

---

## 📄 License
This project is open source and available under the [MIT License](LICENSE).

---

## 🤝 Contributing
Contributions, issues, and feature requests are welcome!  
Feel free to check the [issues page](https://github.com/yourusername/expense-tracker/issues).

---

## ⭐ Show your support
Give a ⭐️ if this project helped you!

