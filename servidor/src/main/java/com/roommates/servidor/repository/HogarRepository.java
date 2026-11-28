/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.roommates.servidor.repository;
import com.roommates.servidor.model.Hogar;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 *
 * @author Joel
 */


public interface HogarRepository extends JpaRepository<Hogar, Long> {

    Optional<Hogar> findByNombreHogar(String nombreHogar);
}
