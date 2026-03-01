



/**
 *
 * @author j0el97
 */



import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;


class ConexionDB {

    private static final String URL =
            "jdbc:mysql://localhost:3306/speedfast_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";      // ← CAMBIAR SI ES NECESARIO
    private static final String PASS = "root";      // ← CAMBIAR SI ES NECESARIO

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}


class Repartidor {
    int id;
    String nombre;

    public Repartidor(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return id + " - " + nombre;
    }
}

class Pedido {
    int id;
    String direccion;
    String tipo;
    String estado;

    public Pedido(int id, String direccion, String tipo, String estado) {
        this.id = id;
        this.direccion = direccion;
        this.tipo = tipo;
        this.estado = estado;
    }

    @Override
    public String toString() {
        return id + " - " + direccion;
    }
}

class Entrega {
    int id;
    int pedidoId;
    int repartidorId;
    Timestamp fechaHora;
}


class RepartidorDAO {

    public void create(String nombre) throws SQLException {
        String sql = "INSERT INTO repartidor(nombre) VALUES (?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        }
    }

    public DefaultTableModel readAll() throws SQLException {
        String sql = "SELECT * FROM repartidor";
        DefaultTableModel model =
                new DefaultTableModel(new String[]{"ID", "Nombre"}, 0);

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nombre")
                });
            }
        }
        return model;
    }

    public void update(int id, String nombre) throws SQLException {
        String sql = "UPDATE repartidor SET nombre=? WHERE id=?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM repartidor WHERE id=?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Vector<Repartidor> getComboData() throws SQLException {
        Vector<Repartidor> lista = new Vector<>();
        String sql = "SELECT * FROM repartidor";

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Repartidor(
                        rs.getInt("id"),
                        rs.getString("nombre")));
            }
        }
        return lista;
    }
}


class PedidoDAO {

    public void create(String direccion, String tipo, String estado) throws SQLException {
        String sql = "INSERT INTO pedido(direccion,tipo,estado) VALUES (?,?,?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, direccion);
            ps.setString(2, tipo);
            ps.setString(3, estado);
            ps.executeUpdate();
        }
    }

    public DefaultTableModel readAll() throws SQLException {
        String sql = "SELECT * FROM pedido";
        DefaultTableModel model =
                new DefaultTableModel(new String[]{"ID","Dirección","Tipo","Estado"},0);

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("direccion"),
                        rs.getString("tipo"),
                        rs.getString("estado")
                });
            }
        }
        return model;
    }

    public void update(int id, String direccion, String tipo, String estado) throws SQLException {
        String sql = "UPDATE pedido SET direccion=?,tipo=?,estado=? WHERE id=?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, direccion);
            ps.setString(2, tipo);
            ps.setString(3, estado);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM pedido WHERE id=?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Vector<Pedido> getComboData() throws SQLException {
        Vector<Pedido> lista = new Vector<>();
        String sql = "SELECT * FROM pedido";

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Pedido(
                        rs.getInt("id"),
                        rs.getString("direccion"),
                        rs.getString("tipo"),
                        rs.getString("estado")));
            }
        }
        return lista;
    }
}


class EntregaDAO {

    public void create(int pedidoId, int repartidorId) throws SQLException {
        String sql = """
                INSERT INTO entrega(pedido_id,repartidor_id,fecha_hora)
                VALUES (?,?,NOW())
                """;

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pedidoId);
            ps.setInt(2, repartidorId);
            ps.executeUpdate();
        }
    }

    public DefaultTableModel readAll() throws SQLException {
        String sql = """
                SELECT e.id, p.direccion, r.nombre, e.fecha_hora
                FROM entrega e
                JOIN pedido p ON e.pedido_id=p.id
                JOIN repartidor r ON e.repartidor_id=r.id
                """;

        DefaultTableModel model =
                new DefaultTableModel(
                        new String[]{"ID","Pedido","Repartidor","Fecha"},0);

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getTimestamp(4)
                });
            }
        }
        return model;
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM entrega WHERE id=?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}


public class SpeedFastFullApp extends JFrame {

    private JTable tabla;
    private JTextField txtNombre;
    private JComboBox<Pedido> cbPedido;
    private JComboBox<Repartidor> cbRepartidor;

    private RepartidorDAO repartidorDAO = new RepartidorDAO();
    private PedidoDAO pedidoDAO = new PedidoDAO();
    private EntregaDAO entregaDAO = new EntregaDAO();

    public SpeedFastFullApp() {
        setTitle("SpeedFast - Gestión");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        tabla = new JTable();
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel panel = new JPanel();

        txtNombre = new JTextField(10);
        JButton btnCrearRep = new JButton("Registrar Repartidor");

        btnCrearRep.addActionListener(e -> crearRepartidor());

        panel.add(new JLabel("Nombre:"));
        panel.add(txtNombre);
        panel.add(btnCrearRep);

        cbPedido = new JComboBox<>();
        cbRepartidor = new JComboBox<>();
        JButton btnEntrega = new JButton("Registrar Entrega");

        btnEntrega.addActionListener(e -> crearEntrega());

        panel.add(cbPedido);
        panel.add(cbRepartidor);
        panel.add(btnEntrega);

        add(panel, BorderLayout.NORTH);

        cargarTablas();
        cargarCombos();
    }

    /* ================= VALIDACIONES ================= */
    private void crearRepartidor() {
        try {
            if (txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nombre obligatorio");
                return;
            }

            repartidorDAO.create(txtNombre.getText());
            JOptionPane.showMessageDialog(this, "Repartidor creado");
            cargarTablas();
            cargarCombos();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    private void crearEntrega() {
        try {
            Pedido p = (Pedido) cbPedido.getSelectedItem();
            Repartidor r = (Repartidor) cbRepartidor.getSelectedItem();

            if (p == null || r == null) {
                JOptionPane.showMessageDialog(this,
                        "Debe seleccionar pedido y repartidor");
                return;
            }

            entregaDAO.create(p.id, r.id);
            JOptionPane.showMessageDialog(this, "Entrega registrada");
            cargarTablas();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    private void cargarTablas() {
        try {
            tabla.setModel(entregaDAO.readAll());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error cargando tabla");
        }
    }

    private void cargarCombos() {
        try {
            cbPedido.setModel(new DefaultComboBoxModel<>(pedidoDAO.getComboData()));
            cbRepartidor.setModel(new DefaultComboBoxModel<>(repartidorDAO.getComboData()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error cargando combos");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new SpeedFastFullApp().setVisible(true));
    }
}