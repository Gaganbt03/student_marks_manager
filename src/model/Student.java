package model;

/**
 * Domain model representing a student and their examination result.
 * Uses encapsulation with private fields and public accessors.
 * Implements {@link ResultOperations} for total, average, and grade calculation.
 */
public class Student implements ResultOperations {

  // ---------------------------------------------------------------------------
  // Private fields (encapsulation)
  // ---------------------------------------------------------------------------

  /** University Seat Number / Roll Number — unique identifier. */
  private String usn;

  /** Full name of the student. */
  private String name;

  /** Marks obtained in subject 1 (0–100). */
  private int marks1;

  /** Marks obtained in subject 2 (0–100). */
  private int marks2;

  /** Marks obtained in subject 3 (0–100). */
  private int marks3;

  /** Sum of all three subject marks (computed). */
  private int total;

  /** Arithmetic mean of the three subject marks (computed). */
  private double average;

  /** Letter grade derived from average (computed). */
  private String grade;

  // ---------------------------------------------------------------------------
  // Constructors
  // ---------------------------------------------------------------------------

  /** Default constructor required for frameworks and manual object creation. */
  public Student() {
  }

  /**
   * Convenience constructor for creating a student with marks only.
   * Total, average, and grade are calculated automatically.
   *
   * @param usn    unique student identifier
   * @param name   student full name
   * @param marks1 marks in subject 1
   * @param marks2 marks in subject 2
   * @param marks3 marks in subject 3
   */
  public Student(String usn, String name, int marks1, int marks2, int marks3) {
    this.usn = usn;
    this.name = name;
    this.marks1 = marks1;
    this.marks2 = marks2;
    this.marks3 = marks3;
    refreshCalculatedFields();
  }

  /**
   * Full constructor including pre-computed result fields (e.g. when loading from DB).
   */
  public Student(String usn, String name, int marks1, int marks2, int marks3,
      int total, double average, String grade) {
    this.usn = usn;
    this.name = name;
    this.marks1 = marks1;
    this.marks2 = marks2;
    this.marks3 = marks3;
    this.total = total;
    this.average = average;
    this.grade = grade;
  }

  // ---------------------------------------------------------------------------
  // ResultOperations implementation
  // ---------------------------------------------------------------------------

  @Override
  public int calculateTotal() {
    return marks1 + marks2 + marks3;
  }

  @Override
  public double calculateAverage() {
    return calculateTotal() / 3.0;
  }

  @Override
  public String calculateGrade() {
    double avg = calculateAverage();
    if (avg >= 90) {
      return "A";
    } else if (avg >= 80) {
      return "B";
    } else if (avg >= 70) {
      return "C";
    } else if (avg >= 60) {
      return "D";
    } else {
      return "F";
    }
  }

  /**
   * Recalculates and stores total, average, and grade in the entity fields.
   * Call this after updating any mark value.
   */
  public void refreshCalculatedFields() {
    this.total = calculateTotal();
    this.average = calculateAverage();
    this.grade = calculateGrade();
  }

  // ---------------------------------------------------------------------------
  // Getters and setters
  // ---------------------------------------------------------------------------

  public String getUsn() {
    return usn;
  }

  public void setUsn(String usn) {
    this.usn = usn;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public int getMarks1() {
    return marks1;
  }

  public void setMarks1(int marks1) {
    this.marks1 = marks1;
  }

  public int getMarks2() {
    return marks2;
  }

  public void setMarks2(int marks2) {
    this.marks2 = marks2;
  }

  public int getMarks3() {
    return marks3;
  }

  public void setMarks3(int marks3) {
    this.marks3 = marks3;
  }

  public int getTotal() {
    return total;
  }

  public void setTotal(int total) {
    this.total = total;
  }

  public double getAverage() {
    return average;
  }

  public void setAverage(double average) {
    this.average = average;
  }

  public String getGrade() {
    return grade;
  }

  public void setGrade(String grade) {
    this.grade = grade;
  }

  @Override
  public String toString() {
    return String.format(
        "Student{usn='%s', name='%s', marks1=%d, marks2=%d, marks3=%d, total=%d, average=%.2f, grade='%s'}",
        usn, name, marks1, marks2, marks3, total, average, grade);
  }
}
