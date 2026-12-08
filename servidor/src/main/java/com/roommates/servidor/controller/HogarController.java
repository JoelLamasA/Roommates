/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;

import com.roommates.servidor.dto.CrearHogarRequest;
import com.roommates.servidor.dto.UnirseHogarRequest;
import com.roommates.servidor.model.Hogar;
import com.roommates.servidor.model.Usuario;
import com.roommates.servidor.repository.HogarRepository;
import com.roommates.servidor.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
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
    @Transactional
        public ResponseEntity<?> crear(@RequestBody CrearHogarRequest datos){
           ResultadoValidacion validacion = validarSolicitud(datos.nombreHogar(), datos.password(), datos.idUsuario());
           
            if (validacion.error != null){
                return validacion.error;
            }
            
            String nombreHogar = datos.nombreHogar().trim();
            
            if (hogarRepo.findByNombreHogar(nombreHogar).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya existe un hogar con ese nombre");
            }
       
            Hogar nuevoHogar = new Hogar();
            nuevoHogar.setNombreHogar(nombreHogar);
            nuevoHogar.setPassword(UsuarioController.generarHash(datos.password()));
            Hogar hogarGuardado = hogarRepo.save(nuevoHogar);
       
            Usuario usuario = validacion.usuario();
            usuario.setIdHogar(hogarGuardado.getId());
            usuario.setRol("ADMIN");
            usuario.setNombreHogar(hogarGuardado.getNombreHogar());
            
       
            return ResponseEntity.ok(usuarioRepo.save(usuario));
       
    }
    @PostMapping("/unirse")
    @Transactional
        public ResponseEntity<?> unirse(@RequestBody UnirseHogarRequest datos) {
           ResultadoValidacion validacion = validarSolicitud(datos.nombreHogar(), datos.password(), datos.idUsuario());
           
           if (validacion.error != null){
               return validacion.error;
           }
           
           String nombreHogar = datos.nombreHogar().trim();
           Hogar hogar = hogarRepo.findByNombreHogar(nombreHogar).orElse(null);
           
           if (hogar == null || !hogar.getPassword().equals(UsuarioController.generarHash(datos.password()))) {
               return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Nombre de hogar o contraseña incorrectos");
           }
                
           Usuario usuario = validacion.usuario();
           
           usuario.setIdHogar(hogar.getId());
           usuario.setRol("USER");
           usuario.setNombreHogar(hogar.getNombreHogar());
           
           return ResponseEntity.ok(usuarioRepo.save(usuario));   

    }
    private ResultadoValidacion validarSolicitud(String nombreHogar, String password, Long idUsuario) {
        
        if (nombreHogar == null || nombreHogar.isBlank() ||
            password == null || password.isBlank() ||
            idUsuario == null) {
            
            return new ResultadoValidacion(null,
                ResponseEntity.badRequest().body("El nombre del hogar, la contraseña y el usuario son obligatorios"));
        }
        
        Usuario usuario = usuarioRepo.findById(idUsuario).orElse(null);
           
        if (usuario == null) {
            return new ResultadoValidacion(null,
                ResponseEntity.status(HttpStatus.NOT_FOUND).body("El usuario no existe"));
        }
        
        if(!usuario.isActivo()){
            return new ResultadoValidacion(null, 
                ResponseEntity.status(HttpStatus.FORBIDDEN).body("Esta cuenta está inactiva"));
        }
           
        if (usuario.getIdHogar() != null) {
            return new ResultadoValidacion(null,
                ResponseEntity.status(HttpStatus.CONFLICT).body("Este usuario ya pertenece a un hogar"));
        }
        
        return new ResultadoValidacion(usuario, null);
    } 
    
    private record ResultadoValidacion(Usuario usuario, ResponseEntity<?> error) {
        
    }
    
}
