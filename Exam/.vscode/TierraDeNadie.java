import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.*;

public class TierraDeNadie extends JFrame {

    // ── Estado del jugador ────────────────────────────────────────────
    private int corazones        = 3;
    private int dinero           = 1500;
    private boolean tienePerro       = false;
    private boolean investigoDeDia   = false;
    private boolean habloConTomasa   = false;
    private boolean trabajaParaEllos = false;
    private boolean confioEnLuna     = false;
    private boolean completoRutaA    = false;
    private boolean traicionoTadeo   = false;
    private boolean vendioGrabacion  = false;
    private boolean ignoroPueblo     = false;
    private String  rutaActual       = "";

    // ── Sonido ────────────────────────────────────────────────────────
    private Clip    musicaActual = null;
    private boolean musicaActiva = true;

    // ── UI ────────────────────────────────────────────────────────────
    private JPanel     mainPanel;
    private CardLayout cardLayout;
    private final Map<String, BufferedImage> imageCache = new HashMap<>();

    // ── Estilos ───────────────────────────────────────────────────────
    private static final Color BG_COLOR   = new Color(15, 15, 20);
    private static final Color BTN_COLOR  = new Color(170, 25, 25);
    private static final Color BTN_HOVER  = new Color(210, 55, 55);
    private static final Color TEXT_COLOR = new Color(230, 215, 180);
    private static final Font  TEXT_FONT  = new Font("SansSerif", Font.PLAIN, 15);
    private static final Font  BTN_FONT   = new Font("SansSerif", Font.BOLD, 13);
    private static final Font  HUD_FONT   = new Font("Monospaced", Font.BOLD, 14);

    // ══════════════════════════════════════════════════════════════════
    public TierraDeNadie() {
        setTitle("Tierra de Nadie");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setResizable(true);

        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(BG_COLOR);

        mainPanel.add(buildMenu(),    "MENU");
        mainPanel.add(buildLoading(), "LOADING");

        add(mainPanel);
        cardLayout.show(mainPanel, "MENU");
        SwingUtilities.invokeLater(() -> playMenuMusic());
        setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════
    //  CARGA DE IMAGENES
    // ══════════════════════════════════════════════════════════════════

    private BufferedImage getRawImage(String nombre) {
        if (imageCache.containsKey(nombre)) return imageCache.get(nombre);
        String[] intentos = {
            "src/game/" + nombre,
            "src\\game\\" + nombre,
            nombre,
            "../src/game/" + nombre,
            "game/" + nombre
        };
        for (String ruta : intentos) {
            try {
                File f = new File(ruta);
                if (f.exists() && f.canRead()) {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) { imageCache.put(nombre, img); return img; }
                }
            } catch (IOException ignored) {}
        }
        try (InputStream is = getClass().getResourceAsStream("/game/" + nombre)) {
            if (is != null) {
                BufferedImage img = ImageIO.read(is);
                if (img != null) { imageCache.put(nombre, img); return img; }
            }
        } catch (IOException ignored) {}
        System.err.println("No se encontro: " + nombre);
        imageCache.put(nombre, null);
        return null;
    }

    private Image getScaled(String nombre, int w, int h) {
        BufferedImage raw = getRawImage(nombre);
        if (raw == null || w <= 0 || h <= 0) return null;
        return raw.getScaledInstance(w, h, Image.SCALE_SMOOTH);
    }

    // ══════════════════════════════════════════════════════════════════
    //  SONIDO
    // ══════════════════════════════════════════════════════════════════

    private byte[] generarTono(double frecuencia, int duracionMs, double volumen) {
        int sr       = 44100;
        int muestras = sr * duracionMs / 1000;
        byte[] buf   = new byte[muestras * 2];
        int fadeMs   = sr * 15 / 1000;
        for (int i = 0; i < muestras; i++) {
            double ang = 2.0 * Math.PI * i * frecuencia / sr;
            double env = 1.0;
            if (i < fadeMs)                env = (double) i / fadeMs;
            else if (i > muestras - fadeMs) env = (double)(muestras - i) / fadeMs;
            short val      = (short)(Math.sin(ang) * 32767 * volumen * env);
            buf[i * 2]     = (byte)(val & 0xff);
            buf[i * 2 + 1] = (byte)((val >> 8) & 0xff);
        }
        return buf;
    }

