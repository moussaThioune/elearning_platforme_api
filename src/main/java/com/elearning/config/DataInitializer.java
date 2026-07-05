package com.elearning.config;

import com.elearning.entity.*;
import com.elearning.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) return;
        log.info("Initializing demo data...");

        // Admin
        User admin = User.builder()
            .firstName("Admin").lastName("ELearning")
            .email("admin@elearning.com")
            .password(passwordEncoder.encode("Admin@2024"))
            .role(Role.ROLE_ADMIN).enabled(true).build();
        userRepository.save(admin);

        // Teacher
        User teacher = User.builder()
            .firstName("Moussa").lastName("Diallo")
            .email("teacher@elearning.com")
            .password(passwordEncoder.encode("Teacher@2024"))
            .role(Role.ROLE_TEACHER).enabled(true)
            .bio("Développeur senior passionné par l'enseignement avec 10 ans d'expérience").build();
        userRepository.save(teacher);

        // Student
        User student = User.builder()
            .firstName("Ibrahima").lastName("Sow")
            .email("student@elearning.com")
            .password(passwordEncoder.encode("Student@2024"))
            .role(Role.ROLE_STUDENT).enabled(true).build();
        userRepository.save(student);

        User moussa = User.builder()
                .firstName("Moussa").lastName("Thioune")
                .email("moussampthioune@gmail.com")
                .password(passwordEncoder.encode("Student@2024"))
                .role(Role.ROLE_STUDENT).enabled(true).build();
        userRepository.save(moussa);

        // Courses
        createCourse("Introduction à Java", "Apprenez les bases de la programmation orientée objet avec Java", "java", "BEGINNER", teacher);
        createCourse("Python pour la Data Science", "Maîtrisez Python pour l'analyse de données et le Machine Learning", "python", "INTERMEDIATE", teacher);
        createCourse("Angular 17 - Guide complet", "Construisez des applications web modernes avec Angular", "angular", "INTERMEDIATE", teacher);
        createCourse("Spring Boot & REST API", "Développez des APIs REST robustes avec Spring Boot", "springboot", "INTERMEDIATE", teacher);
        createCourse("SQL & Bases de données", "Maîtrisez SQL de zéro à avancé avec des exercices pratiques", "sql", "BEGINNER", teacher);
        createCourse("JavaScript Moderne ES2024", "Du JavaScript classique aux dernières fonctionnalités ES2024", "javascript", "BEGINNER", teacher);
        createCourse("Algorithmes & Structures de données", "Les fondamentaux de l'algorithmique pour tout développeur", "algorithms", "INTERMEDIATE", teacher);

        // Bibliothèque
        seedLibrary();

        log.info("Demo data initialized. Accounts: admin@elearning.com / teacher@elearning.com / student@elearning.com (password: *@2024)");
    }

    private void seedLibrary() {
        if (bookRepository.count() > 0) return;

        List<Book> books = new ArrayList<>();

        // ── Littérature africaine ──────────────────────────────────────────────
        books.add(Book.builder()
            .title("Une si longue lettre")
            .author("Mariama Bâ")
            .description("Roman épistolaire majeur de la littérature africaine francophone. " +
                "À travers une longue lettre adressée à son amie Aïssatou, Ramatoulaye, récemment veuve, " +
                "fait le bilan de sa vie de femme au Sénégal. Une réflexion profonde sur la condition féminine, " +
                "la polygamie, la liberté et la modernité dans la société sénégalaise.")
            .category("Littérature").genre("Roman épistolaire")
            .language("Français").year(1979).pages(131)
            .publisher("Les Nouvelles Éditions Africaines")
            .isbn("978-2-7236-0009-0")
            .available(true).build());

        books.add(Book.builder()
            .title("L'aventure ambiguë")
            .author("Cheikh Hamidou Kane")
            .description("Chef-d'œuvre de la littérature africaine francophone. Samba Diallo, " +
                "jeune Peul issu d'une famille noble et religieuse, est envoyé à l'école française, " +
                "puis en France. Ce roman explore le déchirement entre la culture africaine traditionnelle " +
                "et la modernité occidentale, la quête d'identité et la crise spirituelle.")
            .category("Littérature").genre("Roman")
            .language("Français").year(1961).pages(191)
            .publisher("Julliard")
            .isbn("978-2-264-00386-5")
            .available(true).build());

        books.add(Book.builder()
            .title("Les bouts de bois de Dieu")
            .author("Ousmane Sembène")
            .description("Roman historique retraçant la grande grève des cheminots du Dakar-Niger " +
                "de 1947-1948. À travers de nombreux personnages, Sembène décrit la lutte des travailleurs " +
                "africains contre la domination coloniale française, la prise de conscience politique " +
                "et le rôle des femmes dans ce mouvement social.")
            .category("Littérature").genre("Roman historique")
            .language("Français").year(1960).pages(382)
            .publisher("Le Livre Contemporain")
            .isbn("978-2-266-03244-0")
            .available(true).build());

        books.add(Book.builder()
            .title("Sous l'orage")
            .author("Seydou Badian")
            .description("Premier grand roman malien, Sous l'orage aborde le conflit entre tradition " +
                "et modernité à travers l'histoire d'amour de Kany et Sibiri. Le père de Kany veut la " +
                "marier de force tandis qu'elle aspire à une vie moderne. Un classique incontournable " +
                "de la littérature d'Afrique de l'Ouest.")
            .category("Littérature").genre("Roman")
            .language("Français").year(1957).pages(157)
            .publisher("Présence Africaine")
            .isbn("978-2-7087-0024-8")
            .available(true).build());

        books.add(Book.builder()
            .title("Le monde s'effondre (Things Fall Apart)")
            .author("Chinua Achebe")
            .description("Le roman le plus célèbre de la littérature africaine, traduit en plus de " +
                "50 langues. L'histoire d'Okonkwo, guerrier igbo dans le Nigeria colonial de la fin du XIXe siècle, " +
                "et de la destruction de son monde par l'arrivée des colons britanniques. Un récit puissant " +
                "sur l'identité, la résistance et la colonisation.")
            .category("Littérature").genre("Roman")
            .language("Français").year(1958).pages(241)
            .publisher("Présence Africaine")
            .isbn("978-2-07-036062-6")
            .available(true).build());

        books.add(Book.builder()
            .title("Ville cruelle")
            .author("Eza Boto (Mongo Beti)")
            .description("Premier roman de Mongo Beti, publié sous le pseudonyme Eza Boto. " +
                "L'histoire de Banda, jeune Camerounais qui affronte les réalités brutales de la " +
                "société coloniale lors d'un voyage en ville pour vendre sa cacao. " +
                "Un roman d'initiation marquant la naissance d'une voix critique africaine.")
            .category("Littérature").genre("Roman")
            .language("Français").year(1954).pages(223)
            .publisher("Présence Africaine")
            .isbn("978-2-7087-0001-9")
            .available(true).build());

        books.add(Book.builder()
            .title("Cahier d'un retour au pays natal")
            .author("Aimé Césaire")
            .description("Poème fondateur de la littérature antillaise et africaine, " +
                "et manifeste de la Négritude. Aimé Césaire retrace le voyage d'un homme " +
                "vers sa terre natale martiniquaise, entre révolte, douleur et affirmation " +
                "de l'identité noire. Un texte poétique d'une force littéraire exceptionnelle.")
            .category("Littérature").genre("Poésie")
            .language("Français").year(1939).pages(126)
            .publisher("Présence Africaine")
            .isbn("978-2-7087-0628-8")
            .available(true).build());

        books.add(Book.builder()
            .title("Xala")
            .author("Ousmane Sembène")
            .description("Roman satirique d'Ousmane Sembène, adapté au cinéma par l'auteur lui-même. " +
                "El Hadji Abdou Kader Bèye, homme d'affaires sénégalais enrichi, est frappé du xala " +
                "(impuissance sexuelle) le soir de son troisième mariage. Une satire mordante de " +
                "la bourgeoisie africaine post-coloniale.")
            .category("Littérature").genre("Roman satirique")
            .language("Français").year(1973).pages(170)
            .publisher("Présence Africaine")
            .isbn("978-2-7087-0397-3")
            .available(true).build());

        // ── Informatique / Génie logiciel ─────────────────────────────────────
        books.add(Book.builder()
            .title("Introduction aux algorithmes")
            .author("Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest")
            .description("La référence mondiale en algorithmique. Couvre les algorithmes de tri, " +
                "structures de données, graphes, programmation dynamique, et bien plus. " +
                "Indispensable pour tout étudiant en informatique et génie logiciel. " +
                "Utilisé dans les meilleures universités du monde.")
            .category("Informatique").genre("Manuel universitaire")
            .language("Français").year(2010).pages(1312)
            .publisher("Dunod")
            .isbn("978-2-10-054526-1")
            .available(true).build());

        books.add(Book.builder()
            .title("UML 2 - De l'apprentissage à la pratique")
            .author("Laurent Audibert")
            .description("Guide complet pour maîtriser UML 2. Couvre tous les diagrammes UML : " +
                "classes, séquences, cas d'utilisation, activités, états, composants et déploiement. " +
                "Nombreux exemples pratiques et exercices corrigés. Idéal pour les étudiants " +
                "en génie logiciel.")
            .category("Informatique").genre("Manuel universitaire")
            .language("Français").year(2009).pages(356)
            .publisher("Ellipses")
            .isbn("978-2-7298-4106-0")
            .available(true).build());

        books.add(Book.builder()
            .title("Design Patterns — Catalogue des modèles de conception")
            .author("Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides")
            .description("Le livre des 'Gang of Four' — la référence absolue en conception orientée objet. " +
                "Présente 23 patterns de conception fondamentaux organisés en trois catégories : " +
                "créationnels, structurels et comportementaux. Un ouvrage incontournable pour tout " +
                "ingénieur logiciel souhaitant écrire du code maintenable et réutilisable.")
            .category("Informatique").genre("Manuel professionnel")
            .language("Français").year(1999).pages(480)
            .publisher("Vuibert")
            .isbn("978-2-7117-8644-1")
            .available(true).build());

        books.add(Book.builder()
            .title("Le langage Java — Maîtrisez la programmation objet")
            .author("James Gosling, Bill Joy, Guy Steele")
            .description("La spécification officielle du langage Java par ses créateurs. " +
                "Couvre la syntaxe, la programmation orientée objet, la gestion des exceptions, " +
                "les collections, la concurrence et les entrées/sorties. " +
                "La référence indispensable pour tout développeur Java.")
            .category("Informatique").genre("Manuel de référence")
            .language("Français").year(2015).pages(800)
            .publisher("Pearson")
            .isbn("978-2-7440-7905-3")
            .available(true).build());

        books.add(Book.builder()
            .title("Clean Code — Coder proprement")
            .author("Robert C. Martin (Uncle Bob)")
            .description("Un manuel de bonnes pratiques de développement logiciel. " +
                "Montre comment écrire du code propre, lisible et maintenable. " +
                "Aborde le nommage, les fonctions, les commentaires, le formatage, " +
                "la gestion des erreurs, les tests unitaires et le refactoring. " +
                "Lecture obligatoire pour tout développeur sérieux.")
            .category("Informatique").genre("Manuel professionnel")
            .language("Français").year(2009).pages(431)
            .publisher("Pearson")
            .isbn("978-0-13-235088-4")
            .available(true).build());

        books.add(Book.builder()
            .title("Génie logiciel — Méthodes et techniques")
            .author("Ian Sommerville")
            .description("La référence en génie logiciel. Couvre le cycle de vie du logiciel, " +
                "les méthodes agiles (Scrum, XP), l'ingénierie des exigences, la conception " +
                "architecturale, les tests, la maintenance et la gestion de projet logiciel. " +
                "Utilisé dans les cours de génie logiciel partout dans le monde.")
            .category("Informatique").genre("Manuel universitaire")
            .language("Français").year(2016).pages(810)
            .publisher("Pearson")
            .isbn("978-2-7440-7710-3")
            .available(true).build());

        books.add(Book.builder()
            .title("Bases de données — Conception, réalisation et utilisation")
            .author("Ramez Elmasri, Shamkant B. Navathe")
            .description("Manuel de référence sur les systèmes de gestion de bases de données. " +
                "Couvre la modélisation entité-relation, le modèle relationnel, le langage SQL, " +
                "la normalisation, les transactions, les bases de données distribuées et NoSQL. " +
                "Idéal pour les étudiants en informatique et systèmes d'information.")
            .category("Informatique").genre("Manuel universitaire")
            .language("Français").year(2017).pages(1008)
            .publisher("Pearson")
            .isbn("978-2-7440-7840-7")
            .available(true).build());

        // ── Histoire & Sciences sociales ──────────────────────────────────────
        books.add(Book.builder()
            .title("Histoire générale de l'Afrique — Vol. I")
            .author("UNESCO (sous la dir. de Joseph Ki-Zerbo)")
            .description("Premier volume de la monumentale Histoire générale de l'Afrique publiée " +
                "par l'UNESCO. Rédigé par des historiens africains, cet ouvrage présente " +
                "la méthodologie et la préhistoire africaine. Une œuvre de référence qui " +
                "restitue l'histoire du continent depuis une perspective africaine.")
            .category("Histoire").genre("Histoire")
            .language("Français").year(1980).pages(829)
            .publisher("UNESCO / Présence Africaine")
            .isbn("978-92-3-201707-4")
            .available(true).build());

        books.add(Book.builder()
            .title("Discours sur le colonialisme")
            .author("Aimé Césaire")
            .description("Essai-pamphlet fulgurant publié en 1950, dans lequel Aimé Césaire " +
                "dénonce le colonialisme comme une forme de barbarie et démontre que " +
                "la colonisation déshumanise autant le colonisateur que le colonisé. " +
                "Un texte fondateur de la pensée anticoloniale et de la Négritude.")
            .category("Histoire").genre("Essai politique")
            .language("Français").year(1950).pages(92)
            .publisher("Présence Africaine")
            .isbn("978-2-7087-0617-2")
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

        // Add sample lessons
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
                .description("Leçon " + (i+1) + " du cours " + title)
                .type(i % 3 == 0 ? Lesson.LessonType.VIDEO : i % 3 == 1 ? Lesson.LessonType.PDF : Lesson.LessonType.CODE_EXERCISE)
                .duration(20 + (i * 5))
                .orderIndex(i)
                .course(saved).build();
            saved.getLessons().add(lesson);
        }
        courseRepository.save(saved);
    }
}
