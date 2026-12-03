/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.roommates.servidor.controller;

/**
 *
 * @author Joel
 */
import com.roommates.servidor.dto.CrearListaCompraRequest;
import com.roommates.servidor.model.ListaCompra;
import com.roommates.servidor.repository.HogarRepository;
import com.roommates.servidor.repository.ListaCompraRepository;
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

@RestController 
@RequestMapping("/lista_compra")

public class ListaCompraController {
    
    private final ListaCompraRepository listaCompraRepo;
    private final HogarRepository hogarRepo;
    
   
    public ListaCompraController (ListaCompraRepository listaCompraRepo, HogarRepository hogarRepo){
        this.listaCompraRepo = listaCompraRepo;
        this.hogarRepo = hogarRepo;
    }
    
    @GetMapping("/hogar/{idHogar}")
    public ResponseEntity<?> listarPorHogar (@PathVariable Long idHogar){
        
        if (!hogarRepo.existsById(idHogar)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El hogar no existe.");
        }
        
        List<ListaCompra> productos = listaCompraRepo.findByIdHogar(idHogar);
        return ResponseEntity.ok(productos);
    }   
    
    @PostMapping("/crear")
    public ResponseEntity<?> crear (@RequestBody CrearListaCompraRequest datos) {
        
        if (datos.nombre() == null || datos.nombre().isBlank() || datos.idHogar() == null) {
            return ResponseEntity.badRequest().body("El nombre del producto y el hogar son obligatorios");
        }
        
        if (!hogarRepo.existsById(datos.idHogar())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El hogar no existe");
        }
        
        ListaCompra nuevoProducto = new ListaCompra();
        nuevoProducto.setNombre(datos.nombre().trim());
        nuevoProducto.setCantidad(datos.cantidad() != null ? datos.cantidad().trim() : "");
        nuevoProducto.setComprado(false);
        nuevoProducto.setIdHogar(datos.idHogar());
        
        ListaCompra productoGuardado = listaCompraRepo.save(nuevoProducto);
        return ResponseEntity.ok(productoGuardado);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEstado (@RequestBody ListaCompra datosNuevos, @PathVariable Long id){
       ListaCompra productoExistente = listaCompraRepo.findById(id).orElse(null);
       
       if (productoExistente == null) {
           return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El producto no existe");          
       }
           
       productoExistente.setComprado(datosNuevos.isComprado());
       return ResponseEntity.ok(listaCompraRepo.save(productoExistente));
    } 
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar (@PathVariable Long id) {
        
        if (!listaCompraRepo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El producto no existe");
        }
        
        listaCompraRepo.deleteById(id);
        return ResponseEntity.ok("Producto eliminado correctamente");
    }
}