    private Clip reproducirPCM(byte[] pcm, boolean loop) {
        try {
            AudioFormat fmt = new AudioFormat(44100, 16, 1, true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(fmt, pcm, 0, pcm.length);
            if (loop) clip.loop(Clip.LOOP_CONTINUOUSLY);
            else      clip.start();
            return clip;
        } catch (Exception e) { return null; }
    }

    private void detenerMusica() {
        if (musicaActual != null) {
            musicaActual.stop();
            musicaActual.close();
            musicaActual = null;
        }
    }

    /**
     * MUSICA DEL MENU — tranquila
     * Guitarra acustica suave: notas largas en Am pentatónica con reverb simulado.
     * Muy lento, 60 BPM, notas sostenidas con decaimiento natural.
     * Ningún ritmo brusco, solo melodía flotante.
     */
    private void playMenuMusic() {
        if (!musicaActiva) return;
        detenerMusica();
        new Thread(() -> {
            try {
                int sr      = 44100;
                int bpm     = 55;
                int beat    = sr * 60 / bpm;
                // Melodia Am pentatonica muy suave: La Do Mi Sol La (una octava arriba)
                // Notas largas, 2 beats cada una, con silencio entre ellas
                double[] notas = {
                    220.0,   // La2  — 2 beats
                    261.63,  // Do3
                    329.63,  // Mi3
                    392.00,  // Sol3
                    440.00,  // La3
                    392.00,  // Sol3
                    329.63,  // Mi3
                    261.63,  // Do3
                };
                int notaDur  = beat * 2;                // cada nota dura 2 beats
                int totalMus = notas.length * notaDur;
                byte[] buf   = new byte[totalMus * 2];

                for (int n = 0; n < notas.length; n++) {
                    int offset = n * notaDur;
                    double f   = notas[n];
                    for (int i = 0; i < notaDur; i++) {
                        // Guitarra: sin principal + 2do armónico suave
                        double ang   = 2.0 * Math.PI * i * f / sr;
                        // Decaimiento natural tipo cuerda pulsada
                        double decay = Math.exp(-2.2 * i / notaDur);
                        // Fade in corto al inicio de cada nota
                        double fadeIn = Math.min(1.0, (double)i / (sr / 25));
                        double muestra = (Math.sin(ang) * 0.7 + Math.sin(ang * 2) * 0.2) * 0.13 * decay * fadeIn;

                        // Reverb muy simple: eco suave del inicio
                        int reverbDelay = sr / 8; // 125ms
                        if (i >= reverbDelay) {
                            double angRev = 2.0 * Math.PI * (i - reverbDelay) * f / sr;
                            double decRev = Math.exp(-2.2 * (i - reverbDelay) / notaDur);
                            muestra += Math.sin(angRev) * 0.03 * decRev;
                        }

                        short val = (short)(muestra * 32767);
                        int idx   = (offset + i) * 2;
                        buf[idx]     = (byte)(val & 0xff);
                        buf[idx + 1] = (byte)((val >> 8) & 0xff);
                    }
                }

                AudioFormat fmt = new AudioFormat(sr, 16, 1, true, false);
                Clip clip = AudioSystem.getClip();
                clip.open(fmt, buf, 0, buf.length);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                musicaActual = clip;
            } catch (Exception ignored) {}
        }).start();
    }

    /**
     * MUSICA DE ESCENAS — tranquila, ambiental
     * Pad atmosférico: tres notas de Am sostenidas con ondulación lenta.
     * Sin percusión, sin ritmo marcado. Solo textura de fondo suave.
     * Como viento nocturno con cuerdas lejanas.
     */
    private void playEscenaMusic() {
        if (!musicaActiva) return;
        detenerMusica();
        new Thread(() -> {
            try {
                int sr      = 44100;
                int ciclo   = sr * 8;  // 8 segundos por ciclo
                byte[] buf  = new byte[ciclo * 2];

                // Acorde Am sostenido: La2 + Do3 + Mi3
                double[] freqs = { 110.0, 130.81, 164.81 };
                double[] vols  = { 0.08,  0.06,   0.05   };

                // Segunda capa: La3 muy suave (una octava arriba)
                double freqAlta = 220.0;
                double volAlta  = 0.04;

                for (int i = 0; i < ciclo; i++) {
                    double muestra = 0;

                    // Pad principal: notas sostenidas con tremolo muy lento
                    double tremolo = 1.0 + 0.04 * Math.sin(2.0 * Math.PI * i * 0.15 / sr);

                    for (int f = 0; f < freqs.length; f++) {
                        // Ligero detune entre canales para sensacion de amplitud
                        double detune = 1.0 + (f * 0.0008);
                        double ang    = 2.0 * Math.PI * i * freqs[f] * detune / sr;
                        // Mezcla sin + triangular suave para timbre cálido
                        double tri = 2.0 * Math.abs(((i * freqs[f] / sr) % 1.0) - 0.5) - 0.5;
                        muestra += (Math.sin(ang) * 0.7 + tri * 0.3) * vols[f] * tremolo;
                    }

                    // Capa alta con vibrato muy lento
                    double vibrato = 1.0 + 0.003 * Math.sin(2.0 * Math.PI * i * 0.2 / sr);
                    double angAlta = 2.0 * Math.PI * i * freqAlta * vibrato / sr;
                    muestra += Math.sin(angAlta) * volAlta * tremolo;

                    // Fade in y fade out del ciclo para que el loop no corte
                    int fadeCiclo = sr / 4;  // 250ms
                    double envCiclo = 1.0;
                    if (i < fadeCiclo)              envCiclo = (double)i / fadeCiclo;
                    else if (i > ciclo - fadeCiclo) envCiclo = (double)(ciclo - i) / fadeCiclo;
                    muestra *= envCiclo;

                    short val      = (short)(muestra * 32767);
                    buf[i * 2]     = (byte)(val & 0xff);
                    buf[i * 2 + 1] = (byte)((val >> 8) & 0xff);
                }

                AudioFormat fmt = new AudioFormat(sr, 16, 1, true, false);
                Clip clip = AudioSystem.getClip();
                clip.open(fmt, buf, 0, buf.length);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                musicaActual = clip;
            } catch (Exception ignored) {}
        }).start();
    }

    /** Click suave en botones */
    private void playClick() {
        new Thread(() -> {
            byte[] pcm = generarTono(700, 35, 0.2);
            Clip c = reproducirPCM(pcm, false);
            if (c != null) { try { Thread.sleep(80); } catch (InterruptedException ig) {} c.close(); }
        }).start();
    }

    /** Tono descendente al perder corazon */
    private void playDanio() {
        new Thread(() -> {
            try {
                int sr   = 44100;
                int dur  = sr * 450 / 1000;
                byte[] b = new byte[dur * 2];
                for (int i = 0; i < dur; i++) {
                    double freq   = 280 - (180.0 * i / dur);
                    double ang    = 2.0 * Math.PI * i * freq / sr;
                    double env    = 1.0 - (double)i / dur;
                    short val     = (short)(Math.sin(ang) * 32767 * 0.4 * env);
                    b[i * 2]      = (byte)(val & 0xff);
                    b[i * 2 + 1]  = (byte)((val >> 8) & 0xff);
                }
                Clip c = reproducirPCM(b, false);
                if (c != null) { Thread.sleep(550); c.close(); }
            } catch (Exception ignored) {}
        }).start();
    }

    /** Dos tonos ascendentes al ganar dinero */
    private void playDinero() {
        new Thread(() -> {
            try {
                for (double f : new double[]{523.25, 659.25}) {
                    byte[] pcm = generarTono(f, 120, 0.3);
                    Clip c = reproducirPCM(pcm, false);
                    Thread.sleep(130);
                    if (c != null) c.close();
                }
            } catch (Exception ignored) {}
        }).start();
    }

    /** Acorde mayor ascendente para eventos positivos */
    private void playPositivo() {
        new Thread(() -> {
            try {
                for (double f : new double[]{523.25, 659.25, 783.99}) {
                    byte[] pcm = generarTono(f, 100, 0.28);
                    Clip c = reproducirPCM(pcm, false);
                    Thread.sleep(110);
                    if (c != null) c.close();
                }
            } catch (Exception ignored) {}
        }).start();
    }

    // ══════════════════════════════════════════════════════════════════
    //  HELPERS DE UI
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildSceneLayout(String imageName, String textoHTML, Object[][] botones) {
        JPanel root = new JPanel(new BorderLayout()) {
            private int cw = -1, ch = -1;
            private Image ci = null;
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = getWidth(), h = getHeight();
                if (w != cw || h != ch) { ci = getScaled(imageName, w, h); cw = w; ch = h; }
                if (ci != null) g.drawImage(ci, 0, 0, w, h, this);
                else {
                    g.setColor(BG_COLOR); g.fillRect(0, 0, w, h);
                    g.setColor(new Color(80, 80, 90));
                    g.setFont(new Font("Monospaced", Font.PLAIN, 14));
                    g.drawString("[ imagen no encontrada: " + imageName + " ]", 20, 40);
                }
            }
        };

        // HUD arriba
        JPanel hudWrapper = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 150)); g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        hudWrapper.setOpaque(false);
        hudWrapper.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));
        StringBuilder hearts = new StringBuilder();
        for (int i = 0; i < corazones; i++) hearts.append("\u2764 ");
        for (int i = corazones; i < 3;  i++) hearts.append("\u2B1B ");
        JLabel lh = new JLabel(hearts.toString().trim() + "        $" + dinero);
        lh.setFont(HUD_FONT);
        lh.setForeground(TEXT_COLOR);
        hudWrapper.add(lh);

        // Barra inferior
        JPanel bottomBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 200)); g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bottomBar.setOpaque(false);
        bottomBar.setLayout(new BorderLayout());
        bottomBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel texto = new JLabel(
            "<html><div style='width:820px; line-height:1.55;'>" + textoHTML + "</div></html>"
        );
        texto.setForeground(TEXT_COLOR);
        texto.setFont(TEXT_FONT);
        texto.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        for (Object[] def : botones) {
            String   label  = (String)   def[0];
            Runnable action = (Runnable) def[1];
            JButton b = makeBtn(label);
            b.addActionListener(e -> action.run());
            btnRow.add(b);
        }

        bottomBar.add(texto,  BorderLayout.CENTER);
        bottomBar.add(btnRow, BorderLayout.SOUTH);
        root.add(hudWrapper, BorderLayout.NORTH);
        root.add(bottomBar,  BorderLayout.SOUTH);
        return root;
    }

    private JButton makeBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(BTN_FONT);
        b.setForeground(Color.WHITE);
        b.setBackground(BTN_COLOR);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(260, 40));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(BTN_HOVER); }
            public void mouseExited (MouseEvent e) { b.setBackground(BTN_COLOR); }
        });
        b.addActionListener(e -> playClick());
        return b;
    }

    private void goTo(String id) {
        JPanel panel = buildScene(id);
        if (panel == null) return;
        mainPanel.add(panel, id);
        cardLayout.show(mainPanel, id);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void goToDeath() {
        detenerMusica();
        JPanel root = buildSceneLayout("muerte.png",
            "<b style='color:#FF5555; font-size:16px;'>HAS MUERTO</b><br>" +
            "Te asaltaron en la oscuridad y no sobreviviste. La historia de Nico qued\u00f3 sin resolver.",
            new Object[][]{
                {"Volver al Men\u00fa", (Runnable)() -> {
                    resetGame();
                    cardLayout.show(mainPanel, "MENU");
                    playMenuMusic();
                }}
            });
        mainPanel.add(root, "MUERTE");
        cardLayout.show(mainPanel, "MUERTE");
    }

    private void goToFinal() {
        detenerMusica();
        String img, title, desc;
        if (completoRutaA && !vendioGrabacion) {
            img = "final1.png"; title = "FINAL 1 \u2014 EL PUEBLO LIBRE";
            desc = "Gracias a las pruebas publicadas junto a Luna, el esc\u00e1ndalo sacude al gobierno y al cartel. El pueblo despierta y se libera. \u00a1Ganaste!";
        } else if (traicionoTadeo && !vendioGrabacion) {
            img = "final5.png"; title = "FINAL 5 \u2014 EL NUEVO JEFE";
            desc = "Traicionaste a Tadeo y tomaste el control del cartel. El poder es tuyo... \u00bfa qu\u00e9 precio?";
        } else if (vendioGrabacion) {
            img = "final3.png"; title = "FINAL 3 \u2014 EL PRECIO DEL SILENCIO";
            desc = "Vendiste la grabaci\u00f3n y ganaste mucho dinero. Todo sigue igual de mal en el pueblo.";
        } else if (ignoroPueblo) {
            img = "final6.png"; title = "FINAL 6 \u2014 NADIE TE CREY\u00d3";
            desc = "Rescataste a Nico, pero ignoraste al pueblo. Nadie te crey\u00f3. La injusticia contin\u00faa.";
        } else {
            img = "final2.png"; title = "FINAL 2 \u2014 REGRESO A CASA";
            desc = "Rescataste a Nico. Todo lo dem\u00e1s sigue igual de mal, pero al menos tu familia est\u00e1 a salvo.";
        }
        JPanel root = buildSceneLayout(img,
            "<b style='color:#FFDD44; font-size:16px;'>" + title + "</b><br>" + desc,
            new Object[][]{
                {"Volver al Men\u00fa", (Runnable)() -> {
                    resetGame();
                    cardLayout.show(mainPanel, "MENU");
                    playMenuMusic();
                }}
            });
        mainPanel.add(root, "FINAL_" + img);
        cardLayout.show(mainPanel, "FINAL_" + img);
    }

    private void resetGame() {
        corazones = 3; dinero = 1500;
        tienePerro = false; investigoDeDia = false;
        habloConTomasa = false; trabajaParaEllos = false;
        confioEnLuna = false; completoRutaA = false;
        traicionoTadeo = false; vendioGrabacion = false;
        ignoroPueblo = false; rutaActual = "";
    }

    private boolean alive() { return corazones > 0; }

    // ══════════════════════════════════════════════════════════════════
    //  MENU PRINCIPAL — titulo y botones a la izquierda, botones grandes
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildMenu() {
        // Fondo con imagen menu.png
        JPanel p = new JPanel(new BorderLayout()) {
            private int cw = -1, ch = -1;
            private Image ci = null;
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = getWidth(), h = getHeight();
                if (w != cw || h != ch) { ci = getScaled("menu.png", w, h); cw = w; ch = h; }
                if (ci != null) g.drawImage(ci, 0, 0, w, h, this);
                else {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setPaint(new GradientPaint(0, 0, new Color(55, 8, 8), 0, h, BG_COLOR));
                    g2.fillRect(0, 0, w, h);
                }
            }
        };

        // Columna izquierda semitransparente con titulo + botones
        JPanel leftCol = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 155));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.setBorder(new EmptyBorder(70, 50, 50, 50));
        leftCol.setPreferredSize(new Dimension(420, 0));

        // Titulo alineado a la izquierda
        JLabel title = new JLabel("TIERRA");
        title.setFont(new Font("Serif", Font.BOLD, 62));
        title.setForeground(new Color(220, 35, 35));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title2 = new JLabel("DE NADIE");
        title2.setFont(new Font("Serif", Font.BOLD, 62));
        title2.setForeground(new Color(220, 35, 35));
        title2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Un juego de decisiones");
        sub.setFont(new Font("Serif", Font.ITALIC, 17));
        sub.setForeground(new Color(190, 170, 130));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lugar = new JLabel("");
        lugar.setFont(new Font("Serif", Font.ITALIC, 15));
        lugar.setForeground(new Color(140, 120, 90));
        lugar.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Botones grandes alineados a la izquierda
        JButton btnJ = new JButton("\u25BA  JUGAR");
        btnJ.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnJ.setForeground(Color.WHITE);
        btnJ.setBackground(BTN_COLOR);
        btnJ.setFocusPainted(false);
        btnJ.setBorderPainted(false);
        btnJ.setOpaque(true);
        btnJ.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnJ.setPreferredSize(new Dimension(300, 62));
        btnJ.setMaximumSize(new Dimension(300, 62));
        btnJ.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnJ.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnJ.setBackground(BTN_HOVER); }
            public void mouseExited (MouseEvent e) { btnJ.setBackground(BTN_COLOR); }
        });
        btnJ.addActionListener(e -> { playClick(); showLoading(); });

        JButton btnS = new JButton("\u2715  SALIR");
        btnS.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnS.setForeground(new Color(200, 200, 200));
        btnS.setBackground(new Color(45, 45, 55));
        btnS.setFocusPainted(false);
        btnS.setBorderPainted(false);
        btnS.setOpaque(true);
        btnS.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnS.setPreferredSize(new Dimension(300, 62));
        btnS.setMaximumSize(new Dimension(300, 62));
        btnS.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnS.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnS.setBackground(new Color(75, 75, 90)); }
            public void mouseExited (MouseEvent e) { btnS.setBackground(new Color(45, 45, 55)); }
        });
        btnS.addActionListener(e -> System.exit(0));

        leftCol.add(title);
        leftCol.add(title2);
        leftCol.add(Box.createVerticalStrut(8));
        leftCol.add(sub);
        leftCol.add(lugar);
        leftCol.add(Box.createVerticalStrut(55));
        leftCol.add(btnJ);
        leftCol.add(Box.createVerticalStrut(16));
        leftCol.add(btnS);
        leftCol.add(Box.createVerticalGlue());

        p.add(leftCol, BorderLayout.WEST);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════
    //  PANTALLA DE CARGA
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildLoading() {
        String[] opts = {"pcbolillo.png", "pcnoche.png", "pcperro.png"};
        String chosen = opts[new Random().nextInt(opts.length)];

        JPanel root = new JPanel(new BorderLayout()) {
            private int cw = -1, ch = -1; private Image ci = null;
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = getWidth(), h = getHeight();
                if (w != cw || h != ch) { ci = getScaled(chosen, w, h); cw = w; ch = h; }
                if (ci != null) g.drawImage(ci, 0, 0, w, h, this);
                else { g.setColor(BG_COLOR); g.fillRect(0, 0, w, h); }
            }
        };

        JPanel bottom = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 190)); g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bottom.setOpaque(false);
        bottom.setLayout(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        JButton btn = makeBtn("Continuar \u2192");
        btn.setVisible(false);
        btn.addActionListener(e -> goTo("ESCENA1"));
        bottom.add(btn);
        root.add(bottom, BorderLayout.SOUTH);

        Timer t = new Timer(1800, e -> { btn.setVisible(true); root.repaint(); });
        t.setRepeats(false);
        root.putClientProperty("timer", t);
        return root;
    }

    private void showLoading() {
        resetGame();
        playEscenaMusic();
        JPanel loading = buildLoading();
        mainPanel.add(loading, "LOADING");
        cardLayout.show(mainPanel, "LOADING");
        Timer t = (Timer) loading.getClientProperty("timer");
        if (t != null) t.start();
    }

    // ══════════════════════════════════════════════════════════════════
    //  FABRICA DE ESCENAS
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildScene(String id) {
        switch (id) {
            case "ESCENA1":  return buildEscena1();
            case "ESCENA2":  return buildEscena2();
            case "ESCENA3":  return buildEscena3();
            case "ESCENA4":  return buildEscena4();
            case "ESCENA5":  return buildEscena5();
            case "ESCENA6":  return buildEscena6();
            case "ESCENA7":  return buildEscena7();
            case "ESCENA8":  return buildEscena8();
            case "ESCENA9":  return buildEscena9();
            case "ESCENA10": return buildEscena10();
            case "ESCENA11": return buildEscena11();
            case "ESCENA12": return buildEscena12();
            case "ESCENA13": return buildEscena13();
            case "ESCENA14": return buildEscena14();
            case "ESCENA15": return buildEscena15();
            default: return null;
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  ESCENAS
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildEscena1() {
        return buildSceneLayout("carta.png",
            "Recibes una carta de tu hermano <b>Nico</b> desde el pueblo.<br>" +
            "<i>\"Hermano... nuestra madre ha fallecido. Espero que vengas. \u2014 Nico.\"</i>",
            new Object[][]{
                {"Siguiente \u2192", (Runnable)() -> goTo("ESCENA2")}
            });
    }

    private JPanel buildEscena2() {
        return buildSceneLayout("casa.png",
            "Regresas al pueblo. Llegas a casa y tu hermano <b>Nico ha desaparecido</b>. La sala est\u00e1 destrozada.",
            new Object[][]{
                {"1. Explorar tu casa", (Runnable)() -> {
                    investigoDeDia = true;
                    JOptionPane.showMessageDialog(this,
                        "Revisas cada cuarto con cuidado.\n\n" +
                        "El cuarto de Nico fue saqueado: cajones abiertos,\n" +
                        "ropa tirada en el piso y su mochila ya no est\u00e1.\n\n" +
                        "Parece que alguien sac\u00f3 sus cosas a la fuerza.",
                        "Cuarto de Nico", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA3");
                }},
                {"2. Ir al funeral", (Runnable)() -> { investigoDeDia = false; goTo("ESCENA3"); }}
            });
    }

    private JPanel buildEscena3() {
        return buildSceneLayout("funeral.png",
            "Est\u00e1s en el funeral de tu madre. Hay silencio y miradas esquivas. <b>Do\u00f1a Tomasa</b> te observa desde lejos.",
            new Object[][]{
                {"1. Callar", (Runnable)() -> { habloConTomasa = false; goTo("ESCENA4"); }},
                {"2. Hablar con do\u00f1a Tomasa", (Runnable)() -> {
                    habloConTomasa = true;
                    JOptionPane.showMessageDialog(this,
                        "Do\u00f1a Tomasa susurra:\n\"Tu hermano le debe dinero al C\u00e1rtel del Valle.\nCuidado con los del Chueco, mijo.\"",
                        "Do\u00f1a Tomasa", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA4");
                }}
            });
    }

    private JPanel buildEscena4() {
        return buildSceneLayout("deuda.png",
            "Dos hombres del cartel te abordan. Tu hermano les debe <b>$800 pesos</b>.<br>" +
            (dinero >= 800
                ? "Tienes $" + dinero + " \u2014 puedes pagar."
                : "<b>Solo tienes $" + dinero + ". No alcanza para pagar.</b>"),
            new Object[][]{
                {"1. Pagar la deuda ($800)", (Runnable)() -> {
                    if (dinero >= 800) {
                        dinero -= 800; trabajaParaEllos = false;
                        JOptionPane.showMessageDialog(this, "Les pagas. Se van en silencio.", "Deuda pagada", JOptionPane.INFORMATION_MESSAGE);
                        goTo("ESCENA5");
                    } else {
                        JOptionPane.showMessageDialog(this, "No tienes suficiente dinero.", "Sin fondos", JOptionPane.WARNING_MESSAGE);
                    }
                }},
                {"2. Negarse a pagar", (Runnable)() -> {
                    trabajaParaEllos = false;
                    corazones = Math.max(0, corazones - 1);
                    playDanio();
                    JOptionPane.showMessageDialog(this, "Te golpean. Perdiste un coraz\u00f3n.", "\u00a1Golpe!", JOptionPane.WARNING_MESSAGE);
                    if (!alive()) { goToDeath(); return; }
                    goTo("ESCENA5");
                }},
                {"3. Trabajar para ellos", (Runnable)() -> {
                    trabajaParaEllos = true;
                    JOptionPane.showMessageDialog(this, "\u2014 Bien pensado. Tenemos un encargo para ti.", "Trato hecho", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA5");
                }}
            });
    }

    private JPanel buildEscena5() {
    return buildSceneLayout("calle.png",
        "Recorres el barrio buscando pistas sobre Nico. \u00bfCu\u00e1ndo vas a investigar?",
        new Object[][]{
            {"1. Investigar de d\u00eda", (Runnable)() -> {
                investigoDeDia = true;
                int r = JOptionPane.showOptionDialog(this,
                    "Encuentras un perro callejero. Te gru\u00f1e, pero se ve hambriento.\n\u00bfQu\u00e9 haces?",
                    "Perro callejero", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                    new String[]{"1. Irse", "2. Darle comida y acariciarlo"}, "1. Irse");
                if (r == 1) {
                    tienePerro = true;
                    playPositivo();
                    JOptionPane.showMessageDialog(this,
                        "El perro mueve la cola y te sigue a todos lados.\n\u00a1Tienes un nuevo aliado!",
                        "\u00a1Nuevo aliado!", JOptionPane.INFORMATION_MESSAGE);
                }
                goTo("ESCENA6");
            }},
            {"2. Investigar de noche", (Runnable)() -> {
                investigoDeDia = false;
                JOptionPane.showMessageDialog(this,
                    "Al caer la noche la dificultad aumenta.\nSi te preguntan la hora de noche... \u00a1CORRE!",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                int r = JOptionPane.showOptionDialog(this,
                    "Caminas a oscuras por el barrio.\nEscuchas pasos detr\u00e1s de ti y una botella que se rompe...",
                    "Noche peligrosa", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                    new String[]{"1. Seguir caminando r\u00e1pido", "2. Ir a investigar el ruido"}, "1. Seguir caminando r\u00e1pido");
                if (r == 0) {
                    // opcion 0 = "Seguir caminando rapido" → se salva
                    goTo("ESCENA6");
                } else {
                    // opcion 1 = "Ir a investigar" → te asaltan → muerte
                    playDanio();
                    JOptionPane.showMessageDialog(this,
                        "Fuiste a investigar el ruido...\nEran tres tipos con cuchillo.\nNo tuviste oportunidad.",
                        "\u00a1Te asaltaron!", JOptionPane.ERROR_MESSAGE);
                    goToDeath();
                }
            }}
        });
}

    private JPanel buildEscena6() {
        return buildSceneLayout("puente.png",
            "Llegas a un puente peatonal desvencijado. Poca luz. En el extremo opuesto se mueve una sombra.",
            new Object[][]{
                {"1. Cruzar r\u00e1pido", (Runnable)() -> goTo("ESCENA7")},
                {"2. Investigar la sombra", (Runnable)() -> {
                    if (tienePerro) {
                        playPositivo();
                        JOptionPane.showMessageDialog(this,
                            "Tu perro gru\u00f1e con fuerza y los tipos huyen.\n\u00a1El perro te salv\u00f3!",
                            "\u00a1Salvado!", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        corazones = Math.max(0, corazones - 1);
                        playDanio();
                        JOptionPane.showMessageDialog(this,
                            "Dos tipos te encuadran y te roban. Perdiste un coraz\u00f3n.",
                            "\u00a1Asalto!", JOptionPane.WARNING_MESSAGE);
                        if (!alive()) { goToDeath(); return; }
                    }
                    goTo("ESCENA7");
                }}
            });
    }

    private JPanel buildEscena7() {
        if (trabajaParaEllos)                      rutaActual = "B";
        else if (habloConTomasa || investigoDeDia) rutaActual = "A";
        else                                       rutaActual = "C";
        switch (rutaActual) {
            case "A": return buildEscena7A();
            case "B": return buildEscena7B();
            default:  return buildEscena7C();
        }
    }

    private JPanel buildEscena7A() {
        return buildSceneLayout("periodista.png",
            "<b>RUTA A \u2014 El Peri\u00f3dico</b> &nbsp;|&nbsp; En la redacci\u00f3n del Morelia Gazette te intercepta <b>Luna</b>, " +
            "una periodista que lleva meses investigando al C\u00e1rtel del Valle.",
            new Object[][]{
                {"1. Confiar en Luna y colaborar", (Runnable)() -> { confioEnLuna = true;  goTo("ESCENA8"); }},
                {"2. Desconfiar y seguir solo",    (Runnable)() -> { confioEnLuna = false; goTo("ESCENA9"); }}
            });
    }

    private JPanel buildEscena7B() {
        return buildSceneLayout("tadeo.png",
            "<b>RUTA B \u2014 El Crimen</b> &nbsp;|&nbsp; Te citan en un lugar aislado. Frente a ti est\u00e1 <b>Tadeo</b>, " +
            "el l\u00edder del C\u00e1rtel del Valle. Pone un sobre con dinero sobre la mesa.",
            new Object[][]{
                {"1. Aceptar el trabajo", (Runnable)() -> { traicionoTadeo = false; goTo("ESCENA8"); }},
                {"2. Negarse", (Runnable)() -> {
                    detenerMusica();
                    JPanel root = buildSceneLayout("final4.png",
                        "<b style='color:#FFDD44; font-size:16px;'>FINAL 4 \u2014 MUERTE</b><br>" +
                        "Te negaste a Tadeo. El cartel no perdona esa afrenta. Tu historia termina aqu\u00ed.",
                        new Object[][]{
                            {"Volver al Men\u00fa", (Runnable)() -> {
                                resetGame(); cardLayout.show(mainPanel, "MENU"); playMenuMusic();
                            }}
                        });
                    mainPanel.add(root, "FINAL4"); cardLayout.show(mainPanel, "FINAL4");
                }}
            });
    }

    private JPanel buildEscena7C() {
        return buildSceneLayout("agua.png",
            "<b>RUTA C \u2014 El Pueblo</b> &nbsp;|&nbsp; El pueblo protesta furioso por la escasez de agua. " +
            "Pancartas gritan: <i>\"\u00a1Agua es vida, no mercanc\u00eda!\"</i>",
            new Object[][]{
                {"1. Unirse a la protesta", (Runnable)() -> {
                    ignoroPueblo = false;
                    corazones = Math.max(0, corazones - 1);
                    playDanio();
                    JOptionPane.showMessageDialog(this,
                        "Un polic\u00eda te golpea con su escudo. Perdiste un coraz\u00f3n.",
                        "\u00a1Golpe policial!", JOptionPane.WARNING_MESSAGE);
                    if (!alive()) { goToDeath(); return; }
                    goTo("ESCENA8");
                }},
                {"2. Ignorar y seguir tu camino", (Runnable)() -> { ignoroPueblo = true; goTo("ESCENA8"); }}
            });
    }

    private JPanel buildEscena8() {
        switch (rutaActual) {
            case "A": return buildEscena8A();
            case "B": return buildEscena8B();
            default:  return buildEscena8C();
        }
    }

    private JPanel buildEscena8A() {
        completoRutaA = confioEnLuna;
        return buildSceneLayout("archivos.png",
            "<b>Sala de Archivos \u2014 Morelia Gazette</b> &nbsp;|&nbsp; Luna te gu\u00eda entre documentos clasificados. " +
            "Encuentras pruebas de la complicidad entre el gobierno y el cartel, " +
            "y el nombre de <b>Nico</b> en una lista de trabajadores forzados. Lo llevaron a una mina.",
            new Object[][]{
                {"Siguiente \u2192", (Runnable)() -> goTo("ESCENA9")}
            });
    }

    private JPanel buildEscena8B() {
        return buildSceneLayout("encargo.png",
            "<b>El Encargo</b> &nbsp;|&nbsp; Tadeo te desliza un paquete envuelto en cinta plateada. " +
            "\u2014 No lo abras. No preguntes. Solo entr\u00e9galo.",
            new Object[][]{
                {"1. Completar el encargo (+$100)", (Runnable)() -> {
                    traicionoTadeo = false; dinero += 100;
                    playDinero();
                    JOptionPane.showMessageDialog(this, "Entregaste el paquete. Tadeo te paga $100.", "Pago recibido", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA9");
                }},
                {"2. Traicionar a Tadeo", (Runnable)() -> {
                    traicionoTadeo = true;
                    JOptionPane.showMessageDialog(this,
                        "Abres el paquete y fotografías el contenido.\nEsto tendr\u00e1 consecuencias...",
                        "Traici\u00f3n", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA9");
                }}
            });
    }

    private JPanel buildEscena8C() {
        boolean curo = corazones < 3;
        corazones = 3;
        if (curo) playPositivo();
        return buildSceneLayout("clinica.png",
            "<b>Cl\u00ednica Comunitaria del Barrio</b>" +
            (curo ? " &nbsp;\u2014 <i>Tus heridas fueron atendidas. Corazones recuperados \u2764\u2764\u2764</i>" : "") +
            "<br>La enfermera <b>Sonia</b> limpia tus heridas sin hacer preguntas. Al terminar te mira fijamente.",
            new Object[][]{
                {"1. Irse sin preguntar", (Runnable)() -> goTo("ESCENA9")},
                {"2. Hablar con Sonia", (Runnable)() -> {
                    JOptionPane.showMessageDialog(this,
                        "Sonia baja la voz:\n\"Tu hermano estuvo aqu\u00ed hace unos d\u00edas, muy golpeado.\n" +
                        "Lo obligaron a ir a trabajar a una mina en las afueras. Ten cuidado t\u00fa tambi\u00e9n.\"",
                        "Sonia", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA9");
                }}
            });
    }

    private JPanel buildEscena9() {
        return buildSceneLayout("tiangis.png",
            "Pasas por el tianguis del barrio. &nbsp;" +
            "<b>Bolillo $25</b> &nbsp; <b>Coca $45</b> &nbsp; <b>Coca de pi\u00f1a $45</b>" +
            " &nbsp;\u2014&nbsp; Dinero actual: <b>$" + dinero + "</b>",
            new Object[][]{
                {"1. Irse sin comprar", (Runnable)() -> goTo("ESCENA10")},
                {"2. Comprar algo", (Runnable)() -> {
                    String[] opts = {
                        "Bolillo \u2014 $25",
                        "Coca \u2014 $45",
                        "Coca de pi\u00f1a \u2014 $45",
                        "Cancelar"
                    };
                    int r = JOptionPane.showOptionDialog(this,
                        "Tienes $" + dinero + " pesos. \u00bfQu\u00e9 compras?",
                        "Tianguis", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opts, opts[0]);
                    if (r == 0) {
                        if (dinero >= 25) {
                            dinero -= 25;
                            if (corazones < 3) { corazones++; playPositivo(); }
                            JOptionPane.showMessageDialog(this, "Te comiste el bolillo.", "Mmm...", JOptionPane.INFORMATION_MESSAGE);
                        } else JOptionPane.showMessageDialog(this, "No tienes suficiente dinero.", "Sin fondos", JOptionPane.WARNING_MESSAGE);
                    } else if (r == 1) {
                        if (dinero >= 45) {
                            dinero -= 45;
                            if (corazones < 3) { corazones++; playPositivo(); }
                            JOptionPane.showMessageDialog(this, "Te tomaste una Coca bien fr\u00eda.", "Mmm...", JOptionPane.INFORMATION_MESSAGE);
                        } else JOptionPane.showMessageDialog(this, "No tienes suficiente dinero.", "Sin fondos", JOptionPane.WARNING_MESSAGE);
                    } else if (r == 2) {
                        if (dinero >= 45) {
                            dinero -= 45;
                            JOptionPane.showMessageDialog(this, "La coca de pi\u00f1a sab\u00eda raro... No pas\u00f3 nada.", "Qu\u00e9 sabor", JOptionPane.INFORMATION_MESSAGE);
                        } else JOptionPane.showMessageDialog(this, "No tienes suficiente dinero.", "Sin fondos", JOptionPane.WARNING_MESSAGE);
                    }
                    goTo("ESCENA10");
                }}
            });
    }

    private JPanel buildEscena10() {
        boolean puedeSobornar = dinero >= 200;
        return buildSceneLayout("reten.png",
            "Un ret\u00e9n policial bloquea el camino. El oficial te mira con desconfianza.<br>" +
            (puedeSobornar
                ? "Tienes $" + dinero + " \u2014 podr\u00edas darle $200 de mordida."
                : "<b>Solo tienes $" + dinero + ". No alcanza para sobornar.</b>"),
            new Object[][]{
                {"1. Escapar por otro camino", (Runnable)() -> goTo("ESCENA11")},
                {"2. Sobornar ($200)" + (puedeSobornar ? "" : " [Sin fondos]"), (Runnable)() -> {
                    if (puedeSobornar) {
                        dinero -= 200;
                        JOptionPane.showMessageDialog(this, "El oficial guarda el billete. Paso libre.", "Mordida aceptada", JOptionPane.INFORMATION_MESSAGE);
                        goTo("ESCENA11");
                    } else {
                        JOptionPane.showMessageDialog(this, "No tienes suficiente dinero.", "Sin fondos", JOptionPane.WARNING_MESSAGE);
                    }
                }}
            });
    }

    private JPanel buildEscena11() {
        return buildSceneLayout("llamada.png",
            "Tu celular vibra. <b>N\u00famero desconocido \u2014 Llamada entrante.</b><br>" +
            "Solo hay est\u00e1tica y maquinaria pesada de fondo. Luego una voz ronca:<br>" +
            "<i>\"...la mina... al norte... todav\u00eda... vivo...\"</i> &nbsp; La llamada se corta.",
            new Object[][]{
                {"Siguiente \u2192", (Runnable)() -> goTo("ESCENA12")}
            });
    }

    private JPanel buildEscena12() {
        return buildSceneLayout("proyectogobierno.png",
            "Encuentras documentos filtrados: <b>Proyecto Federal de Conversi\u00f3n Qu\u00edmica \u2014 \u00c1rea Restringida.</b><br>" +
            "Desechos t\u00f3xicos no autorizados. Contaminaci\u00f3n del agua y el aire del pueblo.<br>" +
            "El gobierno y el cartel llevan a\u00f1os operando juntos en las sombras.",
            new Object[][]{
                {"Siguiente \u2192", (Runnable)() -> goTo("ESCENA13")}
            });
    }

    private JPanel buildEscena13() {
        return buildSceneLayout("mina.png",
            "Llegas a la entrada de la mina en las afueras del pueblo.<br>" +
            "Contenedores oxidados, guardias, el golpeteo constante de picos contra roca.<br>" +
            "Nico tiene que estar aqu\u00ed adentro.",
            new Object[][]{
                {"Entrar a la mina \u2192", (Runnable)() -> goTo("ESCENA14")}
            });
    }

    private JPanel buildEscena14() {
        return buildSceneLayout("grabacion.png",
            "En las entra\u00f1as de la mina encuentras una <b>sala de control clandestina</b>.<br>" +
            "Hay una grabaci\u00f3n que prueba todo: reuni\u00f3n entre funcionarios del gobierno y el liderazgo del cartel.<br>" +
            "<b>\u00bfQu\u00e9 haces con esta evidencia?</b>",
            new Object[][]{
                {"1. Publicar la grabaci\u00f3n", (Runnable)() -> {
                    vendioGrabacion = false;
                    JOptionPane.showMessageDialog(this, "La env\u00edas a Luna y a tres medios independientes. El reloj corre.", "Publicada", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA15");
                }},
                {"2. Guardar la grabaci\u00f3n", (Runnable)() -> {
                    vendioGrabacion = false;
                    JOptionPane.showMessageDialog(this, "Copias los archivos en tu tel\u00e9fono. Ahora hay que encontrar a Nico.", "Guardada", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA15");
                }},
                {"3. Vender la grabaci\u00f3n", (Runnable)() -> {
                    vendioGrabacion = true; dinero += 5000;
                    playDinero();
                    JOptionPane.showMessageDialog(this, "Te depositan $5,000. La informaci\u00f3n queda enterrada.", "Vendida", JOptionPane.INFORMATION_MESSAGE);
                    goTo("ESCENA15");
                }}
            });
    }

    private JPanel buildEscena15() {
        return buildSceneLayout("hermano.png",
            "En el fondo del t\u00facel encuentras a <b>Nico</b>. Est\u00e1 malherido pero vivo.<br>" +
            "<i>\"...pens\u00e9 que no vendr\u00edas...\"</i><br>" +
            "Te cuenta que el cartel lo amenaz\u00f3 para que trabajara ah\u00ed en silencio.<br>" +
            "Le tomas el brazo y salen juntos hacia la luz del d\u00eda.",
            new Object[][]{
                {"Ver el final \u2192", (Runnable)() -> goToFinal()}
            });
    }

    // ══════════════════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(TierraDeNadie::new);
    }
}