import java.time.LocalDate;
public class OrdenTrabajo {
private int idOrden;
private Equipo equipo;
private String problemaReportado;
private double presupuesto;
private String estado;
private LocalDate fechaIngreso;
private LocalDate fechaEgreso;
private boolean activo;
public OrdenTrabajo(int idOrden, Equipo equipo, String problemaReportado, double presupuesto, String estado, LocalDate fechaIngreso, LocalDate fechaEgreso, boolean activo) {
this.idOrden = idOrden;
this.equipo = equipo;
this.problemaReportado = problemaReportado;
this.presupuesto = presupuesto;
this.estado = estado;
this.fechaIngreso = fechaIngreso;
this.fechaEgreso = fechaEgreso;
this.activo = activo;
}
public OrdenTrabajo(Equipo equipo, String problemaReportado) {
this.equipo = equipo;
this.problemaReportado = problemaReportado;
this.presupuesto = 0.0;
this.estado = "Ingresado";
this.estado = "EnDiagnostico";
this.estado = "EnReparacion";
this.estado = "Entregado";
this.fechaIngreso = LocalDate.now();
this.fechaEgreso = null;
this.activo = true;
}
public int getIdOrden() {
return idOrden;
}
public void setIdOrden(int idOrden) {
this.idOrden = idOrden;
}
public Equipo getEquipo() {
return equipo;
}
public void setEquipo(Equipo equipo) {
this.equipo = equipo;
}
public String getProblemaReportado() {
return problemaReportado;
}
public void setProblemaReportado(String problemaReportado) {
this.problemaReportado = problemaReportado;
}
public double getPresupuesto() {
return presupuesto;
}
public void setPresupuesto(double presupuesto) {
this.presupuesto = presupuesto;
}
public String getEstado() {
return estado;
}
public void setEstado(String estado) {
this.estado = estado;
}
public LocalDate getFechaIngreso() {
return fechaIngreso;
}
public void setFechaIngreso(LocalDate fechaIngreso) {
this.fechaIngreso = fechaIngreso;
}
public LocalDate getFechaEgreso() {
return fechaEgreso;
}
public void setFechaEgreso(LocalDate fechaEgreso) {
this.fechaEgreso = fechaEgreso;
}
public boolean isActivo() {
return activo;
}
public void setActivo(boolean activo) {
this.activo = activo;
}
@Override
public String toString() {
return "Orden Nro: " + idOrden + " - Estado: " + estado + " - Equipo: " + equipo.getMarca();
}
}