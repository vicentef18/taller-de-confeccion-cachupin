package cl.duoc.tallerdeconfeccioncachupin.dao;

import cl.duoc.tallerdeconfeccioncachupin.conexion.ConexionBD;
import cl.duoc.tallerdeconfeccioncachupin.model.Camisa;
import cl.duoc.tallerdeconfeccioncachupin.model.Cliente;
import cl.duoc.tallerdeconfeccioncachupin.model.Pantalon;
import cl.duoc.tallerdeconfeccioncachupin.model.Prenda;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
public class PrendaDAOImpl implements PrendaDAO
{
    private static final int TIPO_CAMISA = 1;
    private static final int TIPO_PANTALON = 2;

    @Override
    public List<Prenda> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT codigo, id_tipo, color, cantidad, estado, rut_cliente, " +
                "tipo_manga, tipo_cuello, tipo_corte, tipo_tiro, c.nombre_completo, c.telefono " +
                "FROM prenda_cachupin p JOIN cliente c ON c.rut = p.rut_cliente ORDER BY codigo";

        List<Prenda> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo");
                int idTipo = rs.getInt("id_tipo");
                String color = rs.getString("color");
                int cantidad = rs.getInt("cantidad");
                String estado = rs.getString("estado");
                String rutCliente = rs.getString("rut_cliente");

                Cliente cliente = new Cliente(rutCliente, rs.getString("nombre_completo"), rs.getString("telefono"));

                Prenda prenda;
                if (idTipo == TIPO_CAMISA) {
                    String tipoManga = rs.getString("tipo_manga");
                    String tipoCuello = rs.getString("tipo_cuello");
                    prenda = new Camisa(codigo, color, cantidad, estado, cliente, tipoManga, tipoCuello);
                } else {
                    String tipoCorte = rs.getString("tipo_corte");
                    String tipoTiro = rs.getString("tipo_tiro");
                    prenda = new Pantalon(codigo, color, cantidad, estado, cliente, tipoCorte, tipoTiro);
                }
                lista.add(prenda);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las prendas desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Prenda prenda) throws PersistenciaException {
        String sql = "INSERT INTO prenda_cachupin " +
                "(id_tipo, codigo, color, cantidad, estado, rut_cliente, " +
                "tipo_manga, tipo_cuello, tipo_corte, tipo_tiro, precio_total) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, prenda);
            guardarConCliente(conn, ps, prenda.getCliente(), false);

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la prenda en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Prenda prenda) throws PersistenciaException {
        String sql = "UPDATE prenda_cachupin SET " +
                "id_tipo = ?, color = ?, cantidad = ?, estado = ?, rut_cliente = ?, " +
                "tipo_manga = ?, tipo_cuello = ?, tipo_corte = ?, tipo_tiro = ?, precio_total = ? " +
                "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(2, prenda.getColor());
            ps.setInt(3, prenda.getCantidad());
            ps.setString(4, prenda.getEstado());
            ps.setString(5, prenda.getCliente().getRut());

            if (prenda instanceof Camisa camisa) {
                ps.setInt(1, TIPO_CAMISA);
                ps.setString(6, camisa.getTipoManga());
                ps.setString(7, camisa.getTipoCuello());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            } else if (prenda instanceof Pantalon pantalon) {
                ps.setInt(1, TIPO_PANTALON);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setString(8, pantalon.getTipoCorte());
                ps.setString(9, pantalon.getTipoTiro());
            }

            ps.setInt(10, prenda.calcularPrecio());
            ps.setString(11, prenda.getCodigo());

            guardarConCliente(conn, ps, prenda.getCliente(), true);

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la prenda en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM prenda_cachupin WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la prenda con código " + codigo + " para eliminar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la prenda de la base de datos.", e);
        }
    }

    private void guardarConCliente(Connection conn, PreparedStatement pedido, Cliente cliente,
                                   boolean actualizar) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre_completo = ?, telefono = ?";
        conn.setAutoCommit(false);
        try (PreparedStatement datosCliente = conn.prepareStatement(sql)) {
            datosCliente.setString(1, cliente.getRut());
            datosCliente.setString(2, cliente.getNombreCompleto());
            datosCliente.setString(3, cliente.getTelefono());
            datosCliente.setString(4, cliente.getNombreCompleto());
            datosCliente.setString(5, cliente.getTelefono());
            datosCliente.executeUpdate();
            if (pedido.executeUpdate() == 0 && actualizar) {
                throw new SQLException("No se encontró la prenda para actualizar.");
            }
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException errorRollback) {
                e.addSuppressed(errorRollback);
            }
            throw e;
        }
    }

    private void cargarParametros(PreparedStatement ps, Prenda prenda) throws SQLException {
        ps.setString(2, prenda.getCodigo());
        ps.setString(3, prenda.getColor());
        ps.setInt(4, prenda.getCantidad());
        ps.setString(5, prenda.getEstado());
        ps.setString(6, prenda.getCliente().getRut());
        ps.setInt(11, prenda.calcularPrecio());

        if (prenda instanceof Camisa camisa) {
            ps.setInt(1, TIPO_CAMISA);
            ps.setString(7, camisa.getTipoManga());
            ps.setString(8, camisa.getTipoCuello());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
        } else if (prenda instanceof Pantalon pantalon) {
            ps.setInt(1, TIPO_PANTALON);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setString(9, pantalon.getTipoCorte());
            ps.setString(10, pantalon.getTipoTiro());
        }
    }
}
