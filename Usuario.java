public class Usuario {
private int idUsuario;
private String nombreUsuario;
private String contrasena;
private String rol;
private boolean requiereCambioPass;
private boolean activo;
private static final String CLAVE_SECRETA_ADMIN = "AdminTaller2026";
private static final String CLAVE_SECRETA_TECNICO = "TecnicoTaller2026";
public Usuario(int idUsuario, String nombreUsuario, String contrasena, String rol, boolean requiereCambioPass, boolean activo) {
this.idUsuario = idUsuario;
this.nombreUsuario = nombreUsuario;
this.contrasena = contrasena;
this.rol = rol;
this.requiereCambioPass = requiereCambioPass;
this.activo = activo;
}
public Usuario(int id, String user, String pass, String claveInvitacion) {
this.idUsuario = id;
this.nombreUsuario = user;
this.contrasena = pass;
this.requiereCambioPass = true;
if (claveInvitacion.equals(CLAVE_SECRETA_ADMIN)) {
this.rol = "Administrador";
this.activo = true;
}
else if (claveInvitacion.equals(CLAVE_SECRETA_TECNICO)) {
this.rol = "Tecnico";
this.activo = true;
}
else {
this.rol = "Pendiente";
this.activo = false;
}
}
public int getIdUsuario() {
return idUsuario;
}
public void setIdUsuario(int idUsuario) {
this.idUsuario = idUsuario;
}
public String getNombreUsuario() {
return nombreUsuario;
}
public void setNombreUsuario(String nombreUsuario) {
this.nombreUsuario = nombreUsuario;
}
public String getContrasena() {
return contrasena;
}
public void setContrasena(String nueva) {
this.contrasena = nueva;
this.requiereCambioPass = false;
}
public String getRol() {
return rol;
}
public void setRol(String rol) {
this.rol = rol;
}
public boolean isRequiereCambioPass() {
return requiereCambioPass;
}
public void setRequiereCambioPass(boolean requiereCambioPass) {
this.requiereCambioPass = requiereCambioPass;
}
public boolean isActivo() {
return activo;
}
public void setActivo(boolean activo) {
this.activo = activo;
}
public boolean verificarLogin(String user, String pass) {
if (this.activo) {
return this.nombreUsuario.equals(user) && this.contrasena.equals(pass);
}
return false;
}
@Override
public String toString() {
return nombreUsuario + " - Rol: " + rol;
}
}