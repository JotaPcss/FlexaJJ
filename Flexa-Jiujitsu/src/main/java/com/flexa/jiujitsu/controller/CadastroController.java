package com.flexa.jiujitsu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.flexa.jiujitsu.dto.CadastroForm;
import com.flexa.jiujitsu.enums.Faixa;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.service.UserService;

import jakarta.validation.Valid;

@Controller
public class CadastroController {

    private final UserService userService;

    public CadastroController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/cadastro")
    public String exibirFormulario(Model model) {
        model.addAttribute("cadastroForm", new CadastroForm());
        model.addAttribute("faixas", Faixa.values());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String processarCadastro(@Valid @ModelAttribute("cadastroForm") CadastroForm form,
                                    BindingResult result, Model model) {
        // 1. Verifica se o e-mail já existe
        if (userService.emailJaExiste(form.getEmail())) {
            result.rejectValue("email", "email.duplicado", "E-mail já cadastrado.");
        }

        // 2. Se houver qualquer erro de validação, volta ao formulário
        if (result.hasErrors()) {
            model.addAttribute("faixas", Faixa.values());
            return "cadastro";
        }

        // 3. Converte o DTO (formulário) para a entidade User
        User user = new User();
        user.setPrimeiroNome(form.getPrimeiroNome());
        user.setUltimoNome(form.getUltimoNome());
        user.setEmail(form.getEmail());
        user.setPasswordHash(form.getSenha()); // Será criptografada no UserService
        user.setBirthDate(form.getDataNascimento());
        user.setFaixa(form.getFaixa());
        user.setPhone(form.getTelefone());
        user.setEmergencyContact(form.getContatoEmergencia());

        // 4. Salva o usuário com senha criptografada
        userService.salvar(user);

        // 5. Redireciona para a página de login com um parâmetro de sucesso
        return "redirect:/login?cadastrado";
    }
}