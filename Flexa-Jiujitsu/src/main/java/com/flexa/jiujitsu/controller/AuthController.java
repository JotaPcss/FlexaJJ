package com.flexa.jiujitsu.controller;

import java.time.LocalDate;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.flexa.jiujitsu.enums.Faixa;
import com.flexa.jiujitsu.enums.Role;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.service.UserService;

import org.springframework.security.crypto.password.PasswordEncoder;
import com.flexa.jiujitsu.enums.Faixa;
import com.flexa.jiujitsu.enums.Role;
import java.time.LocalDate;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login() {
        return "login";  // templates/login.html
    }
    


    @GetMapping("/criar-segundo-admin")
    @ResponseBody
    public String criarSegundoAdmin(UserService userService, PasswordEncoder encoder) {
        String email = "admin2@flexa.com";
        if (userService.emailJaExiste(email)) {
            return "Este email já está cadastrado.";
        }

        User novoAdmin = new User();
        novoAdmin.setPrimeiroNome("Admin");
        novoAdmin.setUltimoNome("Flexa");
        novoAdmin.setEmail(email);
        novoAdmin.setPasswordHash(encoder.encode("flexa"));
        novoAdmin.setBirthDate(LocalDate.of(1990, 1, 1));
        novoAdmin.setFaixa(Faixa.PRETA);
        novoAdmin.setRole(Role.ADMIN);
        userService.salvar(novoAdmin); // já aplica encode, mas usamos encoder.encode para a senha bruta

        return "Segundo admin criado! E-mail: " + email + " | Senha: flexa";
    }
}