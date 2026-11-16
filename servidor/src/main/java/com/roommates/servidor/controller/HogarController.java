/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;
import com.roommates.servidor.model.Hogar;
import com.roommates.servidor.repository.HogarRepository;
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
@RequestMapping("/hogares")

public class HogarController {
    
    private final HogarRepository repo;
   
    public HogarController (HogarRepository repo){
        this.repo = repo;       
    }
    
    @GetMapping 
    public List <Hogar> listar(){
        return repo.findAll();
    }
    
    @PostMapping
    public Hogar crear(@RequestBody Hogar hogar){
        return repo.save(hogar);
    }
}
