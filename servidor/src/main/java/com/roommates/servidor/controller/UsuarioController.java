/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;

import com.roommates.servidor.repository.HogarRepository;
import com.roommates.servidor.model.Usuario;
import com.roommates.servidor.repository.UsuarioRepository;
import com.roommates.servidor.dto.LoginRequest;
import com.roommates.servidor.dto.RegistroRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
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
@RequestMapping("/usuarios")

public class UsuarioController {
    
    private final UsuarioRepository repo;
    private final HogarRepository hogarRepo;
   
    public UsuarioController(UsuarioRepository repo, HogarRepository hogarRepo){
        this.repo = repo;  
        this.hogarRepo = hogarRepo;
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@RequestBody RegistroRequest datos){
        
        if (datos.nombreUsuario()== null || 
            datos.nombreUsuario().isBlank() || 
            datos.password() == null || 
            datos.password().isBlank()) {
            return ResponseEntity.badRequest().body("El nombre de usuario y la contraseña son obligatorios");
            
        }
        
        String nombreUsuario = datos.nombreUsuario().trim();
        
        if (repo.findByNombreUsuario(nombreUsuario).isPresent()){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El nombre de usuario no está disponible");
        }
        
        Usuario nuevo = new Usuario();
        nuevo.setNombreUsuario(nombreUsuario);
        nuevo.setPassword(generarHash(datos.password()));
        nuevo.setActivo(true);
        nuevo.setRol("USER");
                
        Usuario guardado = repo.save(nuevo);
        return ResponseEntity.ok(guardado);
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login (@RequestBody LoginRequest credenciales){
        
        if(credenciales.nombreUsuario() == null || 
           credenciales.nombreUsuario().isBlank() || 
           credenciales.password() == null || 
           credenciales.password().isBlank()) {            
            return ResponseEntity.badRequest().body("Debes indicar el usuario y la contraseña");
            
        }
        
        String nombreUsuario = credenciales.nombreUsuario().trim();
                
        Usuario usuarioEncontrado = repo.findByNombreUsuario(nombreUsuario).orElse(null);
        
        if (usuarioEncontrado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario o contraseña incorrectos");
            
        }
        
        if (!usuarioEncontrado.isActivo()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Esta cuenta está desactivada");
        }
        
        String hashRecibido= generarHash(credenciales.password());
        
        if (!usuarioEncontrado.getPassword().equals(hashRecibido)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario o contraseña incorrectos");
            
        }
        if (usuarioEncontrado.getIdHogar() != null) {
            hogarRepo.findById(usuarioEncontrado.getIdHogar()).ifPresent(hogar -> usuarioEncontrado.setNombreHogar(hogar.getNombreHogar()));
        }
        return ResponseEntity.ok(usuarioEncontrado);
        
    }
    
    @GetMapping("/hogar/{idHogar}")
    public List<Usuario> listarPorHogar(@PathVariable Long idHogar) {
        return repo.findByIdHogar(idHogar);
        
    }
    
        
    public static String generarHash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
            
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el hash de la contraseña", e);
        }
    }
    
}
