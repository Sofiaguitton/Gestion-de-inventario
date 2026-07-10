import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

public class SistemaSoporte {

    private static final String SELECT_CLIENTE = "c.id AS c_id, c.mail AS c_mail, c.nombre AS c_nombre, c.apellido AS c_apellido, c.celular AS c_celular, c.activo AS c_activo";
    private static final String SELECT_EQUIPO = "e.id, e.marca, e.modelo, e.tipo, e.numeroSerie, e.clienteId, e.activo";
    private static final String SELECT_EQUIPO_ALIAS = "e.id AS e_id, e.marca AS e_marca, e.modelo AS e_modelo, e.tipo AS e_tipo, e.numeroSerie AS e_numeroSerie, e.clienteId AS e_clienteId, e.activo AS e_activo";
    private static final String SELECT_ORDEN_ALIAS = "o.id AS o_id, o.equipoId AS o_equipoId, o.problemaReportado AS o_problemaReportado, o.presupuesto AS o_presupuesto, o.estado AS o_estado, o.fechaIngreso AS o_fechaIngreso, o.fechaEgreso AS o_fechaEgreso, o.activo AS o_activo";

    public static void main(String[] args) {
        System.out.println("Iniciando Sistema de Gestion 2026...");
        System.out.println("--- SISTEMA DE GESTION OFFLINE 2026 ---");
        initializeDatabase();
        System.out.println("Usuarios iniciales disponibles: " + obtenerUsuarios().size());
        Cliente c1 = new Cliente("juan@gmail.com", "Juan", "Perez", "112233");
        registrarCliente(c1);
        Equipo e1 = new Equipo("Asus", "Vivobook", "Notebook", "SN-8899", c1);
        registrarEquipo(e1);
        OrdenTrabajo orden = new OrdenTrabajo(e1, "No inicia Windows");
        orden.setIdOrden(500);
        orden.setPresupuesto(8500.0);
        orden.setEstado("Presupuestado");
        System.out.println("\n[SISTEMA]: Lanzando interfaz grafica accesible...");
        VentanaUsuario login = new VentanaUsuario();
        login.setVisible(true);
        System.out.println("Proceso de inicializacion terminado.");
    }

    private static void initializeDatabase() {
        try (Connection conexion = ConexionDB.conectar()) {
            asegurarUsuario("admin", "admin123", "AdminTaller2026");
            asegurarUsuario("pepe_tech", "1234", "TecnicoTaller2026");
        } catch (Exception e) {
            System.out.println("[ERROR]: No se pudo inicializar la base de datos: " + e.getMessage());
        }
    }

    private static void asegurarUsuario(String nombreUsuario, String password, String claveToken) {
        if (buscarUsuario(nombreUsuario) == null) {
            registrarUsuario(new Usuario(0, nombreUsuario, password, claveToken));
        }
    }

    // ----------------------------------------------------------------
    // Seguridad de contraseñas: hash con sal (SHA-256), sin dependencias externas.
    // Formato almacenado: "sal:hash". Las contraseñas antiguas en texto plano
    // (instalaciones previas) se migran automáticamente al hash en el primer login exitoso.
    // ----------------------------------------------------------------

    public static String hashPassword(String passwordPlano) {
        String sal = generarSal();
        return sal + ":" + calcularHash(passwordPlano, sal);
    }

    public static boolean verificarPassword(String passwordPlano, String almacenada) {
        if (almacenada == null) {
            return false;
        }
        int separador = almacenada.indexOf(':');
        if (separador < 0) {
            return almacenada.equals(passwordPlano);
        }
        String sal = almacenada.substring(0, separador);
        String hashEsperado = almacenada.substring(separador + 1);
        return hashEsperado.equals(calcularHash(passwordPlano, sal));
    }

