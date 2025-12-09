# 📦 PILNAS FAILŲ SĄRAŠAS

## ✅ VISO: 25 FAILAI

---

## 📘 DOKUMENTACIJA (3 failai)

### 1. README.md
**Paskirtis:** Greita pradžia
- Kas yra projekte
- Technologijų stack'as
- Testiniai prisijungimai
- Kontaktai

### 2. SUVESTINE.md
**Paskirtis:** Detalus vadovas
- Kas padaryta (60%)
- Kas liko padaryti (40%)
- Žingsnis po žingsnio instrukcijos
- Patarimai

### 3. PROJEKTO_APRASYMAS.md (★ SVARBIAUSIAS!)
**Paskirtis:** Pilnas projekto aprašymas (44 KB)
- Sistemos architektūra
- Kodo pavyzdžiai LAB 1, 2, 3
- REST API endpoints
- JavaFX Controller pavyzdžiai
- Service/Repository pavyzdžiai
- Android kodo pavyzdžiai
**Būtina perskaityti prieš pradedant!**

---

## 🎨 DIAGRAMOS (1 failas)

### diagrams/class_diagram.puml
**Paskirtis:** Klasių diagrama PlantUML formatu
**Kaip naudoti:**
1. Eik į http://www.plantuml.com/plantuml/
2. Nukopijuok visą failo turinį
3. Sugeneruos gražią diagramą
4. Atsisiųsk PNG
5. Įdėk į ataskaitą!

**Alternatyva:** Naudok VS Code su PlantUML extension

---

## 🗄️ DUOMENŲ BAZĖ (1 failas)

### database/database_schema.sql
**Paskirtis:** Pilna MySQL schema
**Kas yra:**
- 14 lentelių
- Foreign key constraints
- Indexes
- Testiniai duomenys (4 vartotojai, 1 restoranas, 3 patiekalai)

**Kaip naudoti:**
```bash
mysql -u root -p
CREATE DATABASE food_delivery_system;
USE food_delivery_system;
source database/database_schema.sql;
```

**Testiniai vartotojai:**
- admin / admin123
- pizzaowner / owner123
- customer1 / customer123
- driver1 / driver123

---

## ☕ JAVA KLASĖS (20 failų)

### BAZINĖS KLASĖS (4 failai)

#### 1. User.java
**Abstrakti bazinė klasė**
- Paveldėjimas (Inheritance)
- CRUD metodai
- Autentifikacija (login/logout)
- Abstract method: getPermissions()

#### 2. UserRole.java
**Enum: ADMIN, RESTAURANT_OWNER, CUSTOMER, DRIVER**
- Display names
- Permission checks

