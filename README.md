# 🍱 FoodShare – Food Donation & Management System

### Turning Surplus Food into Someone's Hope ❤️

FoodShare is a full-stack web application developed using **Java, Spring Boot, MySQL, HTML, CSS, and JavaScript**. It aims to reduce food waste by connecting restaurants that have surplus food with NGOs that can distribute it to people in need.

The platform provides a centralized system where restaurants can donate surplus food, NGOs can discover and request donations, and administrators can manage users and donations.

---

## 🌟 Project Overview

Food waste is a major challenge, while many people still struggle to access sufficient food. FoodShare provides a technology-driven solution by connecting food donors with organizations that help people in need.

Through this platform:

- Restaurants can share their surplus food.
- NGOs can find available food donations and request them.
- Restaurants can manage donation requests and update their status.
- Administrators can monitor users and donations.
- Users can track the progress of food donations.

**Our Mission:** Reduce food waste and make surplus food accessible to people who need it.

---

## ✨ Key Features

### 👨‍🍳 Restaurant Module
- Restaurant registration and login.
- Create and publish food donations.
- Manage donated food details.
- View donation requests from NGOs.
- Accept or update donation statuses.
- Track donation activities.

### 🤝 NGO Module
- NGO registration and login.
- Browse available food donations.
- Request available food donations.
- View requested and accepted donations.
- Track donation status and pickup details.

### 🛡️ Admin Module
- Admin dashboard.
- View application statistics.
- Manage registered users.
- Monitor all food donations.
- Cancel or delete donations.

### 📦 Donation Tracking
- Monitor donation progress.
- View donation status updates.
- Maintain tracking history.
- Follow the donation lifecycle.

---

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot 3 | Backend framework |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Relational database |
| HTML5 | Frontend structure |
| CSS3 | Styling and responsive design |
| JavaScript | Frontend functionality |
| Maven Wrapper | Build and dependency management |
| Git & GitHub | Version control |

---

## 🏗️ Project Architecture

```text
                 FoodShare Application
                          |
             +------------+------------+
             |                         |
         Frontend                  Backend
             |                         |
       HTML / CSS / JS          Spring Boot
                                       |
                              REST API Controllers
                                       |
                              Repository Layer
                                       |
                                Spring Data JPA
                                       |
                                   MySQL
```

---

## 📂 Project Structure

```text
foodshare/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/foodshare/
│       │       ├── ApiController.java
│       │       ├── User.java
│       │       ├── Donation.java
│       │       ├── UserRepository.java
│       │       ├── DonationRepository.java
│       │       └── ...
│       │
│       └── resources/
│           ├── static/
│           │   ├── css/
│           │   ├── js/
│           │   ├── img/
│           │   ├── index.html
│           │   ├── login.html
│           │   ├── restaurant.html
│           │   ├── ngo.html
│           │   └── admin.html
│           │
│           └── application.properties
│
├── .mvn/
│   └── wrapper/
│
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## ⚙️ Installation & Setup

### 1. Prerequisites

Install the following:

- Java JDK 17 or compatible version.
- MySQL Server.
- Visual Studio Code or IntelliJ IDEA.
- Git.

**Note:** Maven does not need to be installed globally because this project includes Maven Wrapper.

### 2. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/FoodShare.git
```

Navigate to the project directory:

```bash
cd FoodShare
```

### 3. Configure MySQL Database

Start your MySQL server and create the database:

```sql
CREATE DATABASE foodshare;
```

Open:

`src/main/resources/application.properties`

Configure your database credentials:

```properties
server.port=8081

spring.datasource.url=jdbc:mysql://localhost:3306/foodshare?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
spring.jpa.show-sql=true

spring.h2.console.enabled=false
spring.jackson.serialization.write-dates-as-timestamps=false
```

Replace `YOUR_MYSQL_PASSWORD` with your MySQL password. Keep real credentials out of GitHub.

### 4. Run the Application

**Windows PowerShell:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

To build the project:

```bash
.\mvnw.cmd clean package
```

### 5. Open the Application

Open your browser:

```text
http://localhost:8081
```

If you change `server.port` in `application.properties`, use that port in your browser.

---

## 🔄 Donation Workflow

```text
Restaurant Registration
          |
          v
     Login to System
          |
          v
    Create Food Donation
          |
          v
    Donation Available
          |
          v
      NGO Login
          |
          v
   Browse Food Donations
          |
          v
    Request Donation
          |
          v
  Restaurant Accepts Request
          |
          v
   Pickup / Delivery Updates
          |
          v
    Donation Completed
```

---

## 🔐 Security & Data Management

- Role-based access for Restaurant, NGO, and Admin users.
- Login and registration functionality.
- Session token-based authentication.
- MySQL database persistence.
- Donation status management.
- Backend validation for important operations.

---

## 🎯 Learning Outcomes

By developing this project, I gained practical experience in:

- Building REST APIs using Spring Boot.
- Connecting Java applications with MySQL.
- Implementing CRUD operations using Spring Data JPA.
- Developing responsive frontend pages.
- Integrating frontend JavaScript with backend APIs.
- Implementing role-based application workflows.
- Using Maven Wrapper for project builds.
- Managing source code with Git and GitHub.

---

## 🚀 Future Enhancements

- Real-time notifications for donation requests.
- Google Maps integration for pickup locations.
- Email notifications.
- Food donation analytics and reports.
- Image uploads for food donations.
- Deployment with a cloud database.

---

## 👨‍💻 Developer

**Developed by:** Gokul

**Project:** FoodShare – Food Donation & Management System

**Domain:** Java Full Stack Development

**GitHub:** https://github.com/YOUR_USERNAME

---

## ❤️ Contributing

Contributions, suggestions, and feedback are welcome!

If you find this project useful, please consider giving it a ⭐ on GitHub.

**Together, let's reduce food waste and share happiness!** 🌱
