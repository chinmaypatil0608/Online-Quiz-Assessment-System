package com.placementquiz;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final int QUESTIONS_PER_QUIZ = 5;

    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            System.out.println("=== ONLINE QUIZ & ASSESSMENT SYSTEM ===");

            System.out.print("Enter student name: ");
            String name = in.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Name cannot be empty.");
                return;
            }

            System.out.print("Enter student email: ");
            String email = in.nextLine().trim();
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                System.out.println("Please enter a valid email address.");
                return;
            }

            System.out.print("Subject (Java / DBMS): ");
            String subjectInput = in.nextLine().trim();
            if (!subjectInput.equalsIgnoreCase("Java") && !subjectInput.equalsIgnoreCase("DBMS")) {
                System.out.println("Please choose Java or DBMS.");
                return;
            }
            String subject = subjectInput.equalsIgnoreCase("Java") ? "Java" : "DBMS";

            StudentDAO studentDAO = new StudentDAO();
            int studentId = studentDAO.findOrCreate(name, email);
            System.out.println("Student record found/created. Student ID: " + studentId);

            List<Question> questions =
                    new QuestionDAO().findRandomBySubject(subject, QUESTIONS_PER_QUIZ);

            if (questions.size() != QUESTIONS_PER_QUIZ) {
                System.out.printf(
                        "Expected %d %s questions, but found %d. Run database/add_sample_questions.sql first.%n",
                        QUESTIONS_PER_QUIZ, subject, questions.size());
                return;
            }

            List<String> answers = new ArrayList<>();
            int score = 0;

            System.out.printf("%nStarting %s quiz. Answer A, B, C, D, or press Enter to leave it unanswered.%n",
                    subject);

            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);

                System.out.printf("%nQ%d. %s%nA. %s%nB. %s%nC. %s%nD. %s%n",
                        i + 1, q.text(), q.a(), q.b(), q.c(), q.d());

                String answer;
                while (true) {
                    System.out.print("Your answer (A/B/C/D, or Enter to skip): ");
                    answer = in.nextLine().trim().toUpperCase();

                    if (answer.isEmpty()
                            || answer.equals("A") || answer.equals("B")
                            || answer.equals("C") || answer.equals("D")) {
                        break;
                    }
                    System.out.println("Invalid choice. Enter A, B, C, D, or press Enter to skip.");
                }

                answers.add(answer);
                if (answer.equals(q.correctOption())) {
                    score++;
                }
            }

            System.out.printf("%n========== QUIZ RESULT ==========%n");
            System.out.printf("Subject: %s%nScore: %d / %d%n", subject, score, questions.size());

            boolean hasIncorrectOrUnanswered = false;
            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                String answer = answers.get(i);

                if (!answer.equals(q.correctOption())) {
                    if (!hasIncorrectOrUnanswered) {
                        System.out.printf("%n========== CORRECT ANSWERS ==========%n");
                        hasIncorrectOrUnanswered = true;
                    }

                    System.out.printf("%nQ%d. %s%nYour answer: %s%nCorrect answer: %s. %s%n",
                            i + 1, q.text(),
                            answer.isEmpty() ? "Not answered" : answer,
                            q.correctOption(), optionText(q, q.correctOption()));
                }
            }

            if (!hasIncorrectOrUnanswered) {
                System.out.println("Excellent! All five answers are correct.");
            }

            new AttemptDAO().save(studentId, subject, score, questions.size());
            System.out.printf("%nAttempt saved successfully.%n");

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            System.err.println("Check that MySQL is running and DB.java has the correct credentials.");
        }
    }

    private static String optionText(Question q, String option) {
        return switch (option) {
            case "A" -> q.a();
            case "B" -> q.b();
            case "C" -> q.c();
            case "D" -> q.d();
            default -> "Unknown option";
        };
    }
}
