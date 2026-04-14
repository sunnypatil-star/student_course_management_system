# Student Course Management System (SCMS)
## Java + PostgreSQL (JDBC) — Complete Reference

---

## Project Structure

```
scms/
├── pom.xml
├── sql/
│   └── 01_setup.sql              ← DB + tables + stored procedure + function + sample data
└── src/main/
    ├── resources/
    │   └── db.properties
    └── java/com/scms/
        ├── Main.java
        ├── config/
        │   └── DBConfig.java     ← 3 connection methods + HikariCP pool
        ├── model/
        │   ├── Student.java
        │   ├── Course.java
        │   └── Enrollment.java
        ├── dao/
        │   ├── StudentDAO.java   ← Statement, PreparedStatement, batch
        │   ├── CourseDAO.java    ← PreparedStatement CRUD
        │   └── EnrollmentDAO.java← CallableStatement, transactions, savepoints
        ├── service/
        │   ├── StudentService.java
        │   ├── CourseService.java
        │   └── EnrollmentService.java
        ├── ui/
        │   ├── AdminMenu.java
        │   └── StudentMenu.java
        └── util/
            ├── ConsoleHelper.java
            └── MetadataDemo.java ← DB metadata, ResultSet metadata, pool comparison
```

---

## Step 1 — Install PostgreSQL

### Ubuntu / Debian
```bash
sudo apt update
sudo apt install -y postgresql postgresql-contrib
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

### macOS (Homebrew)
```bash
brew install postgresql@15
brew services start postgresql@15
```

### Windows
Download installer from https://www.postgresql.org/download/windows/
Default port: 5432, set a password for `postgres` user during install.

---

## Step 2 — Create Database & Schema

```bash
# Connect as postgres superuser
sudo -u postgres psql

# OR on macOS/Windows
psql -U postgres
```

```bash
# Run the setup script
psql -U postgres -f sql/01_setup.sql
```

**OR paste manually:**
```sql
CREATE DATABASE studentdb;
\c studentdb

CREATE TABLE students (
    id    SERIAL PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    dob   DATE NOT NULL
);

CREATE TABLE courses (
    id      SERIAL PRIMARY KEY,
    name    VARCHAR(150) NOT NULL,
    credits INT NOT NULL CHECK (credits > 0)
);

CREATE TABLE enrollments (
    id         SERIAL PRIMARY KEY,
    student_id INT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    course_id  INT NOT NULL REFERENCES courses(id)  ON DELETE CASCADE,
    grade      NUMERIC(4,2) CHECK (grade >= 0 AND grade <= 100),
    UNIQUE (student_id, course_id)
);
```

---

## Step 3 — Stored Procedure & Function

```sql
\c studentdb

-- Stored Procedure: assign_grade
CREATE OR REPLACE PROCEDURE assign_grade(
    p_student_id INT,
    p_course_id  INT,
    p_grade      NUMERIC
)
LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM enrollments
        WHERE student_id = p_student_id AND course_id = p_course_id
    ) THEN
        RAISE EXCEPTION 'Student % not enrolled in course %', p_student_id, p_course_id;
    END IF;
    UPDATE enrollments
    SET grade = p_grade
    WHERE student_id = p_student_id AND course_id = p_course_id;
END;
$$;

-- Function: get_student_avg (GPA)
CREATE OR REPLACE FUNCTION get_student_avg(p_student_id INT)
RETURNS NUMERIC
LANGUAGE plpgsql AS $$
DECLARE
    v_avg NUMERIC;
BEGIN
    SELECT AVG(grade) INTO v_avg
    FROM enrollments
    WHERE student_id = p_student_id AND grade IS NOT NULL;
    RETURN COALESCE(ROUND(v_avg, 2), 0);
END;
$$;
```

**Test in psql:**
```sql
-- Test procedure
CALL assign_grade(1, 2, 88.5);

-- Test function
SELECT get_student_avg(1);
```

---

## Step 4 — Configure Database Connection

Edit `src/main/resources/db.properties`:
```properties
db.host=localhost
db.port=5432
db.name=studentdb
db.user=postgres
db.password=YOUR_PASSWORD_HERE
db.url=jdbc:postgresql://localhost:5432/studentdb
```

Also update the constants in `DBConfig.java`:
```java
private static final String USER     = "postgres";
private static final String PASSWORD = "YOUR_PASSWORD_HERE";
```

---

## Step 5 — Build & Run

### Prerequisites
- Java 17+
- Maven 3.8+

```bash
# Check versions
java -version
mvn -version

# Build fat JAR (includes all dependencies)
cd scms
mvn clean package -q

