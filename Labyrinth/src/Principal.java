import java.awt.*;
import javax.swing.*;

public class Principal extends JFrame {
    public Principal() {
        setTitle("Tacos");
        int ancho = 1000;
        int alto = 600;

        setSize(ancho, alto);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        JPanel Principalpanel = new JPanel(null);
        add(Principalpanel);
        JButton btnList = new JButton();
        btnList.setBounds(360, 177, 280, 110); 
        configurarBoton(btnList);
        btnList.addActionListener(e -> {
            new listMazes();
            dispose();
        });

        JButton btnCreate = new JButton();
        btnCreate.setBounds(360, 347, 280, 110);
        configurarBoton(btnCreate);
        btnCreate.addActionListener(e -> {
            new Create();
            dispose();
        });

        ImageIcon Icon = new ImageIcon("PI.png");
        Image Img = Icon.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(Img));
        background.setBounds(0, 0, ancho, alto);
        Principalpanel.add(btnList);
        Principalpanel.add(btnCreate);
        Principalpanel.add(background);
        setVisible(true);
    }

    private void configurarBoton(JButton btn) {
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}