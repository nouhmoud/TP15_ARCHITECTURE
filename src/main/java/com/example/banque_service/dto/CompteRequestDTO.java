package com.example.banque_service.dto ;


import com.example.banque_service.entities.TypeCompte;
import java.util.Date;

// Utilisez Record pour Java 21+
public record CompteRequestDTO(
        double solde,
        Date dateCreation,
        TypeCompte type
) {}