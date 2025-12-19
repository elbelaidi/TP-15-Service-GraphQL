package com.example.banque.repository;

import com.example.banque.entity.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour la gestion des comptes bancaires
 */
@Repository
public interface CompteRepository extends JpaRepository<Compte, Long> {
    
    /**
     * Calculer la somme de tous les soldes
     */
    @Query("SELECT COALESCE(SUM(c.solde), 0) FROM Compte c")
    double sumSoldes();
    
    /**
     * Compter le nombre total de comptes
     */
    @Query("SELECT COUNT(c) FROM Compte c")
    long countComptes();
    
    /**
     * Trouver tous les comptes avec leurs transactions
     */
    @Query("SELECT c FROM Compte c LEFT JOIN FETCH c.transactions")
    List<Compte> findAllWithTransactions();
}
