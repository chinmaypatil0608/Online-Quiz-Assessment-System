package com.placementquiz;
public record Question(int id, String subject, String difficulty, String text,
                       String a, String b, String c, String d, String correctOption) {}
