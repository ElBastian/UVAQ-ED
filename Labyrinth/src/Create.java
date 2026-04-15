import java.awt.*;
import javax.swing.*;

public class Create extends JFrame {
    private int[][] custom = new int[10][10];
    private JButton[][] cells = new JButton[10][10];
    private boolean editing = false;

    public Create() {
        setTitle("Create.");
        setSize(600, 700);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel topPanel = new JPanel();
        JButton btnEdit = new JButton("Edit");
        JButton btnStart = new JButton("Resolv");
        JButton btnBack = new JButton("Back");
        topPanel.add(btnEdit);
        topPanel.add(btnStart);
        topPanel.add(btnBack);
        add(topPanel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(10, 10));
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                final int r = i, c = j;
                cells[i][j] = new JButton();
                cells[i][j].setBackground(Color.WHITE);
                cells[i][j].setCursor(new Cursor(Cursor.HAND_CURSOR));

                cells[i][j].addActionListener(e -> {
                    if (editing) {
                        if (custom[r][c] == 0) {
                            custom[r][c] = 1;
                            cells[r][c].setBackground(Color.RED);
                        } else {
                            custom[r][c] = 0;
                            cells[r][c].setBackground(Color.WHITE);
                        }
                    }
                });
                grid.add(cells[i][j]);
            }
        }
        add(grid, BorderLayout.CENTER);

        btnEdit.addActionListener(e -> {
            editing = !editing;
            btnEdit.setText(editing ? "Save" : "Edit");
            if (editing) {
                limpiarRastroVerde();
                btnStart.setEnabled(false);
            } else {
                btnStart.setEnabled(true);
            }
        });

        btnBack.addActionListener(e -> {
            new Principal();
            dispose();
        });

        btnStart.addActionListener(e -> {
            btnStart.setEnabled(false);
            btnEdit.setEnabled(false);

            new Thread(() -> {
                limpiarRastroVerde();

                boolean inicioEncontrado = false;

                for (int j = 0; j < 10; j++) {
                    if (custom[0][j] == 0) {
                        inicioEncontrado = true;
                        if (solve(0, j)) {
                            JOptionPane.showMessageDialog(this, "SOLLVED");
                        } else {
                            JOptionPane.showMessageDialog(this, "NOT FOUND SOLUTION");
                        }
                        break;
                    }
                }

                if (!inicioEncontrado) {
                    JOptionPane.showMessageDialog(this,
                            "ERROR");
                }

                btnStart.setEnabled(true);
                btnEdit.setEnabled(true);
            }).start();
        });

        setVisible(true);
    }

    private void limpiarRastroVerde() {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (custom[i][j] == 2) {
                    custom[i][j] = 0;
                    cells[i][j].setBackground(Color.WHITE);
                }
            }
        }
    }

    private boolean solve(int r, int c) {
        if (r < 0 || c < 0 || r >= 10 || c >= 10 || custom[r][c] != 0) {
            return false;
        }

        custom[r][c] = 2;
        cells[r][c].setBackground(Color.GREEN);

        try {
            Thread.sleep(100);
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
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
        }
        cells[r][c].setBackground(Color.WHITE);
        custom[r][c] = 0;

        return false;
    }
}