# Run
java -jar target/scms-jar-with-dependencies.jar
```

### Without Maven (manual compile)
```bash
# Download PostgreSQL driver + HikariCP JARs to lib/
# postgresql-42.7.3.jar
# HikariCP-5.1.0.jar
# slf4j-simple-2.0.12.jar
# slf4j-api-2.0.12.jar

javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" com.scms.Main
```

---

## JDBC Concepts Reference

### Connection Method 1 — URL + Username/Password
```java
Connection con = DriverManager.getConnection(
    "jdbc:postgresql://localhost:5432/studentdb",
    "postgres",
    "password"
);
```

### Connection Method 2 — Single JDBC URL
```java
Connection con = DriverManager.getConnection(
    "jdbc:postgresql://localhost:5432/studentdb?user=postgres&password=password"
);
```

### Connection Method 3 — JDBC URL + Properties
```java
Properties props = new Properties();
props.setProperty("user", "postgres");
props.setProperty("password", "password");
props.setProperty("ssl", "false");
Connection con = DriverManager.getConnection(
    "jdbc:postgresql://localhost:5432/studentdb", props
);
```

### Statement (basic SELECT)
```java
Statement stmt = con.createStatement();
ResultSet rs = stmt.executeQuery("SELECT * FROM students");
```

### PreparedStatement (INSERT/UPDATE — prevents SQL injection)
```java
PreparedStatement ps = con.prepareStatement(
    "INSERT INTO students (name, email, dob) VALUES (?, ?, ?)"
);
ps.setString(1, "Alice");
ps.setString(2, "alice@uni.edu");
ps.setDate(3, Date.valueOf(LocalDate.of(2001, 3, 15)));
ps.executeUpdate();
```

### CallableStatement (stored procedure)
```java
CallableStatement cs = con.prepareCall("CALL assign_grade(?, ?, ?)");
cs.setInt(1, studentId);
cs.setInt(2, courseId);
cs.setBigDecimal(3, grade);
cs.execute();
```

### CallableStatement (function with return value)
```java
CallableStatement cs = con.prepareCall("{ ? = CALL get_student_avg(?) }");
cs.registerOutParameter(1, Types.NUMERIC);
cs.setInt(2, studentId);
cs.execute();
BigDecimal gpa = cs.getBigDecimal(1);
```

### Batch Insert
```java
con.setAutoCommit(false);
PreparedStatement ps = con.prepareStatement(
    "INSERT INTO students (name, email, dob) VALUES (?, ?, ?)"
);
for (Student s : students) {
    ps.setString(1, s.getName());
    ps.setString(2, s.getEmail());
    ps.setDate(3, Date.valueOf(s.getDob()));
    ps.addBatch();          // queue it
}
int[] results = ps.executeBatch();  // fire all at once
con.commit();
```

### Transaction with Savepoints
```java
con.setAutoCommit(false);
for (int courseId : courseIds) {
    Savepoint sp = con.setSavepoint("sp_course_" + courseId);
    try {
        // ... enroll ...
        con.commit();
    } catch (SQLException e) {
        con.rollback(sp);    // only undo this one enrollment
    }
}
con.commit();
```

---

## Sample Output

### Startup
```
╔══════════════════════════════════════════════════════╗
║      STUDENT COURSE MANAGEMENT SYSTEM (SCMS)        ║
║           Java + PostgreSQL (JDBC)                   ║
╚══════════════════════════════════════════════════════╝

[Pool] HikariCP initialized - max size: 10

  ══════════════════════════════════════
    STUDENT COURSE MANAGEMENT SYSTEM
  ══════════════════════════════════════
  1. Admin Portal
  2. Student Portal
  0. Exit

  Select role:
```

### View All Students (Admin)
```
  +──────+──────────────────────+──────────────────────────────+──────────────+
  | ID   | Name                 | Email                        | DOB          |
  +──────+──────────────────────+──────────────────────────────+──────────────+
  | 1    | Alice Johnson        | alice@university.edu         | 2001-03-15   |
  | 2    | Bob Smith            | bob@university.edu           | 2000-07-22   |
  | 3    | Carol Williams       | carol@university.edu         | 2002-01-10   |
  +──────+──────────────────────+──────────────────────────────+──────────────+
```

### View All Enrollments
```
  +──────+──────────────────────+────────────────────────────────+────────+
  | ID   | Student              | Course                         | Grade  |
  +──────+──────────────────────+────────────────────────────────+────────+
  | 1    | Alice Johnson        | Introduction to Programming    | 88.50  |
  | 2    | Alice Johnson        | Data Structures                | 75.00  |
  | 3    | Alice Johnson        | Database Systems               | 92.00  |
  | 4    | Bob Smith            | Introduction to Programming    | 65.00  |
  | 5    | Bob Smith            | Algorithms                     | 80.00  |
  +──────+──────────────────────+────────────────────────────────+────────+
