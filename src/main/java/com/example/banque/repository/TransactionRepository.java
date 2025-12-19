
package com.example.banque.repository;

import com.example.banque.entity.Compte;
import com.example.banque.entity.Transaction;
import com.example.banque.entity.TypeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour la gestion des transactions bancaires
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    /**
     * Trouver toutes les transactions d'un compte
     */
    List<Transaction> findByCompte(Compte compte);
    
    /**
     * Trouver toutes les transactions d'un compte par son ID
     */
    @Query("SELECT t FROM Transaction t WHERE t.compte.id = :compteId")
    List<Transaction> findByCompteId(@Param("compteId") Long compteId);
    
    /**
     * Compter le nombre total de transactions
     */
    @Query("SELECT COUNT(t) FROM Transaction t")
    long countTransactions();
    
    /**
     * Calculer la somme des montants par type de transaction
     */
    @Query("SELECT COALESCE(SUM(t.montant), 0) FROM Transaction t WHERE t.type = :type")
    double sumByType(@Param("type") TypeTransaction type);
    
    /**
     * Trouver toutes les transactions avec leurs comptes
     */
    @Query("SELECT t FROM Transaction t LEFT JOIN FETCH t.compte")
    List<Transaction> findAllWithCompte();
}
