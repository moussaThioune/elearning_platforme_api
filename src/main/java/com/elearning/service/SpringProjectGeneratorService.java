package com.elearning.service;

import com.elearning.entity.Project;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Génère un vrai squelette de projet Maven Spring Boot (pom.xml + arborescence + classes
 * d'exemple) avec Lombok, Spring Data JPA, Spring Data REST et MySQL déjà configurés,
 * pour que les étudiants puissent l'ouvrir directement dans leur IDE et travailler le cas pratique.
 */
@Service
public class SpringProjectGeneratorService {

    public byte[] generateZip(Project project) throws IOException {
        String groupId = project.getGroupId();
        String artifactId = project.getArtifactId();
        String pkg = project.getPackageName();
        String pkgPath = pkg.replace('.', '/');
        String appClassName = capitalize(artifactId) + "Application";

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(baos)) {
            addEntry(zip, artifactId + "/pom.xml", pomXml(groupId, artifactId, appClassName, pkg));
            addEntry(zip, artifactId + "/README.md", readme(project));
            addEntry(zip, artifactId + "/src/main/java/" + pkgPath + "/" + appClassName + ".java",
                applicationClass(pkg, appClassName));
            addEntry(zip, artifactId + "/src/main/java/" + pkgPath + "/entity/Item.java", entityClass(pkg));
            addEntry(zip, artifactId + "/src/main/java/" + pkgPath + "/repository/ItemRepository.java", repositoryClass(pkg));
            addEntry(zip, artifactId + "/src/main/resources/application.properties", applicationProperties(artifactId));
            addEntry(zip, artifactId + "/.gitignore", gitignore());
        }
        return baos.toByteArray();
    }

    private void addEntry(ZipOutputStream zip, String path, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(path));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        StringBuilder sb = new StringBuilder();
        boolean upperNext = true;
        for (char c : s.toCharArray()) {
            if (c == '-' || c == '_') { upperNext = true; continue; }
            sb.append(upperNext ? Character.toUpperCase(c) : c);
            upperNext = false;
        }
        return sb.toString();
    }

    private String pomXml(String groupId, String artifactId, String appClassName, String pkg) {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <project xmlns="http://maven.apache.org/POM/4.0.0"
                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                     xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
                <modelVersion>4.0.0</modelVersion>

                <parent>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-starter-parent</artifactId>
                    <version>3.2.5</version>
                    <relativePath/>
                </parent>

                <groupId>%s</groupId>
                <artifactId>%s</artifactId>
                <version>0.0.1-SNAPSHOT</version>
                <name>%s</name>
                <description>Projet pratique généré par EduAssist</description>

                <properties>
                    <java.version>17</java.version>
                </properties>

                <dependencies>
                    <!-- Web (contrôleurs REST) -->
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-web</artifactId>
                    </dependency>

                    <!-- JPA / Hibernate -->
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-data-jpa</artifactId>
                    </dependency>

                    <!-- Expose automatiquement les repositories en REST -->
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-data-rest</artifactId>
                    </dependency>

                    <!-- Pilote MySQL -->
                    <dependency>
                        <groupId>com.mysql</groupId>
                        <artifactId>mysql-connector-j</artifactId>
                        <scope>runtime</scope>
                    </dependency>

                    <!-- Lombok -->
                    <dependency>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                        <optional>true</optional>
                    </dependency>

                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-test</artifactId>
                        <scope>test</scope>
                    </dependency>
                </dependencies>

                <build>
                    <plugins>
                        <plugin>
                            <groupId>org.springframework.boot</groupId>
                            <artifactId>spring-boot-maven-plugin</artifactId>
                            <configuration>
                                <excludes>
                                    <exclude>
                                        <groupId>org.projectlombok</groupId>
                                        <artifactId>lombok</artifactId>
                                    </exclude>
                                </excludes>
                            </configuration>
                        </plugin>
                    </plugins>
                </build>
            </project>
            """.formatted(groupId, artifactId, appClassName);
    }

    private String applicationClass(String pkg, String appClassName) {
        return """
            package %s;

            import org.springframework.boot.SpringApplication;
            import org.springframework.boot.autoconfigure.SpringBootApplication;

            @SpringBootApplication
            public class %s {
                public static void main(String[] args) {
                    SpringApplication.run(%s.class, args);
                }
            }
            """.formatted(pkg, appClassName, appClassName);
    }

    private String entityClass(String pkg) {
        return """
            package %s.entity;

            import jakarta.persistence.*;
            import lombok.*;

            /** Entité d'exemple — à adapter ou remplacer selon le cas pratique demandé. */
            @Entity
            @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
            public class Item {
                @Id
                @GeneratedValue(strategy = GenerationType.IDENTITY)
                private Long id;

                @Column(nullable = false)
                private String name;

                private String description;
            }
            """.formatted(pkg);
    }

    private String repositoryClass(String pkg) {
        return """
            package %s.repository;

            import %s.entity.Item;
            import org.springframework.data.repository.PagingAndSortingRepository;
            import org.springframework.data.repository.CrudRepository;
            import org.springframework.data.rest.core.annotation.RepositoryRestResource;

            /**
             * Exposée automatiquement en REST par Spring Data REST :
             * GET/POST/PUT/DELETE sur /api/items grâce à @RepositoryRestResource.
             */
            @RepositoryRestResource(path = "items")
            public interface ItemRepository extends PagingAndSortingRepository<Item, Long>, CrudRepository<Item, Long> {
            }
            """.formatted(pkg, pkg);
    }

    private String applicationProperties(String artifactId) {
        return """
            spring.application.name=%s

            # Base de données MySQL — adaptez selon votre installation locale
            spring.datasource.url=jdbc:mysql://localhost:3306/%s?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
            spring.datasource.username=root
            spring.datasource.password=

            spring.jpa.hibernate.ddl-auto=update
            spring.jpa.show-sql=true

            # Spring Data REST : préfixe des endpoints générés (ex: /api/items)
            spring.data.rest.base-path=/api
            """.formatted(artifactId, artifactId.replace('-', '_'));
    }

    private String readme(Project project) {
        String description = project.getDescription() != null && !project.getDescription().isBlank()
            ? project.getDescription()
            : "Décrivez ici votre travail et vos choix d'implémentation.";
        return """
            # %s

            ## Cas pratique

            %s

            ## Démarrage

            1. Importez ce projet dans votre IDE (IntelliJ, Eclipse, VS Code...) comme projet Maven.
            2. Créez la base de données MySQL correspondante (ou laissez `createDatabaseIfNotExist=true` la créer automatiquement).
            3. Adaptez `src/main/resources/application.properties` si besoin (utilisateur/mot de passe MySQL).
            4. Lancez la classe `*Application.java`, ou `mvn spring-boot:run`.
            5. Les entités exposées via `@RepositoryRestResource` sont automatiquement disponibles en REST
               (ex: `GET http://localhost:8080/api/items`).

            ## Dépendances incluses

            - Spring Web (contrôleurs REST)
            - Spring Data JPA (Hibernate)
            - Spring Data REST (exposition automatique des repositories)
            - MySQL Connector/J
            - Lombok
            """.formatted(project.getTitle(), description);
    }

    private String gitignore() {
        return "target/\n.idea/\n*.iml\n.vscode/\n.DS_Store\n";
    }
}
