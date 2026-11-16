/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.roommates.servidor.repository;

/**
 *
 * @author Joel
 */

import com.roommates.servidor.model.CatalogoProducto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CatalogoProductoRepository extends JpaRepository <CatalogoProducto, Long> {
    
}
