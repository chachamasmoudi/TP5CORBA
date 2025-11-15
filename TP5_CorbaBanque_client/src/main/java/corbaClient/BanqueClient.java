package corbaClient;

import org.omg.CORBA.ORB;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import corbaBanque.*;

public class BanqueClient {
    public static void main(String[] args) {
        try {
            System.out.println("=== CLIENT CORBA BANQUE ===");

            // Initialiser ORB
            ORB orb = ORB.init(args, null);

            // Obtenir le service de nommage
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);

            // Résoudre le service banque
            String nomService = "BanqueService";
            IBanqueRemote banque = IBanqueRemoteHelper.narrow(ncRef.resolve_str(nomService));

            System.out.println(" Connexion au serveur réussie !");

            // === TESTS DES FONCTIONNALITÉS ===

            // 1. Création de comptes
            System.out.println("\n--- CRÉATION DE COMPTES ---");
            Compte nouveauCompte1 = new Compte(0, 1000.0f);
            boolean creation1 = banque.creerCompte(nouveauCompte1);
            System.out.println("Création compte 1: " + (creation1 ? "SUCCÈS" : "ÉCHEC"));

            Compte nouveauCompte2 = new Compte(0, 500.0f);
            boolean creation2 = banque.creerCompte(nouveauCompte2);
            System.out.println("Création compte 2: " + (creation2 ? "SUCCÈS" : "ÉCHEC"));

            Compte nouveauCompte3 = new Compte(0, 2000.0f);
            boolean creation3 = banque.creerCompte(nouveauCompte3);
            System.out.println("Création compte 3: " + (creation3 ? "SUCCÈS" : "ÉCHEC"));

            // 2. Consultation des comptes
            System.out.println("\n--- CONSULTATION DES COMPTES ---");
            Compte c1 = banque.getCompte(1);
            if (c1 != null && c1.code != -1) {  // ← Vérifier code != -1
                System.out.println(" Compte 1 - Code: " + c1.code + ", Solde: " + c1.solde + " €");
            } else {
                System.out.println(" Compte 1 non trouvé");
            }

            Compte c2 = banque.getCompte(2);
            if (c2 != null && c2.code != -1) {  // ← Vérifier code != -1
                System.out.println(" Compte 2 - Code: " + c2.code + ", Solde: " + c2.solde + " €");
            } else {
                System.out.println(" Compte 2 non trouvé");
            }

// Test compte inexistant
            Compte c98 = banque.getCompte(9);
            if (c98 != null && c98.code == -1) {  // ← Vérifier code == -1 pour "non trouvé"
                System.out.println(" Compte 9 correctement non trouvé (test d'erreur)");
            } else if (c98 != null) {
                System.out.println(" Compte 9 trouvé (inattendu) - Code: " + c98.code);
            } else {
                System.out.println(" Erreur: Compte 9 est null");
            }
            // Test compte inexistant
            Compte c92 = banque.getCompte(9);
            if (c92 == null) {
                System.out.println(" Compte 9 correctement non trouvé (test d'erreur)");
            }

            // 3. Opérations bancaires
            System.out.println("\n--- OPÉRATIONS BANCAIRES ---");

            // Versement
            boolean versement = banque.verser(200.0f, 1);
            System.out.println("Versement 200€ sur compte 1: " + (versement ? "SUCCÈS" : "ÉCHEC"));

            // Retrait valide
            boolean retraitValide = banque.retirer(150.0f, 2);
            System.out.println("Retrait 150€ du compte 2: " + (retraitValide ? "SUCCÈS" : "ÉCHEC"));

            // Retrait avec solde insuffisant
            boolean retraitEchec = banque.retirer(1000.0f, 2);
            System.out.println("Retrait 1000€ du compte 2 (solde insuffisant): " +
                    (retraitEchec ? "SUCCÈS" : "ÉCHEC attendu"));

            // 4. Conversion Euro → DT
            System.out.println("\n--- CONVERSION DE DEVISE ---");
            double montantDT = banque.conversion(100.0f);
            System.out.println("100.0 € = " + montantDT + " DT");

            montantDT = banque.conversion(50.5f);
            System.out.println(" 50.5 € = " + montantDT + " DT");

            // 5. Liste de tous les comptes
            System.out.println("\n--- LISTE DE TOUS LES COMPTES ---");
            Compte[] tousComptes = banque.getComptes();
            System.out.println("Nombre total de comptes: " + tousComptes.length);

            for (Compte compte : tousComptes) {
                System.out.println("   Compte " + compte.code + ": " + compte.solde + " €");
            }

            // 6. Tests supplémentaires
            System.out.println("\n--- TESTS SUPPLÉMENTAIRES ---");

            // Versement sur compte 3
            banque.verser(300.0f, 3);
            Compte c3ApresVersement = banque.getCompte(3);
            if (c3ApresVersement != null) {
                System.out.println(" Compte 3 après versement: " + c3ApresVersement.solde + " €");
            }

            // Conversion de différents montants
            System.out.println("\n--- CONVERSIONS MULTIPLES ---");
            float[] montantsTest = {10.0f, 25.75f, 100.0f, 500.0f};  // ← Changer double[] en float[]
            for (float montant : montantsTest) {
                double resultat = banque.conversion(montant);
                System.out.println(String.format("  %.2f € = %.2f DT", montant, resultat));
            }

            System.out.println("\n==================================================");
            System.out.println("=== TESTS TERMINÉS AVEC SUCCÈS ===");
            System.out.println("==================================================");

        } catch (Exception e) {
            System.err.println(" Erreur client: " + e.getMessage());
            e.printStackTrace();
        }
    }
}