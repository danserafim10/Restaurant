# LaAndrei - Restaurant Management System

Aplicație JavaFX pentru gestionarea unui restaurant, cu funcționalități pentru manageri, ospătari și oaspeți.

## 🚀 Tehnologii Utilizate

- **Java 21**
- **JavaFX 21** - Interfață grafică
- **Hibernate 6.4** - ORM pentru persistență
- **PostgreSQL** - Bază de date
- **Maven** - Build tool
- **Gson** - JSON processing

## 📋 Cerințe

- Java JDK 21 sau superior
- PostgreSQL 12 sau superior
- Maven 3.6+ (sau folosește Maven Wrapper inclus)

## ⚙️ Configurare

### 1. Baza de date

Creează baza de date PostgreSQL:

```sql
CREATE DATABASE restaurant_laandrei;
```

Rulează scripturile SQL pentru inițializare:

```bash
psql -U postgres -d restaurant_laandrei -f setup_database.sql
```

### 2. Configurare conexiune

**Opțiunea 1 (Recomandată):** Copiază `.env.example` în `.env` și actualizează cu datele tale:

```bash
cp .env.example .env
# Editează .env și adaugă parola ta PostgreSQL
```

**Opțiunea 2:** Editează direct `src/main/resources/META-INF/persistence.xml`:

```xml
<property name="jakarta.persistence.jdbc.url" value="jdbc:postgresql://localhost:5432/restaurant_laandrei"/>
<property name="jakarta.persistence.jdbc.user" value="postgres"/>
<property name="jakarta.persistence.jdbc.password" value="your_password_here"/>
```

**⚠️ Important:** Actualizează `your_password_here` cu parola ta PostgreSQL!

### 3. Utilizatori de test

La prima rulare, aplicația creează automat:

- **Manager:** `admin` / `pass123`
- **Ospătar:** `waiter` / `pass123`
- **Oaspete:** Acces fără autentificare

## 🏃 Rulare

### Cu Maven Wrapper (recomandat):

```bash
.\mvnw clean javafx:run
```

### Cu Maven instalat:

```bash
mvn clean javafx:run
```

## 📁 Structură Proiect

```
src/main/java/org/example/laandrei/
├── model/          # Entități JPA (User, Masa, Comanda, etc.)
├── repository/     # Repository-uri pentru acces la date
├── service/        # Logica de business
├── view/           # View-uri JavaFX (LoginView, ManagerView, WaiterView, GuestView)
└── Launcher.java   # Entry point
```

## 🔑 Funcționalități

- ✅ Autentificare utilizatori (Manager, Ospătar, Oaspete)
- ✅ Gestionare mese și comenzi
- ✅ Gestionare produse (Mâncare și Băuturi)
- ✅ Sistem de oferte
- ✅ Import/export JSON
- ✅ Persistență date cu JPA/Hibernate

## 📝 Licență

Proiect academic - Facultate