#### 3. Administrator.java
**Paveldi iš User**
- Visas CRUD funkcionalumas
- Filtravimas (Reikalavimas #4)
- Žinučių redagavimas

#### 4. RestaurantOwner.java
**Paveldi iš User**
- Restoranų valdymas
- Patiekalų valdymas
- Užsakymų peržiūra

---

### KLIENTŲ IR VAIRUOTOJŲ KLASĖS (2 failai)

#### 5. Customer.java
**Paveldi iš User**
- Užsakymų kūrimas (Reikalavimas #7)
- Lojalumo taškai (Reikalavimas #14)
- Atsiliepimai (Reikalavimas #10)
- Užsakymų istorija (Reikalavimas #12)

#### 6. Driver.java
**Paveldi iš User**
- Užsakymų pristatymas (Reikalavimas #8)
- Vietos atnaujinimas
- Prieinamumo valdymas
- Užsakymų istorija (Reikalavimas #12)

---

### VERSLO LOGIKOS KLASĖS (8 failai)

#### 7. Restaurant.java
**Restoranų valdymas**
- Patiekalų CRUD (Reikalavimas #5)
- Užsakymų priėmimas
- Darbo laikas
- Vertinimas

#### 8. Dish.java
**Patiekalai**
- Dinaminės kainos (Reikalavimas #13)
- Kategorijos
- Prieinamumas

#### 9. Order.java
**Užsakymai - PAGRINDINĖ KLASĖ**
- Užsakymo statusai
- Kainų skaičiavimas
- Lojalumo taškai (Reikalavimas #14)
- Dinaminės kainos (Reikalavimas #13)
- Validacija

#### 10. OrderItem.java
**Užsakymo eilutės**
- Susieja Order ir Dish
- Kiekio valdymas
- Subtotals

#### 11. Message.java
**Susirašinėjimas (Reikalavimas #9)**
- Tarp Customer, Driver, Restaurant
- Read/unread statusas
- Timestamp

#### 12. Review.java
**Atsiliepimai (Reikalavimas #10)**
- Vertinimas 1-5
- Komentarai
- Atsakymai

#### 13. LoyaltyProgram.java
**Bonus taškai (Reikalavimas #14)**
- Taškų kaupimas
- Taškų panaudojimas
- Membership levels (Bronze/Silver/Gold/Platinum)
- Nuolaidos

#### 14. PriceModifier.java
**Dinaminės kainos (Reikalavimas #13)**
- Laiko intervalai
- Savaitės dienos
- Procentinis modifikatorius
- Validacija

---

### PAGALBINĖS KLASĖS (1 failas)

#### 15. Location.java
**GPS vieta**
- Latitude/Longitude
- Atstumo skaičiavimas (Haversine formula)

---

### ENUMERACIJOS (5 failai)

#### 16. OrderStatus.java
**Užsakymo statusai**
```
PENDING → CONFIRMED → PREPARING → READY_FOR_PICKUP 
→ PICKED_UP → IN_DELIVERY → COMPLETED / CANCELLED
```

#### 17. PaymentMethod.java
**Mokėjimo būdai**
- CASH (Grynieji)
- CARD (Kortelė)
- MOBILE_PAYMENT (Mobilus)

#### 18. RestaurantType.java
**Restoranų tipai**
- ITALIAN, CHINESE, JAPANESE, FAST_FOOD, CAFE, PIZZA, VEGETARIAN, OTHER

#### 19. DishCategory.java
**Patiekalų kategorijos**
- APPETIZER, MAIN_COURSE, DESSERT, DRINK, SIDE_DISH

#### 20. MembershipLevel.java
**Lojalumo lygiai**
- BRONZE (0-100 pts)
- SILVER (100-500 pts)
- GOLD (500-1000 pts)
- PLATINUM (1000+ pts)

---

## 📊 STATISTIKA

### Klasės su paveldėjimu:
```
User (abstract)
├── Administrator
├── RestaurantOwner
├── Customer
└── Driver
```

### Reliacijos (Kompozicija/Agregacija):
- Restaurant → Dish (One-to-Many)
- Order → OrderItem (One-to-Many, Composition)
- Customer → Order (One-to-Many)
- Restaurant → Order (One-to-Many)
- Driver → Order (One-to-Many)
- Order → Message (One-to-Many)
- Customer → LoyaltyProgram (One-to-One)

### CRUD funkcionalumas:
- ✅ Visos 15 klasių turi CRUD metodus
- ✅ CREATE: create() metodai
- ✅ READ: getters, toString()
- ✅ UPDATE: update() metodai
- ✅ DELETE: delete() metodai (soft delete)

---

## 🎯 REIKALAVIMŲ ĮGYVENDINIMAS

| # | Reikalavimas | Klasė/Failas | Metodas |
|---|--------------|--------------|---------|
| 1 | Autentifikacija | User.java | login() |
| 2 | 4 tipai, paveldėjimas | User + 4 subklasės | - |
| 3 | Admin CRUD | Administrator.java | create/read/update/delete |
| 4 | Filtravimas | Administrator.java | filterUsers(), filterOrders() |
| 5 | Restoranai valdo | Restaurant.java | addDish(), updateDish() |
| 6 | Susirašinėjimas | Restaurant.java | sendMessage() |
| 7 | Klientai užsisako | Customer.java | placeOrder() |
| 8 | Vairuotojai pristato | Driver.java | acceptOrder(), completeDelivery() |
| 9 | Susirašinėjimas | Message.java | - |
| 10 | Atsiliepimai | Review.java | validateRating() |
| 11 | Paskyrų kūrimas | Customer/Driver.java | Constructor |
| 12 | Užsakymų peržiūra | Customer/Driver.java | viewOrderHistory() |
| 13 | Dinaminės kainos | PriceModifier.java | applyModifier() |
| 14 | Bonus taškai | LoyaltyProgram.java | addPoints(), redeemPoints() |

---

## ✅ KAS JAU PADARYTA (60%)

1. ✅ Visa klasių struktūra (20 Java failų)
2. ✅ Paveldėjimas (User → 4 subklasės)
3. ✅ Kompozicija/Agregacija (Order-OrderItem, Restaurant-Dish)
4. ✅ CRUD metodai visose klasėse
5. ✅ Biznis logika (užsakymai, kainos, taškai)
6. ✅ Duomenų bazės schema (14 lentelių)
7. ✅ Testiniai duomenys
8. ✅ Klasių diagrama (PlantUML)
9. ✅ Pilna dokumentacija (44 KB)
10. ✅ Kodo pavyzdžiai (Controller, Service, Repository)

---

## ⚠️ KAS LIKO PADARYTI (40%)

### LAB 1 - JavaFX Desktop (20%)
- ⚠️ Login.fxml langas
- ⚠️ AdminDashboard.fxml
- ⚠️ RestaurantDashboard.fxml
- ⚠️ TableView komponentai
- ⚠️ FXML Controllers
- ⚠️ CSS stiliai

### LAB 2 - DB Integracija (10%)
- ⚠️ Repository interfaces (JpaRepository)
- ⚠️ Service klasės
- ⚠️ application.properties
- ⚠️ Prijungimas prie JavaFX

### LAB 3 - REST API + Android (10%)
- ⚠️ REST Controllers (@RestController)
- ⚠️ DTO klasės
- ⚠️ Android MainActivity
- ⚠️ RecyclerView adapters
- ⚠️ Retrofit setup

### Ataskaita ir diagramos (10%)
- ⚠️ ER diagrama
- ⚠️ Use Case diagrama
- ⚠️ Sequence diagramos (3+)
- ⚠️ Ekranų kopijos
- ⚠️ Ataskaitos tekstas

---

## 💡 KAIP NAUDOTI

### 1. PRADĖK NUO DOKUMENTACIJOS
```
1. Skaityk SUVESTINE.md (šis failas)
2. Skaityk PROJEKTO_APRASYMAS.md (SVARBIAUSIAS!)
3. Peržiūrėk Java klases
```

### 2. SUKURK DUOMENŲ BAZĘ
```bash
mysql -u root -p
CREATE DATABASE food_delivery_system;
USE food_delivery_system;
source database/database_schema.sql;
```

### 3. PRADĖK SPRING BOOT PROJEKTĄ
```
1. Eik į https://start.spring.io/
2. Pasirink dependencies (Web, JPA, MySQL, Security)
3. Generate ir atsisiųsk
4. Nukopijuok Java klases iš java_classes/
5. Konfigūruok application.properties
```

### 4. TESTUOK
```bash
mvn spring-boot:run
# Turėtų pasileisti ant http://localhost:8080
```

### 5. DARYKIS UI
- JavaFX Desktop (LAB 1)
- REST API (LAB 3)
- Android (LAB 3)

---

## 🎓 MOKYMOSI EILIŠKUMAS

### Diena 1: Supratimas
1. ⏱️ 1h: Skaityk visą dokumentaciją
2. ⏱️ 2h: Peržiūrėk visas Java klases
3. ⏱️ 1h: Sukurk duomenų bazę

### Diena 2-3: Backend
1. ⏱️ 3h: Spring Boot setup
2. ⏱️ 3h: Repository ir Service klasės
3. ⏱️ 2h: Testavimas

### Diena 4-5: Desktop UI
1. ⏱️ 4h: JavaFX langai
2. ⏱️ 4h: CRUD funkcionalumas

### Diena 6-7: REST API
1. ⏱️ 3h: Controllers
2. ⏱️ 3h: Testavimas su Postman

### Diena 8-9: Android
1. ⏱️ 4h: Android UI
2. ⏱️ 4h: Retrofit integracija

### Diena 10: Ataskaita
1. ⏱️ 8h: Rašymas, diagramos, screenshots

---

## 🎉 SĖKMĖS!

Tu turi viską, ko reikia kursiniam darbui. Jei kyla klausimų:
1. Skaityk PROJEKTO_APRASYMAS.md
2. Žiūrėk į klasių komentarus
3. Rašyk man - galiu padėti!

**Visa medžiaga yra:** `/mnt/user-data/outputs/`

**Atsisiųsk viską ir pradėk! 🚀**

---

## 📞 KONTAKTAI

Jei reikia pagalbos su:
- ❓ Java klasėmis → žiūrėk komentarus kode
- ❓ DB schema → žiūrėk database_schema.sql
- ❓ JavaFX → PROJEKTO_APRASYMAS.md LAB 1
- ❓ REST API → PROJEKTO_APRASYMAS.md LAB 3
- ❓ Android → PROJEKTO_APRASYMAS.md LAB 3

**Sėkmės su kursiniu darbu! 💪**
