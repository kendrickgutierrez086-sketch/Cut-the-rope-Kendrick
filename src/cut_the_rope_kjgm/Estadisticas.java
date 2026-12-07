package cut_the_rope_kjgm;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla y administrador de estadisticas del jugador.
 * Los datos se guardan en datos/usuario/estadisticas.dat.
 */
public class Estadisticas extends Pantalla {

    private Datos datos;
    private JLabel lblPartidas;
    private JLabel lblNiveles;
    private JLabel lblPromedio;
    private JLabel lblTiempo;
    private JLabel lblPuntaje;
    private JTable tablaHistorial;
    private JTable tablaRanking;

    public Estadisticas() {
        cargarDatos();
        construirInterfaz();
        configurarVentana();
        setTitle(texto("Estadisticas y ranking", "Statistics and ranking"));
        setSize(360, 640);
    }

    // Lee el archivo binario del usuario que inicio sesion.
    private void cargarDatos() {
        Usuario usuario = GestorUsuarios.usuarioActual;
        if (usuario == null) {
            datos = new Datos();
            return;
        }

        File archivo = archivoEstadisticas(usuario.nombreUsuario);
        if (!archivo.exists()) {
            datos = new Datos();
            return;
        }

        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(archivo))) {
            datos = (Datos) entrada.readObject();
            if (datos == null) {
                datos = new Datos();
            }
        } catch (Exception e) {
            // Si el archivo falta o esta dañado, la pantalla sigue funcionando.
            datos = new Datos();
        }
    }

    private static File archivoEstadisticas(String usuario) {
        return new File(GestorUsuarios.CARPETA_DATOS + File.separator
                + usuario + File.separator + "estadisticas.dat");
    }

    // Guarda las estadisticas como archivo binario.
    private static boolean guardarDatos(String usuario, Datos datos) {
        File archivo = archivoEstadisticas(usuario);
        File carpeta = archivo.getParentFile();

        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        try (ObjectOutputStream salida = new ObjectOutputStream(
                new FileOutputStream(archivo))) {
            salida.writeObject(datos);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Registra el resultado de un intento de nivel.
     * Debe llamarse una sola vez al terminar el nivel, tanto si gana como si pierde.
     */
    public static boolean registrarSesion(int nivel, int segundos, int puntaje,
            int fallos, int estrellas, boolean completado) {

        Usuario usuario = GestorUsuarios.usuarioActual;
        if (usuario == null) {
            return false;
        }

        Datos datos = cargarDatosUsuario(usuario.nombreUsuario);
        Registro registro = new Registro();
        registro.fecha = new Date();
        registro.nivel = nivel;
        registro.segundos = segundos;
        registro.puntaje = puntaje;
        registro.fallos = fallos;
        registro.estrellas = estrellas;
        registro.completado = completado;

        datos.historial.add(registro);
        datos.tiempoTotal += segundos;

        // El puntaje general del perfil es la suma de los mejores puntajes
        // guardados en las partidas del usuario.
        int puntajeGeneral = 0;
        Partida[] partidas = GestorPartidas.cargarTodas();
        for (Partida partida : partidas) {
            if (partida != null) {
                puntajeGeneral += partida.puntaje;
            }
        }
        usuario.puntajeGeneral = puntajeGeneral;

        boolean guardoEstadisticas = guardarDatos(usuario.nombreUsuario, datos);
        boolean guardoPerfil = GestorUsuarios.guardar(usuario);
        return guardoEstadisticas && guardoPerfil;
    }

    private static Datos cargarDatosUsuario(String usuario) {
        File archivo = archivoEstadisticas(usuario);
        if (!archivo.exists()) {
            return new Datos();
        }

        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(archivo))) {
            Datos datos = (Datos) entrada.readObject();
            return datos == null ? new Datos() : datos;
        } catch (Exception e) {
            return new Datos();
        }
    }

    // Construye la ventana sin depender de archivos .form de NetBeans.
    private void construirInterfaz() {
        JPanel principal = new JPanel();
        principal.setLayout(new java.awt.BorderLayout(8, 8));
        principal.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel(texto("Estadisticas y ranking", "Statistics and ranking"), SwingConstants.CENTER);
        titulo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        principal.add(titulo, java.awt.BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab(texto("Mis estadisticas", "My statistics"), crearPanelEstadisticas());
        pestanas.addTab(texto("Historial", "History"), crearPanelHistorial());
        pestanas.addTab(texto("Ranking", "Ranking"), crearPanelRanking());
        principal.add(pestanas, java.awt.BorderLayout.CENTER);

        JButton btnVolver = new JButton(Textos.t("Volver"));
        btnVolver.addActionListener(e -> Navegador.regresar());
        JPanel inferior = new JPanel();
        inferior.add(btnVolver);
        principal.add(inferior, java.awt.BorderLayout.SOUTH);

        setContentPane(principal);
    }

    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel();
        panel.setLayout(new java.awt.GridLayout(0, 1, 5, 5));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 8, 15, 8));

        lblPartidas = new JLabel();
        lblNiveles = new JLabel();
        lblPromedio = new JLabel();
        lblTiempo = new JLabel();
        lblPuntaje = new JLabel();

        panel.add(lblPartidas);
        panel.add(lblNiveles);
        panel.add(lblPromedio);
        panel.add(lblTiempo);
        panel.add(lblPuntaje);
        actualizarResumen();

        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new java.awt.BorderLayout());
        String[] columnas = {
            texto("Fecha", "Date"), texto("Nivel", "Level"), texto("Resultado", "Result"),
            texto("Tiempo", "Time"), texto("Puntaje", "Score"), texto("Fallos", "Failures")
        };

        tablaHistorial = new JTable(new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        llenarHistorial();
        panel.add(new JScrollPane(tablaHistorial), java.awt.BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelRanking() {
        JPanel panel = new JPanel(new java.awt.BorderLayout());
        String[] columnas = {
            texto("Posicion", "Rank"), texto("Jugador", "Player"), texto("Puntaje", "Score")
        };

        tablaRanking = new JTable(new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        llenarRanking();
        panel.add(new JScrollPane(tablaRanking), java.awt.BorderLayout.CENTER);
        return panel;
    }

    private void actualizarResumen() {
        int partidasJugadas = datos.historial.size();
        boolean[] niveles = new boolean[Partida.NIVELES];
        for (Registro r : datos.historial) {
            if (r.completado && r.nivel >= 1 && r.nivel <= Partida.NIVELES) {
                niveles[r.nivel - 1] = true;
            }
        }

        int nivelesCompletados = 0;
        for (boolean nivel : niveles) {
            if (nivel) {
                nivelesCompletados++;
            }
        }

        long promedio = partidasJugadas == 0 ? 0 : datos.tiempoTotal / partidasJugadas;
        Usuario usuario = GestorUsuarios.usuarioActual;
        int puntaje = usuario == null ? 0 : usuario.puntajeGeneral;

        lblPartidas.setText(texto("Partidas jugadas: ", "Games played: ") + partidasJugadas);
        lblNiveles.setText(texto("Niveles completados: ", "Levels completed: ") + nivelesCompletados
                + "/" + Partida.NIVELES);
        lblPromedio.setText(texto("Tiempo promedio por nivel: ", "Average time per level: ") + formatoTiempo(promedio));
        lblTiempo.setText(texto("Tiempo total jugado: ", "Total time played: ") + formatoTiempo(datos.tiempoTotal));
        lblPuntaje.setText(texto("Puntaje general: ", "Total score: ") + puntaje);
    }

    private void llenarHistorial() {
        DefaultTableModel modelo = (DefaultTableModel) tablaHistorial.getModel();
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        for (int i = datos.historial.size() - 1; i >= 0; i--) {
            Registro r = datos.historial.get(i);
            modelo.addRow(new Object[]{
                formato.format(r.fecha),
                r.nivel,
                r.completado ? texto("Completado", "Completed") : texto("Perdido", "Failed"),
                formatoTiempo(r.segundos),
                r.puntaje,
                r.fallos
            });
        }
    }

    // Recorre las carpetas de usuarios para construir el ranking general.
    private void llenarRanking() {
        List<Jugador> jugadores = new ArrayList<>();
        File carpetaDatos = new File(GestorUsuarios.CARPETA_DATOS);
        buscarJugadores(carpetaDatos, jugadores);

        Collections.sort(jugadores, new Comparator<Jugador>() {
            @Override
            public int compare(Jugador a, Jugador b) {
                return Integer.compare(b.puntaje, a.puntaje);
            }
        });

        DefaultTableModel modelo = (DefaultTableModel) tablaRanking.getModel();
        int limite = Math.min(10, jugadores.size());

        for (int i = 0; i < limite; i++) {
            Jugador jugador = jugadores.get(i);
            modelo.addRow(new Object[]{i + 1, jugador.nombre, jugador.puntaje});
        }
    }

    // Recursividad: busca perfiles .dat dentro de la carpeta general y sus subcarpetas.
    // Caso base: la ruta no es una carpeta o no contiene archivos.
    private void buscarJugadores(File carpeta, List<Jugador> jugadores) {
        if (carpeta == null || !carpeta.isDirectory()) {
            return;
        }

        File[] archivos = carpeta.listFiles();
        if (archivos == null) {
            return;
        }

        for (File archivo : archivos) {
            if (archivo.isDirectory()) {
                buscarJugadores(archivo, jugadores);
            } else if (archivo.getName().equals("perfil.dat")) {
                try (ObjectInputStream entrada = new ObjectInputStream(
                        new FileInputStream(archivo))) {
                    Usuario u = (Usuario) entrada.readObject();
                    if (u != null && u.nombreUsuario != null) {
                        jugadores.add(new Jugador(u.nombreUsuario, u.puntajeGeneral));
                    }
                } catch (Exception e) {
                    // Un perfil dañado no debe impedir que se muestre el ranking.
                }
            }
        }
    }

    private String texto(String espanol, String ingles) {
        return "EN".equals(Textos.idioma) ? ingles : espanol;
    }

    private String formatoTiempo(long segundos) {
        long horas = segundos / 3600;
        long minutos = (segundos % 3600) / 60;
        long seg = segundos % 60;
        if (horas > 0) {
            return String.format("%02d:%02d:%02d", horas, minutos, seg);
        }
        return String.format("%02d:%02d", minutos, seg);
    }

    @Override
    public void actualizarTextos() {
        cargarDatos();
        actualizarResumen();
        if (tablaHistorial != null) {
            ((DefaultTableModel) tablaHistorial.getModel()).setRowCount(0);
            llenarHistorial();
        }
        if (tablaRanking != null) {
            ((DefaultTableModel) tablaRanking.getModel()).setRowCount(0);
            llenarRanking();
        }
    }

    // Datos guardados en el archivo estadisticas.dat.
    private static class Datos implements Serializable {
        private static final long serialVersionUID = 1L;
        ArrayList<Registro> historial = new ArrayList<>();
        long tiempoTotal = 0;
    }

    // Un registro representa un intento terminado de un nivel.
    private static class Registro implements Serializable {
        private static final long serialVersionUID = 1L;
        Date fecha;
        int nivel;
        int segundos;
        int puntaje;
        int fallos;
        int estrellas;
        boolean completado;
    }

    private static class Jugador {
        String nombre;
        int puntaje;

        Jugador(String nombre, int puntaje) {
            this.nombre = nombre;
            this.puntaje = puntaje;
        }
    }
}
