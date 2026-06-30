package service;

import database.DatabaseConnection;
import model.Student;
import util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for student result persistence and retrieval.
 * Encapsulates JDBC operations and keeps SQL details away from the UI.
 */
public class StudentService {

  private static final String INSERT_SQL = """
      INSERT INTO students (usn, name, marks1, marks2, marks3, total, average, grade)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?)
      """;

  private static final String SELECT_BY_USN_SQL = """
      SELECT usn, name, marks1, marks2, marks3, total, average, grade
      FROM students WHERE usn = ?
      """;

  private static final String SELECT_ALL_SQL = """
      SELECT usn, name, marks1, marks2, marks3, total, average, grade
      FROM students ORDER BY usn
      """;

  private static final String EXISTS_BY_USN_SQL = """
      SELECT 1 FROM students WHERE usn = ? LIMIT 1
      """;

  private static final String UPDATE_SQL = """
      UPDATE students
      SET name = ?, marks1 = ?, marks2 = ?, marks3 = ?, total = ?, average = ?, grade = ?
      WHERE usn = ?
      """;

  private static final String DELETE_SQL = "DELETE FROM students WHERE usn = ?";

  /**
   * Persists a new student record after validation and result calculation.
   *
   * @param student student entity to save
   * @return {@code true} when one row was inserted
   * @throws IllegalArgumentException when validation fails or USN already exists
   * @throws SQLException             on database errors
   */
  public boolean addStudent(Student student) throws SQLException {
    ValidationUtil.validateForSaveOrUpdate(student);
    student.refreshCalculatedFields();

    if (existsByUsn(student.getUsn())) {
      throw new IllegalArgumentException(
          "A student with USN '" + student.getUsn() + "' already exists. Use Update instead.");
    }

    try (Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {

      bindStudentForInsert(ps, student);
      return ps.executeUpdate() == 1;
    }
  }

  /**
   * Searches for a student by USN / Roll Number.
   *
   * @param usn unique student identifier
   * @return optional containing the student when found
   * @throws IllegalArgumentException when USN is blank
   * @throws SQLException             on database errors
   */
  public Optional<Student> findByUsn(String usn) throws SQLException {
    ValidationUtil.validateUsn(usn);

    try (Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(SELECT_BY_USN_SQL)) {

      ps.setString(1, usn.trim());

      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRowToStudent(rs));
        }
        return Optional.empty();
      }
    }
  }

  /**
   * Retrieves all student records ordered by USN.
   *
   * @return list of students (never {@code null})
   * @throws SQLException on database errors
   */
  public List<Student> findAll() throws SQLException {
    List<Student> students = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
        ResultSet rs = ps.executeQuery()) {

      while (rs.next()) {
        students.add(mapRowToStudent(rs));
      }
    }

    return students;
  }

  /**
   * Updates an existing student record identified by USN.
   *
   * @param student student with updated values
   * @return {@code true} when one row was updated
   * @throws IllegalArgumentException when validation fails
   * @throws SQLException             on database errors
   */
  public boolean updateStudent(Student student) throws SQLException {
    ValidationUtil.validateForSaveOrUpdate(student);
    student.refreshCalculatedFields();

    if (!existsByUsn(student.getUsn())) {
      return false;
    }

    try (Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {

      ps.setString(1, student.getName().trim());
      ps.setInt(2, student.getMarks1());
      ps.setInt(3, student.getMarks2());
      ps.setInt(4, student.getMarks3());
      ps.setInt(5, student.getTotal());
      ps.setDouble(6, student.getAverage());
      ps.setString(7, student.getGrade());
      ps.setString(8, student.getUsn().trim());

      return ps.executeUpdate() == 1;
    }
  }

  /**
   * Deletes a student record by USN.
   *
   * @param usn unique student identifier
   * @return {@code true} when one row was deleted
   * @throws IllegalArgumentException when USN is blank
   * @throws SQLException             on database errors
   */
  public boolean deleteStudent(String usn) throws SQLException {
    ValidationUtil.validateUsn(usn);

    try (Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {

      ps.setString(1, usn.trim());
      return ps.executeUpdate() == 1;
    }
  }

  /**
   * Checks whether a student record exists for the given USN.
   */
  public boolean existsByUsn(String usn) throws SQLException {
    if (usn == null || usn.isBlank()) {
      return false;
    }

    try (Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(EXISTS_BY_USN_SQL)) {

      ps.setString(1, usn.trim());

      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  private void bindStudentForInsert(PreparedStatement ps, Student student) throws SQLException {
    ps.setString(1, student.getUsn().trim());
    ps.setString(2, student.getName().trim());
    ps.setInt(3, student.getMarks1());
    ps.setInt(4, student.getMarks2());
    ps.setInt(5, student.getMarks3());
    ps.setInt(6, student.getTotal());
    ps.setDouble(7, student.getAverage());
    ps.setString(8, student.getGrade());
  }

  /**
   * Maps a single ResultSet row to a {@link Student} entity.
   */
  private Student mapRowToStudent(ResultSet rs) throws SQLException {
    return new Student(
        rs.getString("usn"),
        rs.getString("name"),
        rs.getInt("marks1"),
        rs.getInt("marks2"),
        rs.getInt("marks3"),
        rs.getInt("total"),
        rs.getDouble("average"),
        rs.getString("grade"));
  }
}
