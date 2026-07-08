public class Equipo {
private int idEquipo;
private String marca;
private String modelo;
private String tipo;
private String numeroSerie;
private Cliente cliente;
private boolean activo;
public Equipo(int idEquipo, String marca, String modelo, String tipo, String numeroSerie, Cliente cliente, boolean activo) {
this.idEquipo = idEquipo;
this.marca = marca;
this.modelo = modelo;
this.tipo = tipo;
this.numeroSerie = numeroSerie;
this.cliente = cliente;
this.activo = activo;
}
public Equipo(String marca, String modelo, String tipo, String numeroSerie, Cliente cliente) {
this.marca = marca;
this.modelo = modelo;
this.tipo = tipo;
this.numeroSerie = numeroSerie;
this.cliente = cliente;
this.activo = true;
}
public int getIdEquipo() {
return idEquipo;
}
public void setIdEquipo(int idEquipo) {
this.idEquipo = idEquipo;
}
public String getMarca() {
return marca;
}
public void setMarca(String marca) {
this.marca = marca;
}
public String getModelo() {
return modelo;
}
public void setModelo(String modelo) {
this.modelo = modelo;
}
public String getTipo() {
return tipo;
}
public void setTipo(String tipo) {
this.tipo = tipo;
}
public String getNumeroSerie() {
return numeroSerie;
}
public void setNumeroSerie(String numeroSerie) {
this.numeroSerie = numeroSerie;
}
public Cliente getCliente() {
return cliente;
}
public void setCliente(Cliente cliente) {
this.cliente = cliente;
}
public boolean isActivo() {
return activo;
}
public void setActivo(boolean activo) {
this.activo = activo;
}
@Override
public String toString() {
return tipo + " " + marca + " " + modelo + " - Serie: " + numeroSerie;
}
}