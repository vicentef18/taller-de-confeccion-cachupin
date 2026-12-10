package cl.duoc.tallerdeconfeccioncachupin.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El rut del cliente es obligatorio");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto () {
        return nombreCompleto;
    }

    public void setNombreCompleto (String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono () {
        return telefono;
    }

    public void setTelefono (String telefono){
        if (telefono == null || telefono.trim().length() != 9) {
                throw new IllegalArgumentException("El teléfono debe tener 9 dígitos");
        }
        this.telefono = telefono.trim();
    }
}