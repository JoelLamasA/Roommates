/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;
import com.roommates.servidor.model.Hogar;
import com.roommates.servidor.model.Tarea;
import com.roommates.servidor.repository.TareaRepository;
import java.util.List;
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
    
     private final TareaRepository repo;
   
    public TareaController (TareaRepository repo){
        this.repo = repo;       
    }
    
    @GetMapping 
    public List <Tarea> listar(){
        return repo.findAll();
    }
    
    @PostMapping
    public Tarea crear(@RequestBody Tarea tarea){
        return repo.save(tarea);
    }
    
    /*@GetMapping("/hogar/{idHogar}")
    public List<Tarea> listarPorHogar (@PathVariable Long idHogar){
        
        return repo.findByIdHogar(idHogar);
        
    }
   @PutMapping("/{id}")
   public Tarea actualizarEstado (@RequestBody Tarea datosNuevos, @PathVariable Long id){
       Tarea tareaExistente = repo.findById(id).orElse(null);
       
       if(tareaExistente != null){
           tareaExistente.setEstado(datosNuevos.getEstado());
           return repo.save(tareaExistente);          
       }
       return null;
   } */
   
   
}
