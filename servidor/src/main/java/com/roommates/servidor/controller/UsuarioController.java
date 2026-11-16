/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;
import com.roommates.servidor.model.Usuario;
import com.roommates.servidor.repository.UsuarioRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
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
   
    public UsuarioController (UsuarioRepository repo){
        this.repo = repo;       
    }
    
    @GetMapping 
    public List <Usuario> listar(){
        return repo.findAll();
    }
    
    @PostMapping
    public Usuario crear(@RequestBody Usuario usuario){
        return repo.save(usuario);
    }
    
}
