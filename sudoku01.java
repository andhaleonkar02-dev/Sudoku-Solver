import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SudokuTable extends JFrame {
    private JTextField[][] sudokuCells;
    private int[][] originalSudoku; // To store the original puzzle state

    public SudokuTable() {
        setTitle("Sudoku Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);

        JPanel sudokuPanel = new JPanel(new GridLayout(9, 9, 2, 2));
        sudokuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sudokuPanel.setBackground(Color.BLACK);
        sudokuCells = new JTextField[9][9];
        originalSudoku = new int[9][9];

        Font cellFont = new Font("Arial", Font.PLAIN, 20);
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                sudokuCells[row][col] = new JTextField(2);
                sudokuCells[row][col].setFont(cellFont);
                sudokuCells[row][col].setHorizontalAlignment(JTextField.CENTER);
                sudokuCells[row][col].setBackground(Color.WHITE);
                sudokuCells[row][col].setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

                // Set thicker borders for 3x3 grids
                if (row % 3 == 0 && row != 0) {
                    sudokuCells[row][col].setBorder(BorderFactory.createMatteBorder(3, 1, 1, 1, Color.BLACK));
                }
                if (col % 3 == 0 && col != 0) {
                    sudokuCells[row][col].setBorder(BorderFactory.createMatteBorder(1, 3, 1, 1, Color.BLACK));
                }

                sudokuPanel.add(sudokuCells[row][col]);
            }
        }

        JButton solveButton = new JButton("Solve");
        JButton resetButton = new JButton("Reset");

        // Solve button logic
        solveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int[][] sudoku = new int[9][9];
                try {
                    for (int row = 0; row < 9; row++) {
                        for (int col = 0; col < 9; col++) {
                            String text = sudokuCells[row][col].getText();
                            if (!text.equals("")) {
                                int value = Integer.parseInt(text);
                                if (value < 1 || value > 9) throw new NumberFormatException();
                                sudoku[row][col] = value;
                            } else {
                                sudoku[row][col] = 0;
                            }
                        }
                    }

                    if (sudokuSolver(sudoku, 0, 0)) {
                        printSudoku(sudoku);
                    } else {
                        JOptionPane.showMessageDialog(null, "No solution exists for this Sudoku.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Please enter valid numbers (1-9) only.");
                }
            }
        });

        // Reset button logic
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                for (int row = 0; row < 9; row++) {
                    for (int col = 0; col < 9; col++) {
                        sudokuCells[row][col].setText("");
                        sudokuCells[row][col].setEditable(true); // Allow user input again
                        sudokuCells[row][col].setBackground(Color.WHITE); // Reset background
                    }
                }
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(1, 2, 10, 10));
        buttonPanel.add(solveButton);
        buttonPanel.add(resetButton);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        getContentPane().add(sudokuPanel, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);
    }

    // Print the solved Sudoku to the grid
    public void printSudoku(int[][] sudoku) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                sudokuCells[row][col].setText(String.valueOf(sudoku[row][col]));
                sudokuCells[row][col].setEditable(false); // Disable editing for solved cells
                sudokuCells[row][col].setBackground(Color.LIGHT_GRAY); // Set a different background color
            }
        }
    }

    // The Sudoku solver and helper methods
    public static boolean sudokuSolver(int[][] sudoku, int row, int col) {
        if (row == 9) return true;

        int nextRow = row, nextCol = col + 1;
        if (nextCol == 9) {
            nextRow = row + 1;
            nextCol = 0;
        }

        if (sudoku[row][col] != 0) {
            return sudokuSolver(sudoku, nextRow, nextCol);
        }

        for (int digit = 1; digit <= 9; digit++) {
            if (isSafe(sudoku, row, col, digit)) {
                sudoku[row][col] = digit;
                if (sudokuSolver(sudoku, nextRow, nextCol)) return true;
                sudoku[row][col] = 0;
            }
        }

        return false;
    }

    public static boolean isSafe(int[][] sudoku, int row, int col, int digit) {
        for (int i = 0; i < 9; i++) {
            if (sudoku[i][col] == digit || sudoku[row][i] == digit) return false;
        }

        int sr = (row / 3) * 3;
        int sc = (col / 3) * 3;
        for (int i = sr; i < sr + 3; i++) {
            for (int j = sc; j < sc + 3; j++) {
                if (sudoku[i][j] == digit) return false;
            }
        }

        return true;
    }

    public static void main(String[] args) {
        SudokuTable instance = new SudokuTable();
        instance.setVisible(true);
    }
}
