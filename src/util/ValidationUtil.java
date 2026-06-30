package util;

import model.Student;

/**
 * Validates student input before persistence or calculation.
 * Keeps validation logic out of the UI and service layers (single responsibility).
 */
public final class ValidationUtil {

  public static final int MIN_MARK = 0;
  public static final int MAX_MARK = 100;
  public static final int MAX_USN_LENGTH = 20;
  public static final int MAX_NAME_LENGTH = 100;

  private ValidationUtil() {
  }

  /**
   * Validates a complete student record for save or update operations.
   *
   * @param student student entity built from user input
   * @throws IllegalArgumentException when any field fails validation
   */
  public static void validateForSaveOrUpdate(Student student) {
    if (student == null) {
      throw new IllegalArgumentException("Student data is missing.");
    }
    validateUsn(student.getUsn());
    validateName(student.getName());
    validateMark(student.getMarks1(), "Marks 1");
    validateMark(student.getMarks2(), "Marks 2");
    validateMark(student.getMarks3(), "Marks 3");
  }

  /**
   * Validates only the mark fields (used by Calculate).
   *
   * @param marks1 marks in subject 1
   * @param marks2 marks in subject 2
   * @param marks3 marks in subject 3
   * @throws IllegalArgumentException when any mark is invalid
   */
  public static void validateMarks(int marks1, int marks2, int marks3) {
    validateMark(marks1, "Marks 1");
    validateMark(marks2, "Marks 2");
    validateMark(marks3, "Marks 3");
  }

  /**
   * Validates USN / Roll Number format and length.
   */
  public static void validateUsn(String usn) {
    if (usn == null || usn.isBlank()) {
      throw new IllegalArgumentException("USN / Roll Number cannot be empty.");
    }
    String trimmed = usn.trim();
    if (trimmed.length() > MAX_USN_LENGTH) {
      throw new IllegalArgumentException("USN / Roll Number must not exceed " + MAX_USN_LENGTH + " characters.");
    }
    if (!trimmed.matches("[A-Za-z0-9\\-_/]+")) {
      throw new IllegalArgumentException(
          "USN / Roll Number may contain only letters, digits, hyphen, underscore, or slash.");
    }
  }

  /**
   * Validates student name.
   */
  public static void validateName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Student name cannot be empty.");
    }
    String trimmed = name.trim();
    if (trimmed.length() > MAX_NAME_LENGTH) {
      throw new IllegalArgumentException("Student name must not exceed " + MAX_NAME_LENGTH + " characters.");
    }
    if (!trimmed.matches("[A-Za-z\\s.'\\-]+")) {
      throw new IllegalArgumentException(
          "Student name may contain only letters, spaces, period, apostrophe, or hyphen.");
    }
  }

  /**
   * Parses and validates a mark from raw text input.
   *
   * @param rawText   value from a JTextField
   * @param fieldName label used in error messages
   * @return validated mark
   */
  public static int parseMark(String rawText, String fieldName) {
    if (rawText == null || rawText.isBlank()) {
      throw new IllegalArgumentException(fieldName + " is required.");
    }
    String trimmed = rawText.trim();
    if (trimmed.contains(".") || trimmed.contains(",")) {
      throw new IllegalArgumentException(fieldName + " must be a whole number between 0 and 100.");
    }
    try {
      int mark = Integer.parseInt(trimmed);
      validateMark(mark, fieldName);
      return mark;
    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException(fieldName + " must be a valid whole number between 0 and 100.");
    }
  }

  /**
   * Validates a single mark is within the allowed range.
   */
  public static void validateMark(int mark, String fieldName) {
    if (mark < MIN_MARK || mark > MAX_MARK) {
      throw new IllegalArgumentException(
          fieldName + " must be between " + MIN_MARK + " and " + MAX_MARK + ".");
    }
  }
}
