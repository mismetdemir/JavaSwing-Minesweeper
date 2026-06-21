import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Minesweeper extends JFrame {
    private int rows = 10;
    private int cols = 10;
    private int totalMines = 15;
    private int remainingTiles = 85;
    private int openedTiles = 0;
    private boolean gameEnded = false;

    private JButton[][] buttons;
    private boolean[][] mines;
    private boolean[][] opened;
    private boolean[][] flagged;

    private JPanel fieldPanel;
    private JLabel flagsLabel;

    private boolean minesPlaced = false;
    private int remainingFlags;

    private Icon flagIcon = new ImageIcon(new ImageIcon("flag.png").getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH));

    private Icon mineIcon = new ImageIcon(new ImageIcon("mine.png").getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH));

    public Minesweeper() {
        buttons = new JButton[rows][cols];
        mines = new boolean[rows][cols];
        opened = new boolean[rows][cols];
        flagged = new boolean[rows][cols];

        remainingFlags = totalMines;

        fieldPanel = new JPanel(new GridLayout(rows, cols));

        flagsLabel = new JLabel("Remaining Flags: " + remainingFlags, SwingConstants.CENTER);
        flagsLabel.setFont(new Font("Arial", Font.BOLD, 18));

        initializeButtons();

        add(flagsLabel, BorderLayout.NORTH);
        add(fieldPanel, BorderLayout.CENTER);

        setTitle("Minesweeper");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initializeButtons() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                JButton button = new JButton();
                button.setFocusable(false);
                
                int row = i;
                int col = j;

                button.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isLeftMouseButton(e)) {
                            openCell(row, col);
                        } else if (SwingUtilities.isRightMouseButton(e)) {
                            toggleFlag(row, col);
                        }
                    }
                });

                buttons[i][j] = button;
                fieldPanel.add(button);
            }
        }
    }

    private void placeMines(int firstRow, int firstCol) {
        int placedMines = 0;
        
        

        while (placedMines < totalMines) {
            int row = (int) (Math.random() * rows);
            int col = (int) (Math.random() * cols);

            boolean isSafeZone = Math.abs(row - firstRow) <= 1 && Math.abs(col - firstCol) <= 1;

            if (isSafeZone) {
                continue;
            }

            if (!mines[row][col]) {
                mines[row][col] = true;
                placedMines++;
            }
        }

        minesPlaced = true;
    }

    private void openCell(int row, int col) {
        if (gameEnded || flagged[row][col]) {
            return;
        }
        
        if (opened[row][col]) {
            String text = buttons[row][col].getText();

            if (!text.isEmpty()) {
                int numberOnButton = Integer.parseInt(text);
                int flagCount = countAdjacentFlags(row, col);

                if (flagCount == numberOnButton) {
                    openAdjacent(row, col);
                }
            }

            return;
        }

        
        if (!minesPlaced) {
            placeMines(row, col);
        }

        if (mines[row][col]) {
        	buttons[row][col].setBackground(Color.RED);
            buttons[row][col].setIcon(mineIcon);
            revealMines();

            JOptionPane.showMessageDialog(this, "Game Over!");
            System.exit(0);
        }

        int mineCount = countAdjacentMines(row, col);

        opened[row][col] = true;
        openedTiles++;
        //buttons[row][col].setEnabled(false);
        buttons[row][col].setBackground(Color.LIGHT_GRAY);
        buttons[row][col].setOpaque(true);

        if (mineCount > 0) {
            buttons[row][col].setText(String.valueOf(mineCount));
        } else {
            buttons[row][col].setText("");
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    int newRow = row + i;
                    int newCol = col + j;

                    if (isInside(newRow, newCol)) {
                        openCell(newRow, newCol);
                    }
                }
            }
        }
        
        if (openedTiles == remainingTiles) {
            gameEnded = true;
            revealMines();
            JOptionPane.showMessageDialog(this, "You Win!");
            System.exit(0);
        }
    }
    
    private void openAdjacent(int row, int col) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {

                if (i == 0 && j == 0) {
                    continue;
                }

                int newRow = row + i;
                int newCol = col + j;

                if (isInside(newRow, newCol)
                        && !opened[newRow][newCol]
                        && !flagged[newRow][newCol]) {
                    openCell(newRow, newCol);
                }
            }
        }
    }

    private void toggleFlag(int row, int col) {
        if (opened[row][col]) {
            return;
        }

        if (flagged[row][col]) {
            flagged[row][col] = false;
            buttons[row][col].setIcon(null);
            remainingFlags++;
        } else {
            if (remainingFlags == 0) {
                return;
            }

            flagged[row][col] = true;
            buttons[row][col].setIcon(flagIcon);
            remainingFlags--;
        }

        updateFlagsLabel();
    }

    private void updateFlagsLabel() {
        flagsLabel.setText("Remaining Flags: " + remainingFlags);
    }

    private int countAdjacentMines(int row, int col) {
        int count = 0;

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int newRow = row + i;
                int newCol = col + j;

                if (isInside(newRow, newCol) && mines[newRow][newCol]) {
                    count++;
                }
            }
        }

        return count;
    }
    
    private int countAdjacentFlags(int row, int col) {
    	int count = 0;

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int newRow = row + i;
                int newCol = col + j;

                if (isInside(newRow, newCol) && flagged[newRow][newCol]) {
                    count++;
                }
            }
        }

        return count;
    }

    private boolean isInside(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    private void revealMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (mines[i][j]) {
                    buttons[i][j].setIcon(mineIcon);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Minesweeper::new);
    }
}