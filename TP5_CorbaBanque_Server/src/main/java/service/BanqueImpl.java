package service;

import corbaBanque.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class BanqueImpl extends IBanqueRemotePOA {

    private Map<Integer, Compte> comptes = new HashMap<>();
    private int dernierCode = 0;

    @Override
    public boolean creerCompte(Compte cpte) {
        int nouveauCode = ++dernierCode;

        Compte nouveauCompte = new Compte();
        nouveauCompte.code = nouveauCode;
        nouveauCompte.solde = cpte.solde;

        comptes.put(nouveauCode, nouveauCompte);

        System.out.println("[SERVEUR] Compte créé - Code: " + nouveauCode +
                ", Solde initial: " + cpte.solde + " €");
        return true;
    }

    @Override
    public boolean verser(float mt, int code) {
        Compte compte = comptes.get(code);
        if (compte == null) {
            System.out.println("[SERVEUR] Versement échoué - Compte " + code + " non trouvé");
            return false;
        }

        if (mt <= 0) {
            System.out.println("[SERVEUR] Versement échoué - Montant invalide: " + mt);
            return false;
        }

        float ancienSolde = compte.solde;
        compte.solde += mt;

        System.out.println("[SERVEUR] Versement réussi - Compte: " + code +
                ", Montant: " + mt + " €" +
                ", Ancien solde: " + ancienSolde + " €" +
                ", Nouveau solde: " + compte.solde + " €");
        return true;
    }

    @Override
    public boolean retirer(float mt, int code) {
        Compte compte = comptes.get(code);
        if (compte == null) {
            System.out.println("[SERVEUR] Retrait échoué - Compte " + code + " non trouvé");
            return false;
        }

        if (mt <= 0) {
            System.out.println("[SERVEUR] Retrait échoué - Montant invalide: " + mt);
            return false;
        }

        if (compte.solde < mt) {
            System.out.println("[SERVEUR] Retrait échoué - Solde insuffisant: " +
                    compte.solde + " € pour retrait de " + mt + " €");
            return false;
        }

        float ancienSolde = compte.solde;
        compte.solde -= mt;

        System.out.println("[SERVEUR] Retrait réussi - Compte: " + code +
                ", Montant: " + mt + " €" +
                ", Ancien solde: " + ancienSolde + " €" +
                ", Nouveau solde: " + compte.solde + " €");
        return true;
    }

    @Override
    public Compte getCompte(int code) {
        Compte compte = comptes.get(code);
        if (compte != null) {
            System.out.println("[SERVEUR] Consultation compte " + code +
                    " - Solde: " + compte.solde + " €");
            return compte;
        } else {
            // Au lieu de retourner null, retourner un Compte avec code = -1 et solde = 0
            System.out.println("[SERVEUR] Consultation échouée - Compte " + code + " non trouvé");
            Compte compteVide = new Compte();
            compteVide.code = -1;  // Code invalide pour indiquer "non trouvé"
            compteVide.solde = 0.0f;
            return compteVide;
        }
    }
    @Override
    public Compte[] getComptes() {
        // CORRECTION : Utiliser le type exact généré par CORBA
        Compte[] resultat = comptes.values().toArray(new Compte[0]);
        System.out.println("[SERVEUR] Liste des comptes demandée - " +
                resultat.length + " comptes trouvés");
        return resultat;
    }

    @Override
    public double conversion(float mt) {
        double tauxConversion = 3.25; // 1€ = 3.25 DT
        double resultat = mt * tauxConversion;

        System.out.println("[SERVEUR] Conversion: " + mt + " EUR = " +
                resultat + " DT (taux: " + tauxConversion + ")");
        return resultat;
    }
}