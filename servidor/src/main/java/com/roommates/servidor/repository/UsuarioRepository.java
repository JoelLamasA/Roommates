/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.roommates.servidor.repository;

/**
 *
 * @author Joel
 */

import com.roommates.servidor.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository <Usuario, Long> {
    
    Optional<Usuario> findByNombreUsuario (String nombreUsuario);
    
    List<Usuario> findByIdHogar(Long idHogar);
}