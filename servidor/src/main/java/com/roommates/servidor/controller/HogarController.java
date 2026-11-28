/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;

import com.roommates.servidor.dto.CrearHogarRequest;
import com.roommates.servidor.dto.LoginRequest;
import com.roommates.servidor.dto.RegistroRequest;
import com.roommates.servidor.model.Hogar;
import com.roommates.servidor.model.Usuario;
import com.roommates.servidor.repository.HogarRepository;
import com.roommates.servidor.repository.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/**
 *
 * @author Joel
 */

@RestController 
@RequestMapping("/hogares")

public class HogarController {
    
    private final HogarRepository hogarRepo;
    private final UsuarioRepository usuarioRepo;
    
    public HogarController (HogarRepository hogarRepo, UsuarioRepository usuarioRepo){
        this.hogarRepo = hogarRepo;
        this.usuarioRepo = usuarioRepo;       
    }
        
    @PostMapping("/crear")
    public ResponseEntity<?> crear(@RequestBody CrearHogarRequest datos){
        
        if (datos.nombreHogar()== null || 
            datos.nombreHogar().isBlank() || 
            datos.password() == null || 
            datos.password().isBlank() ||
            datos.idUsuario() ==  null) {
            return ResponseEntity.badRequest().body("El nombre del hogar, la contraseña y el usuario son obligatorios");
            
        }
        return null;
        /*String nombreUsuario = datos.nombreUsuario().trim();
        
        if (repo.findByNombreUsuario(nombreUsuario).isPresent()){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El nombre de usuario no está disponible");
        }
        
        Usuario nuevo = new Usuario();
        nuevo.setNombreUsuario(nombreUsuario);
        nuevo.setPassword(generarHash(datos.password()));
        nuevo.setActivo(true);
        nuevo.setRol("USER");
                
        Usuario guardado = repo.save(nuevo);
        return ResponseEntity.ok(guardado);*/
    }
}
