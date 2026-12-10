package cl.duoc.tallerdeconfeccioncachupin.model;

public class Camisa extends Prenda
{
    public static final String TIPO = "Camisa";
    public static final int PRECIO_BASE = 10000;
    public static final int RECARGO_MANGA_LARGA = 2000;

    private String tipoManga;
    private String tipoCuello;

    public Camisa(String codigo, String color, int cantidad, String estado, Cliente cliente, String tipoManga, String tipoCuello) {
        super(codigo, color, cantidad, estado, cliente);
        setTipoManga(tipoManga);
        setTipoCuello(tipoCuello);
    }

    public String getTipoManga() {
        return tipoManga;
    }

    public void setTipoManga(String tipoManga) {
        if (tipoManga == null || tipoManga.isBlank()) {
            throw new IllegalArgumentException("Seleccione el tipo de manga");
        }
        this.tipoManga = tipoManga;
    }

    public String getTipoCuello() {
        return tipoCuello;
    }

    public void setTipoCuello(String tipoCuello) {
        if (tipoCuello == null || tipoCuello.isBlank()) {
            throw new IllegalArgumentException("Seleccione el tipo de cuello");
        }
        this.tipoCuello = tipoCuello;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecio(){
        int precioUnitario = PRECIO_BASE;
        if (tipoManga.equalsIgnoreCase("larga")){
            precioUnitario +=  RECARGO_MANGA_LARGA;
        }
        return precioUnitario * getCantidad();
    }

}
