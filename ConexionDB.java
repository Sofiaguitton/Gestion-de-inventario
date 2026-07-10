import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ConexionDB {
    private static final String URL = "jdbc:sqlite:inventario.db";
    private static final BlockingQueue<Connection> POOL = new LinkedBlockingQueue<>();

    public static Connection conectar() {
        Connection conexion = POOL.poll();
        if (conexion == null) {
            try {
                conexion = DriverManager.getConnection(URL);
                System.out.println("[DATABASE]: Conexion exitosa a SQLite en inventario.db.");
                configurarConexion(conexion);
                crearEsquema(conexion);
            } catch (SQLException e) {
                System.out.println("[ERROR]: No se pudo conectar a SQLite: " + e.getMessage());
                return null;
            }
        }

        final Connection conexionReal = conexion;
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        try {
                            if (!conexionReal.isClosed()) {
                                POOL.offer(conexionReal);
                            }
                        } catch (SQLException ignored) {
                        }
                        return null;
                    }
                    try {
                        return method.invoke(conexionReal, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    private static void configurarConexion(Connection conexion) throws SQLException {
        try (Statement stmt = conexion.createStatement()) {
            stmt.execute("PRAGMA journal_mode = WAL");
            stmt.execute("PRAGMA synchronous = NORMAL");
            stmt.execute("PRAGMA foreign_keys = ON");
            stmt.execute("PRAGMA cache_size = -65536");
        }
    }

    private static void crearEsquema(Connection conexion) throws SQLException {
        try (Statement stmt = conexion.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, nombreUsuario TEXT UNIQUE NOT NULL, contrasena TEXT NOT NULL, rol TEXT NOT NULL, requiereCambioPass INTEGER NOT NULL, activo INTEGER NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS clientes (id INTEGER PRIMARY KEY AUTOINCREMENT, mail TEXT UNIQUE NOT NULL, nombre TEXT NOT NULL, apellido TEXT NOT NULL, celular TEXT NOT NULL, activo INTEGER NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS equipos (id INTEGER PRIMARY KEY AUTOINCREMENT, marca TEXT NOT NULL, modelo TEXT NOT NULL, tipo TEXT NOT NULL, numeroSerie TEXT UNIQUE NOT NULL, clienteId INTEGER NOT NULL, activo INTEGER NOT NULL, FOREIGN KEY(clienteId) REFERENCES clientes(id))");
            stmt.execute("CREATE TABLE IF NOT EXISTS ordenes (id INTEGER PRIMARY KEY AUTOINCREMENT, equipoId INTEGER NOT NULL, problemaReportado TEXT NOT NULL, presupuesto REAL NOT NULL, estado TEXT NOT NULL, fechaIngreso TEXT, fechaEgreso TEXT, activo INTEGER NOT NULL, FOREIGN KEY(equipoId) REFERENCES equipos(id))");

            stmt.execute("CREATE INDEX IF NOT EXISTS idx_clientes_mail ON clientes(mail)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_clientes_nombre ON clientes(nombre)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_clientes_apellido ON clientes(apellido)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_equipos_cliente ON equipos(clienteId)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_equipos_serie ON equipos(numeroSerie)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_ordenes_equipo ON ordenes(equipoId)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_ordenes_activo_estado ON ordenes(activo, estado)");
        }
    }
}