    private static String generarSal() {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal);
    }

    private static String calcularHash(String passwordPlano, String sal) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(Base64.getDecoder().decode(sal));
            byte[] hash = digest.digest(passwordPlano.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    public static Usuario autenticarUsuario(String usuario, String password) {
        Usuario encontrado = buscarUsuario(usuario);
        if (encontrado == null || !encontrado.isActivo()) {
            return null;
        }
        String almacenada = encontrado.getContrasena();
        if (!verificarPassword(password, almacenada)) {
            return null;
        }
        if (!almacenada.contains(":")) {
            actualizarPasswordUsuario(encontrado.getIdUsuario(), hashPassword(password));
        }
        return encontrado;
    }

    private static void actualizarPasswordUsuario(int idUsuario, String nuevaContrasenaHasheada) {
        String sql = "UPDATE usuarios SET contrasena = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, nuevaContrasenaHasheada);
            stmt.setInt(2, idUsuario);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo migrar la contraseña: " + e.getMessage());
        }
    }

    public static Usuario buscarUsuario(String nombreUsuario) {
        String sql = "SELECT id, nombreUsuario, contrasena, rol, requiereCambioPass, activo FROM usuarios WHERE nombreUsuario = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, nombreUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("id"), rs.getString("nombreUsuario"), rs.getString("contrasena"), rs.getString("rol"), rs.getBoolean("requiereCambioPass"), rs.getBoolean("activo"));
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo buscar usuario: " + e.getMessage());
        }
        return null;
    }

    public static boolean registrarUsuario(Usuario nuevo) {
        if (buscarUsuario(nuevo.getNombreUsuario()) != null) {
            System.out.println("[ALERTA]: El nombre de usuario ya existe.");
            return false;
        }
        String sql = "INSERT INTO usuarios(nombreUsuario, contrasena, rol, requiereCambioPass, activo) VALUES(?,?,?,?,?)";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, nuevo.getNombreUsuario());
            stmt.setString(2, hashPassword(nuevo.getContrasena()));
            stmt.setString(3, nuevo.getRol());
            stmt.setBoolean(4, nuevo.isRequiereCambioPass());
            stmt.setBoolean(5, nuevo.isActivo());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    nuevo.setIdUsuario(keys.getInt(1));
                }
            }
            System.out.println("[SISTEMA]: Nuevo usuario registrado.");
            return true;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo registrar usuario: " + e.getMessage());
            return false;
        }
    }

    public static List<Usuario> obtenerUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT id, nombreUsuario, contrasena, rol, requiereCambioPass, activo FROM usuarios ORDER BY id";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                usuarios.add(new Usuario(rs.getInt("id"), rs.getString("nombreUsuario"), rs.getString("contrasena"), rs.getString("rol"), rs.getBoolean("requiereCambioPass"), rs.getBoolean("activo")));
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudieron cargar usuarios: " + e.getMessage());
        }
        return usuarios;
    }

    public static boolean actualizarRolUsuario(int idUsuario, String nuevoRol) {
        String sql = "UPDATE usuarios SET rol = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, nuevoRol);
            stmt.setInt(2, idUsuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo actualizar el rol: " + e.getMessage());
            return false;
        }
    }

    public static boolean cambiarActivoUsuario(int idUsuario, boolean activo) {
        String sql = "UPDATE usuarios SET activo = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setBoolean(1, activo);
            stmt.setInt(2, idUsuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo cambiar el estado del usuario: " + e.getMessage());
            return false;
        }
    }

    public static List<Cliente> obtenerClientes() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, mail, nombre, apellido, celular, activo FROM clientes";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapearCliente(rs, ""));
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudieron cargar clientes: " + e.getMessage());
        }
        return clientes;
    }

    public static List<Equipo> obtenerEquipos() {
        List<Equipo> equipos = new ArrayList<>();
        String sql = "SELECT " + SELECT_EQUIPO + ", " + SELECT_CLIENTE + " FROM equipos e LEFT JOIN clientes c ON c.id = e.clienteId";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = mapearCliente(rs, "c_");
                equipos.add(mapearEquipo(rs, "", cliente));
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudieron cargar equipos: " + e.getMessage());
        }
        return equipos;
    }

    public static List<Cliente> buscarClientes(String criterio) {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, mail, nombre, apellido, celular, activo FROM clientes WHERE lower(mail) LIKE ? OR lower(nombre) LIKE ? OR lower(apellido) LIKE ? OR lower(celular) LIKE ?";
        String filtro = "%" + criterio.toLowerCase() + "%";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, filtro);
            stmt.setString(2, filtro);
            stmt.setString(3, filtro);
            stmt.setString(4, filtro);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapearCliente(rs, ""));
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudieron buscar clientes: " + e.getMessage());
        }
        return clientes;
    }

    public static Cliente buscarCliente(String mail) {
        String sql = "SELECT id, mail, nombre, apellido, celular, activo FROM clientes WHERE mail = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, mail);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs, "");
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo buscar cliente: " + e.getMessage());
        }
        return null;
    }

    private static Cliente buscarClientePorId(int idCliente) {
        String sql = "SELECT id, mail, nombre, apellido, celular, activo FROM clientes WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs, "");
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo buscar cliente por ID: " + e.getMessage());
        }
        return null;
    }

    public static Equipo buscarEquipo(String serie) {
        String sql = "SELECT " + SELECT_EQUIPO + ", " + SELECT_CLIENTE
                + " FROM equipos e LEFT JOIN clientes c ON c.id = e.clienteId WHERE e.numeroSerie = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, serie);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Cliente cliente = mapearCliente(rs, "c_");
                    return mapearEquipo(rs, "", cliente);
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo buscar equipo: " + e.getMessage());
        }
        return null;
    }

    public static List<Equipo> buscarEquipos(String criterio) {
        List<Equipo> equipos = new ArrayList<>();
        String sql = "SELECT " + SELECT_EQUIPO + ", " + SELECT_CLIENTE
                + " FROM equipos e LEFT JOIN clientes c ON c.id = e.clienteId "
                + "WHERE lower(e.marca) LIKE ? OR lower(e.modelo) LIKE ? OR lower(e.tipo) LIKE ? OR lower(e.numeroSerie) LIKE ? "
                + "OR lower(c.nombre) LIKE ? OR lower(c.apellido) LIKE ?";
        String filtro = "%" + criterio.toLowerCase() + "%";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) {
                stmt.setString(i, filtro);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cliente cliente = mapearCliente(rs, "c_");
                    equipos.add(mapearEquipo(rs, "", cliente));
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudieron buscar equipos: " + e.getMessage());
        }
        return equipos;
    }

    public static OrdenTrabajo obtenerUltimaOrdenPorEquipoId(int idEquipo) {
        String sql = "SELECT " + SELECT_ORDEN_ALIAS + ", " + SELECT_EQUIPO_ALIAS + ", " + SELECT_CLIENTE
                + " FROM ordenes o LEFT JOIN equipos e ON e.id = o.equipoId "
                + "LEFT JOIN clientes c ON c.id = e.clienteId "
                + "WHERE o.equipoId = ? AND o.activo = 1 ORDER BY o.id DESC LIMIT 1";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, idEquipo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearOrden(rs, "o_", "e_", "c_");
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo obtener la ultima orden del equipo: " + e.getMessage());
        }
        return null;
    }

    public static Map<Integer, OrdenTrabajo> obtenerUltimaOrdenPorEquipoIds(List<Integer> ids) {
        Map<Integer, OrdenTrabajo> resultado = new HashMap<>();
        if (ids == null || ids.isEmpty()) {
            return resultado;
        }
        StringBuilder inClause = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) inClause.append(",");
            inClause.append("?");
        }
        String sql = "SELECT " + SELECT_ORDEN_ALIAS + ", " + SELECT_EQUIPO_ALIAS + ", " + SELECT_CLIENTE
                + " FROM ordenes o "
                + "LEFT JOIN equipos e ON e.id = o.equipoId "
                + "LEFT JOIN clientes c ON c.id = e.clienteId "
                + "WHERE o.activo = 1 AND o.equipoId IN (" + inClause + ") "
                + "AND o.id IN (SELECT MAX(id) FROM ordenes WHERE activo = 1 GROUP BY equipoId)";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                stmt.setInt(i + 1, ids.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrdenTrabajo orden = mapearOrden(rs, "o_", "e_", "c_");
                    if (orden.getEquipo() != null) {
                        resultado.put(orden.getEquipo().getIdEquipo(), orden);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudieron obtener las ultimas ordenes de los equipos: " + e.getMessage());
        }
        return resultado;
    }

    public static boolean registrarCliente(Cliente nuevo) {
        if (buscarCliente(nuevo.getMail()) != null) {
            System.out.println("[ALERTA]: El cliente ya existe.");
            return false;
        }
        String sql = "INSERT INTO clientes(mail, nombre, apellido, celular, activo) VALUES(?,?,?,?,?)";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, nuevo.getMail());
            stmt.setString(2, nuevo.getNombre());
            stmt.setString(3, nuevo.getApellido());
            stmt.setString(4, nuevo.getCelular());
            stmt.setBoolean(5, nuevo.isActivo());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    nuevo.setIdCliente(keys.getInt(1));
                }
            }
            System.out.println("[SISTEMA]: Cliente registrado.");
            return true;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo registrar cliente: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarCliente(Cliente cliente) {
        String sql = "UPDATE clientes SET mail = ?, nombre = ?, apellido = ?, celular = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, cliente.getMail());
            stmt.setString(2, cliente.getNombre());
            stmt.setString(3, cliente.getApellido());
            stmt.setString(4, cliente.getCelular());
            stmt.setInt(5, cliente.getIdCliente());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo actualizar el cliente: " + e.getMessage());
            return false;
        }
    }

    public static boolean cambiarActivoCliente(int idCliente, boolean activo) {
        String sql = "UPDATE clientes SET activo = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setBoolean(1, activo);
            stmt.setInt(2, idCliente);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo cambiar el estado del cliente: " + e.getMessage());
            return false;
        }
    }

    public static boolean registrarEquipo(Equipo nuevo) {
        if (buscarEquipo(nuevo.getNumeroSerie()) != null) {
            System.out.println("[ALERTA]: El equipo ya esta registrado.");
            return false;
        }
        Cliente cliente = nuevo.getCliente();
        if (cliente == null) {
            System.out.println("[ERROR]: El equipo debe estar asociado a un cliente.");
            return false;
        }
        if (cliente.getIdCliente() == 0) {
            Cliente existente = buscarCliente(cliente.getMail());
            if (existente == null) {
                System.out.println("[ERROR]: El cliente asociado no existe en la base de datos.");
                return false;
            }
            cliente = existente;
            nuevo.setCliente(cliente);
        }
        String sql = "INSERT INTO equipos(marca, modelo, tipo, numeroSerie, clienteId, activo) VALUES(?,?,?,?,?,?)";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, nuevo.getMarca());
            stmt.setString(2, nuevo.getModelo());
            stmt.setString(3, nuevo.getTipo());
            stmt.setString(4, nuevo.getNumeroSerie());
            stmt.setInt(5, cliente.getIdCliente());
            stmt.setBoolean(6, nuevo.isActivo());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    nuevo.setIdEquipo(keys.getInt(1));
                }
            }
            System.out.println("[SISTEMA]: Equipo cargado.");
            return true;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo registrar equipo: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarEquipo(Equipo equipo) {
        String sql = "UPDATE equipos SET marca = ?, modelo = ?, tipo = ?, numeroSerie = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, equipo.getMarca());
            stmt.setString(2, equipo.getModelo());
            stmt.setString(3, equipo.getTipo());
            stmt.setString(4, equipo.getNumeroSerie());
            stmt.setInt(5, equipo.getIdEquipo());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo actualizar el equipo: " + e.getMessage());
            return false;
        }
    }

    public static boolean cambiarActivoEquipo(int idEquipo, boolean activo) {
        String sql = "UPDATE equipos SET activo = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setBoolean(1, activo);
            stmt.setInt(2, idEquipo);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo cambiar el estado del equipo: " + e.getMessage());
            return false;
        }
    }

    public static Map<String, Integer> obtenerEstadisticasResumen() {
        Map<String, Integer> estadisticas = new HashMap<>();
        estadisticas.put("clientes", contarRegistros("SELECT COUNT(*) FROM clientes WHERE activo = 1"));
        estadisticas.put("equipos", contarRegistros("SELECT COUNT(*) FROM equipos WHERE activo = 1"));
        estadisticas.put("ordenes", contarRegistros("SELECT COUNT(*) FROM ordenes WHERE activo = 1"));
        estadisticas.put("pendientes", contarRegistros("SELECT COUNT(*) FROM ordenes WHERE activo = 1 AND lower(estado) NOT LIKE '%entregado%' AND lower(estado) NOT LIKE '%finalizado%'"));
        estadisticas.put("presupuestados", contarRegistros("SELECT COUNT(*) FROM ordenes WHERE activo = 1 AND lower(estado) LIKE '%presup%'"));
        return estadisticas;
    }

    public static List<OrdenTrabajo> obtenerTodasLasOrdenes() {
        return obtenerTodasLasOrdenes(0);
    }

    private static List<OrdenTrabajo> obtenerTodasLasOrdenes(int limite) {
        String sql = "SELECT " + SELECT_ORDEN_ALIAS + ", " + SELECT_EQUIPO_ALIAS + ", " + SELECT_CLIENTE
                + " FROM ordenes o "
                + "LEFT JOIN equipos e ON e.id = o.equipoId "
                + "LEFT JOIN clientes c ON c.id = e.clienteId "
                + "WHERE o.activo = 1 ORDER BY o.id DESC";
        if (limite > 0) {
            sql += " LIMIT ?";
        }
        List<OrdenTrabajo> ordenes = new ArrayList<>();
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            if (limite > 0) {
                stmt.setInt(1, limite);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(mapearOrden(rs, "o_", "e_", "c_"));
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudieron cargar las ordenes: " + e.getMessage());
        }
        return ordenes;
    }

    public static List<OrdenTrabajo> obtenerOrdenesRecientes(int limite) {
        return obtenerTodasLasOrdenes(limite);
    }

    public static List<OrdenTrabajo> obtenerOrdenesPendientes() {
        String sql = "SELECT " + SELECT_ORDEN_ALIAS + ", " + SELECT_EQUIPO_ALIAS + ", " + SELECT_CLIENTE
                + " FROM ordenes o "
                + "LEFT JOIN equipos e ON e.id = o.equipoId "
                + "LEFT JOIN clientes c ON c.id = e.clienteId "
                + "WHERE o.activo = 1 AND lower(o.estado) NOT LIKE '%entregado%' AND lower(o.estado) NOT LIKE '%finalizado%' "
                + "ORDER BY o.id DESC";
        return listarOrdenes(sql);
    }

    public static List<OrdenTrabajo> buscarOrdenes(String criterio, String estadoFiltro) {
        String texto = criterio == null ? "" : criterio.toLowerCase().trim();
        boolean filtrarPorEstado = estadoFiltro != null && !"Todas".equalsIgnoreCase(estadoFiltro);
        if (texto.isEmpty() && !filtrarPorEstado) {
            return obtenerTodasLasOrdenes();
        }

        StringBuilder sql = new StringBuilder("SELECT " + SELECT_ORDEN_ALIAS + ", " + SELECT_EQUIPO_ALIAS + ", " + SELECT_CLIENTE
                + " FROM ordenes o "
                + "LEFT JOIN equipos e ON e.id = o.equipoId "
                + "LEFT JOIN clientes c ON c.id = e.clienteId "
                + "WHERE o.activo = 1");

        List<Object> params = new ArrayList<>();
        if (filtrarPorEstado) {
            sql.append(" AND lower(o.estado) = ?");
            params.add(estadoFiltro.toLowerCase());
        }
        if (!texto.isEmpty()) {
            sql.append(" AND (lower(o.estado) LIKE ? OR lower(e.marca) LIKE ? OR lower(e.modelo) LIKE ? OR lower(e.numeroSerie) LIKE ? "
                    + "OR lower(COALESCE(c.nombre, '') || ' ' || COALESCE(c.apellido, '')) LIKE ?)");
            String filtro = "%" + texto + "%";
            for (int i = 0; i < 5; i++) {
                params.add(filtro);
            }
        }
        sql.append(" ORDER BY o.id DESC");
        return listarOrdenes(sql.toString(), params.toArray());
    }

    public static boolean guardarOrdenTrabajo(OrdenTrabajo orden) {
        if (orden.getEquipo() == null || orden.getEquipo().getIdEquipo() == 0) {
            System.out.println("[ERROR]: La orden debe estar asociada a un equipo registrado.");
            return false;
        }
        String sql = "INSERT INTO ordenes(equipoId, problemaReportado, presupuesto, estado, fechaIngreso, fechaEgreso, activo) VALUES(?,?,?,?,?,?,?)";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, orden.getEquipo().getIdEquipo());
            stmt.setString(2, orden.getProblemaReportado());
            stmt.setDouble(3, orden.getPresupuesto());
            stmt.setString(4, orden.getEstado());
            stmt.setString(5, orden.getFechaIngreso() != null ? orden.getFechaIngreso().toString() : null);
            stmt.setString(6, orden.getFechaEgreso() != null ? orden.getFechaEgreso().toString() : null);
            stmt.setBoolean(7, orden.isActivo());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    orden.setIdOrden(keys.getInt(1));
                }
            }
            System.out.println("[SISTEMA]: Orden de trabajo guardada.");
            return true;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo guardar orden de trabajo: " + e.getMessage());
            return false;
        }
    }

    public static boolean actualizarOrden(OrdenTrabajo orden) {
        String sql = "UPDATE ordenes SET estado = ?, presupuesto = ?, fechaEgreso = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, orden.getEstado());
            stmt.setDouble(2, orden.getPresupuesto());
            stmt.setString(3, orden.getFechaEgreso() != null ? orden.getFechaEgreso().toString() : null);
            stmt.setInt(4, orden.getIdOrden());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo actualizar la orden: " + e.getMessage());
            return false;
        }
    }

    public static boolean cambiarActivoOrden(int idOrden, boolean activo) {
        String sql = "UPDATE ordenes SET activo = ? WHERE id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setBoolean(1, activo);
            stmt.setInt(2, idOrden);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo dar de baja la orden: " + e.getMessage());
            return false;
        }
    }

    private static int contarRegistros(String sql) {
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo contar registros: " + e.getMessage());
        }
        return 0;
    }

    private static Equipo buscarEquipoPorId(int idEquipo) {
        String sql = "SELECT " + SELECT_EQUIPO + ", " + SELECT_CLIENTE
                + " FROM equipos e LEFT JOIN clientes c ON c.id = e.clienteId WHERE e.id = ?";
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, idEquipo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Cliente cliente = mapearCliente(rs, "c_");
                    return mapearEquipo(rs, "", cliente);
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudo buscar equipo por ID: " + e.getMessage());
        }
        return null;
    }

    private static Cliente mapearCliente(ResultSet rs, String prefijo) throws SQLException {
        int id = rs.getInt(prefijo + "id");
        if (rs.wasNull()) {
            return null;
        }
        return new Cliente(id,
                rs.getString(prefijo + "mail"),
                rs.getString(prefijo + "nombre"),
                rs.getString(prefijo + "apellido"),
                rs.getString(prefijo + "celular"),
                rs.getBoolean(prefijo + "activo"));
    }

    private static Equipo mapearEquipo(ResultSet rs, String prefijo, Cliente cliente) throws SQLException {
        String p = prefijo;
        return new Equipo(rs.getInt(p + "id"),
                rs.getString(p + "marca"),
                rs.getString(p + "modelo"),
                rs.getString(p + "tipo"),
                rs.getString(p + "numeroSerie"),
                cliente,
                rs.getBoolean(p + "activo"));
    }

    private static OrdenTrabajo mapearOrden(ResultSet rs, String prefijoOrden, String prefijoEquipo, String prefijoCliente) throws SQLException {
        String po = prefijoOrden;
        Cliente cliente = mapearCliente(rs, prefijoCliente);
        Equipo equipo = mapearEquipo(rs, prefijoEquipo, cliente);
        LocalDate fechaIngreso = rs.getString(po + "fechaIngreso") != null ? LocalDate.parse(rs.getString(po + "fechaIngreso")) : null;
        LocalDate fechaEgreso = rs.getString(po + "fechaEgreso") != null ? LocalDate.parse(rs.getString(po + "fechaEgreso")) : null;
        return new OrdenTrabajo(rs.getInt(po + "id"),
                equipo,
                rs.getString(po + "problemaReportado"),
                rs.getDouble(po + "presupuesto"),
                rs.getString(po + "estado"),
                fechaIngreso,
                fechaEgreso,
                rs.getBoolean(po + "activo"));
    }

    private static List<OrdenTrabajo> listarOrdenes(String sql, Object... params) {
        List<OrdenTrabajo> ordenes = new ArrayList<>();
        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement stmt = conexion.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                if (params[i] instanceof Integer) {
                    stmt.setInt(i + 1, (Integer) params[i]);
                } else if (params[i] instanceof Double) {
                    stmt.setDouble(i + 1, (Double) params[i]);
                } else if (params[i] instanceof Boolean) {
                    stmt.setBoolean(i + 1, (Boolean) params[i]);
                } else {
                    stmt.setString(i + 1, params[i] != null ? params[i].toString() : null);
                }
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(mapearOrden(rs, "o_", "e_", "c_"));
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR]: No se pudieron listar ordenes: " + e.getMessage());
        }
        return ordenes;
    }
}
