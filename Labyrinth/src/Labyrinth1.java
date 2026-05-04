import java.awt.*;
import javax.swing.*;

public class Labyrinth1 extends JFrame {
    private JButton[][] cells = new JButton[10][10];
    private int[][] mazeData = {
            { 1, 1, 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 1, 1, 1, 1, 1, 1, 0 },
            { 0, 1, 1, 1, 0, 0, 0, 0, 1, 0 },
            { 0, 0, 0, 0, 0, 1, 1, 0, 1, 0 },
            { 1, 1, 1, 1, 0, 1, 1, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 1, 1, 1, 1, 0 },
            { 0, 1, 1, 1, 1, 1, 0, 0, 0, 0 },
            { 0, 1, 0, 0, 0, 0, 0, 1, 1, 0 },
            { 0, 0, 0, 1, 1, 1, 0, 1, 1, 0 },
            { 1, 1, 0, 0, 0, 0, 0, 0, 0, 0 }
    };

    private ImageIcon wallIcon;

    public Labyrinth1() {
        setTitle("Labyrinth1");
        setSize(600, 700);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel();
        JButton btnSolve = new JButton("Solve");
        JButton btnBack = new JButton("Back to menu");
        topPanel.add(btnSolve);
        topPanel.add(btnBack);
        add(topPanel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(10, 10));
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                cells[i][j] = new JButton();
                cells[i][j].setBackground(mazeData[i][j] == 1 ? Color.RED : Color.WHITE);
                cells[i][j].setEnabled(false);
                grid.add(cells[i][j]);
            }
        }
        add(grid, BorderLayout.CENTER);

        btnBack.addActionListener(e -> {
            new Principal();
            dispose();
        });

        btnSolve.addActionListener(e -> {
            btnSolve.setEnabled(false);

            new Thread(() -> {
                limpiarTablero();

                boolean iniciado = false;
                for (int i = 0; i < 10 && !iniciado; i++) {
                    for (int j = 0; j < 10 && !iniciado; j++) {
                        if (mazeData[i][j] == 0) {
                            iniciado = true;
                            if (solve(i, j)) {
                                JOptionPane.showMessageDialog(this, "RESOLVED");
                            } else {
                                JOptionPane.showMessageDialog(this, "NOT FOUND SOLUTION");
                            }
                        }
                    }
                }
                btnSolve.setEnabled(true);
            }).start();
        });

        setVisible(true);
    }

    private void limpiarTablero() {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (mazeData[i][j] == 2) {
                    mazeData[i][j] = 0;
                    cells[i][j].setBackground(Color.WHITE);
                }
            }
        }
    }

    private boolean solve(int r, int c) {
        if (r < 0 || c < 0 || r >= 10 || c >= 10 || mazeData[r][c] != 0)
            return false;
        mazeData[r][c] = 2;
        cells[r][c].setBackground(Color.GREEN);
        try {
            Thread.sleep(80);
        } catch (InterruptedException e) {
        }
        if (r == 9)
            return true;
        if (solve(r + 1, c))
            return true;
        if (solve(r, c + 1))
            return true;
        if (solve(r - 1, c))
            return true;
        if (solve(r, c - 1))
            return true;

        cells[r][c].setBackground(Color.WHITE);
        mazeData[r][c] = 0;
        return false;
    }
}