```

### Assign Grade (Stored Procedure)
```
  ══════════════════════════════════════
    ASSIGN GRADE (via Stored Procedure)
  ══════════════════════════════════════
  Student ID: 2
  Course ID: 4
  Grade (0-100): 95.5
  [CallableStatement] assign_grade executed successfully.
  ✓ Grade assigned via assign_grade() procedure.
```

### Student GPA (DB Function)
```
  ══════════════════════════════════════
    MY GPA
  ══════════════════════════════════════
  Student  : Alice Johnson (ID: 1)
  GPA      : 85.17 / 100
  (via get_student_avg() PostgreSQL function)
```

### Batch Insert
```
  Inserting 5 students in batch...
  [Batch] Inserted 5 students.
  ✓ Batch insert complete. 5/5 rows inserted.
```

### Multi-Enroll with Savepoints
```
  Processing multi-enrollment with savepoints...
  ✓ Enrolled in course 3
  ✓ Enrolled in course 4
  ✗ Skipped course 1 (duplicate key value violates unique constraint)
  [Transaction] Multi-enroll committed.
  ✓ Multi-enroll complete.
```

### Database Metadata
```
╔══════════════════════════════════════╗
║        DATABASE METADATA             ║
╚══════════════════════════════════════╝
  DB Product   : PostgreSQL
  DB Version   : 16.2
  Driver Name  : PostgreSQL JDBC Driver
  Driver Ver   : 42.7.3
  JDBC Version : 4.2
  URL          : jdbc:postgresql://localhost:5432/studentdb
  Username     : postgres
  Max Conn     : 8388607
  Transactions : true

  ── Tables in 'studentdb' ──────────
  Table: courses                    Type: TABLE
  Table: enrollments                Type: TABLE
  Table: students                   Type: TABLE
```

### ResultSet Metadata
```
╔══════════════════════════════════════╗
║       RESULTSET METADATA             ║
╚══════════════════════════════════════╝
  Total Columns: 5

  Col#  Column Name               Type Name       Precision  Nullable
  ──────────────────────────────────────────────────────────────────────────
  1     id                        int4            10         NO
  2     name                      varchar         100        NO
  3     email                     varchar         150        NO
  4     dob                       date            13         NO
  5     enrolled_courses          int8            19         YES
```

### Connection Pooling Comparison
```
╔══════════════════════════════════════╗
║    CONNECTION POOLING COMPARISON     ║
╚══════════════════════════════════════╝
  Running 20 connection cycles...

  Without pooling (DriverManager):    843 ms
  With pooling (HikariCP):             12 ms
  Speedup:                            70.3x faster
```

---

## Feature → Code Mapping

| Feature                  | Location                              | JDBC API Used            |
|--------------------------|---------------------------------------|--------------------------|
| Connection Method 1      | `DBConfig.connectMethod1()`           | `DriverManager`          |
| Connection Method 2      | `DBConfig.connectMethod2()`           | `DriverManager`          |
| Connection Method 3      | `DBConfig.connectMethod3()`           | `Properties`             |
| Connection Pooling       | `DBConfig.getPooledConnection()`      | `HikariCP`               |
| Basic SELECT             | `StudentDAO.getAllStudents()`         | `Statement`              |
| INSERT / UPDATE / DELETE | All DAOs                              | `PreparedStatement`      |
| Stored Procedure         | `EnrollmentDAO.assignGradeProcedure()`| `CallableStatement`      |
| DB Function (GPA)        | `EnrollmentDAO.getStudentGpa()`       | `CallableStatement`      |
| Batch Insert             | `StudentDAO.batchInsertStudents()`    | `addBatch/executeBatch`  |
| Transaction + Rollback   | `EnrollmentDAO.enrollStudent()`       | `commit/rollback`        |
| Savepoints               | `EnrollmentDAO.enrollMultiple()`      | `setSavepoint/rollback`  |
| DB Metadata              | `MetadataDemo.showDatabaseMetadata()` | `DatabaseMetaData`       |
| ResultSet Metadata       | `MetadataDemo.showResultSetMetadata()`| `ResultSetMetaData`      |

---

## Troubleshooting

| Error | Fix |
|-------|-----|
| `Connection refused` | PostgreSQL not running. `sudo systemctl start postgresql` |
| `password authentication failed` | Wrong password in `DBConfig.java` / `db.properties` |
| `database "studentdb" does not exist` | Run `sql/01_setup.sql` first |
| `procedure assign_grade does not exist` | Re-run the stored procedure SQL block |
| `ClassNotFoundException: org.postgresql.Driver` | JAR not on classpath; rebuild with Maven |
