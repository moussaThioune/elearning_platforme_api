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

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final BookRepository bookRepository;
    private final ExamRepository examRepository;
    private final ExamStudentRepository examStudentRepository;
    private final QcmRepository qcmRepository;
    private final QcmPassageRepository qcmPassageRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // ── Comptes administrateur ────────────────────────────────────────────
        User admin = ensureAccount("admin@elearning.com", "Admin", "ELearning",
            "Admin@2024", Role.ROLE_ADMIN, null, null);
        ensureAccount("moussampthioune@gmail.com", "Moussa", "Thioune",
            "Admin@2024", Role.ROLE_ADMIN, null, null);

        // ── Comptes professeur (partenaires) ─────────────────────────────────
        User teacher = ensureAccount("teacher@elearning.com", "Moussa", "Diallo",
            "Teacher@2024", Role.ROLE_TEACHER, null,
            "Développeur senior passionné par l'enseignement avec 10 ans d'expérience en Java et Spring Boot.");
        ensureAccount("prof.sall@elearning.com", "Aminata", "Sall",
            "Teacher@2024", Role.ROLE_TEACHER, null,
            "Ingénieure en réseaux et télécommunications, 8 ans d'expérience en administration systèmes et cybersécurité.");
        ensureAccount("prof.ndiaye@elearning.com", "Cheikh", "Ndiaye",
            "Teacher@2024", Role.ROLE_TEACHER, null,
            "Expert en bases de données et systèmes d'information, ancien consultant pour plusieurs entreprises sénégalaises.");
        ensureAccount("prof.ba@elearning.com", "Fatou", "Ba",
            "Teacher@2024", Role.ROLE_TEACHER, null,
            "Data scientist et formatrice en Python, spécialisée en machine learning et analyse de données.");
        ensureAccount("prof.kane@elearning.com", "Oumar", "Kane",
            "Teacher@2024", Role.ROLE_TEACHER, null,
            "Développeur fullstack Angular/Spring Boot avec 6 ans d'expérience dans des startups tech africaines.");

        // ── Comptes étudiant (apprenants) ─────────────────────────────────────
        ensureAccount("student@elearning.com", "Ibrahima", "Sow",
            "Student@2024", Role.ROLE_STUDENT, "genie-logiciel", null);
        ensureAccount("etudiant.diallo@elearning.com", "Mariama", "Diallo",
            "Student@2024", Role.ROLE_STUDENT, "genie-logiciel", null);
        ensureAccount("etudiant.fall@elearning.com", "Abdoulaye", "Fall",
            "Student@2024", Role.ROLE_STUDENT, "reseau", null);
        ensureAccount("etudiant.sarr@elearning.com", "Rokhaya", "Sarr",
            "Student@2024", Role.ROLE_STUDENT, "comptabilite", null);
        ensureAccount("etudiant.gueye@elearning.com", "Mamadou", "Gueye",
            "Student@2024", Role.ROLE_STUDENT, "genie-logiciel", null);
        ensureAccount("etudiant.mbaye@elearning.com", "Aissatou", "Mbaye",
            "Student@2024", Role.ROLE_STUDENT, "sante", null);
        ensureAccount("etudiant.toure@elearning.com", "Ousmane", "Touré",
            "Student@2024", Role.ROLE_STUDENT, "reseau", null);
        ensureAccount("etudiant.cisse@elearning.com", "Khadija", "Cissé",
            "Student@2024", Role.ROLE_STUDENT, "comptabilite", null);
        ensureAccount("etudiant.diouf@elearning.com", "Lamine", "Diouf",
            "Student@2024", Role.ROLE_STUDENT, "genie-logiciel", null);
        ensureAccount("etudiant.ndoye@elearning.com", "Binta", "Ndoye",
            "Student@2024", Role.ROLE_STUDENT, "sante", null);

        // ── Demandes en attente de validation (PAYMENT_SUBMITTED) ────────────
        // Étudiants en attente
        ensurePending("pending.koita@elearning.com", "Seydou", "Koïta",
            Role.ROLE_STUDENT, "genie-logiciel", "WAVE", "77 412 33 21", "WAVE-TXN-20240701-8821");
        ensurePending("pending.dieng@elearning.com", "Ndéye", "Dieng",
            Role.ROLE_STUDENT, "comptabilite", "ORANGE_MONEY", "76 534 89 10", "OM-REF-20240702-4412");
        ensurePending("pending.wane@elearning.com", "Babacar", "Wane",
            Role.ROLE_STUDENT, "reseau", "WAVE", "70 218 45 67", "WAVE-TXN-20240703-3309");
        ensurePending("pending.lo@elearning.com", "Coumba", "Lo",
            Role.ROLE_STUDENT, "sante", "ORANGE_MONEY", "78 901 22 34", "OM-REF-20240704-7756");
        ensurePending("pending.traore@elearning.com", "Moustapha", "Traoré",
            Role.ROLE_STUDENT, "genie-logiciel", "WAVE", "77 654 11 98", "WAVE-TXN-20240705-1147");
        // Professeurs en attente
        ensurePending("pending.prof.sy@elearning.com", "Adja", "Sy",
            Role.ROLE_TEACHER, null, "WAVE", "77 300 44 55", "WAVE-TXN-20240706-5523");
        ensurePending("pending.prof.diop@elearning.com", "Ibou", "Diop",
            Role.ROLE_TEACHER, null, "ORANGE_MONEY", "76 412 77 88", "OM-REF-20240707-9934");

        if (courseRepository.count() == 0) {
            createCourse("Introduction à Java", "Apprenez les bases de la programmation orientée objet avec Java", "java", "BEGINNER", teacher);
            createCourse("Python pour la Data Science", "Maîtrisez Python pour l'analyse de données et le Machine Learning", "python", "INTERMEDIATE", teacher);
            createCourse("Angular 17 - Guide complet", "Construisez des applications web modernes avec Angular", "angular", "INTERMEDIATE", teacher);
            createCourse("Spring Boot & REST API", "Développez des APIs REST robustes avec Spring Boot", "springboot", "INTERMEDIATE", teacher);
            createCourse("SQL & Bases de données", "Maîtrisez SQL de zéro à avancé avec des exercices pratiques", "sql", "BEGINNER", teacher);
            createCourse("JavaScript Moderne ES2024", "Du JavaScript classique aux dernières fonctionnalités ES2024", "javascript", "BEGINNER", teacher);
            createCourse("Algorithmes & Structures de données", "Les fondamentaux de l'algorithmique pour tout développeur", "algorithms", "INTERMEDIATE", teacher);
        }

        if (bookRepository.count() == 0) {
            seedLibrary();
        }

        // ── Créer un examen d'exemple POO Java ────────────────────────────────
        createSampleExam(teacher);

        // ── Créer un QCM d'exemple ────────────────────────────────────────────
        createSampleQcm(teacher);

        // ── Créer un QCM sur les exceptions et les String ─────────────────────
        createExceptionsStringsQcm(teacher);

        log.info("Demo accounts ready — password for all: *@2024");
        log.info("  Admin:    admin@elearning.com / moussampthioune@gmail.com");
        log.info("  Teachers: teacher@elearning.com | prof.sall | prof.ndiaye | prof.ba | prof.kane @elearning.com");
        log.info("  Students: student@elearning.com | etudiant.diallo/fall/sarr/gueye/mbaye/toure/cisse/diouf/ndoye @elearning.com");
    }

    private User ensureAccount(String email, String firstName, String lastName,
                               String rawPassword, Role role, String specialization, String bio) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User u = User.builder()
                .firstName(firstName).lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .role(role)
                .specialization(specialization)
                .bio(bio)
                .enabled(true)
                .registrationStatus("APPROVED")
                .build();
            log.info("Creating demo account: {}", email);
            return userRepository.save(u);
        });
    }

    private void ensurePending(String email, String firstName, String lastName,
                               Role role, String specialization,
                               String paymentMethod, String paymentPhone, String paymentReference) {
        userRepository.findByEmail(email).orElseGet(() -> {
            User u = User.builder()
                .firstName(firstName).lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode("Student@2024"))
                .role(role)
                .specialization(specialization)
                .enabled(false)
                .registrationStatus("PAYMENT_SUBMITTED")
                .paymentMethod(paymentMethod)
                .paymentPhone(paymentPhone)
                .paymentReference(paymentReference)
                .paymentSubmittedAt(LocalDateTime.now().minusHours((long)(Math.random() * 48 + 1)))
                .build();
            log.info("Creating pending registration: {}", email);
            return userRepository.save(u);
        });
    }

    private void seedLibrary() {
        List<Book> books = new ArrayList<>();

        books.add(Book.builder()
            .title("Une si longue lettre").author("Mariama Bâ")
            .description("Roman épistolaire majeur de la littérature africaine francophone. " +
                "À travers une longue lettre adressée à son amie Aïssatou, Ramatoulaye, récemment veuve, " +
                "fait le bilan de sa vie de femme au Sénégal. Une réflexion profonde sur la condition féminine, " +
                "la polygamie, la liberté et la modernité dans la société sénégalaise.")
            .category("Littérature").genre("Roman épistolaire")
            .language("Français").year(1979).pages(131)
            .publisher("Les Nouvelles Éditions Africaines").isbn("978-2-7236-0009-0")
            .available(true).build());

        books.add(Book.builder()
            .title("L'aventure ambiguë").author("Cheikh Hamidou Kane")
            .description("Chef-d'œuvre de la littérature africaine francophone. Samba Diallo, " +
                "jeune Peul issu d'une famille noble et religieuse, est envoyé à l'école française, " +
                "puis en France. Ce roman explore le déchirement entre la culture africaine traditionnelle " +
                "et la modernité occidentale, la quête d'identité et la crise spirituelle.")
            .category("Littérature").genre("Roman")
            .language("Français").year(1961).pages(191)
            .publisher("Julliard").isbn("978-2-264-00386-5")
            .available(true).build());

        books.add(Book.builder()
            .title("Les bouts de bois de Dieu").author("Ousmane Sembène")
            .description("Roman historique retraçant la grande grève des cheminots du Dakar-Niger " +
                "de 1947-1948. À travers de nombreux personnages, Sembène décrit la lutte des travailleurs " +
                "africains contre la domination coloniale française, la prise de conscience politique " +
                "et le rôle des femmes dans ce mouvement social.")
            .category("Littérature").genre("Roman historique")
            .language("Français").year(1960).pages(382)
            .publisher("Le Livre Contemporain").isbn("978-2-266-03244-0")
            .available(true).build());

        books.add(Book.builder()
            .title("Sous l'orage").author("Seydou Badian")
            .description("Premier grand roman malien, Sous l'orage aborde le conflit entre tradition " +
                "et modernité à travers l'histoire d'amour de Kany et Sibiri.")
            .category("Littérature").genre("Roman")
            .language("Français").year(1957).pages(157)
            .publisher("Présence Africaine").isbn("978-2-7087-0024-8")
            .available(true).build());

        books.add(Book.builder()
            .title("Le monde s'effondre (Things Fall Apart)").author("Chinua Achebe")
            .description("Le roman le plus célèbre de la littérature africaine, traduit en plus de " +
                "50 langues. L'histoire d'Okonkwo, guerrier igbo dans le Nigeria colonial de la fin du XIXe siècle.")
            .category("Littérature").genre("Roman")
            .language("Français").year(1958).pages(241)
            .publisher("Présence Africaine").isbn("978-2-07-036062-6")
            .available(true).build());

        books.add(Book.builder()
            .title("Cahier d'un retour au pays natal").author("Aimé Césaire")
            .description("Poème fondateur de la littérature antillaise et africaine, " +
                "et manifeste de la Négritude.")
            .category("Littérature").genre("Poésie")
            .language("Français").year(1939).pages(126)
            .publisher("Présence Africaine").isbn("978-2-7087-0628-8")
            .available(true).build());

        books.add(Book.builder()
            .title("Xala").author("Ousmane Sembène")
            .description("Roman satirique d'Ousmane Sembène. Satire mordante de la bourgeoisie africaine post-coloniale.")
            .category("Littérature").genre("Roman satirique")
            .language("Français").year(1973).pages(170)
            .publisher("Présence Africaine").isbn("978-2-7087-0397-3")
            .available(true).build());

        books.add(Book.builder()
            .title("Introduction aux algorithmes")
            .author("Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest")
            .description("La référence mondiale en algorithmique. Couvre les algorithmes de tri, " +
                "structures de données, graphes, programmation dynamique, et bien plus.")
            .category("Informatique").genre("Manuel universitaire")
            .language("Français").year(2010).pages(1312)
            .publisher("Dunod").isbn("978-2-10-054526-1")
            .available(true).build());

        books.add(Book.builder()
            .title("UML 2 - De l'apprentissage à la pratique").author("Laurent Audibert")
            .description("Guide complet pour maîtriser UML 2. Couvre tous les diagrammes UML.")
            .category("Informatique").genre("Manuel universitaire")
            .language("Français").year(2009).pages(356)
            .publisher("Ellipses").isbn("978-2-7298-4106-0")
            .available(true).build());

        books.add(Book.builder()
            .title("Design Patterns — Catalogue des modèles de conception")
            .author("Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides")
            .description("Le livre des 'Gang of Four' — la référence absolue en conception orientée objet.")
            .category("Informatique").genre("Manuel professionnel")
            .language("Français").year(1999).pages(480)
            .publisher("Vuibert").isbn("978-2-7117-8644-1")
            .available(true).build());

        books.add(Book.builder()
            .title("Clean Code — Coder proprement").author("Robert C. Martin (Uncle Bob)")
            .description("Un manuel de bonnes pratiques de développement logiciel.")
            .category("Informatique").genre("Manuel professionnel")
            .language("Français").year(2009).pages(431)
            .publisher("Pearson").isbn("978-0-13-235088-4")
            .available(true).build());

        books.add(Book.builder()
            .title("Génie logiciel — Méthodes et techniques").author("Ian Sommerville")
            .description("La référence en génie logiciel. Couvre le cycle de vie du logiciel, " +
                "les méthodes agiles (Scrum, XP), l'ingénierie des exigences.")
            .category("Informatique").genre("Manuel universitaire")
            .language("Français").year(2016).pages(810)
            .publisher("Pearson").isbn("978-2-7440-7710-3")
            .available(true).build());

        books.add(Book.builder()
            .title("Bases de données — Conception, réalisation et utilisation")
            .author("Ramez Elmasri, Shamkant B. Navathe")
            .description("Manuel de référence sur les systèmes de gestion de bases de données.")
            .category("Informatique").genre("Manuel universitaire")
            .language("Français").year(2017).pages(1008)
            .publisher("Pearson").isbn("978-2-7440-7840-7")
            .available(true).build());

        books.add(Book.builder()
            .title("Histoire générale de l'Afrique — Vol. I")
            .author("UNESCO (sous la dir. de Joseph Ki-Zerbo)")
            .description("Premier volume de la monumentale Histoire générale de l'Afrique publiée par l'UNESCO.")
            .category("Histoire").genre("Histoire")
            .language("Français").year(1980).pages(829)
            .publisher("UNESCO / Présence Africaine").isbn("978-92-3-201707-4")
            .available(true).build());

        books.add(Book.builder()
            .title("Discours sur le colonialisme").author("Aimé Césaire")
            .description("Essai-pamphlet dans lequel Aimé Césaire dénonce le colonialisme comme une forme de barbarie.")
            .category("Histoire").genre("Essai politique")
            .language("Français").year(1950).pages(92)
            .publisher("Présence Africaine").isbn("978-2-7087-0617-2")
            .available(true).build());

        bookRepository.saveAll(books);
        log.info("Bibliothèque initialisée : {} livres ajoutés.", books.size());
    }

    private void createCourse(String title, String description, String category, String level, User teacher) {
        Course course = Course.builder()
            .title(title).description(description)
            .category(category).level(level)
            .teacher(teacher).published(true).build();
        Course saved = courseRepository.save(course);

        List<String> lessonTitles = List.of(
            "Introduction et installation de l'environnement",
            "Variables, types de données et opérateurs",
            "Structures de contrôle : if/else, switch",
            "Boucles : for, while, do-while",
            "Fonctions et méthodes",
            "Collections et tableaux",
            "Programmation orientée objet",
            "Gestion des exceptions",
            "Projet final : Mini application"
        );

        for (int i = 0; i < lessonTitles.size(); i++) {
            Lesson lesson = Lesson.builder()
                .title(lessonTitles.get(i))
                .description("Leçon " + (i + 1) + " du cours " + title)
                .type(i % 3 == 0 ? Lesson.LessonType.VIDEO : i % 3 == 1 ? Lesson.LessonType.PDF : Lesson.LessonType.CODE_EXERCISE)
                .duration(20 + (i * 5))
                .orderIndex(i)
                .course(saved).build();
            saved.getLessons().add(lesson);
        }
        courseRepository.save(saved);
    }

    private void createSampleExam(User teacher) {
        // Ne créer qu'une fois
        if (examRepository.count() > 0) {
            return;
        }

        User student = userRepository.findByEmail("moussampthioune@gmail.com")
            .orElseThrow(() -> new RuntimeException("Étudiant moussampthioune@gmail.com non trouvé"));

        Exam exam = Exam.builder()
            .title("Programmation Orientée Objet en Java")
            .description("Examen de 30 minutes couvrant les principes fondamentaux de la POO : classes, " +
                "héritage, polymorphisme, encapsulation et abstraction. Répondez à chaque question en détail.")
            .professor(teacher)
            .status(ExamStatus.PUBLISHED)
            .createdAt(LocalDateTime.now())
            .build();

        // Questions de l'examen
        List<ExamQuestion> questions = new ArrayList<>();

        questions.add(ExamQuestion.builder()
            .exam(exam)
            .orderIndex(1)
            .questionText("Définissez le concept d'encapsulation en programmation orientée objet et " +
                "expliquez comment elle améliore la maintenabilité du code. Donnez un exemple avec du code Java.")
            .referenceAnswer("L'encapsulation est le regroupement des données (attributs) et des méthodes " +
                "(comportement) au sein d'une classe. Elle consiste à masquer les détails internes de l'objet " +
                "en utilisant des modificateurs d'accès (private, public, protected). Avantages: contrôle de l'accès, " +
                "sécurité des données, facilité de maintenance. Exemple: classe BankAccount avec balance private et " +
                "méthodes public pour débiter/créditer.")
            .maxScore(10)
            .build());

        questions.add(ExamQuestion.builder()
            .exam(exam)
            .orderIndex(2)
            .questionText("Expliquez la différence entre l'héritage et le polymorphisme. " +
                "Comment se manifeste le polymorphisme en Java?")
            .referenceAnswer("Héritage: mécanisme permettant à une classe (subclass) d'hériter des attributs " +
                "et méthodes d'une autre classe (superclass). Polymorphisme: capacité d'un objet à prendre plusieurs formes " +
                "ou à être traité de plusieurs façons. Se manifeste par: 1) Polymorphisme de compilation (overloading) - " +
                "plusieurs méthodes avec même nom mais paramètres différents. 2) Polymorphisme d'exécution (overriding) - " +
                "une méthode redéfinie dans une classe fille. Exemple: List peut référencer ArrayList ou LinkedList.")
            .maxScore(10)
            .build());

        questions.add(ExamQuestion.builder()
            .exam(exam)
            .orderIndex(3)
            .questionText("Écrivez une classe Java 'Employe' avec les attributs suivants: " +
                "id, nom, prenom, salaire, dateEmbauche. Incluez constructeur, getters/setters, " +
                "et une méthode calculerAnciennete() retournant le nombre d'années d'expérience.")
            .referenceAnswer("public class Employe {\n" +
                "  private int id;\n" +
                "  private String nom, prenom;\n" +
                "  private double salaire;\n" +
                "  private LocalDate dateEmbauche;\n" +
                "  \n" +
                "  public Employe(int id, String nom, String prenom, double salaire, LocalDate dateEmbauche) {\n" +
                "    this.id = id;\n" +
                "    this.nom = nom;\n" +
                "    this.prenom = prenom;\n" +
                "    this.salaire = salaire;\n" +
                "    this.dateEmbauche = dateEmbauche;\n" +
                "  }\n" +
                "  \n" +
                "  public int calculerAnciennete() {\n" +
                "    return (int) ChronoUnit.YEARS.between(dateEmbauche, LocalDate.now());\n" +
                "  }\n" +
                "  // getters/setters...\n" +
                "}")
            .maxScore(15)
            .build());

        questions.add(ExamQuestion.builder()
            .exam(exam)
            .orderIndex(4)
            .questionText("Qu'est-ce qu'une interface en Java? Quelle est la différence " +
                "avec une classe abstraite? Donnez un exemple d'utilisation.")
            .referenceAnswer("Interface: contrat définissant les méthodes que les classes doivent implémenter. " +
                "Différence avec classe abstraite: interface ne peut avoir que des méthodes abstraites (avant Java 8), " +
                "pas d'attributs d'instance, pas de constructeur. Classe abstraite: peut avoir des méthodes concrètes, " +
                "des attributs, des constructeurs. Utilisation: Serializable, Comparable, Runnable. Une classe " +
                "peut implémenter plusieurs interfaces mais n'héritera que d'une classe.")
            .maxScore(10)
            .build());

        questions.add(ExamQuestion.builder()
            .exam(exam)
            .orderIndex(5)
            .questionText("Créez une hiérarchie de classes pour un système de gestion de véhicules. " +
                "Définissez une classe mère 'Vehicule' et au moins 2 classes filles ('Voiture', 'Moto'). " +
                "Incluez une méthode polymorphe pour calculer la taxe.")
            .referenceAnswer("public abstract class Vehicule {\n" +
                "  protected String marque, modele;\n" +
                "  protected int annee;\n" +
                "  \n" +
                "  public abstract double calculerTaxe();\n" +
                "}\n" +
                "public class Voiture extends Vehicule {\n" +
                "  private int nbPortes;\n" +
                "  @Override\n" +
                "  public double calculerTaxe() { return nbPortes > 5 ? 150 : 100; }\n" +
                "}\n" +
                "public class Moto extends Vehicule {\n" +
                "  private int cylindree;\n" +
                "  @Override\n" +
                "  public double calculerTaxe() { return cylindree > 500 ? 50 : 25; }\n" +
                "}")
            .maxScore(20)
            .build());

        exam.setQuestions(questions);
        Exam savedExam = examRepository.save(exam);

        // Ajouter l'étudiant moussampthioune@gmail.com à l'examen
        ExamStudent examStudent = ExamStudent.builder()
            .exam(savedExam)
            .studentName(student.getFirstName() + " " + student.getLastName())
            .studentEmail(student.getEmail())
            .status(StudentExamStatus.INVITED)
            .accessToken(generateAccessToken())
            .invitedAt(LocalDateTime.now())
            .build();

        examStudentRepository.save(examStudent);

        log.info("Examen d'exemple créé: '{}' avec {} questions. Étudiant: {}", 
            savedExam.getTitle(), questions.size(), student.getEmail());
    }

    private String generateAccessToken() {
        return java.util.UUID.randomUUID().toString();
    }

    // Ajoute l'étudiant au QCM s'il n'y est pas déjà (auto-réparation en cas d'échec partiel précédent)
    private void ensureStudentAssigned(Qcm qcm, User student) {
        boolean alreadyAssigned = qcm.getAssignedStudents().stream()
            .anyMatch(s -> s.getStudentEmail().equalsIgnoreCase(student.getEmail()));
        if (alreadyAssigned) return;

        qcm.getAssignedStudents().add(QcmStudent.builder()
            .qcm(qcm)
            .studentName(student.getFirstName() + " " + student.getLastName())
            .studentEmail(student.getEmail())
            .build());
        qcmRepository.save(qcm);
    }

    private void createSampleQcm(User teacher) {
        User student = userRepository.findByEmail("moussampthioune@gmail.com")
            .orElseThrow(() -> new RuntimeException("Étudiant moussampthioune@gmail.com non trouvé"));

        // Déjà créé (éventuellement lors d'un précédent démarrage) → s'assurer juste que l'étudiant est assigné
        java.util.Optional<Qcm> existing = qcmRepository.findByTitle("QCM - Concepts Fondamentaux Java");
        if (existing.isPresent()) {
            ensureStudentAssigned(existing.get(), student);
            return;
        }

        Qcm qcm = Qcm.builder()
            .title("QCM - Concepts Fondamentaux Java")
            .description("Quiz à choix multiples sur les concepts de base de Java et POO. " +
                "5 questions avec 4 réponses possibles. Temps limité.")
            .professor(teacher)
            .status("PUBLISHED")
            .createdAt(LocalDateTime.now())
            .build();

        // Questions du QCM
        List<QcmQuestion> questions = new ArrayList<>();

        // Question 1
        QcmQuestion q1 = QcmQuestion.builder()
            .qcm(qcm)
            .orderIndex(1)
            .questionText("Qu'est-ce qu'un package en Java?")
            .points(2)
            .build();
        List<QcmChoice> choices1 = new ArrayList<>();
        choices1.add(QcmChoice.builder().question(q1).orderIndex(1).choiceText("Un ensemble de classes organisées en répertoires").isCorrect(true).build());
        choices1.add(QcmChoice.builder().question(q1).orderIndex(2).choiceText("Un fichier exécutable Java").isCorrect(false).build());
        choices1.add(QcmChoice.builder().question(q1).orderIndex(3).choiceText("Un fichier de configuration").isCorrect(false).build());
        choices1.add(QcmChoice.builder().question(q1).orderIndex(4).choiceText("Un type de variable").isCorrect(false).build());
        q1.setChoices(choices1);
        questions.add(q1);

        // Question 2
        QcmQuestion q2 = QcmQuestion.builder()
            .qcm(qcm)
            .orderIndex(2)
            .questionText("Quel mot-clé Java permet d'éviter qu'une classe soit héritable?")
            .points(2)
            .build();
        List<QcmChoice> choices2 = new ArrayList<>();
        choices2.add(QcmChoice.builder().question(q2).orderIndex(1).choiceText("protected").isCorrect(false).build());
        choices2.add(QcmChoice.builder().question(q2).orderIndex(2).choiceText("final").isCorrect(true).build());
        choices2.add(QcmChoice.builder().question(q2).orderIndex(3).choiceText("private").isCorrect(false).build());
        choices2.add(QcmChoice.builder().question(q2).orderIndex(4).choiceText("abstract").isCorrect(false).build());
        q2.setChoices(choices2);
        questions.add(q2);

        // Question 3
        QcmQuestion q3 = QcmQuestion.builder()
            .qcm(qcm)
            .orderIndex(3)
            .questionText("Quelle est la portée d'une variable déclarée avec le mot-clé private?")
            .points(2)
            .build();
        List<QcmChoice> choices3 = new ArrayList<>();
        choices3.add(QcmChoice.builder().question(q3).orderIndex(1).choiceText("Accessible depuis n'importe où").isCorrect(false).build());
        choices3.add(QcmChoice.builder().question(q3).orderIndex(2).choiceText("Accessible uniquement dans la classe").isCorrect(true).build());
        choices3.add(QcmChoice.builder().question(q3).orderIndex(3).choiceText("Accessible dans le package").isCorrect(false).build());
        choices3.add(QcmChoice.builder().question(q3).orderIndex(4).choiceText("Accessible dans la classe et ses sous-classes").isCorrect(false).build());
        q3.setChoices(choices3);
        questions.add(q3);

        // Question 4
        QcmQuestion q4 = QcmQuestion.builder()
            .qcm(qcm)
            .orderIndex(4)
            .questionText("Quel mot-clé Java est utilisé pour implémenter une interface?")
            .points(2)
            .build();
        List<QcmChoice> choices4 = new ArrayList<>();
        choices4.add(QcmChoice.builder().question(q4).orderIndex(1).choiceText("extends").isCorrect(false).build());
        choices4.add(QcmChoice.builder().question(q4).orderIndex(2).choiceText("implements").isCorrect(true).build());
        choices4.add(QcmChoice.builder().question(q4).orderIndex(3).choiceText("inherits").isCorrect(false).build());
        choices4.add(QcmChoice.builder().question(q4).orderIndex(4).choiceText("uses").isCorrect(false).build());
        q4.setChoices(choices4);
        questions.add(q4);

        // Question 5
        QcmQuestion q5 = QcmQuestion.builder()
            .qcm(qcm)
            .orderIndex(5)
            .questionText("Quel est le rôle du mot-clé 'static' en Java?")
            .points(2)
            .build();
        List<QcmChoice> choices5 = new ArrayList<>();
        choices5.add(QcmChoice.builder().question(q5).orderIndex(1).choiceText("Rendre une variable ou méthode accessible sans créer d'instance de la classe").isCorrect(true).build());
        choices5.add(QcmChoice.builder().question(q5).orderIndex(2).choiceText("Rendre une classe immuable").isCorrect(false).build());
        choices5.add(QcmChoice.builder().question(q5).orderIndex(3).choiceText("Empêcher l'héritage").isCorrect(false).build());
        choices5.add(QcmChoice.builder().question(q5).orderIndex(4).choiceText("Définir une interface").isCorrect(false).build());
        q5.setChoices(choices5);
        questions.add(q5);

        qcm.setQuestions(questions);
        Qcm savedQcm = qcmRepository.save(qcm);
        ensureStudentAssigned(savedQcm, student);

        log.info("QCM d'exemple créé: '{}' avec {} questions. Étudiant: {}",
            savedQcm.getTitle(), questions.size(), student.getEmail());
    }

    private void createExceptionsStringsQcm(User teacher) {
        final String TITLE = "QCM - Exceptions et Chaînes de caractères (String) en Java";

        User student = userRepository.findByEmail("moussampthioune@gmail.com")
            .orElseThrow(() -> new RuntimeException("Étudiant moussampthioune@gmail.com non trouvé"));

        // Déjà créé (éventuellement lors d'un précédent démarrage) → s'assurer juste que l'étudiant est assigné
        java.util.Optional<Qcm> existing = qcmRepository.findByTitle(TITLE);
        if (existing.isPresent()) {
            ensureStudentAssigned(existing.get(), student);
            return;
        }

        Qcm qcm = Qcm.builder()
            .title(TITLE)
            .description("Quiz à choix multiples sur la gestion des exceptions (try/catch/finally, " +
                "hiérarchie Throwable) et la classe String en Java (immutabilité, comparaison, StringBuilder). " +
                "8 questions avec 4 réponses possibles.")
            .professor(teacher)
            .status("PUBLISHED")
            .createdAt(LocalDateTime.now())
            .build();

        List<QcmQuestion> questions = new ArrayList<>();

        // Question 1
        QcmQuestion eq1 = QcmQuestion.builder()
            .qcm(qcm).orderIndex(1)
            .questionText("Quelle est la classe mère de toutes les exceptions et erreurs en Java ?")
            .points(2).build();
        List<QcmChoice> echoices1 = new ArrayList<>();
        echoices1.add(QcmChoice.builder().question(eq1).orderIndex(1).choiceText("Exception").isCorrect(false).build());
        echoices1.add(QcmChoice.builder().question(eq1).orderIndex(2).choiceText("Throwable").isCorrect(true).build());
        echoices1.add(QcmChoice.builder().question(eq1).orderIndex(3).choiceText("RuntimeException").isCorrect(false).build());
        echoices1.add(QcmChoice.builder().question(eq1).orderIndex(4).choiceText("Object").isCorrect(false).build());
        eq1.setChoices(echoices1);
        questions.add(eq1);

        // Question 2
        QcmQuestion eq2 = QcmQuestion.builder()
            .qcm(qcm).orderIndex(2)
            .questionText("Quel mot-clé permet de lancer manuellement une exception en Java ?")
            .points(2).build();
        List<QcmChoice> echoices2 = new ArrayList<>();
        echoices2.add(QcmChoice.builder().question(eq2).orderIndex(1).choiceText("throws").isCorrect(false).build());
        echoices2.add(QcmChoice.builder().question(eq2).orderIndex(2).choiceText("throw").isCorrect(true).build());
        echoices2.add(QcmChoice.builder().question(eq2).orderIndex(3).choiceText("catch").isCorrect(false).build());
        echoices2.add(QcmChoice.builder().question(eq2).orderIndex(4).choiceText("raise").isCorrect(false).build());
        eq2.setChoices(echoices2);
        questions.add(eq2);

        // Question 3
        QcmQuestion eq3 = QcmQuestion.builder()
            .qcm(qcm).orderIndex(3)
            .questionText("Quel bloc s'exécute toujours, qu'une exception soit levée ou non ?")
            .points(2).build();
        List<QcmChoice> echoices3 = new ArrayList<>();
        echoices3.add(QcmChoice.builder().question(eq3).orderIndex(1).choiceText("catch").isCorrect(false).build());
        echoices3.add(QcmChoice.builder().question(eq3).orderIndex(2).choiceText("try").isCorrect(false).build());
        echoices3.add(QcmChoice.builder().question(eq3).orderIndex(3).choiceText("finally").isCorrect(true).build());
        echoices3.add(QcmChoice.builder().question(eq3).orderIndex(4).choiceText("finalize").isCorrect(false).build());
        eq3.setChoices(echoices3);
        questions.add(eq3);

        // Question 4
        QcmQuestion eq4 = QcmQuestion.builder()
            .qcm(qcm).orderIndex(4)
            .questionText("Qu'est-ce qui différencie une exception \"checked\" d'une exception \"unchecked\" en Java ?")
            .points(2).build();
        List<QcmChoice> echoices4 = new ArrayList<>();
        echoices4.add(QcmChoice.builder().question(eq4).orderIndex(1).choiceText("Aucune différence, ce sont des synonymes").isCorrect(false).build());
        echoices4.add(QcmChoice.builder().question(eq4).orderIndex(2).choiceText("La checked doit être déclarée (throws) ou capturée à la compilation, pas l'unchecked").isCorrect(true).build());
        echoices4.add(QcmChoice.builder().question(eq4).orderIndex(3).choiceText("L'unchecked ne peut jamais être capturée").isCorrect(false).build());
        echoices4.add(QcmChoice.builder().question(eq4).orderIndex(4).choiceText("La checked n'existe que pour les erreurs système").isCorrect(false).build());
        eq4.setChoices(echoices4);
        questions.add(eq4);

        // Question 5
        QcmQuestion sq1 = QcmQuestion.builder()
            .qcm(qcm).orderIndex(5)
            .questionText("Que renvoie l'expression \"Bonjour\".equals(\"bonjour\") en Java ?")
            .points(2).build();
        List<QcmChoice> schoices1 = new ArrayList<>();
        schoices1.add(QcmChoice.builder().question(sq1).orderIndex(1).choiceText("true").isCorrect(false).build());
        schoices1.add(QcmChoice.builder().question(sq1).orderIndex(2).choiceText("false").isCorrect(true).build());
        schoices1.add(QcmChoice.builder().question(sq1).orderIndex(3).choiceText("Une erreur de compilation").isCorrect(false).build());
        schoices1.add(QcmChoice.builder().question(sq1).orderIndex(4).choiceText("null").isCorrect(false).build());
        sq1.setChoices(schoices1);
        questions.add(sq1);

        // Question 6
        QcmQuestion sq2 = QcmQuestion.builder()
            .qcm(qcm).orderIndex(6)
            .questionText("Les objets de type String sont-ils mutables en Java ?")
            .points(2).build();
        List<QcmChoice> schoices2 = new ArrayList<>();
        schoices2.add(QcmChoice.builder().question(sq2).orderIndex(1).choiceText("Oui, on peut modifier leur contenu directement").isCorrect(false).build());
        schoices2.add(QcmChoice.builder().question(sq2).orderIndex(2).choiceText("Non, ils sont immuables : toute modification crée un nouvel objet").isCorrect(true).build());
        schoices2.add(QcmChoice.builder().question(sq2).orderIndex(3).choiceText("Seulement si déclarés avec 'final'").isCorrect(false).build());
        schoices2.add(QcmChoice.builder().question(sq2).orderIndex(4).choiceText("Seulement en dehors du String pool").isCorrect(false).build());
        sq2.setChoices(schoices2);
        questions.add(sq2);

        // Question 7
        QcmQuestion sq3 = QcmQuestion.builder()
            .qcm(qcm).orderIndex(7)
            .questionText("Quelle classe utiliser pour concaténer efficacement de nombreuses chaînes dans une boucle ?")
            .points(2).build();
        List<QcmChoice> schoices3 = new ArrayList<>();
        schoices3.add(QcmChoice.builder().question(sq3).orderIndex(1).choiceText("String").isCorrect(false).build());
        schoices3.add(QcmChoice.builder().question(sq3).orderIndex(2).choiceText("StringBuilder").isCorrect(true).build());
        schoices3.add(QcmChoice.builder().question(sq3).orderIndex(3).choiceText("StringConstant").isCorrect(false).build());
        schoices3.add(QcmChoice.builder().question(sq3).orderIndex(4).choiceText("CharSequenceBuilder").isCorrect(false).build());
        sq3.setChoices(schoices3);
        questions.add(sq3);

        // Question 8
        QcmQuestion sq4 = QcmQuestion.builder()
            .qcm(qcm).orderIndex(8)
            .questionText("Que retourne \"Hello\".charAt(1) ?")
            .points(2).build();
        List<QcmChoice> schoices4 = new ArrayList<>();
        schoices4.add(QcmChoice.builder().question(sq4).orderIndex(1).choiceText("'H'").isCorrect(false).build());
        schoices4.add(QcmChoice.builder().question(sq4).orderIndex(2).choiceText("'e'").isCorrect(true).build());
        schoices4.add(QcmChoice.builder().question(sq4).orderIndex(3).choiceText("'l'").isCorrect(false).build());
        schoices4.add(QcmChoice.builder().question(sq4).orderIndex(4).choiceText("Une erreur (index invalide)").isCorrect(false).build());
        sq4.setChoices(schoices4);
        questions.add(sq4);

        qcm.setQuestions(questions);
        Qcm savedQcm = qcmRepository.save(qcm);
        ensureStudentAssigned(savedQcm, student);

        log.info("QCM 'Exceptions et String' créé: '{}' avec {} questions. Étudiant: {}",
            savedQcm.getTitle(), questions.size(), student.getEmail());
    }
}
