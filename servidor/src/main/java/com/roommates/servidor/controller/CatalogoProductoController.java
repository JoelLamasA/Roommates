/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;

/**
 *
 * @author Joel
 */

import com.roommates.servidor.model.CatalogoProducto;
import com.roommates.servidor.repository.CatalogoProductoRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping("/catalogo_productos")

public class CatalogoProductoController {
    
        private final CatalogoProductoRepository repo;
   
    public CatalogoProductoController (CatalogoProductoRepository repo){
        this.repo = repo;       
    }
    
    @GetMapping 
    public List <CatalogoProducto> listar(){
        return repo.findAll();
    }
    
    @PostMapping
    public CatalogoProducto crear(@RequestBody CatalogoProducto catalogo_producto){
        return repo.save(catalogo_producto);
    }
}
