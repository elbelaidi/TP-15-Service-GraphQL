
package com.example.banque.controller;

import com.example.banque.dto.CompteRequest;
import com.example.banque.dto.TransactionRequest;
import com.example.banque.entity.*;
import com.example.banque.repository.CompteRepository;
import com.example.banque.repository.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contrôleur GraphQL pour la gestion des comptes et transactions bancaires
 */
@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {
    
    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;
    
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    // ===== MÉTHODES POUR LES COMPTES =====
    
    /**
     * Récupérer tous les comptes
     */
    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }
    
    /**
     * Récupérer un compte par son ID
     */
    @QueryMapping
    public Compte compteById(@Argument Long id) {
        Optional<Compte> compte = compteRepository.findById(id);
        if (compte.isEmpty()) {
            throw new RuntimeException(String.format("Compte %s non trouvé", id));
        }
        return compte.get();
    }
    
    /**
     * Calculer les statistiques globales des soldes
     */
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
    
    /**
     * Créer ou modifier un compte
     */
    @MutationMapping
    public Compte saveCompte(@Argument("compte") CompteRequest compteRequest) {
        Compte compte = new Compte();
        compte.setSolde(compteRequest.getSolde());
        compte.setType(compteRequest.getType());
        
        // Parser la date de création
        try {
            Date dateCreation = dateFormat.parse(compteRequest.getDateCreation());
            compte.setDateCreation(dateCreation);
        } catch (ParseException e) {
            // Si la date est invalide, utiliser la date du jour
            compte.setDateCreation(new Date());
        }
        
        return compteRepository.save(compte);
    }
    
    // ===== MÉTHODES POUR LES TRANSACTIONS =====
    
    /**
     * Récupérer toutes les transactions
     */
    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAllWithCompte();
    }
    
    /**
     * Récupérer toutes les transactions d'un compte
     */
    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        // Vérifier que le compte existe
        Optional<Compte> compte = compteRepository.findById(id);
        if (compte.isEmpty()) {
            throw new RuntimeException(String.format("Compte %s non trouvé", id));
        }
        
        return transactionRepository.findByCompte(compte.get());
    }
    

    /**
     * Calculer les statistiques des transactions
     */
    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.countTransactions();
        double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        
        return Map.of(
            "count", count,
            "sumDepots", sumDepots,
            "sumRetraits", sumRetraits
        );
    }
    
    /**
     * Ajouter une transaction à un compte
     */
    @MutationMapping
    public Transaction addTransaction(@Argument("transaction") TransactionRequest transactionRequest) {
        // Vérifier que le compte existe
        Optional<Compte> compteOpt = compteRepository.findById(transactionRequest.getCompteId());
        if (compteOpt.isEmpty()) {
            throw new RuntimeException(String.format("Compte %s non trouvé", transactionRequest.getCompteId()));
        }
        
        Compte compte = compteOpt.get();
        Transaction transaction = new Transaction();
        transaction.setMontant(transactionRequest.getMontant());
        transaction.setType(transactionRequest.getType());
        transaction.setCompte(compte);
        
        // Parser la date
        try {
            Date date = dateFormat.parse(transactionRequest.getDate());
            transaction.setDate(date);
        } catch (ParseException e) {
            // Si la date est invalide, utiliser la date du jour
            transaction.setDate(new Date());
        }
        
        // Sauvegarder la transaction
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Mettre à jour le solde du compte
        double nouveauSolde = compte.getSolde();
        if (transactionRequest.getType() == TypeTransaction.DEPOT) {
            nouveauSolde += transactionRequest.getMontant();
        } else {
            nouveauSolde -= transactionRequest.getMontant();
        }
        compte.setSolde(nouveauSolde);
        compteRepository.save(compte);
        
        return savedTransaction;
    }
}
