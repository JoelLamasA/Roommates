/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;
import com.roommates.servidor.dto.CrearTareaRequest;
import com.roommates.servidor.model.Tarea;
import com.roommates.servidor.repository.HogarRepository;
import com.roommates.servidor.repository.TareaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Joel
 */

@RestController 
@RequestMapping("/tareas")

public class TareaController {
    
    private final TareaRepository tareaRepo;
    private final HogarRepository hogarRepo;

   
    public TareaController(TareaRepository tareaRepo, HogarRepository hogarRepo){
        this.tareaRepo = tareaRepo;
        this.hogarRepo = hogarRepo;
    }
    
    @GetMapping("/hogar/{idHogar}")
    public ResponseEntity<?> listarPorHogar (@PathVariable Long idHogar){
        
        if (!hogarRepo.existsById(idHogar)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El hogar no existe.");
        }
        
        List<Tarea> tareas = tareaRepo.findByIdHogar(idHogar);
        return ResponseEntity.ok(tareas);
    }
    
    @PostMapping("/crear")
    public ResponseEntity<?> crear (@RequestBody CrearTareaRequest datos) {
        
        if (datos.titulo() == null || datos.titulo().isBlank() || datos.idHogar() == null) {
            return ResponseEntity.badRequest().body("El título y el hogar son obligatorios");
        }
        
        if (!hogarRepo.existsById(datos.idHogar())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El hogar no existe");
        }
        
        Tarea nuevaTarea = new Tarea();
        nuevaTarea.setTitulo(datos.titulo().trim());
        nuevaTarea.setDescripcion(datos.descripcion() != null ? datos.descripcion().trim() : null);
        nuevaTarea.setEstado("PENDIENTE");
        nuevaTarea.setIdHogar(datos.idHogar());
        
        Tarea tareaGuardada = tareaRepo.save(nuevaTarea);
        return ResponseEntity.ok(tareaGuardada);
    }
      
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEstado (@RequestBody Tarea datosNuevos, @PathVariable Long id){
       Tarea tareaExistente = tareaRepo.findById(id).orElse(null);
       
       if (tareaExistente == null) {
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La tarea no existe");          
       }
       
       if (datosNuevos.getEstado() == null || datosNuevos.getEstado().isBlank()){
           return ResponseEntity.badRequest().body("El estado es obligatorio");
       }
       
       tareaExistente.setEstado(datosNuevos.getEstado().trim());
       return ResponseEntity.ok(tareaRepo.save(tareaExistente));
    } 
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar (@PathVariable Long id) {
        
        if (!tareaRepo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La tarea no existe");
        }
        
        tareaRepo.deleteById(id);
        return ResponseEntity.ok("Tarea eliminada correctamente");
    }
   
}
