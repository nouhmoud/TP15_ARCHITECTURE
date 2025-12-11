package com.example.banque_service.repositories;



import com.example.banque_service.entities.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CompteRepository extends JpaRepository<Compte, Long> {

    // Requête personnalisée pour calculer la somme des soldes de tous les comptes
    @Query("select sum(c.solde) from Compte c")
    double sumSoldes();
}