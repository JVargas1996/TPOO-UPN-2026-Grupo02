package modelo;

public class Proveedor {
    private String ruc;
    private String razonSocial;
    private String telefono;

    public Proveedor(String ruc, String razonSocial, String telefono) {
        if (ruc == null || !ruc.trim().matches("\\d{11}")) {
            throw new IllegalArgumentException("El RUC debe tener exactamente 11 dígitos numéricos.");
        }
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social no puede estar vacía.");
        }
        this.ruc = ruc.trim();
        this.razonSocial = razonSocial.trim();
        setTelefono(telefono);
    }

    public String getRuc() {
        return ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return ruc + " | " + razonSocial + " | Tel: " + telefono;
    }
}