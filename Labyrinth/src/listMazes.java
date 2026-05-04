import java.awt.*;
import javax.swing.*;

public class listMazes extends JFrame {
    public listMazes() {
        setTitle("List");
        int w = 1000, h = 600;
        setSize(w, h);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel panel = new JPanel(null);
        add(panel);

        panel.add(cBtn(176, 155, 280, 108, () -> new Labyrinth1())); 
        panel.add(cBtn(176, 292, 280, 108, () -> new Labyrinth2()));
        panel.add(cBtn(176, 428, 280, 108, () -> new Labyrinth3()));
        panel.add(cBtn(543, 155, 280, 108, () -> new Labyrinth4()));
        panel.add(cBtn(543, 292, 280, 108, () -> new Labyrinth5()));

        JButton btnPrev = cBtn(818, 496, 140, 60, () -> new Principal());
        panel.add(btnPrev);

        ImageIcon icon = new ImageIcon("LLI.png");
        Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(img));
        background.setBounds(0, 0, w, h);
        panel.add(background);

        setVisible(true);
    }

    private JButton cBtn(int x, int y, int w, int h, Runnable action) {
        JButton btn = new JButton();
        btn.setBounds(x, y, w, h);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            action.run();
            dispose();
        });
        return btn;
    }
}