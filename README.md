# Online Quiz & Assessment System

A console-based Java + JDBC + MySQL project.

## Features
- Enter a student's name and email before starting a quiz.
- Automatically find an existing student by email or create a new student record.
- Choose Java or DBMS as the quiz subject.
- Get five randomly selected questions for each attempt (provided at least five are available for that subject).
- See the correct option and answer text for every incorrect or unanswered question after the attempt.
- Calculate the score and save each attempt against the student's database ID.

## Requirements
- JDK 17+
- MySQL Server
- MySQL Connector/J JAR

## Setup
1. Run `database/schema.sql` in MySQL Workbench.
2. Run `database/add_sample_questions.sql` in MySQL Workbench. On a clean question table, it inserts 50 Java questions and 50 DBMS questions (100 total). Re-running it skips exact matching subject/question-text pairs; it does not remove older or differently worded sample rows.
3. Open `src/com/placementquiz/DB.java` and set your MySQL username and password.
4. Put the MySQL Connector/J JAR inside the `lib` folder.
5. Open Command Prompt in this project folder and run:

```cmd
mkdir out
javac -cp "lib/*" -d out src\\com\\placementquiz\\*.java
java -cp "out;lib/*" com.placementquiz.Main
```

The program uses the email as the student's unique identifier. Re-entering an existing email reuses that student's ID; a new email creates a new student row. This basic quiz project does not implement authentication, so the `password_hash` column receives a placeholder value and no password is requested.

## Quiz behavior
The application asks MySQL for five random questions from the selected subject on every attempt (`ORDER BY RAND() LIMIT 5`). The five rows in one attempt are distinct. A later attempt runs a new random selection, so questions may repeat across attempts. The score is shown out of five; wrong and skipped answers are shown with their correct option and answer text. Each attempt is saved in the `attempts` table.

## If you previously ran the older sample files
If you previously loaded an older question bank and want exactly these 50 Java and 50 DBMS rows, clear the question table before running the current `add_sample_questions.sql`. This deletes all existing questions, including any custom questions you added:

```sql
USE online_quiz;
DELETE FROM questions;
ALTER TABLE questions AUTO_INCREMENT = 1;
```

This clears only the question bank; it does not delete students or quiz attempts. Then run `database/add_sample_questions.sql`.
