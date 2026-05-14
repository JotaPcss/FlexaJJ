package com.flexa.jiujitsu.controller;

import com.flexa.jiujitsu.model.CheckIn;
import com.flexa.jiujitsu.model.Schedule;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.repository.CheckInRepository;
import com.flexa.jiujitsu.repository.ScheduleRepository;
import com.flexa.jiujitsu.service.CheckInService;
import com.flexa.jiujitsu.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final ScheduleRepository scheduleRepository;
    private final CheckInService checkInService;          // ← adicione
    private final CheckInRepository checkInRepository;    // ← adicione

    public AdminController(UserService userService,
                           ScheduleRepository scheduleRepository,
                           CheckInService checkInService,
                           CheckInRepository checkInRepository) {
        this.userService = userService;
        this.scheduleRepository = scheduleRepository;
        this.checkInService = checkInService;
        this.checkInRepository = checkInRepository;
    }

    // ---------- Alunos ----------

    @GetMapping("/alunos")
    public String listarAlunos(@RequestParam(required = false) String q, Model model) {
        List<User> alunos = (q == null || q.isBlank())
                ? userService.listarTodos()
                : userService.buscarPorTermo(q);
        model.addAttribute("alunos", alunos);
        model.addAttribute("termo", q); // para manter o texto na caixa de pesquisa
        return "admin/alunos";
    }

    @PostMapping("/alunos/{id}/ativar")
    public String toggleAtivo(@PathVariable Long id, RedirectAttributes redirect) {
        userService.toggleAtivo(id);
        redirect.addFlashAttribute("sucesso", "Status do aluno alterado.");
        return "redirect:/admin/alunos";
    }

    @PostMapping("/alunos/{id}/reset-senha")
    public String resetSenha(@PathVariable Long id, RedirectAttributes redirect) {
        String novaSenha = userService.resetarSenha(id);
        redirect.addFlashAttribute("sucesso", "Senha resetada para: " + novaSenha);
        return "redirect:/admin/alunos";
    }

    @GetMapping("/alunos/{id}/historico")
    public String historicoAluno(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Optional<User> optUser = userService.buscarPorId(id);
        if (optUser.isEmpty()) {
            redirect.addFlashAttribute("erro", "Aluno não encontrado.");
            return "redirect:/admin/alunos";
        }
        User aluno = optUser.get();
        List<CheckIn> checkins = checkInService.listarTodos(aluno);
        model.addAttribute("aluno", aluno);
        model.addAttribute("checkins", checkins);
        return "admin/historico-aluno";
    }

    // ---------- Turmas ----------

    @GetMapping("/turmas")
    public String listarTurmas(Model model) {
        List<Schedule> schedules = scheduleRepository.findByActiveTrueOrderByStartTime();
        model.addAttribute("schedules", schedules);
        return "admin/turmas";
    }

    @GetMapping("/turmas/nova")
    public String novaTurmaForm(Model model) {
        model.addAttribute("schedule", new Schedule());
        return "admin/turmas-form";
    }

    @PostMapping("/turmas/nova")
    public String salvarNovaTurma(@ModelAttribute Schedule schedule, RedirectAttributes redirect) {
        schedule.setActive(true);
        scheduleRepository.save(schedule);
        redirect.addFlashAttribute("sucesso", "Turma adicionada à grade.");
        return "redirect:/admin/turmas";
    }

    @PostMapping("/turmas/{id}/desativar")
    public String desativarTurma(@PathVariable Long id, RedirectAttributes redirect) {
        scheduleRepository.findById(id).ifPresent(s -> {
            s.setActive(false);
            scheduleRepository.save(s);
        });
        redirect.addFlashAttribute("sucesso", "Turma desativada.");
        return "redirect:/admin/turmas";
    }

    // ---------- Dashboard ----------

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalAlunos = userService.contarAtivos();
        // Corrija o nome do método aqui:
        long checkInsHoje = checkInRepository.countByClassSessionSessionDateAndStatus(
                LocalDate.now(), CheckIn.StatusCheckIn.CONFIRMED);

        LocalDate inicio = LocalDate.now().minusDays(6);
        LocalDate fim = LocalDate.now();
        List<Object[]> frequencia = checkInRepository
                .countByClassSessionClassNameAndSessionDateBetween(inicio, fim);

        List<Map<String, Object>> dadosGrafico = new ArrayList<>();
        for (Object[] row : frequencia) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("turma", row[0]);
            item.put("count", row[1]);
            dadosGrafico.add(item);
        }

        model.addAttribute("totalAlunos", totalAlunos);
        model.addAttribute("checkinsHoje", checkInsHoje);
        model.addAttribute("dadosGrafico", dadosGrafico);
        return "admin/dashboard";
    }
}


