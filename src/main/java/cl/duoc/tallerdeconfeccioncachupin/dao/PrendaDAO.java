package cl.duoc.tallerdeconfeccioncachupin.dao;

import cl.duoc.tallerdeconfeccioncachupin.model.Prenda;
import java.util.List;

public interface PrendaDAO
{
    List<Prenda>obtenerTodos() throws PersistenciaException;
    void insertar(Prenda prenda) throws PersistenciaException;
    void actualizar (Prenda prenda) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
