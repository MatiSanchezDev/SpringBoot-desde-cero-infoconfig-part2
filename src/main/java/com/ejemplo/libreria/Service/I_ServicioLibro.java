package com.ejemplo.libreria.Service;

import com.ejemplo.libreria.Model.Libros;

import java.util.List;
import java.util.Optional;

public interface I_ServicioLibro {
    List<Libros>obtenerTodos();
    Optional<Libros> obtenerPorId(long id);
    Libros guardar (Libros libro);
    void eliminarPorId (long id);
    String buscaLibroPorTitulo (String titulo);
}
