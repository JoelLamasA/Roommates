/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.roommates.servidor.repository;

/**
 *
 * @author Joel
 */
import com.roommates.servidor.model.ListaCompra;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListaCompraRepository extends JpaRepository <ListaCompra, Long> {
    
    List<ListaCompra> findByIdHogar(Long idHogar);
    
}