/* package com.flexa.jiujitsu.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.flexa.jiujitsu.model.CheckIn;
import com.flexa.jiujitsu.model.Schedule;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.repository.ScheduleRepository;
import com.flexa.jiujitsu.service.UserService;


@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    
    private final ScheduleRepository scheduleRepository;

    public AdminController(UserService userService, ScheduleRepository scheduleRepository) {
        this.userService = userService;
        this.scheduleRepository = scheduleRepository;
    }

    // Listar a grade
    @GetMapping("/turmas")
    public String listarTurmas(Model model) {
        List<Schedule> schedules = scheduleRepository.findByActiveTrueOrderByStartTime();
        model.addAttribute("schedules", schedules);
        return "admin/turmas";
    }

    // Formulário para nova turma
    @GetMapping("/turmas/nova")
    public String novaTurmaForm(Model model) {
        model.addAttribute("schedule", new Schedule());
        return "admin/turmas-form";
    }

    // Salvar nova turma
    @PostMapping("/turmas/nova")
    public String salvarNovaTurma(@ModelAttribute Schedule schedule, RedirectAttributes redirect) {
        schedule.setActive(true);
        scheduleRepository.save(schedule);
        redirect.addFlashAttribute("sucesso", "Turma adicionada à grade.");
        return "redirect:/admin/turmas";
    }
    
    @GetMapping("/alunos/{id}/historico")
    public String historicoAluno(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Optional<User> optUser = userService.buscarPorId(id);
        if (optUser.isEmpty()) {
            redirect.addFlashAttribute("erro", "Aluno não encontrado.");
            return "redirect:/admin/alunos";
        }
        User aluno = optUser.get();
        List<CheckIn> checkins = checkInService.listarTodos(aluno); // já existe
        model.addAttribute("aluno", aluno);
        model.addAttribute("checkins", checkins);
        return "admin/historico-aluno";
    }
    
    
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalAlunos = userService.contarAtivos(); // implementar no UserService
        long checkinsHoje = checkInRepository.countByClassSessionSessionDateAndStatus(
                LocalDate.now(), CheckIn.StatusCheckIn.CONFIRMED);

        LocalDate inicio = LocalDate.now().minusDays(6);
        LocalDate fim = LocalDate.now();
        List<Object[]> frequencia = checkInRepository
                .countByClassSessionClassNameAndSessionDateBetween(inicio, fim);

        List<Map<String, Object>> dadosGrafico = new ArrayList<>();
        for (Object[] row : frequencia) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("turma", row[0]);
            item.put("count", row[1]);
            dadosGrafico.add(item);
        }

        model.addAttribute("totalAlunos", totalAlunos);
        model.addAttribute("checkinsHoje", checkinsHoje);
        model.addAttribute("dadosGrafico", dadosGrafico);
        return "admin/dashboard";
    }

    // Desativar turma
    @PostMapping("/turmas/{id}/desativar")
    public String desativarTurma(@PathVariable Long id, RedirectAttributes redirect) {
        scheduleRepository.findById(id).ifPresent(s -> {
            s.setActive(false);
            scheduleRepository.save(s);
        });
        redirect.addFlashAttribute("sucesso", "Turma desativada.");
        return "redirect:/admin/turmas";
    }
    @GetMapping("/alunos")
    public String listarAlunos(Model model) {
        List<User> alunos = userService.listarTodos();
        model.addAttribute("alunos", alunos);
        return "admin/alunos";
    }

    @PostMapping("/alunos/{id}/ativar")
    public String toggleAtivo(@PathVariable Long id, RedirectAttributes redirect) {
        userService.toggleAtivo(id);
        redirect.addFlashAttribute("sucesso", "Status do aluno alterado.");
        return "redirect:/admin/alunos";
    }

    @PostMapping("/alunos/{id}/reset-senha")
    public String resetSenha(@PathVariable Long id, RedirectAttributes redirect) {
        String novaSenha = userService.resetarSenha(id);
        redirect.addFlashAttribute("sucesso", "Senha resetada para: " + novaSenha);
        return "redirect:/admin/alunos";
    }
} */