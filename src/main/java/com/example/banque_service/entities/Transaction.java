package com.example.banque_service.entities;

import jakarta.persistence.*;
// import lombok.AllArgsConstructor; // Vous pouvez retirer ces imports si vous codez tout manuellement
// import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
// @NoArgsConstructor // Retiré si le constructeur par défaut est généré implicitement ou ajouté
// @AllArgsConstructor // Retiré pour ajouter le constructeur manuellement
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private double montant;
    private Date date;

    @Enumerated(EnumType.STRING)
    private TypeTransaction type;

    @ManyToOne
    @JoinColumn(name = "compte_id")
    private Compte compte;

    // --- CONSTRUCTEURS MANUELS ---

    // 1. Constructeur sans arguments (requis par JPA)
    public Transaction() {
    }

    // 2. Constructeur avec TOUS les arguments (requis pour la ligne du contrôleur)
    public Transaction(Long id, double montant, Date date, TypeTransaction type, Compte compte) {
        this.id = id;
        this.montant = montant;
        this.date = date;
        this.type = type;
        this.compte = compte;
    }

    // --- GETTERS & SETTERS MANUELS (assurez-vous qu'ils sont toujours là) ---

    public Long getId() { return id; }
    public double getMontant() { return montant; }
    public Date getDate() { return date; }
    public TypeTransaction getType() { return type; }
    public Compte getCompte() { return compte; }

    public void setId(Long id) { this.id = id; }
    public void setMontant(double montant) { this.montant = montant; }
    public void setDate(Date date) { this.date = date; }
    public void setType(TypeTransaction type) { this.type = type; }
    public void setCompte(Compte compte) { this.compte = compte; }
}