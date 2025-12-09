# 🍕 Food Delivery System

> Maisto užsakymo ir valdymo sistema - Kursinis darbas  
> Programavimo technologijos | VGTU

[![Java](https://img.shields.io/badge/Java-11%2B-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 📋 Apie projektą

**Food Delivery System** - tai pilnai funkcionali maisto užsakymo ir valdymo sistema (kaip Wolt/Bolt Food), realizuota kaip kursinis darbas.

### ✨ Pagrindinės funkcijos

- 🔐 **Autentifikacija** su role-based access control (JWT)
- 👥 **4 vartotojų tipai**: Administratoriai, Restoranų savininkai, Klientai, Vairuotojai
- 🏪 **Restoranų valdymas** su meniu ir užsakymų sistema
- 📦 **Užsakymų sistema** su real-time status tracking
- 💬 **Susirašinėjimas** tarp vartotojų
- ⭐ **Atsiliepimų sistema** su rating
- 💰 **Dinaminės kainos** pagal laiką (#13)
- 🎁 **Bonus taškų programa** (#14)

---

## 🏗️ Architektūra

### Sistemos komponentai

```
┌─────────────────────────────────────────────────────┐
│                   Desktop (JavaFX)                   │
│          Admin Panel + Restaurant Dashboard          │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│              Backend (Spring Boot)                   │
│         REST API + Business Logic + Security         │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│                  Database (MySQL)                    │
│                  14 Tables + Data                    │
└─────────────────────────────────────────────────────┘
                       ▲
                       │
┌──────────────────────┴──────────────────────────────┐
│              Android Application                     │
│        Customer + Driver Mobile Interface            │
└─────────────────────────────────────────────────────┘
```

### Klasių hierarchija

```java
User (abstract)
├── Administrator      // Pilnas CRUD funkcionalumas
├── RestaurantOwner   // Restorano ir meniu valdymas
├── Customer          // Užsakymai, bonus taškai
└── Driver            // Užsakymų pristatymas
```

---

## 🚀 Quick Start

### Reikalavimai

- Java 11+
- Maven 3.6+
- MySQL 8.0+
- IntelliJ IDEA / Eclipse

### 1. Clone repository

```bash
git clone https://github.com/<username>/food-delivery-system.git
cd food-delivery-system
```

### 2. Sukurti duomenų bazę

```bash
mysql -u root -p
CREATE DATABASE food_delivery_system;
USE food_delivery_system;
source database/database_schema.sql;
```

### 3. Konfigūruoti backend

```bash
cd backend/src/main/resources
cp application.properties.example application.properties
# Redaguok application.properties su savo DB credentials
```

### 4. Paleisti backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend veiks: `http://localhost:8080/api`

### 5. Testuoti su Postman

```bash
# Login
POST http://localhost:8080/api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```

---

## 📁 Projekto struktūra

```
food-delivery-system/
├── 📘 README.md                    # Šis failas
├── 🔧 GIT_SETUP.md                 # Git instrukcijos
├── 🚫 .gitignore                   # Git ignore rules
│
├── 📖 docs/                        # Dokumentacija
│   ├── PROJEKTO_APRASYMAS.md       # Pilnas aprašymas (44 KB)
│   ├── SUVESTINE.md                # Detalus vadovas
│   ├── FAILŲ_SĄRAŠAS.md           # Failų aprašymai
│   └── diagrams/
│       └── class_diagram.puml      # Klasių diagrama
│
├── 🗄️ database/                    # Duomenų bazė
│   └── database_schema.sql         # MySQL schema + testiniai duomenys
│
├── ☕ backend/                     # Spring Boot backend
│   ├── pom.xml                     # Maven dependencies
│   └── src/main/
│       ├── java/lt/vgtu/fooddelivery/
│       │   └── model/              # 20 Java klasių
│       └── resources/
│           └── application.properties.example
│
├── 🖥️ desktop/                     # JavaFX Desktop (LAB 1+2)
│   └── (sukursi vėliau)
│
└── 📱 android/                     # Android App (LAB 3)
    └── (sukursi vėliau)
```

---

## 📊 Duomenų bazė

### Schema (14 lentelių)

- `users` - Bazinė vartotojų lentelė
- `administrators`, `restaurant_owners`, `customers`, `drivers` - Paveldėjimas
- `restaurants` - Restoranai
- `dishes` - Patiekalai
- `orders`, `order_items` - Užsakymai
- `messages` - Susirašinėjimas
- `reviews` - Atsiliepimai
- `loyalty_programs` - Bonus taškai
- `price_modifiers` - Dinaminės kainos

### Testiniai vartotojai

| Username | Password | Rolė |
|----------|----------|------|
| admin | admin123 | Administratorius |
| pizzaowner | owner123 | Restorano savininkas |
| customer1 | customer123 | Klientas |
| driver1 | driver123 | Vairuotojas |

---

## 🎓 Laboratoriniai darbai

### LAB 1 - Desktop aplikacija (JavaFX)
- ✅ Klasių diagrama
- ✅ CRUD funkcionalumas
- ⚠️ GUI komponentai (darau)

### LAB 2 - DB integracija
- ✅ Duomenų bazės schema
- ⚠️ Repository klasės (darau)
- ⚠️ Service layer (darau)

### LAB 3 - REST API
- ⚠️ REST Controllers (darau)
- ⚠️ Android aplikacija (darau)
- ⚠️ Retrofit integracija (darau)

---

## 📋 Reikalavimų įgyvendinimas

| # | Reikalavimas | Status | Implementacija |
|---|--------------|--------|----------------|
| 1 | Autentifikacija, roles | ✅ | User.java, JWT |
| 2 | 4 tipai, paveldėjimas | ✅ | User → 4 subklasės |
| 3 | Admin CRUD | ✅ | Administrator.java |
| 4 | Filtravimas | ✅ | filterUsers/Orders() |
| 5 | Restoranai valdo patiekalus | ✅ | Restaurant.java |
| 6 | Susirašinėjimas | ✅ | Message.java |
| 7 | Klientai užsisako | ✅ | Customer.placeOrder() |
| 8 | Vairuotojai pristato | ✅ | Driver.acceptOrder() |
| 9 | Susirašinėjimas | ✅ | Message sistema |
| 10 | Atsiliepimai | ✅ | Review.java |
| 11 | Paskyrų kūrimas | ⚠️ | REST endpoints |
| 12 | Užsakymų istorija | ✅ | viewOrderHistory() |
| 13 | Dinaminės kainos | ✅ | PriceModifier.java |
| 14 | Bonus taškai | ✅ | LoyaltyProgram.java |

---

## 🛠️ Technologijos

### Backend
- **Java 11** - Programming language
- **Spring Boot 2.7.18** - Framework
- **Spring Data JPA** - ORM
- **Spring Security** - Authentication
- **JWT** - Tokenai
- **MySQL 8.0** - Database
- **Maven** - Build tool

### Frontend
- **JavaFX 17+** - Desktop UI
- **Android** - Mobile app
- **Retrofit 2** - HTTP client

### Tools
- **IntelliJ IDEA** - IDE
- **MySQL Workbench** - DB management
- **Postman** - API testing
- **Git** - Version control

---

## 📚 Dokumentacija

Visa detalių dokumentacija yra `docs/` kataloge:

- [📖 PROJEKTO_APRASYMAS.md](docs/PROJEKTO_APRASYMAS.md) - **SVARBIAUSIAS!** Pilnas aprašymas su kodu
- [📘 SUVESTINE.md](docs/SUVESTINE.md) - Žingsnis po žingsnio instrukcijos
- [📋 FAILŲ_SĄRAŠAS.md](docs/FAILŲ_SĄRAŠAS.md) - Visi failai su aprašymais
- [🔧 GIT_SETUP.md](GIT_SETUP.md) - Git workflow instrukcijos

---

## 🤝 Contributing

Šis projektas yra kursinis darbas, bet jei nori pridėti features:

1. Fork projektą
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit pakeitimus (`git commit -m 'Add: Amazing feature'`)
4. Push į branch (`git push origin feature/AmazingFeature`)
5. Atidaryti Pull Request

---

## 📝 License

Distributed under the MIT License. See `LICENSE` for more information.

---

## 👤 Autorius

**Vardas Pavardė**
- Grupė: [kodas]
- Email: [email]
- GitHub: [@username](https://github.com/username)

---

## 🙏 Acknowledgments

- VGTU - Vilniaus Gedimino Technikos Universitetas
- Programavimo technologijos kursas
- Dr. Jūratė Janutėnaitė-Bogdanienė

---

## 📞 Support

Jei kyla klausimų:
- 📖 Skaityk [PROJEKTO_APRASYMAS.md](docs/PROJEKTO_APRASYMAS.md)
- 🐛 Atidaryti [Issue](https://github.com/username/food-delivery-system/issues)
- 📧 Rašyti email

---

**Made with ❤️ by VGTU student | 2024**
