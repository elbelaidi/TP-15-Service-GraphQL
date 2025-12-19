package com.example.banque.dto;

import com.example.banque.entity.TypeCompte;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la création/modification d'un compte
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompteRequest {
    private double solde;
    private String dateCreation;
    private TypeCompte type;
}
