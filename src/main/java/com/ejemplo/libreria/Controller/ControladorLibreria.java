package com.ejemplo.libreria.Controller;

import com.ejemplo.libreria.Model.Libros;
import com.ejemplo.libreria.RepoLibros.RepoLibros;
import com.ejemplo.libreria.Service.I_ServicioLibro;
import com.ejemplo.libreria.Service.ServicioLibro;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/libros")
public class ControladorLibreria {

    private final I_ServicioLibro i_servicio;


    public ControladorLibreria(I_ServicioLibro i_servicio){
        this.i_servicio = i_servicio;
    }

    @GetMapping("/todos")
    public List<Libros> listar(){
        return i_servicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Libros> obtenerPorId(@PathVariable long id){
        Optional<Libros> libros = i_servicio.obtenerPorId(id);
        return libros.map(ResponseEntity::ok).orElseGet(()->
                ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Libros> crear(@RequestBody Libros libro){
        i_servicio.guardar(libro);
        return ResponseEntity.ok(libro);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable long id){
        i_servicio.eliminarPorId(id);
        return ResponseEntity.noContent().build();
    }


}
