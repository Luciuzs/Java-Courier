# 🔧 GIT SETUP INSTRUKCIJOS

## 📦 Kas jau padaryta?

✅ Git repositorija inicializuota  
✅ `.gitignore` sukurtas (sensitive failai nepatenka į Git)  
✅ Projekto struktūra sukurta  
✅ Visi failai nukopijuoti  

---

## 🚀 QUICK START - Lokaliai

### 1. Patikrinti kas bus commit'inta

```bash
cd food-delivery-system
git status
```

### 2. Pridėti failus į staging

```bash
# Pridėti visus failus
git add .

# ARBA pridėti po vieną (rekomenduojama)
git add .gitignore
git add README.md
git add docs/
git add database/
git add backend/
```

### 3. Commit'inti

```bash
git commit -m "Initial commit: Project structure and model classes"
```

### 4. Pakeisti branch į 'main' (rekomenduojama)

```bash
git branch -M main
```

---

## 🌐 GITHUB SETUP - Upload į GitHub

### Variantas A: Per GitHub Web Interface

1. **Eik į GitHub.com**
   - Prisijunk prie paskyros
   - Spausk "New repository" (žalias mygtukas)

2. **Sukurk repository**
   - Repository name: `food-delivery-system`
   - Description: `Maisto užsakymo sistema - Kursinis darbas`
   - Public arba Private (tavo pasirinkimas)
   - **NESPAUSK** "Initialize with README" (mes jau turime)
   - **NESPAUSK** "Add .gitignore" (mes jau turime)
   - Click "Create repository"

3. **Sujunk lokalią repo su GitHub**

```bash
# Pakeisk <username> į savo GitHub username
git remote add origin https://github.com/<username>/food-delivery-system.git

# Push į GitHub
git push -u origin main
```

### Variantas B: Per GitHub CLI (jei turi)

```bash
# Sukurti repo ir push vienu metu
gh repo create food-delivery-system --public --source=. --remote=origin --push
```

---

## 📁 KAS BUS COMMIT'INTA?

### ✅ COMMIT'INAMA (rodoma GitHub'e):

```
✅ README.md
✅ .gitignore
✅ docs/
   ✅ PROJEKTO_APRASYMAS.md
   ✅ SUVESTINE.md
   ✅ FAILŲ_SĄRAŠAS.md
   ✅ diagrams/class_diagram.puml
✅ database/
   ✅ database_schema.sql
✅ backend/
   ✅ pom.xml
   ✅ src/main/java/**/*.java (visos Java klasės)
   ✅ src/main/resources/application.properties.example
```

### ❌ NEBUS COMMIT'INAMA (lokalu):

```
❌ .idea/ (IntelliJ IDEA)
❌ target/ (Maven build)
❌ *.class (compiled files)
❌ *.log (log files)
❌ application.properties (su tikrais credentials)
❌ .env (environment variables)
❌ uploads/ (user data)
```

---

## 🔐 SENSITIVE DATA APSAUGA

### ⚠️ LABAI SVARBU!

**NIEKADA** necommit'ink šių dalykų:

1. **Real credentials:**
   ```
   ❌ application.properties su tikrais passwords
   ❌ .env failai
   ❌ database credentials
   ```

2. **Secret keys:**
   ```
   ❌ JWT secret keys
   ❌ API keys
   ❌ SSL certificates
   ```

3. **Personal data:**
   ```
   ❌ User uploads
   ❌ Database dumps su real data
   ```

### ✅ Vietoj to commit'ink:

```
✅ application.properties.example (šablonas)
✅ .env.example (šablonas)
✅ README su instrukcijomis
```

---

## 📝 GIT WORKFLOW

### Kasdieninis workflow:

```bash
# 1. Patikrinti pakeitimus
git status

# 2. Peržiūrėti kas pasikeitė
git diff

# 3. Pridėti failus
git add .

# 4. Commit'inti su aprašymu
git commit -m "Add: User authentication with JWT"

# 5. Push į GitHub
git push origin main
```

### Commit message pavyzdžiai:

```bash
# Features
git commit -m "Add: Customer loyalty program implementation"
git commit -m "Add: Dynamic pricing based on time"

# Fixes
git commit -m "Fix: Order status validation logic"
git commit -m "Fix: Database connection pool leak"

# Updates
git commit -m "Update: Restaurant CRUD operations"
git commit -m "Update: Documentation with API endpoints"

# Refactor
git commit -m "Refactor: Extract price calculation to service"

# Documentation
git commit -m "Docs: Add sequence diagrams"
```

---

## 🌿 BRANCHING STRATEGY

### Rekomenduojama struktūra:

```bash
main (arba master)
├── develop
├── feature/user-authentication
├── feature/order-management
├── feature/restaurant-crud
└── fix/database-connection
```

### Kaip kurti branch'us:

```bash
# Sukurti naują feature branch
git checkout -b feature/javafx-ui

# Daryti pakeitimus...
git add .
git commit -m "Add: JavaFX login window"

# Merge atgal į main
git checkout main
git merge feature/javafx-ui

# Push
git push origin main
```

---

## 🔍 PATIKRINTI KAS IGNORE'inama

```bash
# Pamatyt kokius failus Git ignoruoja
git status --ignored

# Patikrinti ar failas bus ignore'intas
git check-ignore -v filename.txt
```

---

## 📊 PROJEKTO STATISTIKA

```bash
# Kiek failų commit'inta
git ls-files | wc -l

# Commit istorija
git log --oneline

# Kas pakeitė failą
git log --follow filename.java

# Projekto dydis
git count-objects -vH
```

---

## ⚡ USEFUL COMMANDS

```bash
# Atšaukti uncommitted pakeitimus
git restore filename.java

# Atšaukti paskutinį commit (bet išlaikyti pakeitimus)
git reset --soft HEAD~1

# Atšaukti paskutinį commit (ir išmesti pakeitimus)
git reset --hard HEAD~1

# Pamatyti remote URL
git remote -v

# Update iš GitHub
git pull origin main

# Clone repository
git clone https://github.com/<username>/food-delivery-system.git
```

---

## 🎯 CHECKLIST PRIEŠ PUSH

### Prieš push'inant į GitHub patikrink:

- [ ] `git status` - ar nėra sensitive failų?
- [ ] Ar `application.properties` yra `.gitignore`?
- [ ] Ar nėra `.env` failų staging'e?
- [ ] Ar commit message aiškus?
- [ ] Ar kodas compile'ina?
- [ ] Ar nėra hardcoded passwords?

---

## 🆘 COMMON PROBLEMS

### Problem 1: "Large files detected"

```bash
# Jei per daug didelį failą bandai commit'inti
# Solution: Pridėk į .gitignore
echo "large-file.zip" >> .gitignore
git rm --cached large-file.zip
```

### Problem 2: "Authentication failed"

```bash
# GitHub nebepriima password authentication
# Solution: Naudok Personal Access Token
# 1. GitHub Settings → Developer Settings → Personal Access Tokens
# 2. Generate new token
# 3. Use token as password
```

### Problem 3: "Accidentally committed sensitive data"

```bash
# LABAI SVARBU - jei accidentally commit'inai password!
# 1. Remove from Git history
git filter-branch --force --index-filter \
  "git rm --cached --ignore-unmatch application.properties" \
  --prune-empty --tag-name-filter cat -- --all

# 2. Force push
git push origin --force --all

# 3. PAKEISK PASSWORD IN DATABASE!
```

---

## 📚 LEARN MORE

- Git Documentation: https://git-scm.com/doc
- GitHub Guides: https://guides.github.com/
- Git branching: https://learngitbranching.js.org/
- .gitignore templates: https://github.com/github/gitignore

---

## ✅ NEXT STEPS

1. **Setup lokaliai:**
   ```bash
   cd /home/claude/food-delivery-system
   git add .
   git commit -m "Initial commit"
   git branch -M main
   ```

2. **Sukurk GitHub repository:**
   - Eik į github.com/new
   - Sukurk "food-delivery-system"

3. **Push į GitHub:**
   ```bash
   git remote add origin https://github.com/<username>/food-delivery-system.git
   git push -u origin main
   ```

4. **Development workflow:**
   - Kurkis feature branch'us
   - Commit'ink dažnai
   - Push į GitHub reguliariai

---

**SĖKMĖS! 🚀**

Jei kyla klausimų - rašyk! 😊
