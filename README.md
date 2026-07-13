 # 🛒 KS Grocery - Full Stack E-Commerce Platform

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen)
![React](https://img.shields.io/badge/React-18-blue)
![Python](https://img.shields.io/badge/Python-3.11-yellow)
![FastAPI](https://img.shields.io/badge/FastAPI-ML_Service-teal)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)
![JWT](https://img.shields.io/badge/JWT-Authentication-red)
![License](https://img.shields.io/badge/License-MIT-green)

A modern **Full Stack Grocery E-Commerce Platform** developed using **Spring Boot**, **React.js**, **MySQL**, and **Python**. The application provides secure authentication, online payments, product recommendations, order tracking, and a complete admin dashboard for managing products, users, and orders.

---

# ✨ Features

## Customer Features

- User Registration & Login
- JWT Authentication
- Google OAuth Login
- GitHub OAuth Login
- Browse Products
- Search Products
- Product Categories
- Shopping Cart
- Wishlist
- Save Multiple Addresses
- Place Orders
- Razorpay Payment Integration
- Order Tracking
- Order History
- Email Notifications
- AI-based Product Recommendations

---

## Admin Features

- Dashboard
- Product Management
- Category Management
- User Management
- Order Management
- Update Order Status
- Festival Offer Management
- Sales Analytics
- Inventory Management

---

# 🏗️ System Architecture

```
                    React Frontend
                          │
                          │ REST API
                          ▼
               Spring Boot Backend
            ┌───────────┴───────────┐
            │                       │
            ▼                       ▼
        MySQL Database      Python ML Service
                                     │
                                     ▼
                          Product Recommendation

            │
            ▼
     Razorpay Payment Gateway

            │
            ▼
      Brevo Email Service
```

---

# 🛠️ Tech Stack

## Backend

- Java 17
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- Maven

---

## Frontend

- React.js
- Vite
- Axios
- React Router
- Tailwind CSS
- React Hot Toast

---

## Machine Learning

- Python
- FastAPI
- Pandas
- NumPy
- Scikit-Learn

---

## Database

- MySQL

---

## Third Party Services

- Google OAuth
- GitHub OAuth
- Razorpay Payment Gateway
- Brevo SMTP

---

# 📂 Project Structure

```
FULL-KS
│
├── KS-Backend
│   ├── src
│   ├── pom.xml
│   ├── mvnw
│   └── application.properties
│
├── KS-Frontend
│   ├── src
│   ├── public
│   ├── package.json
│   └── vite.config.js
│
├── ML-Service
│   ├── script.py
│   ├── requirements.txt
│   └── ...
│
├── .gitignore
└── README.md
```

---

# ⚙️ Prerequisites

Install the following software before running the project.

- Java 17+
- Maven
- Node.js 18+
- npm
- Python 3.10+
- MySQL 8+
- Git

---

# 🗄️ Database Setup

Login to MySQL and create the database.

```sql
CREATE DATABASE KS;
```

---

# 🔐 Configure Environment Variables

Create environment variables (or use a local `.env` file that is **not committed**).

```
DB_URL=jdbc:mysql://localhost:3306/KS
DB_USERNAME=root
DB_PASSWORD=your_password

GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret

BREVO_USERNAME=your_brevo_username
BREVO_PASSWORD=your_brevo_password

RAZORPAY_KEY_ID=your_key_id
RAZORPAY_KEY_SECRET=your_key_secret
```

---

# 🚀 Running the Backend

Navigate to backend

```bash
cd KS-Backend
```

Install dependencies

```bash
mvn clean install
```

Run the application

```bash
mvn spring-boot:run
```

or

```bash
./mvnw spring-boot:run
```

Backend will start at

```
http://localhost:8080
```

---

# 💻 Running the Frontend

Navigate to frontend

```bash
cd KS-Frontend
```

Install dependencies

```bash
npm install
```

Start the development server

```bash
npm run dev
```

Frontend runs at

```
http://localhost:5173
```

---

# 🤖 Running the ML Recommendation Service

Navigate to the ML service

```bash
cd ML-Service
```

Create a virtual environment

### Windows

```bash
python -m venv venv

venv\Scripts\activate
```

### Linux / macOS

```bash
python3 -m venv venv

source venv/bin/activate
```

Install dependencies

```bash
pip install -r requirements.txt
```

Run the service

```bash
python script.py
```

> If your ML service is implemented using FastAPI, start it with:

```bash
uvicorn main:app --reload
```

ML Service runs at

```
http://localhost:8000
```

---

# ▶️ Running the Complete Project

Start services in the following order:

### 1. MySQL

Ensure MySQL is running and the `KS` database has been created.

### 2. ML Service

```bash
cd ML-Service
python script.py
```

### 3. Spring Boot Backend

```bash
cd KS-Backend
mvn spring-boot:run
```

### 4. React Frontend

```bash
cd KS-Frontend
npm install
npm run dev
```

Open the application:

```
Frontend : http://localhost:5173

Backend : http://localhost:8080

ML Service : http://localhost:8000
```

---

# 🔑 Authentication

- JWT Authentication
- Google OAuth Login
- GitHub OAuth Login
- Role-Based Authorization

---

# 💳 Payment

Integrated with Razorpay

Features

- Secure Online Payment
- Payment Verification
- Order Creation

---

# 📧 Email Service

Email notifications are sent using Brevo SMTP.

---

# 📊 Recommendation Engine

The Python Recommendation Service provides:

- Personalized Product Recommendations
- Purchase History Analysis
- User Interaction Analysis
- Product Similarity Suggestions

---

# 📡 Sample APIs

Authentication

```
POST /register

POST /login

POST /refresh-token
```

Products

```
GET /products

GET /categories

GET /product/{id}
```

Cart

```
POST /cart

DELETE /cart/{id}
```

Wishlist

```
POST /wishlist

DELETE /wishlist/{id}
```

Orders

```
POST /place-order

GET /orders

GET /order/{id}
```

Payments

```
POST /payment/create-order
```

Admin

```
GET /admin/products

GET /admin/users

GET /admin/orders
```

---

# 📷 Screenshots

Add screenshots of:

- Home Page
- Login Page
- Product Listing
- Product Details
- Cart
- Wishlist
- Checkout
- Payment
- Order Tracking
- Admin Dashboard

---

# 🔒 Security

- Spring Security
- JWT Authentication
- OAuth2 Login
- Password Encryption
- Role-Based Access Control

---

# 🚀 Future Improvements

- Docker Support
- CI/CD Pipeline
- Kubernetes Deployment
- Coupon System
- Product Reviews
- Live Notifications
- AI Chatbot
- Demand Forecasting
- Inventory Prediction

---

# 🤝 Contributing

1. Fork the repository.

2. Create a new branch.

```bash
git checkout -b feature-name
```

3. Commit your changes.

```bash
git commit -m "Added new feature"
```

4. Push to your branch.

```bash
git push origin feature-name
```

5. Create a Pull Request.

---

# 📄 License

This project is licensed under the MIT License.

---

# 👨‍💻 Author

**Abhishek Itagi**

GitHub: https://github.com/itagiabhi2006-sys

LinkedIn: *(Add your LinkedIn profile here)*

Email: *(Add your professional email here if you want it public.)*

---

⭐ If you found this project useful, consider giving it a star on GitHub!
