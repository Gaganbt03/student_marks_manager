package model;

/**
 * Contract for result calculation operations on a student record.
 * Implemented by {@link Student} to demonstrate interface usage (mandatory requirement).
 */
public interface ResultOperations {

  /**
   * Computes the sum of marks across all three subjects.
   *
   * @return total marks (marks1 + marks2 + marks3)
   */
  int calculateTotal();

  /**
   * Computes the arithmetic mean of the three subject marks.
   *
   * @return average marks (total / 3)
   */
  double calculateAverage();

  /**
   * Derives a letter grade from the average marks.
   * Grading scale: A (>=90), B (>=80), C (>=70), D (>=60), F (&lt;60).
   *
   * @return grade letter as a String
   */
  String calculateGrade();
}
