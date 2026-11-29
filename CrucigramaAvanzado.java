import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CrucigramaAvanzado extends JFrame {

    private static final int MAX_INTENTOS = 3;
    private static final String ARCHIVO_RECORDS = "records_crucigrama.txt";
    private static final String[] AREAS = {"Sociales", "Deportes", "Programación"};
    private static final String[] NIVELES = {"Fácil", "Medio", "Experto"};

    private static class FondoNivelPanel extends JPanel {
        private String nivel = "Fácil";
        private boolean modoOscuro = true;

        FondoNivelPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        void setNivel(String nivel) {
            this.nivel = nivel;
            repaint();
        }

        void setModoOscuro(boolean modoOscuro) {
            this.modoOscuro = modoOscuro;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Color c1, c2, figura1, figura2;
            if (modoOscuro) {
                if ("Medio".equals(nivel)) {
                    c1 = new Color(48, 34, 14);
                    c2 = new Color(28, 25, 36);
                    figura1 = new Color(245, 158, 11, 60);
                    figura2 = new Color(234, 88, 12, 50);
                } else if ("Experto".equals(nivel)) {
                    c1 = new Color(52, 16, 32);
                    c2 = new Color(24, 18, 42);
                    figura1 = new Color(239, 68, 68, 60);
                    figura2 = new Color(168, 85, 247, 55);
                } else {
                    c1 = new Color(15, 46, 36);
                    c2 = new Color(20, 28, 38);
                    figura1 = new Color(34, 197, 94, 60);
                    figura2 = new Color(20, 184, 166, 55);
                }
            } else {
                if ("Medio".equals(nivel)) {
                    c1 = new Color(254, 243, 199);
                    c2 = new Color(255, 237, 213);
                    figura1 = new Color(245, 158, 11, 75);
                    figura2 = new Color(234, 88, 12, 65);
                } else if ("Experto".equals(nivel)) {
                    c1 = new Color(254, 226, 226);
                    c2 = new Color(243, 232, 255);
                    figura1 = new Color(239, 68, 68, 70);
                    figura2 = new Color(147, 51, 234, 65);
                } else {
                    c1 = new Color(220, 252, 231);
                    c2 = new Color(204, 251, 241);
                    figura1 = new Color(34, 197, 94, 75);
                    figura2 = new Color(13, 148, 136, 65);
                }
            }

            GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);

            if ("Medio".equals(nivel)) {
                dibujarRombo(g2, (int) (w * 0.14), (int) (h * 0.25), 95, figura1);
                dibujarRombo(g2, (int) (w * 0.68), (int) (h * 0.72), 115, figura2);
                dibujarRombo(g2, (int) (w * 0.45), (int) (h * 0.18), 65, figura2);
            } else if ("Experto".equals(nivel)) {
                dibujarTriangulo(g2, (int) (w * 0.12), (int) (h * 0.78), 130, figura1);
                dibujarTriangulo(g2, (int) (w * 0.72), (int) (h * 0.25), 140, figura2);
                g2.setColor(figura1);
                g2.setStroke(new BasicStroke(3f));
                for (int i = -h; i < w + h; i += 95) {
                    g2.drawLine(i, 0, i + h, h);
                }
            } else {
                g2.setColor(figura1);
                g2.fillOval((int) (w * 0.06), (int) (h * 0.15), 180, 180);
                g2.setColor(figura2);
                g2.fillOval((int) (w * 0.62), (int) (h * 0.58), 220, 220);
                g2.fillOval((int) (w * 0.35), (int) (h * 0.72), 110, 110);
            }

            g2.dispose();
        }

        private void dibujarRombo(Graphics2D g2, int cx, int cy, int radio, Color color) {
            int[] xs = {cx, cx + radio, cx, cx - radio};
            int[] ys = {cy - radio, cy, cy + radio, cy};
            g2.setColor(color);
            g2.fillPolygon(xs, ys, 4);
        }

        private void dibujarTriangulo(Graphics2D g2, int cx, int cy, int tam, Color color) {
            int[] xs = {cx, cx + tam, cx - tam};
            int[] ys = {cy - tam, cy + tam, cy + tam};
            g2.setColor(color);
            g2.fillPolygon(xs, ys, 3);
        }
    }

    private static class Palabra {
        String pista;
        int filaInicio;
        int colInicio;
        boolean horizontal;
        String texto;
        int puntosBase;

        Palabra(String pista, int filaInicio, int colInicio, boolean horizontal, String texto, int puntosBase) {
            this.pista = pista;
            this.filaInicio = filaInicio;
            this.colInicio = colInicio;
            this.horizontal = horizontal;
            this.texto = texto.toUpperCase();
            this.puntosBase = puntosBase;
        }
    }

    private static class DatosTablero {
        char[][] matriz;
        List<Palabra> palabras;
        int tiempoLimiteSegundos;

        DatosTablero(char[][] matriz, List<Palabra> palabras, int tiempoLimiteSegundos) {
            this.matriz = matriz;
            this.palabras = palabras;
            this.tiempoLimiteSegundos = tiempoLimiteSegundos;
        }
    }

    private static class RegistroRecord {
        String jugador;
        String area;
        String nivel;
        int puntaje;
        int segundos;

        RegistroRecord(String jugador, String area, String nivel, int puntaje, int segundos) {
            this.jugador = jugador;
            this.area = area;
            this.nivel = nivel;
            this.puntaje = puntaje;
            this.segundos = segundos;
        }

        String aLinea() {
            return jugador.replace(";", ",") + ";" + area + ";" + nivel + ";" + puntaje + ";" + segundos;
        }

        static RegistroRecord desdeLinea(String linea) {
            String[] partes = linea.split(";");
            if (partes.length < 5) return null;
            try {
                return new RegistroRecord(
                        partes[0],
                        partes[1],
                        partes[2],
                        Integer.parseInt(partes[3].trim()),
                        Integer.parseInt(partes[4].trim())
                );
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }

    private FondoNivelPanel panelFondo;
    private JPanel barraSuperior;
    private JPanel panelLateral;
    private JLabel tituloPista;
    private JTextField[][] casillas;
    private JPanel panelTablero;
    private JLabel lblTextoPista;
    private JLabel lblJugador;
    private JLabel lblPuntaje;
    private JLabel lblIntentos;
    private JLabel lblTiempo;
    private JButton btnVerificar;
    private JButton btnSiguienteNivel;
    private JButton btnTema;
    private JTextField txtNombreBarra;
    private JComboBox<String> comboAreas;
    private JComboBox<String> comboNiveles;

    private boolean modoOscuro = true;
    private Timer cronometro;
    private int tiempoLimite = 105;
    private int tiempoRestante = 105;
    private int intentosRestantes = MAX_INTENTOS;
    private int puntajeActual = 0;
    private boolean partidaTerminada = false;

    private char[][] matrizActual;
    private List<Palabra> palabrasNivelActual = new ArrayList<>();
    private String nombreJugador = "Jugador";
    private String areaActual = "Sociales";
    private String nivelActual = "Fácil";

    public CrucigramaAvanzado() {
        setTitle("Crucigrama Visual — Áreas y Niveles");
        setSize(1260, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        panelFondo = new FondoNivelPanel(new BorderLayout(15, 15));
        setContentPane(panelFondo);

        mostrarSelectorInicial();
        setTitle("Crucigrama Visual — " + nombreJugador);

        inicializarCronometro();
        inicializarBarraSuperior();
        inicializarPanelLateralPistas();
        cargarPartida(areaActual, nivelActual);
        aplicarTema();
    }

    private DatosTablero construirDesdePalabras(int filas, int columnas, List<Palabra> palabras, int tiempoLimiteSeg) {
        char[][] matriz = new char[filas][columnas];
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                matriz[f][c] = '#';
            }
        }

        for (Palabra p : palabras) {
            for (int i = 0; i < p.texto.length(); i++) {
                int f = p.horizontal ? p.filaInicio : p.filaInicio + i;
                int c = p.horizontal ? p.colInicio + i : p.colInicio;

                if (f < 0 || f >= filas || c < 0 || c >= columnas) {
                    throw new IllegalArgumentException("La palabra " + p.texto + " se sale del tablero.");
                }

                char letra = p.texto.charAt(i);
                if (matriz[f][c] != '#' && matriz[f][c] != letra) {
                    throw new IllegalArgumentException(
                            "Conflicto de cruce en (" + f + "," + c + "): '" + matriz[f][c] + "' vs '" + letra + "' en " + p.texto
                    );
                }
                matriz[f][c] = letra;
            }
        }

        return new DatosTablero(matriz, palabras, tiempoLimiteSeg);
    }

    private void inicializarCronometro() {
        cronometro = new Timer(1000, e -> {
            if (partidaTerminada) {
                cronometro.stop();
                return;
            }
            tiempoRestante--;
            actualizarEtiquetaTiempo();
            if (tiempoRestante <= 0) {
                tiempoRestante = 0;
                actualizarEtiquetaTiempo();
                finalizarPorDerrota("¡Se agotó el tiempo!");
            }
        });
    }

    private void actualizarEtiquetaTiempo() {
        int minutos = tiempoRestante / 60;
        int segundos = tiempoRestante % 60;
        if (lblTiempo != null) {
            lblTiempo.setText(String.format("Tiempo: %02d:%02d", minutos, segundos));
        }
    }

    private void actualizarEtiquetaPuntaje() {
        if (lblPuntaje != null) {
            lblPuntaje.setText("Puntos: " + puntajeActual);
        }
    }

    private void actualizarEtiquetaIntentos() {
        if (lblIntentos != null) {
            lblIntentos.setText("Intentos: " + intentosRestantes + "/" + MAX_INTENTOS);
        }
    }

    private void mostrarSelectorInicial() {
        JDialog dialogo = new JDialog(this, "Configurar Partida", true);
        dialogo.setSize(540, 480);
        dialogo.setLocationRelativeTo(null);
        dialogo.setLayout(new BorderLayout(12, 12));
        dialogo.getContentPane().setBackground(new Color(28, 31, 38));

        JPanel panelSuperior = new JPanel();
        panelSuperior.setLayout(new BoxLayout(panelSuperior, BoxLayout.Y_AXIS));
        panelSuperior.setBackground(new Color(28, 31, 38));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(16, 25, 5, 25));

        JLabel titulo = new JLabel("CRUCIGRAMA VISUAL", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNombre = new JLabel("Escribe tu nombre:");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNombre.setForeground(new Color(180, 200, 230));
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField campoNombre = new JTextField(nombreJugador);
        campoNombre.setMaximumSize(new Dimension(280, 32));
        campoNombre.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campoNombre.setHorizontalAlignment(JTextField.CENTER);
        campoNombre.setBackground(new Color(45, 49, 60));
        campoNombre.setForeground(Color.WHITE);
        campoNombre.setCaretColor(Color.CYAN);
        campoNombre.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 2, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        JLabel lblArea = new JLabel("1. Escoge el área temática:");
        lblArea.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblArea.setForeground(new Color(120, 220, 170));
        lblArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        JComboBox<String> selectorArea = new JComboBox<>(AREAS);
        selectorArea.setSelectedItem(areaActual);
        selectorArea.setMaximumSize(new Dimension(240, 32));
        selectorArea.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel lblNivel = new JLabel("2. Escoge la dificultad (3 intentos por partida):");
        lblNivel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNivel.setForeground(new Color(100, 180, 255));
        lblNivel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelSuperior.add(titulo);
        panelSuperior.add(Box.createRigidArea(new Dimension(0, 12)));
        panelSuperior.add(lblNombre);
        panelSuperior.add(Box.createRigidArea(new Dimension(0, 5)));
        panelSuperior.add(campoNombre);
        panelSuperior.add(Box.createRigidArea(new Dimension(0, 12)));
        panelSuperior.add(lblArea);
        panelSuperior.add(Box.createRigidArea(new Dimension(0, 5)));
        panelSuperior.add(selectorArea);
        panelSuperior.add(Box.createRigidArea(new Dimension(0, 12)));
        panelSuperior.add(lblNivel);

        dialogo.add(panelSuperior, BorderLayout.NORTH);

        JPanel panelOpciones = new JPanel(new GridLayout(3, 1, 9, 9));
        panelOpciones.setBackground(new Color(28, 31, 38));
        panelOpciones.setBorder(BorderFactory.createEmptyBorder(5, 25, 18, 25));

        JButton btnFacil = crearBotonNivel("FÁCIL (x1 pts · 01:45) — Base y conceptos directos", new Color(46, 160, 67));
        JButton btnMedio = crearBotonNivel("MEDIO (x2 pts · 02:15) — Más cruces y deducción", new Color(210, 153, 34));
        JButton btnExperto = crearBotonNivel("EXPERTO (x3 pts · 02:45) — Mayor reto y precisión", new Color(207, 65, 65));

        btnFacil.addActionListener(e -> {
            guardarNombreDesdeCampo(campoNombre.getText());
            areaActual = (String) selectorArea.getSelectedItem();
            nivelActual = "Fácil";
            dialogo.dispose();
        });

        btnMedio.addActionListener(e -> {
            guardarNombreDesdeCampo(campoNombre.getText());
            areaActual = (String) selectorArea.getSelectedItem();
            nivelActual = "Medio";
            dialogo.dispose();
        });

        btnExperto.addActionListener(e -> {
            guardarNombreDesdeCampo(campoNombre.getText());
            areaActual = (String) selectorArea.getSelectedItem();
            nivelActual = "Experto";
            dialogo.dispose();
        });

        panelOpciones.add(btnFacil);
        panelOpciones.add(btnMedio);
        panelOpciones.add(btnExperto);
        dialogo.add(panelOpciones, BorderLayout.CENTER);

        dialogo.setVisible(true);
    }

    private void guardarNombreDesdeCampo(String texto) {
        String limpio = texto == null ? "" : texto.trim();
        nombreJugador = limpio.isEmpty() ? "Jugador" : limpio;
    }

    private JButton crearBotonNivel(String texto, Color colorBorde) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setForeground(Color.WHITE);
        boton.setBackground(new Color(42, 46, 56));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(colorBorde, 2, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return boton;
    }

    private void inicializarBarraSuperior() {
        barraSuperior = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 12));
        barraSuperior.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.BLACK));

        lblJugador = new JLabel("Jugador: " + nombreJugador);
        lblJugador.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtNombreBarra = new JTextField(nombreJugador, 7);
        txtNombreBarra.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNombreBarra.setBorder(new LineBorder(Color.BLACK, 1));
        txtNombreBarra.addActionListener(e -> actualizarNombreEnJuego());

        JButton btnAplicarNombre = new JButton("OK");
        btnAplicarNombre.setBackground(new Color(55, 85, 130));
        btnAplicarNombre.setForeground(Color.WHITE);
        btnAplicarNombre.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAplicarNombre.setFocusPainted(false);
        btnAplicarNombre.addActionListener(e -> actualizarNombreEnJuego());

        comboAreas = new JComboBox<>(AREAS);
        comboAreas.setSelectedItem(areaActual);
        comboAreas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comboAreas.addActionListener(e -> {
            String elegidoArea = (String) comboAreas.getSelectedItem();
            if (elegidoArea != null) {
                cargarPartida(elegidoArea, nivelActual);
            }
        });

        comboNiveles = new JComboBox<>(NIVELES);
        comboNiveles.setSelectedItem(nivelActual);
        comboNiveles.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comboNiveles.addActionListener(e -> {
            String elegidoNivel = (String) comboNiveles.getSelectedItem();
            if (elegidoNivel != null) {
                cargarPartida(areaActual, elegidoNivel);
            }
        });

        lblPuntaje = new JLabel("Puntos: 0");
        lblPuntaje.setFont(new Font("Segoe UI", Font.BOLD, 13));

        lblIntentos = new JLabel("Intentos: 3/3");
        lblIntentos.setFont(new Font("Segoe UI", Font.BOLD, 13));

        lblTiempo = new JLabel("Tiempo: 01:45");
        lblTiempo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btnVerificar = new JButton("Verificar");
        btnVerificar.setBackground(new Color(46, 160, 67));
        btnVerificar.setForeground(Color.WHITE);
        btnVerificar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVerificar.setFocusPainted(false);
        btnVerificar.addActionListener(e -> verificarTablero());

        btnSiguienteNivel = new JButton("Siguiente Nivel");
        btnSiguienteNivel.setBackground(new Color(37, 99, 235));
        btnSiguienteNivel.setForeground(Color.WHITE);
        btnSiguienteNivel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSiguienteNivel.setFocusPainted(false);
        btnSiguienteNivel.addActionListener(e -> pasarAlSiguienteNivel());

        btnTema = new JButton("Modo Claro");
        btnTema.setBackground(new Color(71, 85, 105));
        btnTema.setForeground(Color.WHITE);
        btnTema.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnTema.setFocusPainted(false);
        btnTema.addActionListener(e -> alternarModoOscuro());

        JButton btnRecords = new JButton("Récords");
        btnRecords.setBackground(new Color(130, 80, 180));
        btnRecords.setForeground(Color.WHITE);
        btnRecords.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRecords.setFocusPainted(false);
        btnRecords.addActionListener(e -> mostrarVentanaRecords());

        barraSuperior.add(lblJugador);
        barraSuperior.add(txtNombreBarra);
        barraSuperior.add(btnAplicarNombre);
        barraSuperior.add(comboAreas);
        barraSuperior.add(comboNiveles);
        barraSuperior.add(lblPuntaje);
        barraSuperior.add(lblIntentos);
        barraSuperior.add(lblTiempo);
        barraSuperior.add(btnVerificar);
        barraSuperior.add(btnSiguienteNivel);
        barraSuperior.add(btnTema);
        barraSuperior.add(btnRecords);

        add(barraSuperior, BorderLayout.NORTH);
    }

    private void pasarAlSiguienteNivel() {
        int idxNivel = -1;
        for (int i = 0; i < NIVELES.length; i++) {
            if (NIVELES[i].equals(nivelActual)) {
                idxNivel = i;
                break;
            }
        }

        if (idxNivel >= 0 && idxNivel < NIVELES.length - 1) {
            cargarPartida(areaActual, NIVELES[idxNivel + 1]);
        } else {
            int idxArea = -1;
            for (int i = 0; i < AREAS.length; i++) {
                if (AREAS[i].equals(areaActual)) {
                    idxArea = i;
                    break;
                }
            }
            String siguienteArea = AREAS[(idxArea + 1) % AREAS.length];
            cargarPartida(siguienteArea, NIVELES[0]);
        }
        aplicarTema();
    }

    private void alternarModoOscuro() {
        modoOscuro = !modoOscuro;
        aplicarTema();
    }

    private void aplicarTema() {
        if (panelFondo != null) {
            panelFondo.setModoOscuro(modoOscuro);
        }
        if (btnTema != null) {
            btnTema.setText(modoOscuro ? "Modo Claro" : "Modo Oscuro");
        }

        Color fondoPanel = modoOscuro ? new Color(34, 37, 46) : new Color(248, 250, 252);
        Color textoNormal = modoOscuro ? Color.WHITE : new Color(15, 23, 42);
        Color campoFondo = modoOscuro ? new Color(45, 49, 60) : Color.WHITE;

        if (barraSuperior != null) {
            barraSuperior.setBackground(fondoPanel);
        }
        if (lblJugador != null) {
            lblJugador.setForeground(modoOscuro ? new Color(120, 220, 170) : new Color(21, 128, 61));
        }
        if (lblPuntaje != null) {
            lblPuntaje.setForeground(modoOscuro ? new Color(250, 204, 21) : new Color(161, 98, 7));
        }
        if (lblIntentos != null) {
            lblIntentos.setForeground(modoOscuro ? new Color(251, 146, 60) : new Color(194, 65, 12));
        }
        if (lblTiempo != null) {
            lblTiempo.setForeground(modoOscuro ? new Color(255, 140, 140) : new Color(185, 28, 28));
        }
        if (txtNombreBarra != null) {
            txtNombreBarra.setBackground(campoFondo);
            txtNombreBarra.setForeground(textoNormal);
            txtNombreBarra.setCaretColor(modoOscuro ? Color.CYAN : Color.BLACK);
        }
        if (panelLateral != null) {
            panelLateral.setBackground(fondoPanel);
            panelLateral.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(Color.BLACK, 2),
                    BorderFactory.createEmptyBorder(25, 18, 25, 18)
            ));
        }
        if (tituloPista != null) {
            tituloPista.setForeground(modoOscuro ? new Color(100, 180, 255) : new Color(29, 78, 216));
        }
        if (lblTextoPista != null) {
            lblTextoPista.setForeground(textoNormal);
        }

        if (casillas != null && matrizActual != null) {
            for (int f = 0; f < matrizActual.length; f++) {
                for (int c = 0; c < matrizActual[0].length; c++) {
                    if (matrizActual[f][c] != '#') {
                        JTextField celda = casillas[f][c];
                        celda.setBorder(new LineBorder(Color.BLACK, 3));
                        celda.setBackground(campoFondo);
                        celda.setForeground(textoNormal);
                        celda.setCaretColor(textoNormal);
                    }
                }
            }
        }

        revalidate();
        repaint();
    }

    private void actualizarNombreEnJuego() {
        guardarNombreDesdeCampo(txtNombreBarra.getText());
        txtNombreBarra.setText(nombreJugador);
        lblJugador.setText("Jugador: " + nombreJugador);
        setTitle("Crucigrama Visual — " + nombreJugador);
    }

    private void inicializarPanelLateralPistas() {
        panelLateral = new JPanel();
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));
        panelLateral.setPreferredSize(new Dimension(310, 0));

        tituloPista = new JLabel("PISTA");
        tituloPista.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tituloPista.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblTextoPista = new JLabel("<html><center>¡Hola, " + nombreJugador + "! Escribe 1 letra por casilla y haz clic en una celda para ver su pista.</center></html>");
        lblTextoPista.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTextoPista.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelLateral.add(tituloPista);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 20)));
        panelLateral.add(lblTextoPista);

        add(panelLateral, BorderLayout.EAST);
    }

    private DatosTablero obtenerDatosTablero(String area, String nivel) {
        int limiteSeg = "Experto".equals(nivel) ? 165 : ("Medio".equals(nivel) ? 135 : 105);
        List<Palabra> palabras = new ArrayList<>();

        if ("Sociales".equals(area)) {
            if ("Medio".equals(nivel)) {
                // CHUQUISACA (fila 3, col 0): C(3,0) H(3,1) U(3,2) Q(3,3) U(3,4) I(3,5) S(3,6) A(3,7) C(3,8) A(3,9)
                // SUCRE vertical (fila 3, col 6): S(3,6) U(4,6) C(5,6) R(6,6) E(7,6)
                // ANDINA vertical (fila 3, col 7): A(3,7) N(4,7) D(5,7) I(6,7) N(7,7) A(8,7)
                // SALAR horizontal (fila 6, col 2): S(6,2) A(6,3) L(6,4) A(6,5) R(6,6)
                palabras.add(new Palabra("Capital histórica y constitucional de Bolivia, cuna de la independencia.", 3, 0, true, "CHUQUISACA", 140));
                palabras.add(new Palabra("Ciudad boliviana declarada Patrimonio de la Humanidad por su centro histórico.", 3, 6, false, "SUCRE", 130));
                palabras.add(new Palabra("Región geográfica alta y fría del occidente de Bolivia.", 3, 7, false, "ANDINA", 130));
                palabras.add(new Palabra("Gran extensión de sal en el altiplano boliviano, famosa por su efecto espejo.", 6, 2, true, "SALAR", 140));
                return construirDesdePalabras(9, 11, palabras, limiteSeg);
            } else if ("Experto".equals(nivel)) {
                // COCHABAMBA (fila 2, col 0): C(2,0) O(2,1) C(2,2) H(2,3) A(2,4) B(2,5) A(2,6) M(2,7) B(2,8) A(2,9)
                // ORURO vertical (fila 2, col 1): O(2,1) R(3,1) U(4,1) R(5,1) O(6,1)
                // AYMARA vertical (fila 2, col 4): A(2,4) Y(3,4) M(4,4) A(5,4) R(6,4) A(7,4)
                // MAMA horizontal (fila 4, col 4): M(4,4) A(4,5) M(4,6) A(4,7)
                // RITO horizontal (fila 6, col 4): R(6,4) I(6,5) T(6,6) O(6,7)
                palabras.add(new Palabra("Departamento boliviano conocido como la ciudad jardín y el valle central.", 2, 0, true, "COCHABAMBA", 190));
                palabras.add(new Palabra("Capital del folklore boliviano, célebre por su carnaval declarado patrimonio.", 2, 1, false, "ORURO", 180));
                palabras.add(new Palabra("Pueblo originario andino de amplia presencia en el altiplano y lago Titicaca.", 2, 4, false, "AYMARA", 180));
                palabras.add(new Palabra("Término de respeto y afecto en lenguas originarias como el quechua y aymara.", 4, 4, true, "MAMA", 160));
                palabras.add(new Palabra("Celebración o costumbre ceremonial tradicional de una comunidad.", 6, 4, true, "RITO", 160));
                return construirDesdePalabras(8, 11, palabras, limiteSeg);
            } else {
                // UYUNI horizontal (fila 1, col 0): U(1,0) Y(1,1) U(1,2) N(1,3) I(1,4)
                // YUNGAS vertical (fila 1, col 1): Y(1,1) U(2,1) N(3,1) G(4,1) A(5,1) S(6,1)
                // NACION horizontal (fila 3, col 1): N(3,1) A(3,2) C(3,3) I(3,4) O(3,5) N(3,6) [cruza en (3,1)=N]
                // INCA vertical (fila 3, col 3): C(3,3) no es I -> usemos CUIDAD vertical (fila 3, col 3): C(3,3) U(4,3) I(5,3) D(6,3) A(7,3) D(8,3) [cruza en (3,3)=C]
                palabras.add(new Palabra("Población potosina puerta de entrada al mayor salar de Bolivia.", 1, 0, true, "UYUNI", 110));
                palabras.add(new Palabra("Región de valles escarpados y vegetación subtropical en La Paz.", 1, 1, false, "YUNGAS", 110));
                palabras.add(new Palabra("Comunidad histórica y política organizada bajo un mismo Estado.", 3, 1, true, "NACION", 120));
                palabras.add(new Palabra("Asentamiento urbano importante de un departamento boliviano.", 3, 3, false, "CUIDAD", 120));
                return construirDesdePalabras(9, 8, palabras, limiteSeg);
            }
        } else if ("Deportes".equals(area)) {
            if ("Medio".equals(nivel)) {
                // CANCHA horizontal (fila 2, col 0): C(2,0) A(2,1) N(2,2) C(2,3) H(2,4) A(2,5)
                // ARBITRO vertical (fila 2, col 1): A(2,1) R(3,1) B(4,1) I(5,1) T(6,1) R(7,1) O(8,1)
                // BALON horizontal (fila 4, col 1): B(4,1) A(4,2) L(4,3) O(4,4) N(4,5)
                // TIRO horizontal (fila 6, col 1): T(6,1) I(6,2) R(6,3) O(6,4)
                palabras.add(new Palabra("Terreno de juego delimitado donde se disputa un partido.", 2, 0, true, "CANCHA", 130));
                palabras.add(new Palabra("Juez encargado de hacer cumplir las reglas durante el encuentro.", 2, 1, false, "ARBITRO", 140));
                palabras.add(new Palabra("Esférico reglamentario empleado en disciplinas como el fútbol o baloncesto.", 4, 1, true, "BALON", 130));
                palabras.add(new Palabra("Lanzamiento o disparo dirigido hacia un objetivo o portería.", 6, 1, true, "TIRO", 120));
                return construirDesdePalabras(9, 7, palabras, limiteSeg);
            } else if ("Experto".equals(nivel)) {
                // CAMPEONATO horizontal (fila 2, col 0): C(2,0) A(2,1) M(2,2) P(2,3) E(2,4) O(2,5) N(2,6) A(2,7) T(2,8) O(2,9)
                // ARBITRO vertical (fila 2, col 1): A(2,1) R(3,1) B(4,1) I(5,1) T(6,1) R(7,1) O(8,1)
                // BALON horizontal (fila 4, col 1): B(4,1) A(4,2) L(4,3) O(4,4) N(4,5)
                // ATLETISMO vertical (fila 2, col 7): A(2,7) T(3,7) L(4,7) E(5,7) T(6,7) I(7,7) S(8,7) M(9,7) O(10,7)
                // TORNEO horizontal (fila 6, col 1): T(6,1) O(6,2) R(6,3) N(6,4) E(6,5) O(6,6)
                palabras.add(new Palabra("Certamen deportivo que define al ganador o campeón de una temporada.", 2, 0, true, "CAMPEONATO", 190));
                palabras.add(new Palabra("Juez encargado de hacer cumplir las reglas durante el encuentro.", 2, 1, false, "ARBITRO", 170));
                palabras.add(new Palabra("Esférico reglamentario empleado en disciplinas como el fútbol o baloncesto.", 4, 1, true, "BALON", 160));
                palabras.add(new Palabra("Disciplina deportiva que reúne pruebas de pista y campo.", 2, 7, false, "ATLETISMO", 180));
                palabras.add(new Palabra("Competencia deportiva organizada entre varios equipos o jugadores.", 6, 1, true, "TORNEO", 170));
                return construirDesdePalabras(11, 11, palabras, limiteSeg);
            } else {
                // FUTBOL horizontal (fila 1, col 0): F(1,0) U(1,1) T(1,2) B(1,3) O(1,4) L(1,5)
                // TORNEO vertical (fila 1, col 2): T(1,2) O(2,2) R(3,2) N(4,2) E(5,2) O(6,2)
                // RED horizontal (fila 3, col 2): R(3,2) E(3,3) D(3,4)
                palabras.add(new Palabra("Deporte de equipo jugado entre dos conjuntos que buscan anotar goles.", 1, 0, true, "FUTBOL", 110));
                palabras.add(new Palabra("Competencia deportiva organizada entre varios equipos o jugadores.", 1, 2, false, "TORNEO", 120));
                palabras.add(new Palabra("Malla sujeta a los postes de la portería donde se marcan los tantos.", 3, 2, true, "RED", 110));
                return construirDesdePalabras(7, 7, palabras, limiteSeg);
            }
        } else {
            if ("Medio".equals(nivel)) {
                // ALGORITMO horizontal (fila 2, col 0): A(2,0) L(2,1) G(2,2) O(2,3) R(2,4) I(2,5) T(2,6) M(2,7) O(2,8)
                // LOGICA vertical (fila 2, col 1): L(2,1) O(3,1) G(4,1) I(5,1) C(6,1) A(7,1)
                // GETTER horizontal (fila 4, col 1): G(4,1) E(4,2) T(4,3) T(4,4) E(4,5) R(4,6)
                // RAMA vertical (fila 2, col 4): R(2,4) A(3,4) M(4,4) A(5,4)
                palabras.add(new Palabra("Secuencia ordenada y finita de pasos lógicos para resolver un problema.", 2, 0, true, "ALGORITMO", 140));
                palabras.add(new Palabra("Razonamiento booleano y condicional que guía las decisiones del programa.", 2, 1, false, "LOGICA", 130));
                palabras.add(new Palabra("Método de acceso usado para obtener el valor de un atributo privado.", 4, 1, true, "GETTER", 130));
                palabras.add(new Palabra("Línea de desarrollo paralela en sistemas de control de versiones.", 2, 4, false, "RAMA", 120));
                return construirDesdePalabras(8, 10, palabras, limiteSeg);
            } else if ("Experto".equals(nivel)) {
                // RECURSION horizontal (fila 2, col 0): R(2,0) E(2,1) C(2,2) U(2,3) R(2,4) S(2,5) I(2,6) O(2,7) N(2,8)
                // ENLACE vertical (fila 2, col 1): E(2,1) N(3,1) L(4,1) A(5,1) C(6,1) E(7,1)
                // LISTA horizontal (fila 4, col 1): L(4,1) I(4,2) S(4,3) T(4,4) A(4,5)
                // ENTRADA horizontal (fila 6, col 1): E(6,1) N(6,2) T(6,3) R(6,4) A(6,5) D(6,6) A(6,7)
                palabras.add(new Palabra("Técnica en la que una función se invoca a sí misma para resolver subproblemas.", 2, 0, true, "RECURSION", 190));
                palabras.add(new Palabra("Referencia o conexión entre nodos, punteros o recursos de un sistema.", 2, 1, false, "ENLACE", 170));
                palabras.add(new Palabra("Estructura lineal de elementos ordenados donde se insertan o consultan datos.", 4, 1, true, "LISTA", 170));
                palabras.add(new Palabra("Dato o parámetro que recibe un programa o función para ser procesado.", 6, 1, true, "ENTRADA", 180));
                return construirDesdePalabras(8, 10, palabras, limiteSeg);
            } else {
                // ARREGLO horizontal (fila 1, col 0): A(1,0) R(1,1) R(1,2) E(1,3) G(1,4) L(1,5) O(1,6)
                // RAMA vertical (fila 1, col 1): R(1,1) A(2,1) M(3,1) A(4,1)
                // MODULO horizontal (fila 3, col 1): M(3,1) O(3,2) D(3,3) U(3,4) L(3,5) O(3,6)
                palabras.add(new Palabra("Estructura ordenada que almacena elementos del mismo tipo en memoria.", 1, 0, true, "ARREGLO", 120));
                palabras.add(new Palabra("Línea de desarrollo paralela en sistemas de control de versiones.", 1, 1, false, "RAMA", 110));
                palabras.add(new Palabra("Unidad independiente de código que agrupa funciones o componentes.", 3, 1, true, "MODULO", 120));
                return construirDesdePalabras(5, 8, palabras, limiteSeg);
            }
        }
    }

    private int obtenerMultiplicadorNivel() {
        if ("Experto".equals(nivelActual)) return 3;
        if ("Medio".equals(nivelActual)) return 2;
        return 1;
    }

    private void cargarPartida(String area, String nivel) {
        this.areaActual = area;
        this.nivelActual = nivel;
        this.partidaTerminada = false;
        this.intentosRestantes = MAX_INTENTOS;
        this.puntajeActual = 0;

        if (panelFondo != null) {
            panelFondo.setNivel(nivel);
        }
        if (comboAreas != null && !area.equals(comboAreas.getSelectedItem())) {
            comboAreas.setSelectedItem(area);
        }
        if (comboNiveles != null && !nivel.equals(comboNiveles.getSelectedItem())) {
            comboNiveles.setSelectedItem(nivel);
        }
        if (btnVerificar != null) {
            btnVerificar.setEnabled(true);
        }

        DatosTablero datos = obtenerDatosTablero(area, nivel);
        this.tiempoLimite = datos.tiempoLimiteSegundos;
        this.tiempoRestante = this.tiempoLimite;
        this.palabrasNivelActual = datos.palabras;

        actualizarEtiquetaTiempo();
        actualizarEtiquetaPuntaje();
        actualizarEtiquetaIntentos();
        cronometro.restart();

        inicializarTablero(datos.matriz);
        aplicarTema();
    }

    private void inicializarTablero(char[][] matriz) {
        if (panelTablero != null) {
            remove(panelTablero);
        }

        this.matrizActual = matriz;
        int filas = matriz.length;
        int columnas = matriz[0].length;

        panelTablero = new JPanel(new GridLayout(filas, columnas, 5, 5));
        panelTablero.setOpaque(false);
        panelTablero.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        casillas = new JTextField[filas][columnas];
        int tamanoFuente = (columnas > 9) ? 16 : 22;

        Color campoFondo = modoOscuro ? new Color(45, 49, 60) : Color.WHITE;
        Color textoNormal = modoOscuro ? Color.WHITE : new Color(15, 23, 42);

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                JTextField celda = new JTextField();
                celda.setHorizontalAlignment(JTextField.CENTER);
                celda.setFont(new Font("Segoe UI", Font.BOLD, tamanoFuente));

                if (matriz[f][c] == '#') {
                    celda.setEnabled(false);
                    celda.setOpaque(false);
                    celda.setBorder(BorderFactory.createEmptyBorder());
                } else {
                    celda.setOpaque(true);
                    celda.setBackground(campoFondo);
                    celda.setForeground(textoNormal);
                    celda.setCaretColor(textoNormal);
                    celda.setBorder(new LineBorder(Color.BLACK, 3));

                    celda.addKeyListener(new KeyAdapter() {
                        @Override
                        public void keyTyped(KeyEvent e) {
                            char ch = e.getKeyChar();
                            if (ch == KeyEvent.VK_BACK_SPACE || ch == KeyEvent.VK_DELETE) {
                                return;
                            }
                            if (!Character.isLetter(ch)) {
                                e.consume();
                                return;
                            }
                            if (celda.getText().length() >= 1 && celda.getSelectedText() == null) {
                                e.consume();
                            }
                        }

                        @Override
                        public void keyReleased(KeyEvent e) {
                            String actual = celda.getText();
                            if (!actual.isEmpty()) {
                                celda.setText(actual.substring(0, 1).toUpperCase());
                            }
                        }
                    });

                    final int filaActual = f;
                    final int colActual = c;
                    celda.addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override
                        public void mouseClicked(java.awt.event.MouseEvent e) {
                            mostrarPistaPorCoordenada(filaActual, colActual);
                        }
                    });
                }

                casillas[f][c] = celda;
                panelTablero.add(celda);
            }
        }

        add(panelTablero, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void mostrarPistaPorCoordenada(int fila, int col) {
        List<Palabra> coincidentes = new ArrayList<>();
        for (Palabra p : palabrasNivelActual) {
            for (int i = 0; i < p.texto.length(); i++) {
                int f = p.horizontal ? p.filaInicio : p.filaInicio + i;
                int c = p.horizontal ? p.colInicio + i : p.colInicio;
                if (f == fila && c == col) {
                    coincidentes.add(p);
                    break;
                }
            }
        }

        if (coincidentes.isEmpty()) return;

        int mult = obtenerMultiplicadorNivel();
        StringBuilder html = new StringBuilder("<html><center>");
        for (Palabra p : coincidentes) {
            String dir = p.horizontal ? "Horizontal" : "Vertical";
            int pts = p.puntosBase * mult;
            html.append("<b>[").append(dir).append(" · +").append(pts).append(" pts]</b><br>")
                    .append(p.pista).append("<br><br>");
        }
        html.append("</center></html>");
        lblTextoPista.setText(html.toString());
    }

    private int calcularPuntosPalabrasCompletas() {
        int mult = obtenerMultiplicadorNivel();
        int puntos = 0;

        for (Palabra p : palabrasNivelActual) {
            boolean palabraCorrecta = true;
            for (int i = 0; i < p.texto.length(); i++) {
                int f = p.horizontal ? p.filaInicio : p.filaInicio + i;
                int c = p.horizontal ? p.colInicio + i : p.colInicio;
                if (f < matrizActual.length && c < matrizActual[0].length) {
                    String val = casillas[f][c].getText().trim().toUpperCase();
                    if (val.isEmpty() || val.charAt(0) != p.texto.charAt(i)) {
                        palabraCorrecta = false;
                        break;
                    }
                }
            }
            if (palabraCorrecta) {
                puntos += p.puntosBase * mult;
            }
        }
        return puntos;
    }

    private void verificarTablero() {
        if (partidaTerminada) return;

        int puntosPalabras = calcularPuntosPalabrasCompletas();
        int aciertosLetras = 0;
        int totalLetras = 0;

        for (int f = 0; f < matrizActual.length; f++) {
            for (int c = 0; c < matrizActual[0].length; c++) {
                if (matrizActual[f][c] != '#') {
                    totalLetras++;
                    String texto = casillas[f][c].getText().trim().toUpperCase();
                    if (!texto.isEmpty() && texto.charAt(0) == matrizActual[f][c]) {
                        casillas[f][c].setBackground(new Color(34, 197, 94));
                        casillas[f][c].setForeground(Color.BLACK);
                        aciertosLetras++;
                    } else {
                        casillas[f][c].setBackground(new Color(239, 68, 68));
                        casillas[f][c].setForeground(Color.WHITE);
                    }
                }
            }
        }

        boolean todoCompletado = (aciertosLetras == totalLetras && totalLetras > 0);

        if (todoCompletado) {
            cronometro.stop();
            partidaTerminada = true;
            btnVerificar.setEnabled(false);

            int mult = obtenerMultiplicadorNivel();
            int segundosUsados = tiempoLimite - tiempoRestante;
            int bonoTiempo = Math.max(50 * mult, (300 * mult) - (segundosUsados * 2));
            puntajeActual = puntosPalabras + bonoTiempo;
            actualizarEtiquetaPuntaje();

            guardarRecord(new RegistroRecord(nombreJugador, areaActual, nivelActual, puntajeActual, segundosUsados));

            JOptionPane.showMessageDialog(
                    this,
                    "¡Felicidades, " + nombreJugador + "! Completaste " + areaActual + " (" + nivelActual + ").\n" +
                            "Puntos por palabras: +" + puntosPalabras + "\n" +
                            "Bono por rapidez (" + segundosUsados + "s): +" + bonoTiempo + "\n" +
                            "PUNTAJE FINAL: " + puntajeActual + " pts\n\n" +
                            "¡Récord guardado! Usa 'Siguiente Nivel' para seguir.",
                    "¡Victoria!",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            puntajeActual = puntosPalabras;
            actualizarEtiquetaPuntaje();

            intentosRestantes--;
            actualizarEtiquetaIntentos();

            if (intentosRestantes <= 0) {
                intentosRestantes = 0;
                actualizarEtiquetaIntentos();
                finalizarPorDerrota("¡Se acabaron los 3 intentos!");
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        nombreJugador + ", aún no está completo.\n" +
                                "Intentos restantes: " + intentosRestantes + "/" + MAX_INTENTOS + "\n" +
                                "Puntos recolectados hasta ahora: " + puntajeActual + " pts",
                        "Intento Fallido",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        }
    }

    private void finalizarPorDerrota(String motivo) {
        cronometro.stop();
        partidaTerminada = true;
        if (btnVerificar != null) {
            btnVerificar.setEnabled(false);
        }

        puntajeActual = calcularPuntosPalabrasCompletas();
        actualizarEtiquetaPuntaje();

        for (int f = 0; f < matrizActual.length; f++) {
            for (int c = 0; c < matrizActual[0].length; c++) {
                if (matrizActual[f][c] != '#') {
                    casillas[f][c].setText(String.valueOf(matrizActual[f][c]));
                    casillas[f][c].setOpaque(true);
                    casillas[f][c].setBackground(new Color(59, 130, 246));
                    casillas[f][c].setForeground(Color.WHITE);
                    casillas[f][c].setBorder(new LineBorder(Color.BLACK, 3));
                    casillas[f][c].setEditable(false);
                }
            }
        }

        StringBuilder solucion = new StringBuilder();
        solucion.append(motivo).append("\n");
        solucion.append("Te quedas con tus puntos recolectados: ").append(puntajeActual).append(" pts\n\n");
        solucion.append("LAS PALABRAS ERAN:\n");

        int num = 1;
        for (Palabra p : palabrasNivelActual) {
            String dir = p.horizontal ? "Horizontal" : "Vertical";
            solucion.append(num++).append(". ").append(p.texto)
                    .append(" (").append(dir).append(") — ").append(p.pista).append("\n");
        }

        JTextArea areaSolucion = new JTextArea(solucion.toString());
        areaSolucion.setEditable(false);
        areaSolucion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        areaSolucion.setBackground(modoOscuro ? new Color(30, 33, 40) : Color.WHITE);
        areaSolucion.setForeground(modoOscuro ? Color.WHITE : Color.BLACK);
        areaSolucion.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(areaSolucion);
        scroll.setPreferredSize(new Dimension(480, 290));

        JOptionPane.showMessageDialog(this, scroll, "Fin de la Partida", JOptionPane.INFORMATION_MESSAGE);
    }

    private void guardarRecord(RegistroRecord nuevo) {
        List<RegistroRecord> records = leerRecords();
        records.add(nuevo);
        ordenarRecords(records);

        if (records.size() > 25) {
            records = records.subList(0, 25);
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO_RECORDS))) {
            for (RegistroRecord r : records) {
                pw.println(r.aLinea());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el récord: " + e.getMessage());
        }
    }

    private List<RegistroRecord> leerRecords() {
        List<RegistroRecord> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_RECORDS);
        if (!archivo.exists()) {
            return lista;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                RegistroRecord r = RegistroRecord.desdeLinea(linea);
                if (r != null) {
                    lista.add(r);
                }
            }
        } catch (IOException ignored) {
        }
        ordenarRecords(lista);
        return lista;
    }

    private void ordenarRecords(List<RegistroRecord> lista) {
        lista.sort(Comparator
                .comparingInt((RegistroRecord r) -> r.puntaje).reversed()
                .thenComparingInt(r -> r.segundos));
    }

    private void mostrarVentanaRecords() {
        List<RegistroRecord> records = leerRecords();
        StringBuilder sb = new StringBuilder();
        sb.append("TABLA DE RÉCORDS (SCORE)\n\n");

        if (records.isEmpty()) {
            sb.append("Todavía no hay récords guardados.\nCompleta un nivel para registrar el primero.");
        } else {
            sb.append(String.format("%-3s %-15s %-13s %-8s %8s %6s%n",
                    "#", "JUGADOR", "ÁREA", "NIVEL", "PUNTOS", "TIEMPO"));
            sb.append("------------------------------------------------------------\n");

            int pos = 1;
            for (RegistroRecord r : records) {
                String nombreFormateado = recortarTexto(r.jugador, 14);
                String areaFormateada = recortarTexto(r.area, 12);
                String nivelFormateado = recortarTexto(r.nivel, 7);
                String puntosFormateados = r.puntaje + " pts";
                String tiempoFormateado = r.segundos + "s";

                sb.append(String.format("%-3d %-15s %-13s %-8s %8s %6s%n",
                        pos++,
                        nombreFormateado,
                        areaFormateada,
                        nivelFormateado,
                        puntosFormateados,
                        tiempoFormateado));
            }
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setBackground(modoOscuro ? new Color(30, 33, 40) : Color.WHITE);
        area.setForeground(modoOscuro ? Color.WHITE : Color.BLACK);
        area.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(560, 300));

        JOptionPane.showMessageDialog(this, scroll, "Récords Guardados", JOptionPane.PLAIN_MESSAGE);
    }

    private String recortarTexto(String texto, int maxLongitud) {
        if (texto == null) return "";
        String limpio = texto.trim();
        if (limpio.length() <= maxLongitud) {
            return limpio;
        }
        if (maxLongitud <= 1) {
            return limpio.substring(0, maxLongitud);
        }
        return limpio.substring(0, maxLongitud - 1) + ".";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CrucigramaAvanzado().setVisible(true));
    }
}