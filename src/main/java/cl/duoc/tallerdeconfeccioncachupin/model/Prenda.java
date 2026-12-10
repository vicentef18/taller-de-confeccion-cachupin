package cl.duoc.tallerdeconfeccioncachupin.model;

public abstract class Prenda implements Calculable
{
    public static final int CANTIDAD_MINIMA = 1;
    public static final int CANTIDAD_MAXIMA = 50;

    private final String codigo;
    private String color;
    private int cantidad;
    private String estado;
    private Cliente cliente;

    protected Prenda(String codigo, String color, int cantidad, String estado, Cliente cliente) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Ingrese el codigo de la prenda");
        }
        this.codigo = codigo.trim().toUpperCase();
        setColor(color);
        setCantidad(cantidad);
        setEstado(estado);
        setCliente(cliente);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("Ingrese color de la prenda");
        }
        this.color = color.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < CANTIDAD_MINIMA || cantidad > CANTIDAD_MAXIMA) {
            throw new IllegalArgumentException("La cantidad de las prendas debe estar entre 1 y 50");
        }
        this.cantidad = cantidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado del pedido es obligatorio.");
        }
        this.estado = estado.trim();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente asociado a la prenda es obligatorio");
        }
        this.cliente = cliente;
    }
    public abstract String getTipo();
    @Override
    public abstract int calcularPrecio();
}
