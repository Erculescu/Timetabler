package com.timetabler.config;

import com.timetabler.model.CadruDidactic;
import com.timetabler.model.Role;
import com.timetabler.model.User;
import com.timetabler.repository.CadruDidacticRepository;
import com.timetabler.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import com.timetabler.model.Cerere;
import com.timetabler.model.Disciplina;
import com.timetabler.model.ProfessorConstraint;
import com.timetabler.model.StatusCerere;
import com.timetabler.repository.CerereRepository;
import com.timetabler.repository.DisciplinaRepository;
import com.timetabler.repository.ProfessorConstraintRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

        private final UserRepository userRepository;
        private final CadruDidacticRepository cadruDidacticRepository;
        private final PasswordEncoder passwordEncoder;
        private final DisciplinaRepository disciplinaRepository;
        private final CerereRepository cerereRepository;
        private final ProfessorConstraintRepository constraintRepository;

        @Override
        public void run(String... args) throws Exception {
                if (userRepository.count() == 0) {
                        // Create Admin
                        User admin = User.builder()
                                        .username("admin")
                                        .password(passwordEncoder.encode("admin"))
                                        .role(Role.ADMIN)
                                        .build();
                        userRepository.save(admin);

                        // Create Secretary
                        User secretary = User.builder()
                                        .username("secretary")
                                        .password(passwordEncoder.encode("secretary"))
                                        .role(Role.SECRETARY)
                                        .build();
                        userRepository.save(secretary);

                        // Create Professor
                        User professor = User.builder()
                                        .username("professor")
                                        .password(passwordEncoder.encode("professor"))
                                        .role(Role.PROFESSOR)
                                        .build();
                        userRepository.save(professor);

                        CadruDidactic cadru = CadruDidactic.builder()
                                        .nume("Prof. Popescu")
                                        .email("popescu@univ.ro")
                                        .grad(1L)
                                        .user(professor)
                                        .build();
                        cadru = cadruDidacticRepository.save(cadru);

                        constraintRepository.save(ProfessorConstraint.builder()
                                        .cadruDidactic(cadru)
                                        .onlyMorning(false)
                                        .consecutiveCourses(false)
                                        .maxDays(5)
                                        .blockedDay("")
                                        .build());

                        System.out.println(
                                        "Default users created: admin/admin, secretary/secretary, professor/professor");
                }

                if (userRepository.findByUsername("professor2").isEmpty()) {
                        System.out.println("Generating extra test professors and requests...");

                        User p2 = User.builder().username("professor2").password(passwordEncoder.encode("professor2"))
                                        .role(Role.PROFESSOR).build();
                        User p3 = User.builder().username("professor3").password(passwordEncoder.encode("professor3"))
                                        .role(Role.PROFESSOR).build();
                        userRepository.save(p2);
                        userRepository.save(p3);

                        CadruDidactic cd2 = CadruDidactic.builder().nume("Prof. Ionescu").email("ionescu@univ.ro")
                                        .grad(2L).user(p2).build();
                        CadruDidactic cd3 = CadruDidactic.builder().nume("Prof. Radu").email("radu@univ.ro").grad(2L)
                                        .user(p3).build();
                        cd2 = cadruDidacticRepository.save(cd2);
                        cd3 = cadruDidacticRepository.save(cd3);

                        // Add constraints so secretary can generate!
                        constraintRepository.save(ProfessorConstraint.builder()
                                        .cadruDidactic(cd2)
                                        .onlyMorning(true)
                                        .consecutiveCourses(false)
                                        .maxDays(3)
                                        .blockedDay("Friday")
                                        .build());

                        constraintRepository.save(ProfessorConstraint.builder()
                                        .cadruDidactic(cd3)
                                        .onlyMorning(false)
                                        .consecutiveCourses(true)
                                        .maxDays(4)
                                        .blockedDay("Monday")
                                        .build());

                        // Add Disciplines if empty
                        Disciplina d1 = disciplinaRepository
                                        .save(Disciplina.builder().denumire("Analiza Matematica 2").build());
                        Disciplina d2 = disciplinaRepository.save(Disciplina.builder().denumire("Fizica").build());

                        // Add requests for Prof 2
                        cerereRepository.save(Cerere.builder().idCadruDidactic(cd2.getId()).idDisciplina(d1.getId())
                                        .idSerieGrupa(1L).tip("SERIES").status(StatusCerere.PENDING).build());
                        cerereRepository.save(Cerere.builder().idCadruDidactic(cd2.getId()).idDisciplina(d2.getId())
                                        .idSerieGrupa(2L).tip("GROUP").status(StatusCerere.PENDING).build());

                        // Add requests for Prof 3
                        cerereRepository.save(Cerere.builder().idCadruDidactic(cd3.getId()).idDisciplina(d1.getId())
                                        .idSerieGrupa(3L).tip("GROUP").status(StatusCerere.PENDING).build());
                        cerereRepository.save(Cerere.builder().idCadruDidactic(cd3.getId()).idDisciplina(d2.getId())
                                        .idSerieGrupa(4L).tip("SERIES").status(StatusCerere.PENDING).build());

                        System.out.println("Extra test data generated!");
                }
        }
}
