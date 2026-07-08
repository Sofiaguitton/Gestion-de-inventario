import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.util.Scanner;
class Cliente {
private String mail;
private String nombre;
private String apellido;
private String celular;
private int idCliente;
private boolean activo;
public Cliente(String mail, String nombre, String apellido, String celular) {
this.mail = mail;
this.nombre = nombre;
this.apellido = apellido;
this.celular = celular;
this.activo = true;
}
public Cliente(int idCliente, String mail, String nombre, String apellido, String celular, boolean activo) {
this.idCliente = idCliente;
this.mail = mail;
this.nombre = nombre;
this.apellido = apellido;
this.celular = celular;
this.activo = activo;
}
public String getMail() {
return mail;
}
public void setMail(String mail) {
this.mail = mail;
}
public String getNombre() {
return nombre;
}
public void setNombre(String nombre) {
this.nombre = nombre;
}
public String getApellido() {
return apellido;
}
public void setApellido(String apellido) {
this.apellido = apellido;
}
public String getCelular() {
return celular;
}
public void setCelular(String celular) {
this.celular = celular;
}
public int getIdCliente() {
return idCliente;
}
public void setIdCliente(int idCliente) {
this.idCliente = idCliente;
}
public boolean isActivo() {
return activo;
}
public void setActivo(boolean activo) {
this.activo = activo;
}
public String getNombreCompleto() {
return nombre + " " + apellido;
}
@Override
public String toString() {
return nombre + " " + apellido + " Mail " + mail;
}
}