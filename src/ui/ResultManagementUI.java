package ui;

import database.DatabaseConnection;
import model.Student;
import service.StudentService;
import util.SqlErrorMessages;
import util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

/**
 * Modern Swing GUI for the Student Result Management System.
 * Redesigned with a clean dashboard-style layout, custom styling,
 * auto-refresh, focus borders, hover animations, and reactive grade coloring.
 */
public class ResultManagementUI extends JFrame {

  private static final String[] TABLE_COLUMNS = {
      "USN", "Name", "Marks 1", "Marks 2", "Marks 3", "Total", "Average", "Grade"
  };

  // Color Palette
  private static final Color HEADER_BG = new Color(15, 23, 42);       // Slate 900
  private static final Color PANEL_BG = new Color(248, 250, 252);     // Slate 50
  private static final Color BORDER_COLOR = new Color(226, 232, 240);  // Slate 200
  private static final Color READONLY_FIELD_BG = new Color(241, 245, 249); // Slate 100

  // Form fields
  private final JTextField usnField = new JTextField();
  private final JTextField nameField = new JTextField();
  private final JTextField marks1Field = new JTextField();
  private final JTextField marks2Field = new JTextField();
  private final JTextField marks3Field = new JTextField();
  private final JTextField totalField = new JTextField();
  private final JTextField averageField = new JTextField();
  private final JTextField gradeField = new JTextField();

  // Buttons and status
  private final JButton calculateButton = new JButton("Calculate");
  private final JButton saveButton = new JButton("Save");
  private final JButton searchButton = new JButton("Search");
  private final JButton updateButton = new JButton("Update");
  private final JButton deleteButton = new JButton("Delete");
  private final JButton clearButton = new JButton("Clear");
  private final JButton loadAllButton = new JButton("Load All Records");
  
  private final JLabel statusLabel = new JLabel("Ready");
  private final JLabel dbStatusLabel = new JLabel("Database: Offline");
  private final JPanel dbStatusDot = new JPanel() {
    @Override
    protected void paintComponent(java.awt.Graphics g) {
      super.paintComponent(g);
      java.awt.Graphics2D g2d = (java.awt.Graphics2D) g;
      g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
      g2d.setColor(isConnected ? new Color(16, 185, 129) : new Color(239, 68, 68)); // emerald or crimson
      g2d.fillOval(2, 2, 10, 10);
    }
  };
  private boolean isConnected = false;

