package com.elearning.config;

import com.elearning.entity.*;
import com.elearning.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Idempotent seeder for the "Comptabilité & Gestion" and "Sage-Femme d'État" formations:
 * adds dedicated teachers, at least 3 courses per formation, lesson content, and enrolls demo students.
 * Runs on every startup but only creates/updates data as needed (find-or-create, then sync content).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FormationDataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("Checking formation demo data (Comptabilité & Gestion / Sage-Femme d'État)...");

        User comptaTeacher = ensureUser("Fatou", "Ndiaye", "comptabilite.teacher@elearning.com", "Teacher@2024",
            Role.ROLE_TEACHER, "Expert-comptable et formatrice en comptabilité et gestion d'entreprise");

        User sageFemmeTeacher = ensureUser("Awa", "Sarr", "sagefemme.teacher@elearning.com", "Teacher@2024",
            Role.ROLE_TEACHER, "Sage-femme d'État, formatrice en maïeutique et santé maternelle");

        // Comptabilité & Gestion - au moins 3 cours
        ensureCourse("Comptabilité Générale - Les Fondamentaux",
            "Apprenez les principes de base de la comptabilité générale : plan comptable, bilan, compte de résultat et écritures comptables.",
            "comptabilite", "BEGINNER", comptaTeacher, comptaCours1Lessons());

        ensureCourse("Gestion Financière et Analyse de Bilan",
            "Maîtrisez l'analyse financière d'une entreprise : lecture des états financiers, ratios financiers et tableaux de financement.",
            "comptabilite", "INTERMEDIATE", comptaTeacher, comptaCours2Lessons());

        ensureCourse("Fiscalité d'Entreprise et Déclarations",
            "Comprenez le système fiscal des entreprises : impôt sur les sociétés, TVA, charges sociales et obligations déclaratives.",
            "comptabilite", "INTERMEDIATE", comptaTeacher, comptaCours3Lessons());

        // Sage-Femme d'État - au moins 3 cours
        ensureCourse("Anatomie et Physiologie de la Grossesse",
            "Découvrez l'anatomie de l'appareil reproducteur féminin, la physiologie de la grossesse et le développement fœtal.",
            "sage-femme", "BEGINNER", sageFemmeTeacher, sageFemmeCours1Lessons());

        ensureCourse("Suivi Prénatal et Accouchement",
            "Apprenez le protocole de consultation prénatale, les phases de l'accouchement et les techniques d'accompagnement de la parturiente.",
            "sage-femme", "INTERMEDIATE", sageFemmeTeacher, sageFemmeCours2Lessons());

        ensureCourse("Soins du Nouveau-né et Post-partum",
            "Maîtrisez l'examen clinique du nouveau-né, l'allaitement maternel, la surveillance du post-partum et le suivi pédiatrique précoce.",
            "sage-femme", "INTERMEDIATE", sageFemmeTeacher, sageFemmeCours3Lessons());

        // Étudiants - formation Comptabilité & Gestion
        List<User> comptaStudents = List.of(
            ensureUser("Aminata", "Diop", "compta.etudiant1@elearning.com", "Student@2024", Role.ROLE_STUDENT, "Étudiante en Comptabilité & Gestion"),
            ensureUser("Cheikh", "Fall", "compta.etudiant2@elearning.com", "Student@2024", Role.ROLE_STUDENT, "Étudiant en Comptabilité & Gestion"),
            ensureUser("Ousmane", "Ndiaye", "compta.etudiant3@elearning.com", "Student@2024", Role.ROLE_STUDENT, "Étudiant en Comptabilité & Gestion")
        );
        enrollInCategory(comptaStudents, "comptabilite");
        removeEnrollmentsInCategory(comptaStudents, "sage-femme");

        // Étudiantes - formation Sage-Femme d'État
        List<User> sageFemmeStudents = List.of(
            ensureUser("Mariama", "Ba", "sagefemme.etudiant1@elearning.com", "Student@2024", Role.ROLE_STUDENT, "Étudiante en formation Sage-Femme d'État"),
            ensureUser("Ndeye", "Sy", "sagefemme.etudiant2@elearning.com", "Student@2024", Role.ROLE_STUDENT, "Étudiante en formation Sage-Femme d'État"),
            ensureUser("Khady", "Diouf", "sagefemme.etudiant3@elearning.com", "Student@2024", Role.ROLE_STUDENT, "Étudiante en formation Sage-Femme d'État")
        );
        enrollInCategory(sageFemmeStudents, "sage-femme");
        removeEnrollmentsInCategory(sageFemmeStudents, "comptabilite");

        log.info("Formation demo data ready: Comptabilité & Gestion / Sage-Femme d'État (password: *@2024)");
    }

    private User ensureUser(String firstName, String lastName, String email, String rawPassword, Role role, String bio) {
        return userRepository.findByEmail(email).orElseGet(() -> userRepository.save(
            User.builder()
                .firstName(firstName).lastName(lastName).email(email)
                .password(passwordEncoder.encode(rawPassword))
                .role(role).enabled(true).bio(bio).build()
        ));
    }

    private void ensureCourse(String title, String description, String category, String level, User teacher, List<LessonSpec> lessons) {
        Course course = courseRepository.findByTitle(title).orElseGet(() ->
            courseRepository.save(Course.builder()
                .title(title).description(description)
                .category(category).level(level)
                .teacher(teacher).published(true).build()));

        List<Lesson> existingLessons = lessonRepository.findByCourseOrderByOrderIndexAsc(course);

        for (int i = 0; i < lessons.size(); i++) {
            LessonSpec spec = lessons.get(i);
            Lesson lesson = existingLessons.stream()
                .filter(l -> l.getTitle().equals(spec.title()))
                .findFirst()
                .orElseGet(() -> Lesson.builder().title(spec.title()).course(course).build());

            boolean isExcelExercise = spec.type() == Lesson.LessonType.EXCEL_EXERCISE;
            lesson.setDescription(isExcelExercise ? spec.content() : spec.title() + " - " + title);
            lesson.setContent(isExcelExercise ? null : spec.content());
            lesson.setType(spec.type());
            lesson.setDuration(spec.duration());
            lesson.setOrderIndex(i);
            lesson.setStarterCode(spec.starterCode());
            lessonRepository.save(lesson);
        }
    }

    private void enrollInCategory(List<User> students, String category) {
        List<Course> courses = courseRepository.findByCategory(category);
        for (User student : students) {
            boolean changed = false;
            for (Course course : courses) {
                if (!student.getEnrolledCourses().contains(course)) {
                    student.getEnrolledCourses().add(course);
                    changed = true;
                }
            }
            if (changed) userRepository.save(student);
        }
    }

    private void removeEnrollmentsInCategory(List<User> students, String category) {
        List<Course> courses = courseRepository.findByCategory(category);
        for (User student : students) {
            boolean changed = student.getEnrolledCourses().removeAll(courses);
            if (changed) userRepository.save(student);
        }
    }

    private record LessonSpec(String title, Lesson.LessonType type, int duration, String content, String starterCode) {
        LessonSpec(String title, Lesson.LessonType type, int duration, String content) {
            this(title, type, duration, content, null);
        }
    }

    // ===================== Comptabilité & Gestion =====================

    private List<LessonSpec> comptaCours1Lessons() {
        return List.of(
            new LessonSpec("Introduction à la comptabilité générale", Lesson.LessonType.VIDEO, 20, """
                La comptabilité générale est une technique quantitative de collecte, de traitement et de communication d'informations financières concernant une entreprise. Elle permet de répondre à une question essentielle : que possède l'entreprise, que doit-elle, et quel est le résultat de son activité ?

                Objectifs de la comptabilité :
                - Enregistrer chronologiquement toutes les opérations financières de l'entreprise (achats, ventes, paiements, encaissements...)
                - Produire des documents de synthèse (bilan, compte de résultat) permettant d'évaluer la situation financière
                - Fournir une information fiable aux dirigeants, associés, banques, administration fiscale et autres partenaires

                Les grands principes comptables :
                1. Principe de la partie double : chaque opération est enregistrée à la fois au débit d'un compte et au crédit d'un autre, pour un même montant.
                2. Principe de prudence : on ne doit pas surestimer les produits ni sous-estimer les charges et les dettes.
                3. Principe de continuité d'exploitation : on suppose que l'entreprise va poursuivre son activité dans un avenir prévisible.
                4. Principe de l'image fidèle : les comptes doivent donner une image fidèle du patrimoine, de la situation financière et du résultat de l'entreprise.
                5. Principe de permanence des méthodes : les méthodes comptables doivent être appliquées de manière constante d'un exercice à l'autre.

                L'organisation comptable repose sur trois supports principaux :
                - Le journal : enregistrement chronologique de toutes les opérations
                - Le grand livre : regroupement des opérations par compte
                - La balance : récapitulatif de tous les comptes avec leurs soldes

                Dans les leçons suivantes, nous allons découvrir le plan comptable, apprendre à enregistrer des écritures en partie double, puis construire le bilan et le compte de résultat d'une entreprise.
                """),
            new LessonSpec("Le plan comptable et la classification des comptes", Lesson.LessonType.PDF, 25, """
                Le plan comptable est un référentiel qui liste et organise l'ensemble des comptes utilisés par une entreprise pour enregistrer ses opérations. Dans l'espace OHADA (Afrique de l'Ouest et Centrale), c'est le SYSCOHADA révisé qui s'applique.

                Structure générale du plan comptable (classes de comptes) :
                - Classe 1 : Comptes de ressources durables (capital, réserves, emprunts, provisions)
                - Classe 2 : Comptes d'actif immobilisé (terrains, bâtiments, matériel, immobilisations financières)
                - Classe 3 : Comptes de stocks (marchandises, matières premières, produits finis)
                - Classe 4 : Comptes de tiers (clients, fournisseurs, État, personnel)
                - Classe 5 : Comptes de trésorerie (banques, caisse, titres de placement)
                - Classe 6 : Comptes de charges (achats, services extérieurs, charges de personnel, dotations)
                - Classe 7 : Comptes de produits (ventes, production stockée, subventions)
                - Classe 8 : Comptes des autres charges et produits (hors activités ordinaires)

                Logique de numérotation :
                Chaque compte est identifié par un numéro qui indique sa classe et sa nature. Par exemple :
                - 101 : Capital social
                - 211 : Frais de développement (immobilisation)
                - 401 : Fournisseurs
                - 411 : Clients
                - 512 : Banques
                - 601 : Achats de marchandises
                - 701 : Ventes de marchandises

                Cette codification permet de classer toutes les opérations de façon homogène et de produire facilement les états financiers (bilan = comptes de classes 1 à 5, compte de résultat = comptes de classes 6 et 7).

                Exercice de réflexion : pour chacune des opérations suivantes, identifiez la classe de compte concernée : achat de matières premières, paiement d'un salaire, encaissement d'un client, achat d'un véhicule de livraison, emprunt bancaire à 5 ans.
                """),
            new LessonSpec("Les écritures comptables : débit et crédit", Lesson.LessonType.VIDEO, 30, """
                Le principe de la partie double est le fondement de la comptabilité : toute opération est enregistrée dans au moins deux comptes, une fois au débit et une fois au crédit, pour un montant identique. Le total des débits doit toujours être égal au total des crédits.

                Règles de fonctionnement des comptes :
                - Comptes d'actif (classes 2, 3, 4 clients, 5) : augmentent au débit, diminuent au crédit
                - Comptes de passif (classes 1, 4 fournisseurs) : augmentent au crédit, diminuent au débit
                - Comptes de charges (classe 6) : augmentent au débit
                - Comptes de produits (classe 7) : augmentent au crédit

                Exemples d'écritures courantes :

                1. Achat de marchandises à crédit (10 000) :
                   Débit  601 Achats de marchandises   10 000
                   Crédit 401 Fournisseurs                      10 000

                2. Vente de marchandises au comptant (15 000) :
                   Débit  571 Caisse                   15 000
                   Crédit 701 Ventes de marchandises            15 000

                3. Paiement d'un fournisseur par banque (10 000) :
                   Débit  401 Fournisseurs             10 000
                   Crédit 521 Banque                            10 000

                4. Encaissement d'une créance client (8 000) :
                   Débit  521 Banque                    8 000
                   Crédit 411 Clients                            8 000

                Méthode pour enregistrer une écriture :
                1. Identifier les comptes concernés par l'opération
                2. Déterminer si chaque compte augmente ou diminue
                3. Appliquer la règle débit/crédit selon la nature du compte
                4. Vérifier l'équilibre : total débit = total crédit

                La maîtrise de ces écritures de base est indispensable avant d'aborder le bilan et le compte de résultat dans la prochaine leçon.
                """),
            new LessonSpec("Pratique : enregistrer un journal comptable (exercice Excel)", Lesson.LessonType.EXCEL_EXERCISE, 20, """
                Mettez en pratique le principe de la partie double dans le tableur intégré.

                Un tableau "Journal comptable" est déjà prêt avec les colonnes Date, N° Compte, Libellé, Débit et Crédit, ainsi qu'une ligne TOTAUX (ligne 8) qui calcule automatiquement la somme des colonnes Débit et Crédit grâce à la formule =SOMME(...).

                Enregistrez les 3 opérations suivantes dans les lignes 2 à 4 (une opération = deux lignes, une au débit et une au crédit) :

                1. 01/01 - Apport en capital de l'exploitant par chèque bancaire : 500 000
                   Débit  521 Banque         500 000
                   Crédit 101 Capital                  500 000

                2. 05/01 - Achat de marchandises à crédit auprès d'un fournisseur : 120 000
                   Débit  601 Achats de marchandises   120 000
                   Crédit 401 Fournisseurs                       120 000

                3. 10/01 - Vente de marchandises au comptant, encaissée en caisse : 200 000
                   Débit  571 Caisse           200 000
                   Crédit 701 Ventes de marchandises             200 000

                Une fois toutes les lignes saisies, vérifiez que la ligne TOTAUX affiche bien le même montant en Débit et en Crédit (820 000) : c'est la vérification de l'équilibre de la partie double. Cliquez ensuite sur "Marquer comme terminé".
                """, """
                {"cells":{
                  "A1":{"raw":"Date","bold":true},
                  "B1":{"raw":"N° Compte","bold":true},
                  "C1":{"raw":"Libellé","bold":true},
                  "D1":{"raw":"Débit","bold":true},
                  "E1":{"raw":"Crédit","bold":true},
                  "A8":{"raw":"TOTAUX","bold":true},
                  "D8":{"raw":"=SOMME(D2:D7)","bold":true,"format":"currency"},
                  "E8":{"raw":"=SOMME(E2:E7)","bold":true,"format":"currency"}
                }}
                """),
            new LessonSpec("Le bilan et le compte de résultat", Lesson.LessonType.PDF, 25, """
                Le bilan et le compte de résultat sont les deux états financiers fondamentaux produits à la clôture de l'exercice comptable.

                LE BILAN
                Le bilan est une photographie du patrimoine de l'entreprise à une date donnée. Il se présente en deux colonnes qui s'équilibrent toujours :

                ACTIF (ce que possède l'entreprise) :
                - Actif immobilisé : immobilisations corporelles, incorporelles et financières
                - Actif circulant : stocks, créances clients, disponibilités (banque, caisse)

                PASSIF (comment ce patrimoine est financé) :
                - Capitaux propres : capital, réserves, résultat de l'exercice
                - Dettes financières : emprunts
                - Passif circulant : dettes fournisseurs, dettes fiscales et sociales

                Règle d'or : Total ACTIF = Total PASSIF

                LE COMPTE DE RÉSULTAT
                Le compte de résultat retrace l'activité de l'entreprise sur une période (l'exercice) en opposant :
                - Les CHARGES (classe 6) : ce que l'entreprise a consommé (achats, salaires, loyers, impôts...)
                - Les PRODUITS (classe 7) : ce que l'entreprise a généré (ventes, prestations de services, subventions...)

                La différence Produits - Charges donne le RÉSULTAT NET :
                - Si Produits > Charges → Bénéfice
                - Si Charges > Produits → Perte

                Lien entre les deux documents :
                Le résultat net calculé dans le compte de résultat vient enrichir (bénéfice) ou diminuer (perte) les capitaux propres dans le bilan. C'est ce qui assure la cohérence entre les deux documents.

                Exemple simplifié :
                Une entreprise réalise 100 000 de chiffre d'affaires (produit) et supporte 70 000 de charges. Son résultat net est de 30 000 (bénéfice), qui viendra augmenter ses capitaux propres au bilan de clôture.
                """),
            new LessonSpec("Quiz : Les bases de la comptabilité", Lesson.LessonType.QUIZ, 15, """
                Ce quiz vous permet de vérifier votre compréhension des notions essentielles abordées dans ce module :

                - Le principe de la partie double et la règle débit/crédit
                - La structure du plan comptable SYSCOHADA (classes 1 à 8)
                - La différence entre un compte d'actif, de passif, de charge et de produit
                - La construction et l'équilibre du bilan (Actif = Passif)
                - Le calcul du résultat net à partir du compte de résultat (Produits - Charges)

                Avant de répondre, relisez si besoin les leçons précédentes : "Introduction à la comptabilité générale", "Le plan comptable et la classification des comptes", "Les écritures comptables : débit et crédit" et "Le bilan et le compte de résultat".

                Conseil : pour chaque question, demandez-vous d'abord à quelle classe de compte appartient l'élément concerné (1 à 8), puis appliquez la règle de fonctionnement correspondante (augmentation au débit ou au crédit).

                Bonne chance !
                """)
        );
    }

    private List<LessonSpec> comptaCours2Lessons() {
        return List.of(
            new LessonSpec("Lecture des états financiers", Lesson.LessonType.VIDEO, 25, """
                Savoir lire les états financiers d'une entreprise est une compétence clé pour tout gestionnaire, comptable ou analyste financier. Les trois documents principaux à maîtriser sont le bilan, le compte de résultat et le tableau des flux de trésorerie.

                LE BILAN : une photo à un instant T
                Le bilan présente la situation patrimoniale de l'entreprise à la date de clôture. Pour bien le lire, il faut s'intéresser à :
                - La structure de l'actif : part des immobilisations vs actif circulant (stocks, créances, trésorerie)
                - La structure du passif : part des capitaux propres vs dettes (financières et d'exploitation)
                - Le niveau d'endettement : ratio dettes / capitaux propres

                LE COMPTE DE RÉSULTAT : un film sur une période
                Le compte de résultat retrace les performances de l'entreprise sur l'exercice. On distingue plusieurs niveaux de résultat :
                - La marge commerciale (pour les entreprises de négoce) = Ventes - Coût d'achat des marchandises vendues
                - La valeur ajoutée = Production - Consommations intermédiaires
                - L'excédent brut d'exploitation (EBE) = Valeur ajoutée - Charges de personnel - Impôts et taxes
                - Le résultat d'exploitation = EBE - Dotations aux amortissements et provisions + Reprises
                - Le résultat net = Résultat d'exploitation + Résultat financier + Résultat HAO - Impôt sur les sociétés

                LE TABLEAU DES FLUX DE TRÉSORERIE
                Il explique la variation de la trésorerie entre deux exercices en distinguant trois types de flux :
                - Flux de trésorerie liés à l'activité (exploitation)
                - Flux de trésorerie liés à l'investissement
                - Flux de trésorerie liés au financement

                Méthode de lecture recommandée :
                1. Commencer par le compte de résultat pour comprendre la performance globale
                2. Analyser le bilan pour comprendre la structure financière
                3. Vérifier la cohérence avec le tableau de flux de trésorerie (le résultat ne signifie pas toujours qu'il y a de la trésorerie disponible !)

                Dans les leçons suivantes, nous allons calculer et interpréter les principaux ratios financiers issus de ces documents.
                """),
            new LessonSpec("Analyse de la rentabilité et des ratios financiers", Lesson.LessonType.PDF, 30, """
                Les ratios financiers permettent de transformer les données brutes des états financiers en indicateurs comparables, qui facilitent l'analyse de la performance et de la santé financière d'une entreprise.

                RATIOS DE RENTABILITÉ
                - Taux de marge commerciale = Marge commerciale / Chiffre d'affaires HT × 100
                - Taux de marge nette = Résultat net / Chiffre d'affaires × 100
                - Rentabilité économique (ROA - Return on Assets) = Résultat d'exploitation / Total Actif × 100
                - Rentabilité financière (ROE - Return on Equity) = Résultat net / Capitaux propres × 100

                Le ROE est particulièrement suivi par les actionnaires : il mesure combien l'entreprise génère de bénéfice pour chaque unité monétaire investie par les propriétaires.

                RATIOS DE LIQUIDITÉ
                - Ratio de liquidité générale = Actif circulant / Dettes à court terme (doit être > 1)
                - Ratio de liquidité immédiate = (Trésorerie + Placements) / Dettes à court terme

                Ces ratios indiquent la capacité de l'entreprise à honorer ses dettes à court terme avec ses actifs les plus liquides.

                RATIOS DE STRUCTURE FINANCIÈRE
                - Ratio d'autonomie financière = Capitaux propres / Total Passif (un ratio élevé indique une faible dépendance aux dettes)
                - Ratio d'endettement = Dettes financières / Capitaux propres

                RATIOS DE GESTION (rotation)
                - Délai de rotation des stocks = (Stock moyen / Coût d'achat des marchandises vendues) × 360 jours
                - Délai de règlement clients = (Créances clients / CA TTC) × 360 jours
                - Délai de règlement fournisseurs = (Dettes fournisseurs / Achats TTC) × 360 jours

                Ces délais permettent d'analyser le cycle d'exploitation : plus le délai clients est court et le délai fournisseurs long, plus le besoin en fonds de roulement est faible.

                Exemple d'interprétation :
                Une entreprise avec un ROE de 15 %, un ratio de liquidité générale de 1,8 et un ratio d'autonomie financière de 45 % présente une rentabilité satisfaisante, une bonne liquidité, mais un niveau d'endettement à surveiller.

                Dans la prochaine leçon, nous verrons comment ces notions s'intègrent dans le tableau de financement et le calcul du besoin en fonds de roulement (BFR).
                """),
            new LessonSpec("Tableau de financement et besoin en fonds de roulement", Lesson.LessonType.VIDEO, 30, """
                Le tableau de financement (ou tableau emplois-ressources) permet d'analyser comment l'entreprise a financé ses investissements et comment ont évolué ses grands équilibres financiers entre deux exercices.

                LE FONDS DE ROULEMENT (FR)
                Le fonds de roulement représente l'excédent des ressources stables sur les emplois stables :
                FR = Ressources stables (capitaux propres + dettes financières à long terme) - Emplois stables (actif immobilisé)

                Un FR positif signifie que les ressources durables financent intégralement les immobilisations, et qu'il reste un excédent pour financer le cycle d'exploitation. Un FR négatif est un signal d'alerte (sauf cas particuliers comme la grande distribution).

                LE BESOIN EN FONDS DE ROULEMENT (BFR)
                Le BFR correspond au besoin de financement généré par le décalage entre les encaissements et les décaissements liés à l'activité :
                BFR = (Stocks + Créances clients et autres créances) - (Dettes fournisseurs et autres dettes circulantes)

                Le BFR est généralement positif : l'entreprise doit financer ses stocks et le crédit accordé à ses clients avant d'être payée. Certaines entreprises (grande distribution, par exemple) ont un BFR négatif : elles sont payées au comptant par leurs clients mais paient leurs fournisseurs à 60 ou 90 jours, ce qui constitue une ressource de financement.

                LA TRÉSORERIE NETTE (TN)
                TN = FR - BFR

                Cette relation est fondamentale :
                - Si FR > BFR → Trésorerie nette positive (l'entreprise dispose de liquidités)
                - Si FR < BFR → Trésorerie nette négative (l'entreprise doit recourir à des concours bancaires de court terme)

                LEVIERS POUR AMÉLIORER LA TRÉSORERIE
                1. Augmenter le FR : augmentation de capital, nouveaux emprunts à long terme, mise en réserve des bénéfices
                2. Diminuer le BFR : réduire les stocks (juste-à-temps), négocier des délais de paiement clients plus courts, négocier des délais fournisseurs plus longs

                Exemple :
                FR = 5 000 000 FCFA, BFR = 3 500 000 FCFA → Trésorerie nette = 1 500 000 FCFA (positive)
                Si le BFR augmente à 6 000 000 FCFA (par exemple à cause d'un gonflement des stocks), la trésorerie nette devient négative (-1 000 000 FCFA) et l'entreprise devra recourir à un découvert bancaire.

                Cette analyse dynamique complète l'analyse statique du bilan et prépare l'étude de cas de la prochaine leçon.
                """),
            new LessonSpec("Étude de cas : analyse financière d'une entreprise", Lesson.LessonType.PDF, 35, """
                ÉTUDE DE CAS : SARL "SENEGAL DISTRIBUTION"

                Vous disposez des informations suivantes extraites des états financiers de l'exercice N de la SARL Senegal Distribution (montants en milliers de FCFA) :

                BILAN (extraits) :
                - Actif immobilisé net : 45 000
                - Stocks : 18 000
                - Créances clients : 12 000
                - Trésorerie (banque + caisse) : 5 000
                - Capitaux propres : 40 000
                - Dettes financières long terme : 20 000
                - Dettes fournisseurs : 15 000
                - Autres dettes circulantes : 5 000

                COMPTE DE RÉSULTAT (extraits) :
                - Chiffre d'affaires : 120 000
                - Achats de marchandises consommées : 75 000
                - Charges de personnel : 18 000
                - Autres charges d'exploitation : 8 000
                - Dotations aux amortissements : 6 000
                - Charges financières : 2 000
                - Impôt sur les sociétés : 3 600

                TRAVAIL À FAIRE :

                1. Calculez le total du bilan (Total Actif = Total Passif).
                   Indice : Total Actif = 45 000 + 18 000 + 12 000 + 5 000 = 80 000

                2. Calculez le fonds de roulement (FR).
                   Indice : FR = Ressources stables - Emplois stables = (40 000 + 20 000) - 45 000 = 15 000

                3. Calculez le besoin en fonds de roulement (BFR).
                   Indice : BFR = (Stocks + Créances) - (Dettes fournisseurs + Autres dettes) = (18 000 + 12 000) - (15 000 + 5 000) = 10 000

                4. Calculez la trésorerie nette (TN) et vérifiez la cohérence avec la trésorerie figurant au bilan.
                   Indice : TN = FR - BFR = 15 000 - 10 000 = 5 000 (cohérent avec la trésorerie de 5 000 au bilan)

                5. Calculez le résultat net de l'exercice.
                   Indice : Résultat net = CA - Achats - Charges de personnel - Autres charges - Dotations - Charges financières - IS
                   = 120 000 - 75 000 - 18 000 - 8 000 - 6 000 - 2 000 - 3 600 = 7 400

                6. Calculez et commentez le ROE (Rentabilité financière) et le ratio d'autonomie financière.
                   Indice : ROE = Résultat net / Capitaux propres = 7 400 / 40 000 = 18,5 %
                   Ratio d'autonomie financière = Capitaux propres / Total Passif = 40 000 / 80 000 = 50 %

                ANALYSE ATTENDUE :
                Commentez la situation financière globale de l'entreprise : équilibre financier (FR > BFR), niveau de rentabilité (ROE), et structure de financement (autonomie financière). Proposez deux recommandations pour améliorer encore la performance de l'entreprise.
                """),
            new LessonSpec("Cas pratique : analyse du bilan et calcul de ratios (exercice Excel)", Lesson.LessonType.EXCEL_EXERCISE, 25, """
                Vous disposez ci-dessous du bilan simplifié et d'extraits du compte de résultat de l'entreprise DAKAR SA au 31 décembre N. Les données sont déjà saisies dans le tableur.

                Votre mission :
                1. Vérifiez que le Total Actif et le Total Passif s'équilibrent (les formules SOMME sont déjà en place).
                2. Calculez les 3 ratios financiers en cellules B15, B16 et B17 à l'aide des formules indiquées :
                   - Autonomie financière = Capitaux propres / Total Passif → doit être > 50 % pour indiquer une bonne indépendance
                   - Taux de marge nette = Résultat net / Chiffre d'affaires → exprime la profitabilité en %
                   - Liquidité générale = (Stocks + Créances + Trésorerie) / (Dettes fournisseurs + Autres dettes CT) → doit être > 1
                3. Interprétez chaque ratio dans la colonne G : bonne ou mauvaise situation ? Pourquoi ?

                Données de référence :
                - Total Actif = Total Passif = 11 000 000
                - Résultat net = 1 200 000, Chiffre d'affaires = 12 000 000
                - Capitaux propres = 6 000 000

                Résultats attendus : Autonomie financière ≈ 54,5 %, Taux de marge nette = 10 %, Liquidité générale ≈ 1,28
                """, """
                {"cells":{
                  "A1":{"raw":"BILAN SIMPLIFIÉ - ENTREPRISE DAKAR SA (31/12/N)","bold":true},
                  "A3":{"raw":"ACTIF","bold":true},
                  "A4":{"raw":"Actif immobilisé net"},
                  "B4":{"raw":"8500000","format":"currency"},
                  "A5":{"raw":"Stocks"},
                  "B5":{"raw":"1200000","format":"currency"},
                  "A6":{"raw":"Créances clients"},
                  "B6":{"raw":"980000","format":"currency"},
                  "A7":{"raw":"Trésorerie"},
                  "B7":{"raw":"320000","format":"currency"},
                  "A8":{"raw":"TOTAL ACTIF","bold":true},
                  "B8":{"raw":"=SOMME(B4:B7)","bold":true,"format":"currency"},
                  "D3":{"raw":"PASSIF","bold":true},
                  "D4":{"raw":"Capitaux propres"},
                  "E4":{"raw":"6000000","format":"currency"},
                  "D5":{"raw":"Dettes financières LT"},
                  "E5":{"raw":"2500000","format":"currency"},
                  "D6":{"raw":"Dettes fournisseurs"},
                  "E6":{"raw":"750000","format":"currency"},
                  "D7":{"raw":"Autres dettes CT"},
                  "E7":{"raw":"1750000","format":"currency"},
                  "D8":{"raw":"TOTAL PASSIF","bold":true},
                  "E8":{"raw":"=SOMME(E4:E7)","bold":true,"format":"currency"},
                  "A10":{"raw":"COMPTE DE RÉSULTAT - extraits","bold":true},
                  "A11":{"raw":"Chiffre d'affaires"},
                  "B11":{"raw":"12000000","format":"currency"},
                  "A12":{"raw":"Résultat net"},
                  "B12":{"raw":"1200000","format":"currency"},
                  "A14":{"raw":"RATIOS À CALCULER","bold":true},
                  "F14":{"raw":"Interprétation","bold":true},
                  "A15":{"raw":"Autonomie financière (CP / Total Passif)"},
                  "B15":{"raw":"=E4/E8","format":"percent"},
                  "A16":{"raw":"Taux de marge nette (RN / CA)"},
                  "B16":{"raw":"=B12/B11","format":"percent"},
                  "A17":{"raw":"Liquidité générale ((Stocks+Créances+Tréso) / Dettes CT)"},
                  "B17":{"raw":"=(B5+B6+B7)/(E6+E7)","format":"number"}
                }}
                """),
            new LessonSpec("Quiz : Gestion financière", Lesson.LessonType.QUIZ, 15, """
                Ce quiz porte sur l'ensemble du module "Gestion Financière et Analyse de Bilan". Il couvre :

                - La lecture et l'interprétation des trois états financiers principaux (bilan, compte de résultat, tableau de flux de trésorerie)
                - Le calcul et l'interprétation des principaux ratios : rentabilité (ROE, ROA, marge nette), liquidité, structure financière et délais de rotation
                - Les notions de fonds de roulement (FR), besoin en fonds de roulement (BFR) et trésorerie nette (TN), et leur relation TN = FR - BFR
                - L'application de ces notions à un cas concret d'analyse d'entreprise

                Avant de commencer, assurez-vous de bien maîtriser les formules suivantes :
                - FR = Ressources stables - Emplois stables
                - BFR = (Stocks + Créances) - Dettes circulantes
                - TN = FR - BFR
                - ROE = Résultat net / Capitaux propres

                Conseil : pour les questions de calcul, identifiez d'abord les données nécessaires dans l'énoncé, puis appliquez la formule appropriée étape par étape. N'hésitez pas à revoir l'étude de cas de la leçon précédente pour vous entraîner.

                Bon courage !
                """)
        );
    }

    private List<LessonSpec> comptaCours3Lessons() {
        return List.of(
            new LessonSpec("Introduction au système fiscal et impôt sur les sociétés", Lesson.LessonType.VIDEO, 25, """
                La fiscalité d'entreprise regroupe l'ensemble des impôts et taxes auxquels une entreprise est assujettie dans le cadre de son activité. Une bonne compréhension de ce système est indispensable pour assurer la conformité fiscale et optimiser la gestion financière de l'entreprise.

                LES PRINCIPAUX IMPÔTS D'ENTREPRISE
                - L'impôt sur les sociétés (IS) : impôt sur le bénéfice réalisé par les personnes morales (SA, SARL...)
                - La TVA (taxe sur la valeur ajoutée) : impôt sur la consommation, collecté par les entreprises pour le compte de l'État
                - Les impôts et taxes locaux (patente, contribution foncière...)
                - Les retenues à la source (sur salaires, sur prestations de services rendues par des non-résidents...)

                L'IMPÔT SUR LES SOCIÉTÉS (IS)
                L'IS est calculé sur le bénéfice fiscal de l'entreprise, qui n'est pas toujours identique au résultat comptable. Le calcul suit généralement le schéma suivant :

                Résultat comptable avant impôt
                   + Réintégrations fiscales (charges non déductibles : amendes, charges somptuaires, excédent d'amortissement...)
                   - Déductions fiscales (produits non imposables, plus-values exonérées sous conditions...)
                   = Résultat fiscal

                Le taux d'IS de droit commun est généralement de 30 % du résultat fiscal (taux applicable dans plusieurs pays de l'espace UEMOA, dont le Sénégal).

                L'IMPÔT MINIMUM FORFAITAIRE (IMF)
                Même en cas de déficit, les entreprises sont en principe redevables d'un impôt minimum forfaitaire, calculé sur le chiffre d'affaires (un taux minimal, par exemple 0,5 % du CA, avec un montant plancher). L'entreprise paie le plus élevé entre l'IS calculé sur le résultat fiscal et l'IMF.

                EXEMPLE SIMPLIFIÉ :
                Une entreprise réalise un résultat comptable avant impôt de 10 000 000 FCFA. Après réintégration de 1 000 000 FCFA de charges non déductibles, le résultat fiscal est de 11 000 000 FCFA.
                IS = 11 000 000 × 30 % = 3 300 000 FCFA

                Dans les prochaines leçons, nous étudierons la TVA, les charges sociales et le calendrier des obligations déclaratives.
                """),
            new LessonSpec("La TVA : déclaration et régularisation", Lesson.LessonType.PDF, 30, """
                La TVA (Taxe sur la Valeur Ajoutée) est un impôt indirect supporté in fine par le consommateur final, mais collecté et reversé à l'État par les entreprises à chaque étape du circuit économique.

                PRINCIPE DE FONCTIONNEMENT
                À chaque vente, l'entreprise facture la TVA à son client (TVA collectée). Sur ses achats, elle paie de la TVA à ses fournisseurs (TVA déductible). La différence entre les deux constitue la TVA à reverser à l'État :

                TVA due = TVA collectée (sur les ventes) - TVA déductible (sur les achats et investissements)

                - Si TVA collectée > TVA déductible → l'entreprise doit reverser la différence à l'État
                - Si TVA déductible > TVA collectée → l'entreprise dispose d'un crédit de TVA, reportable sur les déclarations suivantes ou remboursable sous conditions

                TAUX DE TVA
                Dans de nombreux pays de l'UEMOA, le taux normal de TVA est de 18 %. Certaines opérations sont exonérées (exportations, certains produits de première nécessité, opérations bancaires et financières...).

                EXEMPLE DE CALCUL
                Une entreprise réalise au cours du mois :
                - Ventes HT : 10 000 000 FCFA → TVA collectée = 10 000 000 × 18 % = 1 800 000 FCFA
                - Achats de biens et services HT : 6 000 000 FCFA → TVA déductible = 6 000 000 × 18 % = 1 080 000 FCFA

                TVA due = 1 800 000 - 1 080 000 = 720 000 FCFA à reverser au Trésor public.

                LA RÉGULARISATION DE TVA
                La déduction de la TVA sur certains biens (notamment les immobilisations) peut être remise en cause si le bien change d'affectation (par exemple, un bien utilisé pour une activité exonérée après avoir été affecté à une activité taxable). On parle alors de régularisation de TVA : l'entreprise doit reverser une partie de la TVA initialement déduite, calculée au prorata de la durée d'utilisation restante (généralement sur une période de 5 ans pour les biens meubles et 20 ans pour les immeubles).

                ÉCRITURE COMPTABLE TYPE (déclaration mensuelle) :
                Débit  4431 État, TVA collectée         1 800 000
                Crédit 4452 État, TVA déductible                  1 080 000
                Crédit 4441 État, TVA à décaisser                   720 000

                La déclaration de TVA doit être déposée et le montant payé dans les délais fixés par l'administration fiscale (généralement avant le 15 du mois suivant).
                """),
            new LessonSpec("Charges sociales et déclarations CNSS/IPRES", Lesson.LessonType.PDF, 25, """
                Au-delà de la fiscalité, l'entreprise employeur doit s'acquitter de cotisations sociales destinées à financer la protection sociale de ses salariés : retraite, prestations familiales, accidents du travail, maladie...

                LES ORGANISMES SOCIAUX (cas du Sénégal, à titre d'exemple représentatif de la sous-région)
                - CSS (Caisse de Sécurité Sociale) : prestations familiales, accidents du travail et maladies professionnelles
                - IPRES (Institut de Prévoyance Retraite du Sénégal) : régime de retraite (régime général et régime cadre)

                PRINCIPE DE CALCUL DES COTISATIONS
                Les cotisations sociales sont calculées en appliquant un taux au salaire brut (ou à une assiette plafonnée selon le risque), et se répartissent entre :
                - La part salariale (retenue sur le salaire brut du salarié)
                - La part patronale (charge supplémentaire supportée par l'employeur, en plus du salaire brut)

                EXEMPLE ILLUSTRATIF (taux à titre pédagogique) :
                Pour un salarié au salaire brut de 500 000 FCFA :
                - Cotisation retraite (IPRES) : part salariale 5,6 % = 28 000 FCFA ; part patronale 8,4 % = 42 000 FCFA
                - Prestations familiales (CSS) : part patronale 7 % = 35 000 FCFA (entièrement à la charge de l'employeur)
                - Accidents du travail : part patronale 1 à 3 % selon le secteur

                Le salaire net à payer au salarié = Salaire brut - Cotisations salariales - Impôt sur le revenu (retenue à la source)
                Le coût total employeur = Salaire brut + Cotisations patronales

                DÉCLARATIONS SOCIALES
                L'employeur doit déposer périodiquement (généralement chaque trimestre ou chaque mois selon la taille de l'entreprise) une déclaration nominative des salaires (DNS) auprès des caisses sociales, accompagnée du paiement des cotisations dues. Le non-respect de ces obligations expose l'entreprise à des pénalités de retard et à des majorations.

                ÉCRITURE COMPTABLE TYPE (simplifiée) :
                Lors de la comptabilisation de la paie :
                Débit  661 Salaires et appointements (brut)
                Débit  664 Charges sociales (part patronale)
                Crédit 421 Personnel, rémunérations dues (net à payer)
                Crédit 431 Sécurité sociale (cotisations salariales + patronales)
                Crédit 447 État, impôts retenus à la source

                La rigueur dans la tenue de ces déclarations est essentielle : elle protège les droits sociaux des salariés (retraite, prestations familiales) et évite à l'entreprise des redressements coûteux.
                """),
            new LessonSpec("Calendrier fiscal et obligations déclaratives", Lesson.LessonType.VIDEO, 20, """
                La bonne gestion fiscale d'une entreprise repose sur le respect d'un calendrier précis d'obligations déclaratives et de paiements. Un retard, même involontaire, entraîne généralement des pénalités et intérêts de retard.

                PRINCIPALES OBLIGATIONS RÉCURRENTES (calendrier type, à adapter selon la législation locale) :

                CHAQUE MOIS (avant le 15 ou le 20 du mois suivant selon les pays) :
                - Déclaration et paiement de la TVA
                - Versement des retenues à la source sur salaires (IRPP / impôt sur le revenu)
                - Versement des cotisations sociales (CSS, IPRES) selon la périodicité applicable

                CHAQUE TRIMESTRE :
                - Acomptes provisionnels sur l'impôt sur les sociétés (IS), généralement calculés sur la base de l'IS de l'exercice précédent
                - Déclaration des salaires auprès des organismes sociaux (pour certaines entreprises)

                UNE FOIS PAR AN :
                - Déclaration annuelle des résultats (déclaration fiscale de l'IS), avec dépôt des états financiers (bilan, compte de résultat, annexes) généralement avant le 30 avril ou le 30 juin selon la clôture de l'exercice
                - Paiement du solde de liquidation de l'IS (différence entre l'IS dû et les acomptes déjà versés)
                - Déclaration et paiement de la patente / contribution des patentes
                - Déclaration des contributions foncières (pour les entreprises propriétaires d'immeubles)
                - Déclaration récapitulative annuelle des salaires (état 301 ou équivalent)

                BONNES PRATIQUES POUR LE SUIVI FISCAL
                1. Tenir un agenda fiscal partagé entre la direction financière et le service comptable, avec rappels avant chaque échéance
                2. Provisionner mensuellement les charges fiscales et sociales pour éviter les tensions de trésorerie au moment du paiement
                3. Conserver une traçabilité complète des déclarations déposées (accusés de réception, preuves de paiement)
                4. Anticiper les contrôles fiscaux en tenant une comptabilité probante et des pièces justificatives classées

                CONSÉQUENCES DU NON-RESPECT DES DÉLAIS
                - Pénalités de retard (souvent un pourcentage fixe du montant dû)
                - Intérêts de retard (calculés au prorata du temps écoulé)
                - Majoration en cas de récidive ou de mauvaise foi
                - Risque de contrôle fiscal accru pour les entreprises présentant des retards récurrents

                Une gestion fiscale rigoureuse et anticipée est un facteur de pérennité pour l'entreprise et un gage de confiance auprès des partenaires (banques, investisseurs, administration).
                """),
            new LessonSpec("Cas pratique : déclaration mensuelle de TVA (exercice Excel)", Lesson.LessonType.EXCEL_EXERCISE, 20, """
                Vous devez établir la déclaration de TVA du mois de janvier pour l'entreprise SÉNÉGAL IMPORT-EXPORT SARL, assujettie à la TVA au taux normal de 18 %.

                Données du mois de janvier :
                - Ventes HT soumises à TVA : 5 000 000 FCFA
                - Achats HT soumis à TVA : 2 800 000 FCFA (fournisseurs locaux assujettis)
                - Achats exonérés de TVA : 400 000 FCFA (ne génèrent pas de TVA déductible)

                Votre mission :
                1. Le tableur calcule automatiquement la TVA collectée (B5) et la TVA déductible (B9). Vérifiez les formules.
                2. La cellule B12 donne le montant de TVA nette due (si positif → à verser à la DGI ; si négatif → crédit de TVA).
                3. Saisissez en B15 le montant des achats exonérés (400 000) et observez qu'il n'y a pas de TVA déductible sur ce poste.
                4. En cellule D5 et D9, saisissez un commentaire : "Collectée auprès des clients" et "Payée aux fournisseurs".
                5. Quel serait le montant de TVA due si le chiffre d'affaires HT passait à 8 000 000 ? Modifiez B4 pour tester.

                Résultat attendu (données initiales) :
                TVA collectée = 900 000 FCFA | TVA déductible = 504 000 FCFA | TVA nette due = 396 000 FCFA
                """, """
                {"cells":{
                  "A1":{"raw":"DÉCLARATION TVA MENSUELLE - JANVIER","bold":true},
                  "A3":{"raw":"TVA COLLECTÉE (sur les ventes)","bold":true},
                  "A4":{"raw":"Ventes HT soumises à TVA 18%"},
                  "B4":{"raw":"5000000","format":"currency"},
                  "A5":{"raw":"TVA collectée (B4 × 18%)","bold":true},
                  "B5":{"raw":"=B4*0.18","bold":true,"format":"currency"},
                  "A7":{"raw":"TVA DÉDUCTIBLE (sur les achats)","bold":true},
                  "A8":{"raw":"Achats HT soumis à TVA 18%"},
                  "B8":{"raw":"2800000","format":"currency"},
                  "A9":{"raw":"TVA déductible (B8 × 18%)","bold":true},
                  "B9":{"raw":"=B8*0.18","bold":true,"format":"currency"},
                  "A11":{"raw":"RÉSULTAT DE LA DÉCLARATION","bold":true},
                  "A12":{"raw":"TVA nette due  (TVA collectée − TVA déductible)","bold":true},
                  "B12":{"raw":"=B5-B9","bold":true,"format":"currency"},
                  "A13":{"raw":"(valeur négative = crédit de TVA à reporter)"},
                  "A15":{"raw":"Achats HT exonérés (sans TVA déductible)"},
                  "B15":{"raw":"400000","format":"currency"}
                }}
                """),
            new LessonSpec("Quiz : Fiscalité d'entreprise", Lesson.LessonType.QUIZ, 15, """
                Ce quiz récapitule les notions essentielles du module "Fiscalité d'Entreprise et Déclarations" :

                - Le mécanisme de l'impôt sur les sociétés (IS) : du résultat comptable au résultat fiscal, réintégrations et déductions, taux applicable
                - Le fonctionnement de la TVA : TVA collectée, TVA déductible, TVA due ou crédit de TVA, et les cas de régularisation
                - Les cotisations sociales (CSS/IPRES) : part salariale vs part patronale, calcul du salaire net et du coût employeur
                - Le calendrier fiscal : obligations mensuelles, trimestrielles et annuelles, et les conséquences du non-respect des délais

                Avant de répondre, vérifiez que vous savez :
                - Calculer une TVA due à partir de la TVA collectée et de la TVA déductible
                - Distinguer une charge déductible d'une charge à réintégrer pour le calcul de l'IS
                - Identifier les principales échéances fiscales et sociales d'une entreprise

                Conseil : relisez les exemples chiffrés des leçons précédentes, ils reprennent les mécanismes de calcul qui pourront être testés dans ce quiz.

                Bon courage !
                """)
        );
    }

    // ===================== Sage-Femme d'État =====================

    private List<LessonSpec> sageFemmeCours1Lessons() {
        return List.of(
            new LessonSpec("Anatomie de l'appareil reproducteur féminin", Lesson.LessonType.VIDEO, 25, """
                La compréhension de l'anatomie de l'appareil reproducteur féminin est le socle indispensable de la pratique de la sage-femme. Cet appareil comprend des organes internes et externes, dont le fonctionnement coordonné permet la reproduction.

                LES ORGANES GÉNITAUX EXTERNES (VULVE)
                - Le mont du pubis, les grandes lèvres et les petites lèvres : structures de protection
                - Le clitoris : organe érectile sensitif
                - Le vestibule vulvaire : zone où débouchent l'urètre et le vagin
                - Le périnée : ensemble musculo-aponévrotique qui ferme le bassin et soutient les organes pelviens ; sa connaissance est essentielle pour la prévention des déchirures lors de l'accouchement

                LES ORGANES GÉNITAUX INTERNES
                - Le vagin : conduit musculo-membraneux reliant la vulve au col de l'utérus, voie de passage lors de l'accouchement
                - L'utérus : organe musculaire creux, divisé en corps utérin (cavité où se développe la grossesse) et col utérin (qui s'efface et se dilate pendant le travail). La paroi utérine comprend trois couches : périmètre (séreuse), myomètre (muscle, responsable des contractions) et endomètre (muqueuse, qui devient la caduque pendant la grossesse)
                - Les trompes de Fallope (ou trompes utérines) : conduits reliant les ovaires à l'utérus, lieu habituel de la fécondation
                - Les ovaires : glandes sexuelles produisant les ovocytes et les hormones (œstrogènes, progestérone)

                LE BASSIN OSSEUX (PELVIS)
                Le bassin obstétrical est formé par les deux os iliaques, le sacrum et le coccyx. Sa morphologie (forme gynécoïde, androïde, anthropoïde ou platypelloïde) et ses dimensions (détroit supérieur, excavation pelvienne, détroit inférieur) conditionnent le déroulement mécanique de l'accouchement. La sage-femme doit savoir évaluer cliniquement le bassin (pelvimétrie clinique) pour anticiper d'éventuelles difficultés.

                LE CYCLE MENSTRUEL
                Le cycle ovarien (folliculaire, ovulation, lutéal) est synchronisé avec le cycle utérin (phases proliférative, sécrétoire, menstruelle) sous le contrôle de l'axe hypothalamo-hypophyso-ovarien (FSH, LH, œstrogènes, progestérone). Cette compréhension hormonale est indispensable pour appréhender les mécanismes de la fécondation et de la nidation, qui seront abordés dans la leçon suivante sur la physiologie de la grossesse.
                """),
            new LessonSpec("Physiologie de la grossesse et changements maternels", Lesson.LessonType.PDF, 30, """
                La grossesse entraîne d'importantes adaptations physiologiques chez la femme, touchant pratiquement tous les systèmes de l'organisme. La sage-femme doit connaître ces modifications pour distinguer ce qui relève de l'adaptation normale de ce qui constitue un signe d'alerte.

                MODIFICATIONS DE L'APPAREIL GÉNITAL
                - L'utérus passe d'environ 50 g à 1000 g en fin de grossesse, et son volume augmente considérablement sous l'effet de l'hypertrophie et de l'hyperplasie des fibres musculaires (myomètre)
                - Le col utérin se ramollit (signe de Hegar) et devient cyanosé (signe de Chadwick) sous l'effet de la vascularisation accrue
                - Le vagin devient plus souple et plus vascularisé, préparant le passage du fœtus

                MODIFICATIONS CARDIOVASCULAIRES
                - Le volume sanguin circulant augmente de 30 à 50 %, principalement par augmentation du volume plasmatique
                - Le débit cardiaque augmente de 30 à 50 %, par augmentation de la fréquence cardiaque et du volume d'éjection systolique
                - La pression artérielle a tendance à diminuer légèrement au 2e trimestre avant de revenir à la normale en fin de grossesse
                - Une anémie physiologique de dilution peut apparaître (hémodilution)

                MODIFICATIONS RESPIRATOIRES
                - Le volume courant augmente, entraînant une légère hyperventilation et une sensation de dyspnée chez certaines femmes
                - Le diaphragme est progressivement repoussé vers le haut par l'utérus gravide

                MODIFICATIONS DIGESTIVES ET URINAIRES
                - Ralentissement du transit intestinal (sous l'effet de la progestérone), favorisant la constipation
                - Reflux gastro-œsophagien fréquent par relâchement du sphincter œsophagien inférieur
                - Augmentation de la filtration glomérulaire rénale, pollakiurie (envies fréquentes d'uriner)

                MODIFICATIONS ENDOCRINIENNES
                - Le placenta devient une véritable glande endocrine, sécrétant notamment l'hCG (hormone chorionique gonadotrope, à la base des tests de grossesse), les œstrogènes et la progestérone, ainsi que l'hormone lactogène placentaire (hPL)
                - Ces hormones assurent le maintien de la grossesse, préparent les glandes mammaires à la lactation et modulent le métabolisme maternel pour répondre aux besoins du fœtus

                PRISE DE POIDS
                La prise de poids moyenne recommandée pendant la grossesse est de l'ordre de 9 à 12 kg pour une femme de poids normal avant la grossesse, répartie entre le fœtus, le placenta, le liquide amniotique, l'utérus, les seins, le volume sanguin et les réserves maternelles.

                Toutes ces adaptations, normales et nécessaires au bon déroulement de la grossesse, doivent néanmoins être surveillées : une prise de poids excessive, une hypertension ou un œdème important peuvent signaler une complication (pré-éclampsie), qui sera abordée dans le module suivant sur le suivi prénatal.
                """),
            new LessonSpec("Développement embryonnaire et fœtal", Lesson.LessonType.VIDEO, 30, """
                Le développement de l'œuf humain, de la fécondation à la naissance, se déroule en trois grandes périodes : la période pré-embryonnaire, la période embryonnaire et la période fœtale.

                LA FÉCONDATION ET LA NIDATION (semaines 1-2)
                La fécondation a lieu dans le tiers externe de la trompe de Fallope, lorsqu'un spermatozoïde pénètre l'ovocyte. L'œuf fécondé (zygote) se divise rapidement pendant son trajet vers l'utérus (morula, puis blastocyste) et s'implante dans l'endomètre vers le 6e-7e jour après la fécondation : c'est la nidation.

                LA PÉRIODE EMBRYONNAIRE (semaines 3 à 8)
                C'est la période de l'organogenèse : la mise en place de tous les organes principaux.
                - Semaine 3-4 : formation des trois feuillets embryonnaires (ectoderme, mésoderme, endoderme) ; ébauche du système nerveux (tube neural) et du cœur, qui commence à battre vers le 22e jour
                - Semaine 5-6 : développement des bourgeons des membres, des yeux, des oreilles
                - Semaine 7-8 : différenciation des principaux organes internes (foie, reins, poumons en formation)

                Cette période est la plus sensible aux agents tératogènes (médicaments, infections, alcool, tabac) car c'est durant cette phase que se forment les organes.

                LA PÉRIODE FŒTALE (semaine 9 à la naissance)
                - 1er trimestre (jusqu'à 12-14 SA) : poursuite de la maturation des organes, apparition des mouvements actifs (non perçus par la mère), formation des organes génitaux externes
                - 2e trimestre (14-28 SA) : croissance rapide, perception des mouvements actifs par la mère (vers 18-20 SA), développement du système nerveux central, apparition du lanugo (fin duvet)
                - 3e trimestre (28-42 SA) : maturation pulmonaire (production de surfactant, essentielle pour la respiration à la naissance), prise de poids importante, mise en place de la présentation (le plus souvent céphalique vers la fin de la grossesse)

                LE PLACENTA, LE CORDON OMBILICAL ET LE LIQUIDE AMNIOTIQUE
                - Le placenta assure les échanges materno-fœtaux (oxygène, nutriments, déchets) et la fonction endocrine de la grossesse
                - Le cordon ombilical relie le fœtus au placenta : il contient deux artères ombilicales et une veine ombilicale
                - Le liquide amniotique protège le fœtus, lui permet de bouger, et participe au développement pulmonaire (le fœtus "respire" du liquide amniotique)

                REPÈRES POUR LA PRATIQUE
                La sage-femme utilise l'âge gestationnel (calculé en semaines d'aménorrhée, SA, à partir du premier jour des dernières règles) pour situer le développement fœtal et planifier les examens prénataux adaptés à chaque étape, qui seront détaillés dans la prochaine leçon.
                """),
            new LessonSpec("Les examens prénataux essentiels", Lesson.LessonType.PDF, 25, """
                Le suivi prénatal repose sur un calendrier d'examens cliniques, biologiques et échographiques permettant de surveiller le bon déroulement de la grossesse et de dépister précocement les situations à risque.

                EXAMENS CLINIQUES À CHAQUE CONSULTATION
                - Mesure du poids et de la pression artérielle (dépistage de la pré-éclampsie)
                - Mesure de la hauteur utérine (suivi de la croissance fœtale)
                - Recherche des bruits du cœur fœtal (à partir d'environ 10-12 SA au Doppler, 18-20 SA au stéthoscope obstétrical)
                - Recherche d'œdèmes, signes fonctionnels (céphalées, troubles visuels, douleurs abdominales)
                - Recherche de la présentation fœtale (palpation abdominale) en fin de grossesse

                EXAMENS BIOLOGIQUES
                - Groupe sanguin et rhésus (avec recherche d'agglutinines irrégulières si la mère est rhésus négatif)
                - Numération formule sanguine (dépistage de l'anémie)
                - Glycémie (dépistage du diabète gestationnel, notamment entre 24 et 28 SA par hyperglycémie provoquée par voie orale - HGPO)
                - Sérologies : toxoplasmose, rubéole, syphilis, VIH (avec accord de la patiente), hépatite B
                - Recherche de protéinurie et glycosurie à la bandelette urinaire à chaque consultation
                - Dépistage de la drépanocytose et autres pathologies selon le contexte épidémiologique local

                EXAMENS ÉCHOGRAPHIQUES (3 échographies de référence)
                - Échographie du 1er trimestre (11-13 SA + 6 jours) : confirmation de la grossesse, datation précise, dépistage de certaines anomalies (mesure de la clarté nucale), diagnostic de grossesse multiple
                - Échographie du 2e trimestre (20-22 SA) : étude morphologique détaillée du fœtus, contrôle de la croissance, localisation du placenta
                - Échographie du 3e trimestre (30-32 SA) : évaluation de la croissance fœtale, de la quantité de liquide amniotique, de la présentation et de la position du placenta (dépistage du placenta prævia)

                CALENDRIER DES CONSULTATIONS PRÉNATALES (CPN)
                L'Organisation Mondiale de la Santé recommande au moins 8 contacts prénatals au cours de la grossesse, répartis sur les trois trimestres, afin de détecter précocement les complications, de fournir des conseils nutritionnels et de préparer la femme à l'accouchement et à l'allaitement.

                VACCINATIONS ET SUPPLÉMENTATIONS
                - Vaccination antitétanique (VAT) selon le statut vaccinal antérieur
                - Supplémentation systématique en fer et en acide folique
                - Supplémentation en sulfate ferreux et déparasitage selon les protocoles nationaux

                L'ensemble de ces examens permet à la sage-femme de classer la grossesse comme à bas risque ou à risque, et d'orienter si nécessaire vers une consultation spécialisée. Ces principes seront approfondis dans le module suivant consacré au suivi prénatal et à l'accouchement.
                """),
            new LessonSpec("Cas pratique : grille de surveillance de la grossesse (exercice Excel)", Lesson.LessonType.EXCEL_EXERCISE, 20, """
                Cas clinique : Madame FALL, 28 ans, primigeste, consulte pour son suivi de grossesse. Sa DPA (date présumée d'accouchement) est dans 24 semaines. Vous devez compléter sa fiche de surveillance.

                Votre mission :
                1. Remplissez les données de chaque consultation prénatale dans les lignes 4 à 9 :
                   - 16 SA : poids 58 kg, TA 115/70, HU 14 cm, BCF 148 bpm
                   - 20 SA : poids 60 kg, TA 120/75, HU 18 cm, BCF 152 bpm
                   - 24 SA : poids 62,5 kg, TA 118/72, HU 22 cm, BCF 144 bpm
                   - 28 SA : poids 64 kg, TA 130/85 (à surveiller !), HU 26 cm, BCF 156 bpm
                   - 32 SA : poids 66,5 kg, TA 128/82, HU 30 cm, BCF 148 bpm
                   - 36 SA : poids 68 kg, TA 125/78, HU 34 cm, BCF 142 bpm
                2. La cellule C11 calcule automatiquement la prise de poids totale (poids à 36 SA − poids à 16 SA). Est-elle dans la norme (8-14 kg en général) ?
                3. Dans la colonne G, saisissez vos observations cliniques pour chaque consultation (normal, surveillance, alerte).
                4. Identifiez la consultation où la TA diastolique dépasse 80 mmHg et signalez-la en rouge (mettre "ALERTE HTA" dans la colonne G).

                Norme HU attendue : SA − 4 (ex. : à 28 SA, HU ≈ 24 cm). Comparez les valeurs saisies.
                """, """
                {"cells":{
                  "A1":{"raw":"FICHE DE SURVEILLANCE DE GROSSESSE","bold":true},
                  "A2":{"raw":"Patiente : Mme FALL — DPA : dans 24 semaines"},
                  "A3":{"raw":"SA","bold":true},
                  "B3":{"raw":"Date visite","bold":true},
                  "C3":{"raw":"Poids (kg)","bold":true},
                  "D3":{"raw":"TA (mmHg)","bold":true},
                  "E3":{"raw":"HU (cm)","bold":true},
                  "F3":{"raw":"BCF (bpm)","bold":true},
                  "G3":{"raw":"Observations","bold":true},
                  "A4":{"raw":"16"},
                  "A5":{"raw":"20"},
                  "A6":{"raw":"24"},
                  "A7":{"raw":"28"},
                  "A8":{"raw":"32"},
                  "A9":{"raw":"36"},
                  "A11":{"raw":"Prise de poids totale (kg)","bold":true},
                  "C11":{"raw":"=C9-C4","bold":true,"format":"number"}
                }}
                """),
            new LessonSpec("Quiz : Anatomie et physiologie", Lesson.LessonType.QUIZ, 15, """
                Ce quiz porte sur les notions fondamentales du module "Anatomie et Physiologie de la Grossesse" :

                - L'anatomie de l'appareil reproducteur féminin : organes externes (vulve, périnée) et internes (vagin, utérus, trompes, ovaires), ainsi que le bassin obstétrical
                - Les principales adaptations physiologiques maternelles pendant la grossesse (cardiovasculaires, respiratoires, digestives, endocriniennes)
                - Les grandes étapes du développement embryonnaire et fœtal, des trois feuillets embryonnaires à la maturation pulmonaire du troisième trimestre
                - Le calendrier et le contenu des examens prénataux essentiels (cliniques, biologiques, échographiques)

                Avant de répondre, assurez-vous de pouvoir :
                - Nommer et situer les principaux organes de l'appareil reproducteur féminin
                - Expliquer pourquoi le volume sanguin et le débit cardiaque augmentent pendant la grossesse
                - Associer chaque trimestre de la grossesse aux principales étapes du développement fœtal
                - Citer les trois échographies de référence et leur objectif principal

                Conseil : revoyez en particulier la leçon "Développement embryonnaire et fœtal" qui présente une chronologie utile pour situer les autres notions du module.

                Bon courage !
                """)
        );
    }

    private List<LessonSpec> sageFemmeCours2Lessons() {
        return List.of(
            new LessonSpec("Consultations prénatales : protocole et surveillance", Lesson.LessonType.VIDEO, 30, """
                La consultation prénatale (CPN) est le pilier de la surveillance de la grossesse. Elle permet de suivre l'évolution normale de la grossesse, de dépister précocement les anomalies et de préparer la mère à l'accouchement.

                LE MODÈLE DE CONTACT PRÉNATAL OMS (8 CONTACTS)
                Le modèle recommandé par l'OMS prévoit :
                - 1 contact au 1er trimestre (avant 12 SA)
                - 2 contacts au 2e trimestre (vers 20 SA et 26 SA)
                - 5 contacts au 3e trimestre (vers 30, 34, 36, 38 et 40 SA)

                Ce calendrier renforcé permet d'augmenter les chances de détecter précocement les complications (pré-éclampsie, retard de croissance, présentations dystociques) et d'améliorer la communication avec la femme enceinte.

                CONTENU TYPE D'UNE CONSULTATION PRÉNATALE
                1. Interrogatoire : antécédents médicaux, obstétricaux, gynécologiques ; recherche de signes fonctionnels (saignements, contractions, perte de liquide, mouvements actifs fœtaux)
                2. Examen général : poids, taille, IMC, pression artérielle, recherche d'œdèmes et de pâleur (anémie)
                3. Examen obstétrical : mesure de la hauteur utérine, palpation abdominale (présentation, position), recherche des bruits du cœur fœtal
                4. Examens complémentaires selon le terme : bandelette urinaire, bilans biologiques, échographies
                5. Conseils et éducation : nutrition, hygiène, signes de danger devant amener à consulter en urgence, planification de l'accouchement (lieu, accompagnement)
                6. Prescriptions : supplémentation en fer/acide folique, vaccination antitétanique, traitement préventif intermittent du paludisme si applicable

                CLASSIFICATION DU RISQUE OBSTÉTRICAL
                À chaque consultation, la sage-femme évalue si la grossesse reste "à bas risque" (suivi standard) ou présente des facteurs de risque nécessitant une orientation vers un niveau de soins supérieur : antécédents de césarienne, grossesse multiple, hypertension, diabète, anomalies de présentation, antécédents d'accouchement difficile, etc.

                SIGNES DE DANGER À ENSEIGNER À LA FEMME ENCEINTE
                - Saignements vaginaux
                - Maux de tête sévères, troubles visuels
                - Douleurs abdominales intenses
                - Fièvre
                - Diminution ou absence des mouvements fœtaux
                - Perte de liquide amniotique
                - Œdèmes importants du visage et des mains

                La qualité et la régularité des consultations prénatales sont directement corrélées à la réduction de la mortalité maternelle et néonatale. La leçon suivante aborde les signes du travail et les différentes phases de l'accouchement.
                """),
            new LessonSpec("Signes du travail et phases de l'accouchement", Lesson.LessonType.PDF, 30, """
                Reconnaître le début du travail et en suivre l'évolution est une compétence centrale de la pratique de la sage-femme. Le travail obstétrical se définit comme l'ensemble des phénomènes qui conduisent à l'expulsion du fœtus et des annexes hors des voies génitales maternelles.

                SIGNES ANNONÇANT LE TRAVAIL
                - Contractions utérines régulières, progressivement plus rapprochées, plus longues et plus intenses (à différencier des contractions de Braxton-Hicks, irrégulières et indolores)
                - Modifications du col utérin : effacement (raccourcissement) et dilatation
                - Perte du bouchon muqueux (pertes glaireuses parfois teintées de sang)
                - Rupture de la poche des eaux (écoulement de liquide amniotique), spontanée ou artificielle

                LES TROIS PHASES DE L'ACCOUCHEMENT

                1. PREMIER STADE : LA DILATATION
                Cette phase va du début du travail jusqu'à la dilatation complète du col (10 cm). On distingue :
                - La phase de latence : dilatation de 0 à environ 5-6 cm, contractions encore espacées
                - La phase active : dilatation de 5-6 cm à 10 cm, contractions plus rapprochées et intenses, progression plus rapide
                La surveillance repose sur le partogramme : suivi graphique de la dilatation cervicale, de la descente de la présentation, des contractions, du rythme cardiaque fœtal et des constantes maternelles.

                2. DEUXIÈME STADE : L'EXPULSION
                Après dilatation complète, la phase d'expulsion correspond à la descente, la rotation et la sortie du fœtus à travers la filière génitale, jusqu'à la naissance complète. Elle est marquée par l'envie de pousser de la mère, synchronisée avec les contractions.

                3. TROISIÈME STADE : LA DÉLIVRANCE
                Cette phase correspond au décollement et à l'expulsion du placenta et des membranes, généralement dans les 30 minutes suivant la naissance. La surveillance de l'hémorragie du post-partum immédiat est cruciale durant cette phase (la délivrance dirigée, avec administration d'ocytocine, est recommandée pour prévenir l'hémorragie).

                SURVEILLANCE PENDANT LE TRAVAIL
                - Rythme cardiaque fœtal (auscultation régulière ou monitorage continu selon le contexte)
                - Caractéristiques des contractions (fréquence, durée, intensité)
                - Constantes maternelles (pouls, tension artérielle, température)
                - Progression de la dilatation et de la descente de la présentation
                - Couleur du liquide amniotique en cas de rupture des membranes (un liquide teinté de méconium peut être un signe de souffrance fœtale)

                La maîtrise de ces signes et de ces stades permet à la sage-femme d'anticiper le déroulement normal de l'accouchement et d'identifier rapidement toute déviation par rapport à la normale, nécessitant une prise en charge adaptée.
                """),
            new LessonSpec("Techniques d'accouchement eutocique", Lesson.LessonType.VIDEO, 35, """
                On parle d'accouchement eutocique lorsque le travail et l'expulsion se déroulent de façon normale, par voie basse, sans intervention instrumentale ni complication majeure, pour une présentation céphalique du sommet.

                PRÉPARATION DE L'ACCOUCHEMENT
                - Installation de la parturiente en position confortable (de nombreuses positions sont possibles : décubitus dorsal semi-assis, position semi-gynécologique, position accroupie ou latérale selon les pratiques et préférences)
                - Préparation du matériel stérile : champs, gants, instruments de section et de clampage du cordon, matériel d'aspiration et de réanimation néonatale
                - Vérification de la vacuité vésicale (la patiente est encouragée à uriner régulièrement)

                ACCOMPAGNEMENT DE LA PHASE D'EXPULSION
                - Encourager la parturiente à pousser de manière efficace, en synchronisation avec les contractions, en expirant pendant l'effort
                - Surveiller la progression de la présentation à chaque effort expulsif
                - Protéger le périnée : la sage-femme accompagne la sortie de la tête fœtale de manière progressive et contrôlée pour limiter le risque de déchirure périnéale, en pratiquant si besoin une épisiotomie selon les indications et les protocoles en vigueur

                MÉCANIQUE OBSTÉTRICALE DE LA PRÉSENTATION DU SOMMET
                La descente du fœtus suit une séquence de mouvements caractéristiques :
                1. Engagement de la tête fœtale dans le bassin
                2. Descente et rotation intra-pelvienne
                3. Dégagement de la tête par un mouvement de déflexion (extension)
                4. Rotation de restitution de la tête
                5. Dégagement des épaules (antérieure puis postérieure)
                6. Expulsion complète du corps

                ACCUEIL DU NOUVEAU-NÉ
                À la naissance :
                - Le nouveau-né est séché immédiatement et placé en peau à peau avec sa mère (sauf contre-indication)
                - Le score d'Apgar est évalué à 1 et 5 minutes (couleur, fréquence cardiaque, réflexes, tonus musculaire, respiration)
                - Le cordon ombilical est clampé puis sectionné (le clampage tardif, après l'arrêt des pulsations, est aujourd'hui recommandé en l'absence de complication)
                - Mise au sein précoce encouragée dans la première heure de vie

                LA DÉLIVRANCE DIRIGÉE
                Pour prévenir l'hémorragie du post-partum, la délivrance dirigée comprend :
                - L'administration d'ocytocine immédiatement après la naissance
                - La traction contrôlée du cordon associée à une contre-pression utérine
                - Le massage utérin après l'expulsion du placenta pour favoriser la rétraction utérine

                EXAMEN POST-ACCOUCHEMENT
                - Vérification de l'intégrité du placenta et des membranes
                - Inspection et, si nécessaire, suture des déchirures périnéales
                - Surveillance rapprochée de la mère pendant les deux heures suivant l'accouchement (surveillance du globe utérin, des saignements, des constantes)

                La maîtrise rigoureuse de ces techniques, associée à une surveillance attentive, permet de réduire significativement les complications maternelles et néonatales liées à l'accouchement.
                """),
            new LessonSpec("Gestion de la douleur et accompagnement de la parturiente", Lesson.LessonType.PDF, 25, """
                La douleur de l'accouchement est une expérience physiologique intense, dont la gestion adéquate contribue au bien-être de la mère, à la qualité du vécu de la naissance et, dans certains cas, à la fluidité du travail.

                ORIGINE DE LA DOULEUR DU TRAVAIL
                - Au premier stade : douleur principalement liée aux contractions utérines et à la dilatation cervicale (douleur viscérale, souvent ressentie dans le bas du dos et l'abdomen)
                - Au deuxième stade : douleur liée à la distension des tissus périnéaux et vaginaux lors du passage du fœtus (douleur somatique, plus localisée)

                MÉTHODES NON PHARMACOLOGIQUES
                - Techniques de respiration et de relaxation : respiration lente et contrôlée pendant les contractions, techniques de relaxation musculaire
                - Mobilité et changements de position : la mobilisation pendant le travail (marche, ballon de naissance, positions verticales) peut favoriser la descente fœtale et atténuer la perception de la douleur
                - Soutien continu : la présence d'un accompagnant (partenaire, doula, sage-femme) réduit l'anxiété et la perception douloureuse, et est associée à une meilleure satisfaction maternelle
                - Hydrothérapie : bains ou douches chaudes pendant le travail
                - Massage et contre-pression, notamment au niveau lombaire
                - Musicothérapie et techniques de distraction

                MÉTHODES PHARMACOLOGIQUES
                - Analgésie péridurale : technique la plus efficace pour soulager la douleur du travail, nécessitant la présence d'un anesthésiste et une surveillance spécifique
                - Antalgiques systémiques (selon les protocoles locaux) : utilisés lorsque la péridurale n'est pas disponible ou non souhaitée
                - Anesthésie locale du périnée en cas de suture (épisiotomie ou déchirure)

                ACCOMPAGNEMENT GLOBAL DE LA PARTURIENTE
                - Information claire sur le déroulement du travail et les options disponibles pour la gestion de la douleur, idéalement dès les consultations prénatales
                - Respect du choix de la femme et de son projet de naissance, dans la limite des contraintes médicales
                - Communication rassurante et continue pendant le travail : expliquer les gestes, donner des repères sur la progression
                - Attention portée à l'état émotionnel : anxiété, peur, fatigue, qui peuvent influencer la perception de la douleur et le déroulement du travail (cercle douleur-anxiété-tension)

                RÔLE CENTRAL DE LA SAGE-FEMME
                La sage-femme adapte les techniques de gestion de la douleur à chaque situation, en combinant souvent plusieurs approches (par exemple : mobilité + respiration + soutien continu, en complément ou en alternative à une analgésie pharmacologique). Une bonne gestion de la douleur contribue à un accouchement plus serein, à une meilleure coopération de la parturiente lors de la phase d'expulsion, et à un vécu positif de la naissance.
                """),
            new LessonSpec("Cas pratique : fiche de consultation prénatale CPN (exercice Excel)", Lesson.LessonType.EXCEL_EXERCISE, 25, """
                Cas clinique : Madame DIALLO, 24 ans, gestité 2 parité 1, se présente pour sa 1ère consultation prénatale à 12 SA. Vous devez saisir ses données dans la fiche CPN et assurer le suivi jusqu'à 36 SA (4 consultations au total selon le calendrier OMS).

                Votre mission :
                1. Remplissez les données d'identification (A4, A5, A6, A7) : âge 24 ans, G2P1, DPA à calculer à partir de la date des dernières règles (DDR), nombre de CPN prévues = 4.
                2. Complétez les données cliniques pour chaque consultation (lignes 11 à 14) :
                   - CPN1 (12 SA) : TA 110/70 → saisir 110 en B11, 70 en C11
                   - CPN2 (20 SA) : TA 115/72 → B12/C12
                   - CPN3 (28 SA) : TA 125/80 → B13/C13
                   - CPN4 (36 SA) : TA 128/82 → B14/C14
                3. Remplissez les poids pour chaque CPN (lignes 17-18) : 55 kg, 57,5 kg, 60 kg, 63 kg.
                4. La cellule B19 calcule automatiquement la prise de poids totale. Comparez à la norme (8-14 kg).
                5. En colonne G, notez pour chaque CPN : normal / surveillance / alerte selon les valeurs de TA (alerte si TA diastolique > 90 mmHg).

                Rappel : en rouge si TA diastolique ≥ 90 mmHg (prééclampsie à redouter).
                """, """
                {"cells":{
                  "A1":{"raw":"FICHE DE CONSULTATION PRÉNATALE (CPN)","bold":true},
                  "A3":{"raw":"IDENTIFICATION","bold":true},
                  "A4":{"raw":"Prénom/Nom de la patiente :"},
                  "A5":{"raw":"Âge :"},
                  "A6":{"raw":"Gestité / Parité :"},
                  "A7":{"raw":"DPA (date présumée d'accouchement) :"},
                  "A8":{"raw":"Nombre de CPN prévues :"},
                  "A10":{"raw":"TENSION ARTÉRIELLE (mmHg)","bold":true},
                  "B10":{"raw":"TA Systolique","bold":true},
                  "C10":{"raw":"TA Diastolique","bold":true},
                  "G10":{"raw":"Observations","bold":true},
                  "A11":{"raw":"CPN 1 (12 SA)"},
                  "A12":{"raw":"CPN 2 (20 SA)"},
                  "A13":{"raw":"CPN 3 (28 SA)"},
                  "A14":{"raw":"CPN 4 (36 SA)"},
                  "A16":{"raw":"POIDS (kg)","bold":true},
                  "B16":{"raw":"CPN 1","bold":true},
                  "C16":{"raw":"CPN 2","bold":true},
                  "D16":{"raw":"CPN 3","bold":true},
                  "E16":{"raw":"CPN 4","bold":true},
                  "A17":{"raw":"Poids"},
                  "A19":{"raw":"Prise de poids totale :","bold":true},
                  "B19":{"raw":"=E17-B17","bold":true,"format":"number"}
                }}
                """),
            new LessonSpec("Quiz : Suivi prénatal et accouchement", Lesson.LessonType.QUIZ, 15, """
                Ce quiz couvre l'ensemble du module "Suivi Prénatal et Accouchement" :

                - Le calendrier des consultations prénatales recommandé par l'OMS (8 contacts) et le contenu type d'une CPN
                - Les signes annonçant le début du travail et les trois stades de l'accouchement (dilatation, expulsion, délivrance)
                - Les principales étapes de l'accouchement eutocique et l'accueil du nouveau-né (score d'Apgar, peau à peau, clampage du cordon)
                - Les méthodes pharmacologiques et non pharmacologiques de gestion de la douleur, et le rôle de l'accompagnement continu de la parturiente

                Avant de répondre, assurez-vous de pouvoir :
                - Différencier les contractions de Braxton-Hicks des contractions du travail
                - Décrire les trois stades de l'accouchement et leurs caractéristiques principales
                - Citer au moins trois signes de danger devant amener une femme enceinte à consulter en urgence
                - Expliquer le principe de la délivrance dirigée et son intérêt dans la prévention de l'hémorragie du post-partum

                Conseil : la leçon "Signes du travail et phases de l'accouchement" est particulièrement importante pour ce quiz, relisez-la attentivement si besoin.

                Bon courage !
                """)
        );
    }

    private List<LessonSpec> sageFemmeCours3Lessons() {
        return List.of(
            new LessonSpec("Examen clinique du nouveau-né à la naissance", Lesson.LessonType.VIDEO, 25, """
                L'examen clinique du nouveau-né à la naissance permet d'évaluer son adaptation à la vie extra-utérine et de détecter précocement toute anomalie nécessitant une prise en charge immédiate.

                LE SCORE D'APGAR
                Évalué à 1 minute et à 5 minutes de vie (et parfois à 10 minutes si besoin), le score d'Apgar attribue une note de 0 à 2 pour cinq critères :
                - Apparence (couleur de la peau) : bleue/pâle (0), corps rose extrémités bleues (1), entièrement rose (2)
                - Pouls (fréquence cardiaque) : absent (0), < 100/min (1), > 100/min (2)
                - Grimace (réactivité aux stimulations) : absente (0), faible (1), vive avec cri/toux (2)
                - Activité (tonus musculaire) : flasque (0), légère flexion (1), mouvements actifs (2)
                - Respiration : absente (0), faible/irrégulière (1), vigoureuse avec cri (2)

                Score total sur 10 :
                - 7 à 10 : bonne adaptation
                - 4 à 6 : adaptation modérément perturbée, nécessitant une surveillance et parfois des gestes de stimulation
                - 0 à 3 : détresse sévère, nécessitant une réanimation néonatale immédiate

                EXAMEN MORPHOLOGIQUE COMPLET
                - Mensurations : poids de naissance (normal entre 2 500 g et 4 000 g), taille, périmètre crânien
                - Examen de la peau : coloration, présence de marques de naissance, signes d'infection
                - Examen de la tête : fontanelles, sutures crâniennes, recherche de bosse séro-sanguine ou de céphalhématome
                - Examen cardio-pulmonaire : auscultation cardiaque (recherche de souffle), fréquence respiratoire, recherche de signes de détresse respiratoire (geignement, tirage, battement des ailes du nez)
                - Examen abdominal : palpation, vérification de l'aspect du cordon ombilical
                - Examen des organes génitaux externes et recherche de malformations
                - Examen des membres : recherche d'une luxation congénitale de la hanche (manœuvres de Barlow et Ortolani), compte des doigts et orteils
                - Examen neurologique : tonus, réflexes archaïques (réflexe de succion, de grasping, de Moro, des points cardinaux)

                SOINS IMMÉDIATS À LA NAISSANCE
                - Séchage immédiat et maintien de la chaleur (prévention de l'hypothermie)
                - Désobstruction des voies aériennes si nécessaire
                - Contact peau à peau précoce avec la mère
                - Soins du cordon ombilical (section, clampage, surveillance de l'absence de saignement)
                - Administration de vitamine K (prévention de la maladie hémorragique du nouveau-né) et de soins oculaires préventifs selon les protocoles
                - Identification du nouveau-né (bracelet d'identification)

                Cet examen initial conditionne la suite de la prise en charge : un nouveau-né en bonne santé pourra être mis au sein précocement (sujet de la leçon suivante), tandis qu'un nouveau-né présentant des signes d'alerte sera orienté vers une surveillance ou une prise en charge spécialisée.
                """),
            new LessonSpec("Allaitement maternel et nutrition du nourrisson", Lesson.LessonType.PDF, 25, """
                L'allaitement maternel est recommandé par l'OMS comme mode d'alimentation exclusif pendant les six premiers mois de vie, en raison de ses bénéfices nutritionnels, immunitaires et affectifs, tant pour le nourrisson que pour la mère.

                COMPOSITION ET BÉNÉFICES DU LAIT MATERNEL
                - Le colostrum (premiers jours) : riche en anticorps (immunoglobulines, notamment IgA sécrétoires), en protéines et en facteurs de croissance, il joue un rôle protecteur essentiel pour le système immunitaire immature du nouveau-né
                - Le lait mature : équilibre adapté en protéines, lipides (essentiels pour le développement cérébral), glucides (lactose) et micronutriments, dont la composition évolue au fil de la tétée et de la croissance de l'enfant
                - Bénéfices pour l'enfant : réduction du risque d'infections digestives et respiratoires, diminution du risque d'allergies, contribution au développement cognitif
                - Bénéfices pour la mère : favorise l'involution utérine (par libération d'ocytocine), réduit le risque d'hémorragie du post-partum, espacement naturel des naissances (sous conditions), réduction à long terme du risque de certains cancers

                MISE EN PLACE DE L'ALLAITEMENT
                - Mise au sein précoce, idéalement dans la première heure de vie ("heure dorée"), favorisant la montée de lait et le lien mère-enfant
                - Allaitement à la demande, sans restriction d'horaires ni de durée
                - Vérification de la bonne position et de la bonne prise du sein (le nourrisson doit prendre une grande partie de l'aréole, pas seulement le mamelon) pour assurer une tétée efficace et prévenir les crevasses
                - Encouragement de la cohabitation mère-enfant (rooming-in) pour favoriser l'allaitement à la demande

                SIGNES D'UN ALLAITEMENT EFFICACE
                - Tétées fréquentes (8 à 12 fois par 24h chez le nouveau-né)
                - Déglutition audible pendant la tétée
                - Selles et urines régulières
                - Prise de poids satisfaisante après la perte de poids physiologique initiale (récupération du poids de naissance vers J10-J14)

                DIFFICULTÉS COURANTES ET CONDUITE À TENIR
                - Engorgement mammaire : vidange régulière du sein, application de chaleur avant et de froid après la tétée
                - Crevasses du mamelon : correction de la position du nourrisson, application de lait maternel sur le mamelon
                - Insuffisance de lactation perçue : stimulation par tétées fréquentes, soutien psychologique de la mère

                RÔLE DE LA SAGE-FEMME
                La sage-femme accompagne et soutient la mère dans la mise en place de l'allaitement, corrige les positions inadéquates, rassure face aux difficultés courantes, et oriente vers une consultation spécialisée (lactation) en cas de difficultés persistantes. Elle informe également sur la diversification alimentaire à partir de 6 mois, en complément de la poursuite de l'allaitement.
                """),
            new LessonSpec("Surveillance du post-partum et complications", Lesson.LessonType.VIDEO, 30, """
                Le post-partum (ou suites de couches) désigne la période s'étendant de l'accouchement jusqu'au retour de couches (réapparition des règles), généralement 6 à 8 semaines. C'est une période de transformations physiologiques majeures mais aussi de risques de complications, justifiant une surveillance rigoureuse.

                LE POST-PARTUM IMMÉDIAT (2 HEURES SUIVANT L'ACCOUCHEMENT)
                Cette période est critique pour le dépistage de l'hémorragie du post-partum (HPP), première cause de mortalité maternelle dans le monde. La surveillance porte sur :
                - Le globe utérin : l'utérus doit être bien contracté, ferme, en dessous de l'ombilic (un utérus mou ou non rétracté = signe d'alerte)
                - Les saignements : quantité et aspect des pertes vaginales
                - Les constantes vitales : pouls, tension artérielle, conscience
                - La vessie : une vessie pleine peut gêner la rétraction utérine

                INVOLUTION UTÉRINE
                Après l'accouchement, l'utérus subit une involution progressive : son poids passe d'environ 1000 g juste après l'accouchement à environ 60-80 g six semaines plus tard. La hauteur utérine diminue d'environ 1 cm par jour. Les lochies (écoulements vaginaux post-partum) évoluent en couleur (rouges puis brunâtres puis blanchâtres) et en quantité au fil des jours.

                COMPLICATIONS À SURVEILLER

                1. Hémorragie du post-partum (HPP) : pertes sanguines supérieures à 500 ml après un accouchement par voie basse. Les principales causes sont l'atonie utérine (cause la plus fréquente), les déchirures génitales, la rétention placentaire et les troubles de la coagulation. La prise en charge repose sur le massage utérin, l'administration d'utérotoniques, et la recherche de la cause.

                2. Infections puerpérales : fièvre survenant dans les jours suivant l'accouchement, pouvant être due à une endométrite, une infection de plaie périnéale ou de cicatrice de césarienne, une infection urinaire ou une mastite. Une fièvre persistante doit être explorée et traitée rapidement.

                3. Thrombose veineuse profonde et embolie pulmonaire : la grossesse et le post-partum sont des périodes à risque thromboembolique accru ; surveillance des signes (douleur, œdème, rougeur d'un membre inférieur).

                4. Troubles psychiques du post-partum : le "baby blues" (passager, dans les premiers jours) doit être différencié de la dépression du post-partum (plus durable, nécessitant une prise en charge) et de la psychose puerpérale (urgence psychiatrique).

                SURVEILLANCE GLOBALE DE LA MÈRE
                - Constantes vitales régulières
                - Surveillance du périnée (cicatrisation d'une épisiotomie ou déchirure)
                - Surveillance des seins (engorgement, signes de mastite)
                - Surveillance du transit et de la diurèse
                - Soutien à l'allaitement et au lien mère-enfant
                - Dépistage précoce des signes de détresse psychologique

                Une surveillance attentive et systématique du post-partum permet de prévenir, détecter et traiter précocement les complications, contribuant directement à la réduction de la mortalité maternelle.
                """),
            new LessonSpec("Vaccination et suivi pédiatrique précoce", Lesson.LessonType.PDF, 20, """
                Le suivi pédiatrique précoce vise à accompagner la croissance et le développement du nourrisson, à dépister précocement les anomalies, et à assurer une protection vaccinale conforme au calendrier national.

                LE PROGRAMME ÉLARGI DE VACCINATION (PEV)
                Le calendrier vaccinal type recommandé pour les nourrissons (calendrier représentatif de nombreux programmes nationaux en Afrique de l'Ouest) comprend notamment :

                À LA NAISSANCE :
                - BCG (tuberculose) - dose unique
                - Polio oral (VPO) - dose 0
                - Hépatite B - 1ère dose (selon les schémas, parfois intégrée au pentavalent)

                À 6 SEMAINES :
                - Pentavalent (DTC-HepB-Hib) - 1ère dose
                - Polio oral - dose 1
                - Pneumocoque (PCV) - 1ère dose
                - Rotavirus - 1ère dose

                À 10 SEMAINES :
                - Pentavalent - 2e dose
                - Polio oral - dose 2
                - Pneumocoque - 2e dose
                - Rotavirus - 2e dose

                À 14 SEMAINES :
                - Pentavalent - 3e dose
                - Polio oral - dose 3 et VPI (polio injectable)
                - Pneumocoque - 3e dose

                À 9 MOIS :
                - Rougeole-Rubéole (RR) - 1ère dose
                - Fièvre jaune
                - Méningite A (selon contexte)

                CONSULTATIONS DE SUIVI DU NOURRISSON
                À chaque consultation de suivi (généralement aux mêmes échéances que les vaccinations, puis régulièrement jusqu'à 5 ans) :
                - Mesures anthropométriques : poids, taille, périmètre crânien, report sur les courbes de croissance (carnet de santé)
                - Évaluation du développement psychomoteur selon l'âge : tenue de tête, sourire-réponse, tenue assise, marche, premiers mots...
                - Examen clinique général : recherche de signes de malnutrition, d'anémie, d'infections
                - Vérification du statut vaccinal et mise à jour si nécessaire
                - Conseils nutritionnels : poursuite de l'allaitement, introduction de la diversification alimentaire à partir de 6 mois
                - Dépistage de signes d'alerte : retard de croissance, retard de développement, signes de maladie

                ÉDUCATION DES PARENTS
                - Signes devant amener à consulter en urgence : fièvre élevée, refus de téter, convulsions, difficultés respiratoires, diarrhée avec déshydratation
                - Importance de l'hygiène (lavage des mains, hygiène du cordon ombilical jusqu'à sa chute)
                - Prévention du paludisme chez le nourrisson (moustiquaire imprégnée)
                - Importance du respect du calendrier vaccinal pour la protection individuelle et collective (immunité de groupe)

                RÔLE DE LA SAGE-FEMME
                La sage-femme joue un rôle clé dans l'éducation des parents, la promotion de la vaccination, le dépistage précoce des troubles de croissance ou de développement, et l'orientation vers les services pédiatriques en cas d'anomalie. Ce suivi précoce pose les bases d'une croissance et d'un développement harmonieux de l'enfant.
                """),
            new LessonSpec("Cas pratique : score APGAR et surveillance néonatale (exercice Excel)", Lesson.LessonType.EXCEL_EXERCISE, 20, """
                Cas clinique : Nouveau-né de Mme DIALLO, né par accouchement eutocique à 38 SA + 5 jours. Poids de naissance : 3 100 g. Vous devez évaluer le score APGAR et assurer la surveillance pondérale des premiers jours.

                Votre mission — Partie 1 : Score APGAR
                1. Cotez les 5 critères APGAR à 1 minute en saisissant 0, 1 ou 2 dans les cellules B4 à B8, selon les observations suivantes :
                   - FC : 110 bpm (score 2) | Respiration : cri vigoureux (2) | Tonus : actif (2) | Réactivité : éternuement (2) | Coloration : extrémités légèrement bleues (1)
                2. À 5 minutes (C4:C8) : FC 130 (2), Respiration vigoureux (2), Tonus actif (2), Réactivité (2), Coloration rose (2).
                3. À 10 minutes (D4:D8) : tous à 2.
                4. Les cellules B9, C9, D9 totalisent automatiquement chaque score via SOMME. Interprétez : ≥ 7 = normal ; 4-6 = réanimation légère ; < 4 = réanimation urgente.

                Votre mission — Partie 2 : Suivi pondéral
                5. Saisissez les poids journaliers (en grammes) dans les cellules B13 à F13 :
                   J1 : 3 050 g | J2 : 2 990 g | J3 : 2 980 g | J4 : 3 020 g | J5 : 3 080 g
                6. La ligne 14 calcule automatiquement la variation par rapport au poids de naissance (B13 - 3100).
                   Une perte de poids de plus de 10 % du poids de naissance (< 2 790 g) est une alerte. Y a-t-il une alerte dans ce cas ?

                Résultats attendus : APGAR 1 min = 9, 5 min = 10, 10 min = 10. Perte maximale = 120 g (3,9 %) — pas d'alerte.
                """, """
                {"cells":{
                  "A1":{"raw":"SCORE APGAR ET SURVEILLANCE NÉONATALE","bold":true},
                  "A2":{"raw":"Nouveau-né de Mme DIALLO — Naissance à 38 SA+5 — Poids : 3 100 g"},
                  "A3":{"raw":"CRITÈRE APGAR","bold":true},
                  "B3":{"raw":"1 min","bold":true},
                  "C3":{"raw":"5 min","bold":true},
                  "D3":{"raw":"10 min","bold":true},
                  "E3":{"raw":"Barème","bold":true},
                  "A4":{"raw":"Fréquence cardiaque"},
                  "E4":{"raw":"0 : absent | 1 : < 100 | 2 : ≥ 100"},
                  "A5":{"raw":"Respiration"},
                  "E5":{"raw":"0 : absent | 1 : irrégulière | 2 : cri vigoureux"},
                  "A6":{"raw":"Tonus musculaire"},
                  "E6":{"raw":"0 : flasque | 1 : flexion légère | 2 : mouvements actifs"},
                  "A7":{"raw":"Réactivité (stimuli)"},
                  "E7":{"raw":"0 : nulle | 1 : grimace | 2 : toux / éternuement"},
                  "A8":{"raw":"Coloration"},
                  "E8":{"raw":"0 : bleu/blanc | 1 : extrémités bleues | 2 : entièrement rose"},
                  "A9":{"raw":"SCORE TOTAL","bold":true},
                  "B9":{"raw":"=SOMME(B4:B8)","bold":true,"format":"number"},
                  "C9":{"raw":"=SOMME(C4:C8)","bold":true,"format":"number"},
                  "D9":{"raw":"=SOMME(D4:D8)","bold":true,"format":"number"},
                  "A11":{"raw":"SUIVI PONDÉRAL (grammes)","bold":true},
                  "A12":{"raw":"Jour","bold":true},
                  "B12":{"raw":"J1","bold":true},
                  "C12":{"raw":"J2","bold":true},
                  "D12":{"raw":"J3","bold":true},
                  "E12":{"raw":"J4","bold":true},
                  "F12":{"raw":"J5","bold":true},
                  "A13":{"raw":"Poids (g)"},
                  "A14":{"raw":"Variation / naissance","bold":true},
                  "B14":{"raw":"=B13-3100","format":"number"},
                  "C14":{"raw":"=C13-3100","format":"number"},
                  "D14":{"raw":"=D13-3100","format":"number"},
                  "E14":{"raw":"=E13-3100","format":"number"},
                  "F14":{"raw":"=F13-3100","format":"number"}
                }}
                """),
            new LessonSpec("Quiz : Nouveau-né et post-partum", Lesson.LessonType.QUIZ, 15, """
                Ce quiz porte sur l'ensemble du module "Soins du Nouveau-né et Post-partum" :

                - Le score d'Apgar et son interprétation, ainsi que les principaux éléments de l'examen clinique du nouveau-né
                - Les bénéfices de l'allaitement maternel, la composition du lait maternel (colostrum vs lait mature) et les signes d'un allaitement efficace
                - La surveillance du post-partum immédiat (globe utérin, saignements) et les principales complications : hémorragie du post-partum, infections puerpérales, troubles thromboemboliques et psychiques
                - Le calendrier vaccinal du nourrisson (PEV) et le contenu des consultations de suivi pédiatrique précoce

                Avant de répondre, assurez-vous de pouvoir :
                - Calculer et interpréter un score d'Apgar à partir d'une description clinique
                - Citer au moins trois bénéfices de l'allaitement maternel pour la mère et pour l'enfant
                - Expliquer pourquoi la surveillance du globe utérin est essentielle dans les heures suivant l'accouchement
                - Citer les principales vaccinations prévues à la naissance et lors des premières consultations

                Conseil : la leçon "Surveillance du post-partum et complications" aborde l'hémorragie du post-partum, une urgence obstétricale majeure à bien maîtriser.

                Bon courage !
                """)
        );
    }
}
