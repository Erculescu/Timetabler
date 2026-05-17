package com.timetabler.config;

import com.timetabler.model.*;
import com.timetabler.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

        private final FacultateRepository facultateRepository;
        private final CladireRepository cladireRepository;
        private final SerieRepository serieRepository;
        private final GrupaRepository grupaRepository;
        private final SalaRepository salaRepository;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final DisciplinaRepository disciplinaRepository;
        private final CadruDidacticRepository cadruDidacticRepository;
        private final CerereRepository cerereRepository;

        @Bean
        public CommandLineRunner initData() {
                return args -> {
                        try {
                                System.out.println("DataInitializer: Starting data seeding...");

                                // Seed Metadata (Faculty, Building, Series, Groups, Rooms)
                                long facultyCount = facultateRepository.count();
                                System.out.println("DataInitializer: Faculty count = " + facultyCount);

                                if (facultyCount == 0) {
                                        System.out.println("DataInitializer: Seeding Faculties...");
                                        // 1. Create Faculty
                                        Facultate fmi = Facultate.builder()
                                                        .denumire("Facultatea de Matematica si Informatica")
                                                        .build();
                                        facultateRepository.save(fmi);

                                        // 2. Create Building
                                        Cladire mainBuilding = Cladire.builder()
                                                        .nume("Cladirea Centrala")
                                                        .adresa("Str. Academiei 14")
                                                        .build();
                                        cladireRepository.save(mainBuilding);

                                        // 3. Create Series
                                        Serie serie13 = Serie.builder()
                                                        .nume("Seria 13")
                                                        .dimensiune(100L)
                                                        .facultate(fmi)
                                                        .build();

                                        Serie serie14 = Serie.builder()
                                                        .nume("Seria 14")
                                                        .dimensiune(90L)
                                                        .facultate(fmi)
                                                        .build();

                                        serieRepository.saveAll(List.of(serie13, serie14));

                                        // 4. Create Groups
                                        List<Grupa> groups = new ArrayList<>();
                                        // Groups for Series 13
                                        groups.add(Grupa.builder().nume("331").marime(25).serie(serie13).build());
                                        groups.add(Grupa.builder().nume("332").marime(25).serie(serie13).build());
                                        groups.add(Grupa.builder().nume("333").marime(25).serie(serie13).build());
                                        groups.add(Grupa.builder().nume("334").marime(25).serie(serie13).build());

                                        // Groups for Series 14
                                        groups.add(Grupa.builder().nume("341").marime(30).serie(serie14).build());
                                        groups.add(Grupa.builder().nume("342").marime(30).serie(serie14).build());
                                        groups.add(Grupa.builder().nume("343").marime(30).serie(serie14).build());

                                        grupaRepository.saveAll(groups);

                                        // 5. Create Rooms
                                        List<Sala> rooms = new ArrayList<>();

                                        // Amphitheatres / Course Halls
                                        rooms.add(Sala.builder().nume("Amfiteatrul 1").scaune(120).pcs(0)
                                                        .areProiector(true)
                                                        .echipare(Echipare.PROIECTOR_SMART).cursSeminar(true)
                                                        .cladire(mainBuilding).build());
                                        rooms.add(Sala.builder().nume("Amfiteatrul 2").scaune(100).pcs(0)
                                                        .areProiector(true)
                                                        .echipare(Echipare.STANDARD).cursSeminar(true)
                                                        .cladire(mainBuilding)
                                                        .build());

                                        // Seminar Rooms / Labs
                                        rooms.add(Sala.builder().nume("Sala 301").scaune(30).pcs(30).areProiector(true)
                                                        .echipare(Echipare.LABORATOR).cursSeminar(false)
                                                        .cladire(mainBuilding)
                                                        .build());
                                        rooms.add(Sala.builder().nume("Sala 302").scaune(30).pcs(30).areProiector(true)
                                                        .echipare(Echipare.LABORATOR).cursSeminar(false)
                                                        .cladire(mainBuilding)
                                                        .build());
                                        rooms.add(Sala.builder().nume("Sala 303").scaune(25).pcs(0).areProiector(false)
                                                        .echipare(Echipare.STANDARD).cursSeminar(false)
                                                        .cladire(mainBuilding)
                                                        .build());

                                        salaRepository.saveAll(rooms);

                                        System.out.println("Metadata seeded successfully!");
                                } else {
                                        System.out.println(
                                                        "DataInitializer: Metadata already exists. Skipping initial verification.");
                                }

                                // Ensure enough rooms exist for testing
                                if (salaRepository.count() < 10) {
                                        System.out.println("DataInitializer: Seeding Extra Rooms for Testing...");
                                        Cladire main = cladireRepository.findAll().stream().findFirst().orElse(null);
                                        if (main != null) {
                                                List<Sala> extraRooms = new ArrayList<>();
                                                // More Amphitheatres
                                                extraRooms.add(Sala.builder().nume("Amfiteatrul 3 (Moisil)").scaune(150)
                                                                .pcs(0).areProiector(true)
                                                                .echipare(Echipare.PROIECTOR_SMART).cursSeminar(true)
                                                                .cladire(main).build());
                                                extraRooms.add(Sala.builder().nume("Amfiteatrul 4 (Myller)").scaune(120)
                                                                .pcs(0).areProiector(true)
                                                                .echipare(Echipare.PROIECTOR_SMART).cursSeminar(true)
                                                                .cladire(main).build());

                                                // More Labs
                                                extraRooms.add(Sala.builder().nume("Laborator C112").scaune(30).pcs(30)
                                                                .areProiector(true).echipare(Echipare.LABORATOR)
                                                                .cursSeminar(false).cladire(main).build());
                                                extraRooms.add(Sala.builder().nume("Laborator C903").scaune(25).pcs(25)
                                                                .areProiector(true).echipare(Echipare.LABORATOR)
                                                                .cursSeminar(false).cladire(main).build());
                                                extraRooms.add(Sala.builder().nume("Laborator C413").scaune(20).pcs(20)
                                                                .areProiector(true).echipare(Echipare.LABORATOR)
                                                                .cursSeminar(false).cladire(main).build());
                                                extraRooms.add(Sala.builder().nume("Seminar 309").scaune(40).pcs(0)
                                                                .areProiector(false).echipare(Echipare.STANDARD)
                                                                .cursSeminar(false).cladire(main).build());

                                                salaRepository.saveAll(extraRooms);
                                                System.out.println("DataInitializer: Extra rooms seeded.");
                                        }
                                }

                                // Seed Users
                                long userCount = userRepository.count();
                                System.out.println("DataInitializer: User count = " + userCount);

                                if (userCount == 0) {
                                        System.out.println("DataInitializer: Seeding Users...");
                                        User admin = User.builder()
                                                        .username("admin")
                                                        .password(passwordEncoder.encode("admin"))
                                                        .role(Role.ADMIN)
                                                        .build();
                                        userRepository.save(admin);

                                        User secretary = User.builder()
                                                        .username("secretary")
                                                        .password(passwordEncoder.encode("secretary"))
                                                        .role(Role.SECRETARY)
                                                        .build();
                                        userRepository.save(secretary);

                                        User professor = User.builder()
                                                        .username("professor")
                                                        .password(passwordEncoder.encode("professor"))
                                                        .role(Role.PROFESSOR)
                                                        .build();
                                        userRepository.save(professor);

                                        System.out.println("Users seeded successfully!");
                                } else {
                                        System.out.println("DataInitializer: Users already exist. Skipping.");
                                }

                                if (userRepository.findByUsername("professor2").isEmpty()) {
                                        System.out.println("Seeding additional test professors...");
                                        User p2 = User.builder()
                                                        .username("professor2")
                                                        .password(passwordEncoder.encode("professor2"))
                                                        .role(Role.PROFESSOR)
                                                        .build();
                                        userRepository.save(p2);

                                        User p3 = User.builder()
                                                        .username("professor3")
                                                        .password(passwordEncoder.encode("professor3"))
                                                        .role(Role.PROFESSOR)
                                                        .build();
                                        userRepository.save(p3);

                                        User p4 = User.builder()
                                                        .username("professor4")
                                                        .password(passwordEncoder.encode("professor4"))
                                                        .role(Role.PROFESSOR)
                                                        .build();
                                        userRepository.save(p4);
                                        System.out.println("Additional test users seeded successfully!");
                                }

                                // Seed Disciplines
                                long discCount = disciplinaRepository.count();
                                System.out.println("DataInitializer: Discipline count = " + discCount);

                                if (discCount == 0) {
                                        System.out.println("DataInitializer: Seeding Disciplines...");
                                        String[] disciplineNames = {
                                                        "Bazele programării calculatoarelor",
                                                        "Limba engleză și comunicare de specialitate",
                                                        "Bazele cercetărilor operaționale", "Economie",
                                                        "Bazele tehnologiei informației",
                                                        "Bazele statisticii", "Algebră", "Marketing", "Contabilitate",
                                                        "Algoritmi și tehnici de programare", "Analiză matematică",
                                                        "Bazele ciberneticii economice",
                                                        "Statistică", "Sisteme de operare", "Finanțe", "Management",
                                                        "Microeconomie cantitativă",
                                                        "Probabilități și statistică matematică",
                                                        "Baze de date",
                                                        "Programare Orientată Obiect", "Statistică macroeconomică",
                                                        "Practică de specialitate",
                                                        "Programare evolutivă și algoritmi genetici",
                                                        "Managementul riscului în afaceri internaționale",
                                                        "Structuri de date", "Programare multiparadigmă - Java",
                                                        "Programarea aplicațiilor Windows",
                                                        "SGBD Oracle", "Macroeconomie cantitativă", "Multimedia",
                                                        "Sondaje și anchete statistice",
                                                        "Dispozitive și aplicații mobile",
                                                        "Tehnologii Web",
                                                        "Proiectarea sistemelor informatice",
                                                        "Dezvoltare Software pentru analiza datelor", "Econometrie"
                                        };

                                        List<Disciplina> disciplines = new ArrayList<>();
                                        for (String name : disciplineNames) {
                                                RestrictiiTehnologice tech = RestrictiiTehnologice.NONE;
                                                if (name.toLowerCase().contains("programare")
                                                                || name.toLowerCase().contains("baze de date") ||
                                                                name.toLowerCase().contains("web")
                                                                || name.toLowerCase().contains("mobile") ||
                                                                name.toLowerCase().contains("oracle")
                                                                || name.toLowerCase().contains("java") ||
                                                                name.toLowerCase().contains("windows")
                                                                || name.toLowerCase().contains("software")) {
                                                        tech = RestrictiiTehnologice.REQUIRES_PC;
                                                }

                                                disciplines.add(Disciplina.builder()
                                                                .denumire(name)
                                                                .restrictiiTehnologice(tech)
                                                                .restrictiiCurs(RestrictiiCurs.NONE)
                                                                .restrictiiSeminar(RestrictiiSeminar.NONE)
                                                                .cursSem(true)
                                                                .saptamanal(true)
                                                                .build());
                                        }
                                        disciplinaRepository.saveAll(disciplines);
                                        System.out.println("Disciplines seeded successfully!");
                                } else {
                                        System.out.println("DataInitializer: Disciplines already exist. Skipping.");
                                }

                                // Seed CadruDidactic
                                if (cadruDidacticRepository.count() == 0) {
                                        System.out.println("DataInitializer: Seeding CadruDidactic...");
                                        User professorUser = userRepository.findByUsername("professor").orElse(null);
                                        if (professorUser != null) {
                                                CadruDidactic prof = CadruDidactic.builder()
                                                                .nume("Prof. Dr. Popescu")
                                                                .email("popescu@info.uaic.ro")
                                                                .grad(1L)
                                                                .user(professorUser)
                                                                .build();
                                                cadruDidacticRepository.save(prof);
                                                System.out.println("CadruDidactic seeded successfully!");
                                        }

                                        User u2 = userRepository.findByUsername("professor2").orElse(null);
                                        User u3 = userRepository.findByUsername("professor3").orElse(null);
                                        User u4 = userRepository.findByUsername("professor4").orElse(null);

                                        if (u2 != null)
                                                cadruDidacticRepository.save(CadruDidactic.builder()
                                                                .nume("Prof. Ionescu").email("ionescu@info.uaic.ro")
                                                                .grad(2L).user(u2).build());
                                        if (u3 != null)
                                                cadruDidacticRepository.save(CadruDidactic.builder()
                                                                .nume("Prof. Vasilescu").email("vasilescu@info.uaic.ro")
                                                                .grad(3L).user(u3).build());
                                        if (u4 != null)
                                                cadruDidacticRepository.save(CadruDidactic.builder()
                                                                .nume("Prof. Dumitru").email("dumitru@info.uaic.ro")
                                                                .grad(2L).user(u4).build());

                                        System.out.println("Extra CadruDidactic seeded successfully!");
                                }

                                // Seed Requests
                                long cerereCount = cerereRepository.count();
                                System.out.println("DataInitializer: Current Cerere count = " + cerereCount);

                                if (cerereCount == 0) {
                                        System.out.println("DataInitializer: Seeding Requests...");
                                        CadruDidactic prof = cadruDidacticRepository.findByUser_Username("professor")
                                                        .orElse(null);
                                        Disciplina disc = disciplinaRepository.findAll().stream().findFirst()
                                                        .orElse(null);
                                        Serie serie = serieRepository.findAll().stream().findFirst().orElse(null);

                                        if (prof != null) {
                                                System.out.println("DataInitializer: Found professor for seeding. ID = "
                                                                + prof.getId());
                                        } else {
                                                System.out.println("DataInitializer: Professor 'professor' not found!");
                                        }

                                        if (prof != null && disc != null && serie != null) {
                                                Cerere req1 = Cerere.builder()
                                                                .idCadruDidactic(prof.getId())
                                                                .idDisciplina(disc.getId())
                                                                .idSerieGrupa(serie.getId())
                                                                .status(StatusCerere.PENDING)
                                                                .tip("SERIES")
                                                                .build();
                                                cerereRepository.save(req1);

                                        } else {
                                                System.out.println(
                                                                "DataInitializer: Skipping request seeding due to missing relations.");
                                        }
                                } else {
                                        // Fix existing requests with null professor
                                        CadruDidactic prof = cadruDidacticRepository.findByUser_Username("professor")
                                                        .orElse(null);
                                        if (prof != null) {
                                                List<Cerere> allRequests = cerereRepository.findAll();
                                                boolean updated = false;
                                                for (Cerere c : allRequests) {
                                                        boolean changed = false;
                                                        if (c.getIdCadruDidactic() == null) {
                                                                c.setIdCadruDidactic(prof.getId());
                                                                changed = true;
                                                        }
                                                        if (c.getStatus() == null) {
                                                                c.setStatus(StatusCerere.PENDING);
                                                                changed = true;
                                                        }
                                                        if (changed) {
                                                                cerereRepository.save(c);
                                                                updated = true;
                                                        }
                                                }
                                                if (updated) {
                                                        System.out.println(
                                                                        "DataInitializer: Updated existing requests with default professor/status.");
                                                } else {
                                                        System.out.println(
                                                                        "DataInitializer: No requests needed fixing.");
                                                }
                                        }
                                }

                                CadruDidactic p2 = cadruDidacticRepository
                                                .findByUser_Username("professor2").orElse(null);
                                CadruDidactic p3 = cadruDidacticRepository
                                                .findByUser_Username("professor3").orElse(null);
                                CadruDidactic p4 = cadruDidacticRepository
                                                .findByUser_Username("professor4").orElse(null);

                                if (p2 != null && cerereRepository.count() < 10) {
                                        List<Disciplina> allD = disciplinaRepository.findAll();
                                        List<Grupa> allG = grupaRepository.findAll();

                                        if (allD.size() > 6 && allG.size() > 6) {
                                                cerereRepository.save(Cerere.builder()
                                                                .idCadruDidactic(p2.getId())
                                                                .idDisciplina(allD.get(1).getId())
                                                                .idSerieGrupa(allG.get(0).getId()).tip("GROUP")
                                                                .status(StatusCerere.PENDING).build());
                                                cerereRepository.save(Cerere.builder()
                                                                .idCadruDidactic(p2.getId())
                                                                .idDisciplina(allD.get(2).getId())
                                                                .idSerieGrupa(allG.get(1).getId()).tip("GROUP")
                                                                .status(StatusCerere.PENDING).build());

                                                if (p3 != null) {
                                                        cerereRepository.save(Cerere.builder()
                                                                        .idCadruDidactic(p3.getId())
                                                                        .idDisciplina(allD.get(3).getId())
                                                                        .idSerieGrupa(allG.get(2).getId()).tip("GROUP")
                                                                        .status(StatusCerere.PENDING).build());
                                                        cerereRepository.save(Cerere.builder()
                                                                        .idCadruDidactic(p3.getId())
                                                                        .idDisciplina(allD.get(4).getId())
                                                                        .idSerieGrupa(allG.get(3).getId()).tip("GROUP")
                                                                        .status(StatusCerere.PENDING).build());
                                                }
                                                if (p4 != null) {
                                                        cerereRepository.save(Cerere.builder()
                                                                        .idCadruDidactic(p4.getId())
                                                                        .idDisciplina(allD.get(5).getId())
                                                                        .idSerieGrupa(allG.get(4).getId()).tip("GROUP")
                                                                        .status(StatusCerere.PENDING).build());
                                                        cerereRepository.save(Cerere.builder()
                                                                        .idCadruDidactic(p4.getId())
                                                                        .idDisciplina(allD.get(6).getId())
                                                                        .idSerieGrupa(allG.get(5).getId()).tip("GROUP")
                                                                        .status(StatusCerere.PENDING).build());
                                                }
                                                System.out.println("Extra requests seeded successfully!");
                                        }
                                }

                        } catch (Exception e) {
                                System.err.println("DataInitializer: ERROR during data seeding!");
                                e.printStackTrace();
                        }
                };
        }
}
