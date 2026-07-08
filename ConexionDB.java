import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
public class ConexionDB {
private static final String URL = "jdbc:sqlite:inventario.db";
public static Connection conectar() {
Connection conexion = null;
try {
conexion = DriverManager.getConnection(URL);
System.out.println("[DATABASE]: Conexion exitosa a SQLite en inventario.db.");
crearEsquema(conexion);
} catch (SQLException e) {
System.out.println("[ERROR]: No se pudo conectar a SQLite: " + e.getMessage());
}
return conexion;
}
private static void crearEsquema(Connection conexion) throws SQLException {
try (Statement stmt = conexion.createStatement()) {
stmt.execute("CREATE TABLE IF NOT EXISTS usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, nombreUsuario TEXT UNIQUE NOT NULL, contrasena TEXT NOT NULL, rol TEXT NOT NULL, requiereCambioPass INTEGER NOT NULL, activo INTEGER NOT NULL)");
stmt.execute("CREATE TABLE IF NOT EXISTS clientes (id INTEGER PRIMARY KEY AUTOINCREMENT, mail TEXT UNIQUE NOT NULL, nombre TEXT NOT NULL, apellido TEXT NOT NULL, celular TEXT NOT NULL, activo INTEGER NOT NULL)");
stmt.execute("CREATE TABLE IF NOT EXISTS equipos (id INTEGER PRIMARY KEY AUTOINCREMENT, marca TEXT NOT NULL, modelo TEXT NOT NULL, tipo TEXT NOT NULL, numeroSerie TEXT UNIQUE NOT NULL, clienteId INTEGER NOT NULL, activo INTEGER NOT NULL, FOREIGN KEY(clienteId) REFERENCES clientes(id))");
stmt.execute("CREATE TABLE IF NOT EXISTS ordenes (id INTEGER PRIMARY KEY AUTOINCREMENT, equipoId INTEGER NOT NULL, problemaReportado TEXT NOT NULL, presupuesto REAL NOT NULL, estado TEXT NOT NULL, fechaIngreso TEXT, fechaEgreso TEXT, activo INTEGER NOT NULL, FOREIGN KEY(equipoId) REFERENCES equipos(id))");
}
}
}