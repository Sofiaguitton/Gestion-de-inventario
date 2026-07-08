import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

public class GeneradorPDF {

    private static final Charset PDF_CHARSET = Charset.forName("ISO-8859-1");

    public static File generar(OrdenTrabajo orden, File destino) throws IOException {
        byte[] contenidoStream = construirContentStream(construirLineas(orden));

        List<byte[]> objetos = new ArrayList<>();
        objetos.add("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n".getBytes(PDF_CHARSET));
        objetos.add("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n".getBytes(PDF_CHARSET));
        objetos.add("3 0 obj\n<< /Type /Page /Parent 2 0 R /Resources << /Font << /F1 4 0 R >> >> /MediaBox [0 0 612 792] /Contents 5 0 R >>\nendobj\n".getBytes(PDF_CHARSET));
        objetos.add("4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n".getBytes(PDF_CHARSET));

        ByteArrayOutputStream obj5 = new ByteArrayOutputStream();
        obj5.write(("5 0 obj\n<< /Length " + contenidoStream.length + " >>\nstream\n").getBytes(PDF_CHARSET));
        obj5.write(contenidoStream);
        obj5.write("\nendstream\nendobj\n".getBytes(PDF_CHARSET));
        objetos.add(obj5.toByteArray());

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        pdf.write("%PDF-1.4\n".getBytes(PDF_CHARSET));
        int[] offsets = new int[objetos.size() + 1];
        for (int i = 0; i < objetos.size(); i++) {
            offsets[i + 1] = pdf.size();
            pdf.write(objetos.get(i));
        }
        int xrefOffset = pdf.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(objetos.size() + 1).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int i = 1; i <= objetos.size(); i++) {
            xref.append(String.format("%010d 00000 n \n", offsets[i]));
        }
        pdf.write(xref.toString().getBytes(PDF_CHARSET));
        pdf.write(("trailer\n<< /Size " + (objetos.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF").getBytes(PDF_CHARSET));

        File carpeta = destino.getParentFile();
        if (carpeta != null) {
            carpeta.mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(destino)) {
            fos.write(pdf.toByteArray());
        }
        return destino;
    }

    private static byte[] construirContentStream(List<String> lineas) {
        StringBuilder sb = new StringBuilder();
        sb.append("BT /F1 12 Tf 50 740 Td\n");
        for (int i = 0; i < lineas.size(); i++) {
            String escapada = escapar(lineas.get(i));
            if (i == 0) {
                sb.append("(").append(escapada).append(") Tj\n");
            } else {
                sb.append("0 -18 Td (").append(escapada).append(") Tj\n");
            }
        }
        sb.append("ET");
        return sb.toString().getBytes(PDF_CHARSET);
    }

    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static List<String> construirLineas(OrdenTrabajo orden) {
        List<String> lineas = new ArrayList<>();
        lineas.add("Comprobante de Orden de Trabajo");
        lineas.add("--------------------------------------------");
        lineas.add("Orden N.: " + orden.getIdOrden());
        Equipo equipo = orden.getEquipo();
        lineas.add("Cliente: " + (equipo != null && equipo.getCliente() != null ? equipo.getCliente().getNombreCompleto() : "Sin cliente"));
        if (equipo != null && equipo.getCliente() != null) {
            lineas.add("Contacto: " + equipo.getCliente().getMail() + " - " + equipo.getCliente().getCelular());
        }
        if (equipo != null) {
            lineas.add("Equipo: " + equipo.getTipo() + " " + equipo.getMarca() + " " + equipo.getModelo());
            lineas.add("Numero de serie: " + equipo.getNumeroSerie());
        }
        lineas.add("Problema reportado: " + orden.getProblemaReportado());
        lineas.add("Presupuesto: $" + String.format("%.2f", orden.getPresupuesto()));
        lineas.add("Estado actual: " + orden.getEstado());
        lineas.add("Fecha de ingreso: " + (orden.getFechaIngreso() != null ? orden.getFechaIngreso().toString() : "-"));
        lineas.add("Fecha de egreso: " + (orden.getFechaEgreso() != null ? orden.getFechaEgreso().toString() : "-"));
        return lineas;
    }
}
