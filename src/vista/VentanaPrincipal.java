package vista;

import controller.VistaNoticias;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import model.Noticia;

//La base de la interfaz está hecha por Claude y luego mejorada con los conocimientos que aprendimos en Interfaces
// (porque no fui capaz de hacer un JFrame que me gustase más que esto sin tardar horas)
public class VentanaPrincipal extends JFrame implements VistaNoticias {

    private static final ZoneId ZONA_USUARIO = ZoneId.of("Europe/Madrid");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Color COLOR_FONDO = new Color(245, 245, 247);
    private static final Color COLOR_TARJETA = Color.WHITE;
    private static final Color COLOR_ACENTO = new Color(225, 6, 0);
    private static final Color COLOR_SECUNDARIO = new Color(110, 110, 115);
    private static final Color COLOR_AVISO = new Color(180, 110, 0);

    private final JPanel panelListado = new JPanel();
    private final JLabel lblEstado = new JLabel(" ");
    private final JButton btnActualizar = new JButton("Actualizar");

    private Runnable alActualizar = () -> { };

    public VentanaPrincipal() {
        super("Feed de Noticias F1 - BBC Sport");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearListado(), BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);

        btnActualizar.addActionListener(e -> alActualizar.run());
    }

    public void setAlActualizar(Runnable accion) {
        this.alActualizar = accion;
    }

    @Override
    public void mostrarCargando(boolean cargando) {
        btnActualizar.setEnabled(!cargando);
        setCursor(Cursor.getPredefinedCursor(cargando ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        lblEstado.setForeground(COLOR_SECUNDARIO);
        lblEstado.setText(cargando ? "Cargando noticias..." : " ");
    }

    @Override
    public void mostrarNoticias(List<Noticia> noticias) {
        panelListado.removeAll();
        for (Noticia noticia : noticias) {
            panelListado.add(crearTarjeta(noticia));
            panelListado.add(Box.createVerticalStrut(12));
        }
        panelListado.add(Box.createVerticalGlue());
        panelListado.revalidate();
        panelListado.repaint();
    }

    @Override
    public void mostrarAviso(String mensaje) {
        lblEstado.setForeground(COLOR_AVISO);
        lblEstado.setText("Aviso: " + mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        panelListado.removeAll();

        JLabel error = new JLabel(mensaje, SwingConstants.CENTER);
        error.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        error.setForeground(Color.RED);

        panelListado.add(Box.createVerticalStrut(40));
        panelListado.add(error);
        panelListado.add(Box.createVerticalGlue());
        panelListado.revalidate();
        panelListado.repaint();

        lblEstado.setForeground(Color.RED);
        lblEstado.setText("Sin noticias disponibles");
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_ACENTO);
        cabecera.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Últimas noticias de F1 de la BBC");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        btnActualizar.setFocusPainted(false);
        btnActualizar.setToolTipText("Actualizar la lista descargando el feed de nuevo");

        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(btnActualizar, BorderLayout.EAST);
        return cabecera;
    }

    private JScrollPane crearListado() {
        panelListado.setLayout(new BoxLayout(panelListado, BoxLayout.Y_AXIS));
        panelListado.setBackground(COLOR_FONDO);
        panelListado.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JScrollPane scroll = new JScrollPane(panelListado);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(COLOR_TARJETA);
        barra.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));
        barra.add(lblEstado, BorderLayout.CENTER);
        return barra;
    }

    private JPanel crearTarjeta(Noticia noticia) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 8));
        tarjeta.setBackground(COLOR_TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 225)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JPanel cabeceraTarjeta = new JPanel();
        cabeceraTarjeta.setLayout(new BoxLayout(cabeceraTarjeta, BoxLayout.Y_AXIS));
        cabeceraTarjeta.setOpaque(false);

        JLabel titular = new JLabel("<html><body style='width: 700px'><b>"
                + escapar(noticia.titulo()) + "</b></body></html>");
        titular.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel fecha = new JLabel(noticia.fechaPublicacion()
                .withZoneSameInstant(ZONA_USUARIO)
                .format(FORMATO_FECHA));
        fecha.setForeground(COLOR_SECUNDARIO);

        cabeceraTarjeta.add(titular);
        cabeceraTarjeta.add(Box.createVerticalStrut(4));
        cabeceraTarjeta.add(fecha);

        JLabel descripcion = new JLabel("<html><body style='width: 700px'>"
                + escapar(noticia.descripcion()) + "</body></html>");
        descripcion.setForeground(COLOR_SECUNDARIO);

        JButton btnLeer = new JButton("Leer noticia completa");
        btnLeer.setToolTipText("Abrir el enlace de la noticia en el navegador");
        btnLeer.setFocusPainted(false);
        btnLeer.addActionListener(e -> abrirEnNavegador(noticia.enlace()));

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pie.setOpaque(false);
        pie.add(btnLeer);

        tarjeta.add(cabeceraTarjeta, BorderLayout.NORTH);
        tarjeta.add(descripcion, BorderLayout.CENTER);
        tarjeta.add(pie, BorderLayout.SOUTH);

        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, tarjeta.getPreferredSize().height));
        tarjeta.setAlignmentX(LEFT_ALIGNMENT);
        return tarjeta;
    }

    private void abrirEnNavegador(String enlace) {
        try {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                JOptionPane.showMessageDialog(this, "No se puede abrir el navegador.\n" + enlace);
                return;
            }
            Desktop.getDesktop().browse(new URI(enlace));
        } catch (IOException | URISyntaxException e) {
            JOptionPane.showMessageDialog(this, "No se pudo abrir el enlace:\n" + enlace,
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}