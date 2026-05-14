package com.flexa.jiujitsu;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.flexa.jiujitsu.enums.Faixa;
import com.flexa.jiujitsu.enums.Role;
import com.flexa.jiujitsu.model.Schedule;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.repository.ScheduleRepository;
import com.flexa.jiujitsu.service.ClassSessionService;
import com.flexa.jiujitsu.service.UserService;


@EnableScheduling

@SpringBootApplication
public class FlexaJiujitsuApplication {

	@Bean
	CommandLineRunner criarAdmin(UserService userService, PasswordEncoder encoder) {
	    return args -> {
	        if (!userService.emailJaExiste("admin@flexa.com")) {
	            User admin = new User();
	            admin.setPrimeiroNome("Admin");
	            admin.setUltimoNome("Master");
	            admin.setEmail("admin@flexa.com");
	            admin.setPasswordHash(encoder.encode("123456")); // já aplica o prefixo {bcrypt}
	            admin.setBirthDate(LocalDate.of(1990, 1, 1));
	            admin.setFaixa(Faixa.PRETA);
	            admin.setRole(Role.ADMIN);
	            userService.salvar(admin); // salva com senha criptografada
	            System.out.println(">>> Admin criado: admin@flexa.com / 123456");
	        } else {
	            System.out.println(">>> Admin já existe.");
	        }
	    };
	}
	
	
	@Bean
	public BCryptPasswordEncoder encoder() {
	    return new BCryptPasswordEncoder();
	}
	
	
	@Bean
	CommandLineRunner testarRepositorio(UserService userService) {
	    return args -> {
	        if (userService.emailJaExiste("admin@flexa.com")) {
	            System.out.println(">>> Admin já existe.");
	            return;
	        }
	        User admin = new User();
	        admin.setPrimeiroNome("Admin");
	        admin.setUltimoNome("Master");
	        admin.setEmail("admin@flexa.com");
	        admin.setPasswordHash("123456"); // Será criptografado pelo UserService
	        admin.setBirthDate(LocalDate.of(1990, 1, 1));
	        admin.setFaixa(Faixa.PRETA);
	        admin.setRole(Role.ADMIN);
	        userService.salvar(admin);
	        System.out.println(">>> Admin criado com senha criptografada.");
	    };
	}
	
	
	@Bean
	CommandLineRunner popularGrade(ScheduleRepository scheduleRepo, ClassSessionService sessionService) {
	    return args -> {
	        if (scheduleRepo.count() == 0) {
	            // Segunda / Quarta
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(7, 0), "INICIANTE", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(8, 0), "INTERMEDIÁRIO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(9, 0), "BABY", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(10, 0), "INFANTIL 1", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(10, 0), "INFANTIL 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(12, 0), "AVANÇADO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(16, 0), "JUVENIL", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(17, 0), "JUDÔ INFANTIL 1", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(18, 0), "JUDÔ INFANTIL 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(19, 0), "INICIANTE", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(19, 0), "INFANTIL 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.MONDAY, LocalTime.of(20, 0), "INTERMEDIÁRIO", 50));

	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(7, 0), "INICIANTE", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(8, 0), "INTERMEDIÁRIO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), "BABY", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(10, 0), "INFANTIL 1", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(10, 0), "INFANTIL 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(12, 0), "AVANÇADO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(16, 0), "JUVENIL", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(17, 0), "JUDÔ INFANTIL 1", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(18, 0), "JUDÔ INFANTIL 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(19, 0), "INICIANTE", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(19, 0), "INFANTIL 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.WEDNESDAY, LocalTime.of(20, 0), "INTERMEDIÁRIO", 50));
	            
	            //terca e quinta
	            scheduleRepo.save(new Schedule(DayOfWeek.TUESDAY, LocalTime.of(7, 0), "INTERMEDIÁRIO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.TUESDAY, LocalTime.of(8, 0), "LABORATÓRIO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.TUESDAY, LocalTime.of(16, 0), "INICIANTE", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.TUESDAY, LocalTime.of(17, 0), "INTERMEDIÁRIO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.TUESDAY, LocalTime.of(18, 15), "INFANTIL 1", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.TUESDAY, LocalTime.of(18, 0), "JUVENIL", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.TUESDAY, LocalTime.of(19, 0), "INFANTIL 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.TUESDAY, LocalTime.of(20, 0), "SEM KIMONO", 50));

	            scheduleRepo.save(new Schedule(DayOfWeek.THURSDAY, LocalTime.of(7, 0), "INTERMEDIÁRIO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.THURSDAY, LocalTime.of(8, 0), "LABORATÓRIO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.THURSDAY, LocalTime.of(16, 0), "INICIANTE", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.THURSDAY, LocalTime.of(17, 0), "INTERMEDIÁRIO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.THURSDAY, LocalTime.of(18, 15), "INFANTIL 1", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.THURSDAY, LocalTime.of(18, 0), "JUVENIL", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.THURSDAY, LocalTime.of(19, 0), "INFANTIL 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.THURSDAY, LocalTime.of(20, 0), "SEM KIMONO", 50));
	            
	            //sexta	            
	            scheduleRepo.save(new Schedule(DayOfWeek.FRIDAY, LocalTime.of(8, 0), "TODOS OS NÍVEIS", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.FRIDAY, LocalTime.of(10, 0), "INFANTIL 2 sem kimono", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.FRIDAY, LocalTime.of(12, 0), "SEM KIMONO", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.FRIDAY, LocalTime.of(17, 0), "JUDO INFANTIL 1 E 2", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.FRIDAY, LocalTime.of(18, 0), "DRILL", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.FRIDAY, LocalTime.of(19, 0), "TODOS OS NÍVEIS", 50));
	            scheduleRepo.save(new Schedule(DayOfWeek.FRIDAY, LocalTime.of(19, 0), "INFANTIL 2 sem kimono", 50));
	            
	            scheduleRepo.save(new Schedule(DayOfWeek.SATURDAY, LocalTime.of(10, 0), "TREINO LIVRE", 50));
	            
	            System.out.println(">>> Grade horária inicial criada.");
	        }

	        // Força a geração das sessões para os próximos 30 dias
	        sessionService.gerarSessoesAutomaticamente();
	        System.out.println(">>> Sessões geradas até " + LocalDate.now().plusDays(30));
	    };
	}
	
	public static void main(String[] args) {
		SpringApplication.run(FlexaJiujitsuApplication.class, args);
		
		
		
		
	}
	

}

