package com.ejemplo.libreria.Utils;

import com.ejemplo.libreria.Model.Libros;
import org.springframework.stereotype.Component;

@Component
public class ValidaLibros {

    public Libros libro;

    public boolean tituloValido (){
    return libro.getTitulo() != null && !Boolean.parseBoolean(libro.getTitulo());
    }
}
