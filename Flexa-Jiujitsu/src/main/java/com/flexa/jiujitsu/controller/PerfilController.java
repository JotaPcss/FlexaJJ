package com.flexa.jiujitsu.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.flexa.jiujitsu.dto.EditarPerfilForm;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.service.UserService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/aluno/perfil")
public class PerfilController {

    private final UserService userService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public PerfilController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String verPerfil(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("editarPerfilForm", new EditarPerfilForm(user.getPrimeiroNome(), user.getUltimoNome(),
                user.getPhone(), user.getEmergencyContact()));
        return "aluno/perfil";
    }

    @PostMapping("/editar")
    public String editarPerfil(@Valid @ModelAttribute("editarPerfilForm") EditarPerfilForm form,
                               BindingResult result,
                               @AuthenticationPrincipal User user,
                               @RequestParam("foto") MultipartFile foto,
                               RedirectAttributes redirect) throws IOException {

        if (result.hasErrors()) {
            return "aluno/perfil";
        }

        user.setPrimeiroNome(form.getPrimeiroNome());
        user.setUltimoNome(form.getUltimoNome());
        user.setPhone(form.getTelefone());
        user.setEmergencyContact(form.getContatoEmergencia());

        // Upload da foto, se enviada
        if (!foto.isEmpty()) {
            String nomeArquivo = UUID.randomUUID().toString() + "_" + foto.getOriginalFilename();
            Path caminho = Paths.get(uploadDir, nomeArquivo);
            Files.createDirectories(caminho.getParent());
            foto.transferTo(caminho.toFile());
            user.setPhotoPath("/fotos/" + nomeArquivo);
        }

        userService.salvar(user); // atualiza (senha não será alterada aqui)
        redirect.addFlashAttribute("sucesso", "Perfil atualizado.");
        return "redirect:/aluno/perfil";
    }

    @PostMapping("/alterar-senha")
    public String alterarSenha(@RequestParam("senhaAtual") String senhaAtual,
                               @RequestParam("novaSenha") String novaSenha,
                               @AuthenticationPrincipal User user,
                               RedirectAttributes redirect) {

        if (!userService.verificarSenhaAtual(user, senhaAtual)) {
            redirect.addFlashAttribute("erroSenha", "Senha atual incorreta.");
            return "redirect:/aluno/perfil";
        }

        if (novaSenha.length() < 6) {
            redirect.addFlashAttribute("erroSenha", "Nova senha deve ter ao menos 6 caracteres.");
            return "redirect:/aluno/perfil";
        }

        userService.alterarSenha(user, novaSenha);
        redirect.addFlashAttribute("sucessoSenha", "Senha alterada com sucesso.");
        return "redirect:/aluno/perfil";
    }
}