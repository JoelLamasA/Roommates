/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;

/**
 *
 * @author Joel
 */
import com.roommates.servidor.model.ListaCompra;
import com.roommates.servidor.repository.ListaCompraRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping("/lista_compra")

public class ListaCompraController {
    
    private final ListaCompraRepository repo;
   
    public ListaCompraController (ListaCompraRepository repo){
        this.repo = repo;       
    }
    
    @GetMapping 
    public List <ListaCompra> listar(){
        return repo.findAll();
    }
    
    @PostMapping
    public ListaCompra crear(@RequestBody ListaCompra lista_compra){
        return repo.save(lista_compra);
    }
}