  // Table and service
  private final DefaultTableModel tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }
  };

  private final JTable studentTable = new JTable(tableModel) {
    @Override
    public java.awt.Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
      java.awt.Component c = super.prepareRenderer(renderer, row, column);
      if (!isRowSelected(row)) {
        c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
        c.setForeground(new Color(30, 41, 59));
      } else {
        c.setBackground(new Color(219, 234, 254)); // Light Blue 100
        c.setForeground(new Color(30, 64, 175));   // Dark Blue 800
      }
      return c;
    }
  };
  
  private final StudentService studentService = new StudentService();

  /** Prevents table selection events from overwriting the form during refresh. */
  private boolean suppressTableSelectionEvents;

  /**
   * Constructs the main window and wires all components.
   */
  public ResultManagementUI() {
    super("Student Result Management System");
    initializeLookAndFeel();
    buildLayout();
    configureComponents();
    registerEventHandlers();
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setMinimumSize(new Dimension(1000, 700));
    pack();
    setLocationRelativeTo(null);
  }

  /**
   * Applies look-and-feel and sets default fonts globally.
   */
  private void initializeLookAndFeel() {
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
      Font defaultFont = new Font("Segoe UI", Font.PLAIN, 13);
      java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
      while (keys.hasMoreElements()) {
        Object key = keys.nextElement();
        Object value = UIManager.get(key);
        if (value instanceof javax.swing.plaf.FontUIResource) {
          UIManager.put(key, new javax.swing.plaf.FontUIResource(defaultFont));
        }
      }
    } catch (Exception ex) {
      System.err.println("Could not set system look and feel: " + ex.getMessage());
    }
  }

  /**
   * Builds the root layout: header, form cards, buttons, status bar, and table.
   */
  private void buildLayout() {
    JPanel rootPanel = new JPanel(new BorderLayout(16, 16));
    rootPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
    rootPanel.setBackground(PANEL_BG);

    rootPanel.add(createHeaderPanel(), BorderLayout.NORTH);

    JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
    centerPanel.setOpaque(false);
    
    // Side-by-side entry form and results cards
    centerPanel.add(createWorkspacePanel(), BorderLayout.CENTER);
    
    // Buttons and status bar stacked vertically
    JPanel operationsPanel = new JPanel(new BorderLayout(0, 10));
    operationsPanel.setOpaque(false);
    operationsPanel.add(createButtonPanel(), BorderLayout.CENTER);
    operationsPanel.add(createStatusBar(), BorderLayout.SOUTH);
    centerPanel.add(operationsPanel, BorderLayout.SOUTH);
    
    rootPanel.add(centerPanel, BorderLayout.CENTER);
    rootPanel.add(createTablePanel(), BorderLayout.SOUTH);
    
    setContentPane(rootPanel);
  }

  /**
   * Creates the application title banner with database status badge.
   */
  private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(HEADER_BG);
    headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

    JLabel titleLabel = new JLabel("Student Result Management System", SwingConstants.LEFT);
    titleLabel.setForeground(Color.WHITE);
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

    JLabel subtitleLabel = new JLabel(
        "Add, search, update, and manage student results with MySQL persistence",
        SwingConstants.LEFT);
    subtitleLabel.setForeground(new Color(148, 163, 184)); // Slate 400
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

    JPanel textPanel = new JPanel(new BorderLayout(0, 4));
    textPanel.setOpaque(false);
    textPanel.add(titleLabel, BorderLayout.NORTH);
    textPanel.add(subtitleLabel, BorderLayout.SOUTH);

    // Database connection badge
    JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    badgePanel.setOpaque(false);
    
    dbStatusDot.setPreferredSize(new Dimension(14, 14));
    dbStatusDot.setOpaque(false);
    
    dbStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    dbStatusLabel.setForeground(new Color(239, 68, 68)); // default to offline red
    
    badgePanel.add(dbStatusDot);
    badgePanel.add(dbStatusLabel);

    JPanel rightAlignPanel = new JPanel(new GridBagLayout());
    rightAlignPanel.setOpaque(false);
    rightAlignPanel.add(badgePanel);

    headerPanel.add(textPanel, BorderLayout.WEST);
    headerPanel.add(rightAlignPanel, BorderLayout.EAST);
    return headerPanel;
  }

  /**
   * Groups Input Card and Results Card side-by-side.
   */
  private JPanel createWorkspacePanel() {
    JPanel workspacePanel = new JPanel(new GridBagLayout());
    workspacePanel.setOpaque(false);

    // Left Card - Student Details & Marks
    JPanel leftCard = new JPanel(new GridBagLayout());
    leftCard.setBackground(Color.WHITE);
    leftCard.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(20, 20, 20, 20)
    ));

    JLabel titleLabelLeft = new JLabel("Student Details & Marks");
    titleLabelLeft.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titleLabelLeft.setForeground(new Color(30, 41, 59));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(4, 4, 12, 4);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 3;
    gbc.weightx = 1.0;
    leftCard.add(titleLabelLeft, gbc);

    gbc.gridy = 1;
    gbc.insets = new Insets(4, 4, 4, 4);
    leftCard.add(createFieldLabel("USN / Roll Number:"), gbc);

    gbc.gridy = 2;
    gbc.insets = new Insets(0, 4, 12, 4);
    leftCard.add(usnField, gbc);

    gbc.gridy = 3;
    gbc.insets = new Insets(4, 4, 4, 4);
    leftCard.add(createFieldLabel("Student Name:"), gbc);

    gbc.gridy = 4;
    gbc.insets = new Insets(0, 4, 12, 4);
    leftCard.add(nameField, gbc);

    // Grouping marks horizontally
    gbc.gridwidth = 1;
    gbc.gridy = 5;
    gbc.weightx = 0.33;
    gbc.insets = new Insets(4, 4, 4, 4);
    leftCard.add(createFieldLabel("Marks 1:"), gbc);

    gbc.gridy = 6;
    gbc.insets = new Insets(0, 4, 4, 4);
    leftCard.add(marks1Field, gbc);

    gbc.gridx = 1;
    gbc.gridy = 5;
    leftCard.add(createFieldLabel("Marks 2:"), gbc);

    gbc.gridy = 6;
    leftCard.add(marks2Field, gbc);

    gbc.gridx = 2;
    gbc.gridy = 5;
    leftCard.add(createFieldLabel("Marks 3:"), gbc);

    gbc.gridy = 6;
    leftCard.add(marks3Field, gbc);

    // Right Card - Performance Summary
    JPanel rightCard = new JPanel(new GridBagLayout());
    rightCard.setBackground(Color.WHITE);
    rightCard.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(20, 20, 20, 20)
    ));

    JLabel titleLabelRight = new JLabel("Performance Summary");
    titleLabelRight.setFont(new Font("Segoe UI", Font.BOLD, 16));
    titleLabelRight.setForeground(new Color(30, 41, 59));

    GridBagConstraints gbcR = new GridBagConstraints();
    gbcR.insets = new Insets(4, 4, 12, 4);
    gbcR.anchor = GridBagConstraints.WEST;
    gbcR.fill = GridBagConstraints.HORIZONTAL;

    gbcR.gridx = 0;
    gbcR.gridy = 0;
    gbcR.weightx = 1.0;
    rightCard.add(titleLabelRight, gbcR);

    gbcR.gridy = 1;
    gbcR.insets = new Insets(4, 4, 4, 4);
    rightCard.add(createFieldLabel("Total Marks:"), gbcR);

    gbcR.gridy = 2;
    gbcR.insets = new Insets(0, 4, 12, 4);
    rightCard.add(totalField, gbcR);

    gbcR.gridy = 3;
    gbcR.insets = new Insets(4, 4, 4, 4);
    rightCard.add(createFieldLabel("Average Percentage (%):"), gbcR);

    gbcR.gridy = 4;
    gbcR.insets = new Insets(0, 4, 12, 4);
    rightCard.add(averageField, gbcR);

    gbcR.gridy = 5;
    gbcR.insets = new Insets(4, 4, 4, 4);
    rightCard.add(createFieldLabel("Letter Grade:"), gbcR);

    gbcR.gridy = 6;
    gbcR.insets = new Insets(0, 4, 4, 4);
    rightCard.add(gradeField, gbcR);

    // Add cards to workspace panel
    GridBagConstraints wsGbc = new GridBagConstraints();
    wsGbc.fill = GridBagConstraints.BOTH;
    wsGbc.weighty = 1.0;

    wsGbc.gridx = 0;
    wsGbc.gridy = 0;
    wsGbc.weightx = 0.60;
    workspacePanel.add(leftCard, wsGbc);

    wsGbc.gridx = 1;
    wsGbc.weightx = 0.40;
    wsGbc.insets = new Insets(0, 16, 0, 0);
    workspacePanel.add(rightCard, wsGbc);

    return workspacePanel;
  }

  private JLabel createFieldLabel(String text) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("Segoe UI", Font.BOLD, 12));
    label.setForeground(new Color(71, 85, 105)); // Slate 600
    return label;
  }

  /**
   * Creates the horizontal action button bar.
   */
  private JPanel createButtonPanel() {
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
    buttonPanel.setOpaque(false);
    buttonPanel.setBorder(new EmptyBorder(4, 0, 4, 0));

    styleActionButton(calculateButton, new Color(99, 102, 241));  // Indigo Blue
    styleActionButton(saveButton, new Color(16, 185, 129));       // Emerald Green
    styleActionButton(searchButton, new Color(245, 158, 11));     // Amber Orange
    styleActionButton(updateButton, new Color(59, 130, 246));     // Sapphire Blue
    styleActionButton(deleteButton, new Color(239, 68, 68));       // Crimson Red
    styleActionButton(clearButton, new Color(100, 116, 139));     // Slate Grey
    styleActionButton(loadAllButton, new Color(139, 92, 246));     // Royal Violet

    buttonPanel.add(calculateButton);
    buttonPanel.add(saveButton);
    buttonPanel.add(searchButton);
    buttonPanel.add(updateButton);
    buttonPanel.add(deleteButton);
    buttonPanel.add(clearButton);
    buttonPanel.add(loadAllButton);

    return buttonPanel;
  }

  /**
   * Creates the bottom status bar for feedback.
   */
  private JPanel createStatusBar() {
    JPanel statusPanel = new JPanel(new BorderLayout());
    statusPanel.setOpaque(false);
    statusPanel.setBorder(new EmptyBorder(2, 4, 0, 4));

    statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    statusLabel.setForeground(new Color(71, 85, 105)); // Slate 600
    statusPanel.add(statusLabel, BorderLayout.WEST);
    return statusPanel;
  }

  /**
   * Creates the scrollable JTable panel for all student records.
   */
  private JPanel createTablePanel() {
    JPanel tablePanel = new JPanel(new BorderLayout());
    tablePanel.setOpaque(false);
    tablePanel.setPreferredSize(new Dimension(0, 250));

    JLabel tableTitle = new JLabel("All Student Records");
    tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
    tableTitle.setForeground(new Color(30, 41, 59));
    tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 2, 8, 0));

    studentTable.setRowHeight(32);
    studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    studentTable.setAutoCreateRowSorter(true);
    studentTable.getTableHeader().setReorderingAllowed(false);
    studentTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    
    // Style table grids
    studentTable.setGridColor(BORDER_COLOR);
    studentTable.setShowHorizontalLines(true);
    studentTable.setShowVerticalLines(false);

    // Style table headers
    studentTable.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
      @Override
      public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBackground(new Color(30, 41, 59)); // Slate 800
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setHorizontalAlignment(SwingConstants.CENTER);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(71, 85, 105)));
        return this;
      }
    });

    // Set column alignments
    javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer() {
      @Override
      public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setHorizontalAlignment(SwingConstants.CENTER);
        return this;
      }
    };

    for (int i = 0; i < studentTable.getColumnCount(); i++) {
      if (i != 1) { // Left-align Student Name
        studentTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
      }
    }

    JScrollPane scrollPane = new JScrollPane(studentTable);
    scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    scrollPane.getViewport().setBackground(Color.WHITE);

    tablePanel.add(tableTitle, BorderLayout.NORTH);
    tablePanel.add(scrollPane, BorderLayout.CENTER);
    return tablePanel;
  }

  /**
   * Applies consistent flat styling to text fields with blue focus border.
   */
  private void styleTextField(JTextField field, boolean editable) {
    field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    if (editable) {
      field.setBackground(Color.WHITE);
      field.setForeground(new Color(30, 41, 59)); // Slate 800
      field.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(new Color(203, 213, 225), 1), // Slate 300
          BorderFactory.createEmptyBorder(6, 10, 6, 10)
      ));
      
      field.addFocusListener(new java.awt.event.FocusListener() {
        @Override
        public void focusGained(java.awt.event.FocusEvent e) {
          field.setBorder(BorderFactory.createCompoundBorder(
              BorderFactory.createLineBorder(new Color(59, 130, 246), 1), // Blue 500 focus
              BorderFactory.createEmptyBorder(6, 10, 6, 10)
          ));
        }
        @Override
        public void focusLost(java.awt.event.FocusEvent e) {
          field.setBorder(BorderFactory.createCompoundBorder(
              BorderFactory.createLineBorder(new Color(203, 213, 225), 1), // Slate 300
              BorderFactory.createEmptyBorder(6, 10, 6, 10)
          ));
        }
      });
    } else {
      field.setBackground(READONLY_FIELD_BG);
      field.setForeground(new Color(15, 23, 42)); // Slate 900
      field.setEditable(false);
      field.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(new Color(226, 232, 240), 1), // Slate 200
          BorderFactory.createEmptyBorder(6, 10, 6, 10)
      ));
    }
  }

  /**
   * Applies modern flat button design with active hover and press effects.
   */
  private void styleActionButton(JButton button, Color background) {
    button.setBackground(background);
    button.setForeground(Color.WHITE);
    button.setFocusPainted(false);
    button.setContentAreaFilled(false);
    button.setOpaque(true);
    button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    button.setFont(new Font("Segoe UI", Font.BOLD, 13));
    button.setPreferredSize(new Dimension(135, 38));

    Color hoverBg = getHoverColor(background);
    Color pressBg = background.darker();

    button.addMouseListener(new java.awt.event.MouseAdapter() {
      @Override
      public void mouseEntered(java.awt.event.MouseEvent e) {
        button.setBackground(hoverBg);
      }
      @Override
      public void mouseExited(java.awt.event.MouseEvent e) {
        button.setBackground(background);
      }
      @Override
      public void mousePressed(java.awt.event.MouseEvent e) {
        button.setBackground(pressBg);
      }
      @Override
      public void mouseReleased(java.awt.event.MouseEvent e) {
        if (button.getBounds().contains(e.getPoint())) {
          button.setBackground(hoverBg);
        } else {
          button.setBackground(background);
        }
      }
    });
  }

  private Color getHoverColor(Color bg) {
    int r = Math.min(255, (int) (bg.getRed() * 1.15));
    int g = Math.min(255, (int) (bg.getGreen() * 1.15));
    int b = Math.min(255, (int) (bg.getBlue() * 1.15));
    if (r == bg.getRed() && g == bg.getGreen() && b == bg.getBlue()) {
      return bg.brighter();
    }
    return new Color(r, g, b);
  }

  /**
   * Configures components settings, alignment, and styling.
   */
  private void configureComponents() {
    styleTextField(usnField, true);
    styleTextField(nameField, true);
    styleTextField(marks1Field, true);
    styleTextField(marks2Field, true);
    styleTextField(marks3Field, true);
    styleTextField(totalField, false);
    styleTextField(averageField, false);
    styleTextField(gradeField, false);

    // Results styling customizations
    totalField.setHorizontalAlignment(JTextField.CENTER);
    totalField.setFont(new Font("Segoe UI", Font.BOLD, 15));
    averageField.setHorizontalAlignment(JTextField.CENTER);
    averageField.setFont(new Font("Segoe UI", Font.BOLD, 15));
    
    gradeField.setHorizontalAlignment(JTextField.CENTER);
    gradeField.setFont(new Font("Segoe UI", Font.BOLD, 22));
  }

  /**
   * Registers button listeners and table row selection handling.
   */
  private void registerEventHandlers() {
    calculateButton.addActionListener(e -> handleCalculate());
    saveButton.addActionListener(e -> handleSave());
    searchButton.addActionListener(e -> handleSearch());
    updateButton.addActionListener(e -> handleUpdate());
    deleteButton.addActionListener(e -> handleDelete());
    clearButton.addActionListener(e -> handleClear());
    loadAllButton.addActionListener(e -> handleLoadAll());

    studentTable.getSelectionModel().addListSelectionListener(e -> {
      if (!e.getValueIsAdjusting() && !suppressTableSelectionEvents && studentTable.getSelectedRow() >= 0) {
        populateFormFromSelectedRow();
      }
    });
  }

  // ---------------------------------------------------------------------------
  // Button action handlers
  // ---------------------------------------------------------------------------

  /**
   * Calculates total, average, and grade from the three mark fields.
   */
  private void handleCalculate() {
    try {
      Student student = buildStudentFromForm(false);
      displayCalculatedResults(student);
      setStatus("Result calculated: Total=" + student.getTotal()
          + ", Average=" + String.format("%.2f", student.getAverage())
          + ", Grade=" + student.getGrade());
    } catch (IllegalArgumentException ex) {
      showError(ex.getMessage());
      focusErrorField(ex.getMessage());
    }
  }

  /**
   * Validates input and saves a new student record.
   */
  private void handleSave() {
    try {
      Student student = buildStudentFromForm(true);
      displayCalculatedResults(student);

      if (studentService.addStudent(student)) {
        refreshTableFromDatabase();
        clearFormFields();
        setStatus("Student saved successfully: " + student.getUsn());
        showInfo("Student record saved successfully.");
      } else {
        showError("Failed to save student record.");
      }
    } catch (IllegalArgumentException ex) {
      showError(ex.getMessage());
      focusErrorField(ex.getMessage());
    } catch (SQLException ex) {
      showError(SqlErrorMessages.toUserMessage(ex, "saving the record"));
      setStatus("Save failed.");
    }
  }

  /**
   * Searches for a student by USN and fills the form.
   */
  private void handleSearch() {
    try {
      String usn = usnField.getText().trim();
      ValidationUtil.validateUsn(usn);

      studentService.findByUsn(usn).ifPresentOrElse(
          student -> {
            populateFormFromStudent(student);
            setStatus("Student found: " + student.getName() + " (" + student.getUsn() + ")");
            showInfo("Student found: " + student.getName());
          },
          () -> {
            setStatus("No student found with USN: " + usn);
            showError("No student found with USN: " + usn);
            usnField.requestFocusInWindow();
            usnField.selectAll();
          });
    } catch (IllegalArgumentException ex) {
      showError(ex.getMessage());
      focusErrorField(ex.getMessage());
    } catch (SQLException ex) {
      showError(SqlErrorMessages.toUserMessage(ex, "searching"));
      setStatus("Search failed.");
    }
  }

  /**
   * Updates an existing student record in the database.
   */
  private void handleUpdate() {
    try {
      Student student = buildStudentFromForm(true);
      displayCalculatedResults(student);

      if (studentService.updateStudent(student)) {
        refreshTableFromDatabase();
        setStatus("Student updated successfully: " + student.getUsn());
        showInfo("Student record updated successfully.");
      } else {
        showError("No student found with USN: " + student.getUsn() + ". Save the record first.");
      }
    } catch (IllegalArgumentException ex) {
      showError(ex.getMessage());
      focusErrorField(ex.getMessage());
    } catch (SQLException ex) {
      showError(SqlErrorMessages.toUserMessage(ex, "updating the record"));
      setStatus("Update failed.");
    }
  }

  /**
   * Deletes the student record for the entered USN after confirmation.
   */
  private void handleDelete() {
    try {
      String usn = usnField.getText().trim();
      ValidationUtil.validateUsn(usn);

      int confirm = JOptionPane.showConfirmDialog(
          this,
          "Are you sure you want to delete the record for USN: " + usn + "?",
          "Confirm Delete",
          JOptionPane.YES_NO_OPTION,
          JOptionPane.WARNING_MESSAGE);

      if (confirm != JOptionPane.YES_OPTION) {
        return;
      }

      if (studentService.deleteStudent(usn)) {
        clearFormFields();
        refreshTableFromDatabase();
        setStatus("Student deleted successfully: " + usn);
        showInfo("Student record deleted successfully.");
      } else {
        showError("No student found with USN: " + usn);
      }
    } catch (IllegalArgumentException ex) {
      showError(ex.getMessage());
      focusErrorField(ex.getMessage());
    } catch (SQLException ex) {
      showError(SqlErrorMessages.toUserMessage(ex, "deleting the record"));
      setStatus("Delete failed.");
    }
  }

  /**
   * Clears the form and table selection.
   */
  private void handleClear() {
    clearFormFields();
    studentTable.clearSelection();
    setStatus("Form cleared.");
  }

  /**
   * Loads all records from the database and shows a summary message.
   */
  private void handleLoadAll() {
    try {
      int count = refreshTableFromDatabase();
      setStatus("Loaded " + count + " student record(s).");
      showInfo("Loaded " + count + " student record(s).");
    } catch (SQLException ex) {
      showError(SqlErrorMessages.toUserMessage(ex, "loading records"));
      setStatus("Load failed.");
    }
  }

  /**
   * Verifies database connectivity when the application starts.
   */
  private void verifyDatabaseOnStartup() {
    try {
      DatabaseConnection.testConnection();
      isConnected = true;
      dbStatusLabel.setText("Database: Connected");
      dbStatusLabel.setForeground(new Color(16, 185, 129)); // emerald green
      dbStatusDot.repaint();

      int count = refreshTableFromDatabase();
      setStatus("Connected to database. " + count + " record(s) loaded.");
    } catch (SQLException ex) {
      isConnected = false;
      dbStatusLabel.setText("Database: Offline");
      dbStatusLabel.setForeground(new Color(239, 68, 68)); // crimson red
      dbStatusDot.repaint();

      setStatus("Database connection failed.");
      showError(SqlErrorMessages.toUserMessage(ex, "connecting on startup")
          + System.lineSeparator()
          + System.lineSeparator()
          + "Run sql/schema.sql, then verify MySQL credentials in DatabaseConfig.");
    }
  }

  // ---------------------------------------------------------------------------
  // Validation and form helpers
  // ---------------------------------------------------------------------------

  /**
   * Focuses and selects the text of the field that failed validation.
   */
  private void focusErrorField(String message) {
    if (message == null) return;
    String msg = message.toLowerCase();
    if (msg.contains("usn") || msg.contains("roll number")) {
      usnField.requestFocusInWindow();
      usnField.selectAll();
    } else if (msg.contains("name")) {
      nameField.requestFocusInWindow();
      nameField.selectAll();
    } else if (msg.contains("marks 1") || msg.contains("marks1")) {
      marks1Field.requestFocusInWindow();
      marks1Field.selectAll();
    } else if (msg.contains("marks 2") || msg.contains("marks2")) {
      marks2Field.requestFocusInWindow();
      marks2Field.selectAll();
    } else if (msg.contains("marks 3") || msg.contains("marks3")) {
      marks3Field.requestFocusInWindow();
      marks3Field.selectAll();
    }
  }

  /**
   * Dynamic color shading for read-only Letter Grade based on value.
   */
  private void updateGradeColor(String grade) {
    if (grade == null || grade.trim().isEmpty()) {
      gradeField.setForeground(new Color(15, 23, 42)); // Slate 900
      gradeField.setBackground(READONLY_FIELD_BG);
      return;
    }
    String trimmed = grade.trim().toUpperCase();
    if (trimmed.equals("A") || trimmed.equals("B")) {
      gradeField.setForeground(new Color(16, 185, 129)); // Teal green
      gradeField.setBackground(new Color(240, 253, 250)); // Teal tint
    } else if (trimmed.equals("C") || trimmed.equals("D")) {
      gradeField.setForeground(new Color(245, 158, 11)); // Amber orange
      gradeField.setBackground(new Color(254, 243, 199)); // Amber tint
    } else if (trimmed.equals("F")) {
      gradeField.setForeground(new Color(239, 68, 68)); // Crimson red
      gradeField.setBackground(new Color(254, 242, 242)); // Red tint
    } else {
      gradeField.setForeground(new Color(15, 23, 42));
      gradeField.setBackground(READONLY_FIELD_BG);
    }
  }

  /**
   * Builds a {@link Student} from form fields.
   */
  private Student buildStudentFromForm(boolean requireIdentity) {
    String usn = usnField.getText().trim();
    String name = nameField.getText().trim();

    int marks1 = ValidationUtil.parseMark(marks1Field.getText(), "Marks 1");
    int marks2 = ValidationUtil.parseMark(marks2Field.getText(), "Marks 2");
    int marks3 = ValidationUtil.parseMark(marks3Field.getText(), "Marks 3");

    if (requireIdentity) {
      ValidationUtil.validateUsn(usn);
      ValidationUtil.validateName(name);
    }

    Student student = new Student();
    student.setUsn(usn);
    student.setName(name);
    student.setMarks1(marks1);
    student.setMarks2(marks2);
    student.setMarks3(marks3);
    student.refreshCalculatedFields();
    return student;
  }

  /**
   * Displays computed total, average, and grade in read-only fields.
   */
  private void displayCalculatedResults(Student student) {
    totalField.setText(String.valueOf(student.getTotal()));
    averageField.setText(String.format("%.2f", student.getAverage()));
    gradeField.setText(student.getGrade());
    updateGradeColor(student.getGrade());
  }

  /**
   * Populates the form from a {@link Student} entity.
   */
  private void populateFormFromStudent(Student student) {
    usnField.setText(student.getUsn());
    nameField.setText(student.getName());
    marks1Field.setText(String.valueOf(student.getMarks1()));
    marks2Field.setText(String.valueOf(student.getMarks2()));
    marks3Field.setText(String.valueOf(student.getMarks3()));
    displayCalculatedResults(student);
  }

  /**
   * Copies the selected JTable row into the form fields.
   */
  private void populateFormFromSelectedRow() {
    int viewRow = studentTable.getSelectedRow();
    if (viewRow < 0) {
      return;
    }

    int modelRow = studentTable.convertRowIndexToModel(viewRow);
    usnField.setText(String.valueOf(tableModel.getValueAt(modelRow, 0)));
    nameField.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
    marks1Field.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
    marks2Field.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
    marks3Field.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
    totalField.setText(String.valueOf(tableModel.getValueAt(modelRow, 5)));
    averageField.setText(String.valueOf(tableModel.getValueAt(modelRow, 6)));
    String grade = String.valueOf(tableModel.getValueAt(modelRow, 7));
    gradeField.setText(grade);
    updateGradeColor(grade);
    setStatus("Selected record: " + tableModel.getValueAt(modelRow, 0));
  }

  /**
   * Clears all form fields and resets focus to USN.
   */
  private void clearFormFields() {
    usnField.setText("");
    nameField.setText("");
    marks1Field.setText("");
    marks2Field.setText("");
    marks3Field.setText("");
    totalField.setText("");
    averageField.setText("");
    gradeField.setText("");
    updateGradeColor(null);
    usnField.requestFocusInWindow();
  }

  /**
   * Reloads the JTable from the database without showing a dialog.
   *
   * @return number of rows loaded
   * @throws SQLException when the query fails
   */
  private int refreshTableFromDatabase() throws SQLException {
    List<Student> students = studentService.findAll();
    refreshTable(students);
    return students.size();
  }

  /**
   * Replaces all JTable rows with the supplied student list.
   */
  private void refreshTable(List<Student> students) {
    suppressTableSelectionEvents = true;
    try {
      tableModel.setRowCount(0);
      for (Student student : students) {
        tableModel.addRow(new Object[] {
            student.getUsn(),
            student.getName(),
            student.getMarks1(),
            student.getMarks2(),
            student.getMarks3(),
            student.getTotal(),
            String.format("%.2f", student.getAverage()),
            student.getGrade()
        });
      }
      studentTable.clearSelection();
    } finally {
      suppressTableSelectionEvents = false;
    }
  }

  // ---------------------------------------------------------------------------
  // UI feedback helpers
  // ---------------------------------------------------------------------------

  private void setStatus(String message) {
    statusLabel.setText(message);
  }

  private void showInfo(String message) {
    JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Application entry point.
   */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      ResultManagementUI ui = new ResultManagementUI();
      ui.setVisible(true);
      ui.verifyDatabaseOnStartup();
    });
  }
}
