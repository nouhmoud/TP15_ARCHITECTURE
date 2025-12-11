package com.example.banque_service.controllers;



import com.example.banque_service.dto.CompteRequestDTO;
import com.example.banque_service.entities.Compte;
import com.example.banque_service.entities.Transaction;
import com.example.banque_service.entities.TypeTransaction;
import com.example.banque_service.repositories.CompteRepository;
import com.example.banque_service.repositories.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional; // Nécessaire pour l'atomicité

import java.util.Date;
import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {

    private CompteRepository compteRepository;
    private TransactionRepository transactionRepository; // NOUVEAU: Injection du Repository

    // --- REQUÊTES (Query) ---

    @QueryMapping
    public List<Compte> allComptes(){
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id){
        Compte compte = compteRepository.findById(id).orElse(null);
        if(compte == null) throw new RuntimeException(String.format("Compte %s not found", id));
        else return compte;
    }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;

        return Map.of(
                "count", count,
                "sum", sum,
                "average", average
        );
    }

    // NOUVEAU: Récupère les transactions d'un compte
    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long compteId) {
        Compte compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException(String.format("Compte %s not found", compteId)));

        return transactionRepository.findByCompte(compte);
    }

    // NOUVEAU: Statistiques sur les transactions
    @QueryMapping
    public Map<String, Object> transactionStats() {
        double totalDepot = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double totalRetrait = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        long count = transactionRepository.count();

        return Map.of(
                "totalDepot", totalDepot,
                "totalRetrait", totalRetrait,
                "count", count
        );
    }

    // --- MUTATIONS (Modification de données) ---

    // 1. saveCompte (Utilise le DTO pour corriger le 404)
    @MutationMapping
    public Compte saveCompte(@Argument CompteRequestDTO compteRequest){
        Compte compte = new Compte();
        compte.setSolde(compteRequest.solde());
        compte.setDateCreation(compteRequest.dateCreation());
        compte.setType(compteRequest.type());
        return compteRepository.save(compte);
    }

    // NOUVEAU: Effectuer un Dépôt ou un Retrait
    @MutationMapping
    @Transactional // Assure que la modification du solde ET la création de la transaction sont atomiques
    public Compte effectuerTransaction(@Argument Long compteId, @Argument double montant, @Argument TypeTransaction type){
        Compte compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException(String.format("Compte %s not found", compteId)));

        if (type == TypeTransaction.RETRAIT && compte.getSolde() < montant) {
            throw new RuntimeException("Solde insuffisant pour le retrait.");
        }

        // 1. Mise à jour du solde
        if (type == TypeTransaction.DEPOT) {
            compte.setSolde(compte.getSolde() + montant);
        } else {
            compte.setSolde(compte.getSolde() - montant);
        }
        Compte compteMaj = compteRepository.save(compte);

        // 2. Enregistrement de la transaction
        Transaction transaction = new Transaction(null, montant, new Date(), type, compte);
        transactionRepository.save(transaction);

        return compteMaj;
    }
}