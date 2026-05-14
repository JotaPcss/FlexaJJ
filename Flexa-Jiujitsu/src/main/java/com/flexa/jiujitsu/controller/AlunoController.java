package com.flexa.jiujitsu.controller;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.flexa.jiujitsu.enums.Faixa;
import com.flexa.jiujitsu.model.CheckIn;
import com.flexa.jiujitsu.model.ClassSession;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.repository.CheckInRepository;
import com.flexa.jiujitsu.repository.ClassSessionRepository;
import com.flexa.jiujitsu.service.CheckInService;
import com.flexa.jiujitsu.service.WaitlistService;

@Controller
@RequestMapping("/aluno")
public class AlunoController {

    private final ClassSessionRepository classSessionRepository;
    private final CheckInService checkInService;
    private final CheckInRepository checkInRepository;
    private final WaitlistService waitlistService;

    public AlunoController(ClassSessionRepository classSessionRepository,
                           CheckInService checkInService,
                           CheckInRepository checkInRepository,
                           WaitlistService waitlistService) {
        this.classSessionRepository = classSessionRepository;
        this.checkInService = checkInService;
        this.checkInRepository = checkInRepository;
        this.waitlistService = waitlistService;
    }

    // ---------- Página principal de turmas (com filtro de idade) ----------
    @GetMapping("/turmas")
    public String turmasDoDia(Model model, @AuthenticationPrincipal User user) {
        int idade = calcularIdade(user);
        LocalDate data = encontrarProximoDiaComAulas(idade, LocalDate.now());

        List<ClassSession> sessoes = classSessionRepository
                .findBySessionDateAndStatus(data, ClassSession.StatusSession.SCHEDULED);

        List<ClassSession> sessoesFiltradas = sessoes.stream()
                .filter(s -> isClassAllowed(s.getClassName(), idade))
                .collect(Collectors.toList());

        List<Map<String, Object>> turmas = new ArrayList<>();
        for (ClassSession sessao : sessoesFiltradas) {
            Map<String, Object> card = new LinkedHashMap<>();
            card.put("id", sessao.getId());
            card.put("horario", sessao.getStartTime().toString());
            card.put("nome", sessao.getClassName());
            long ocupadas = checkInService.contarVagasOcupadas(sessao);
            card.put("vagasOcupadas", ocupadas);
            card.put("maxVagas", sessao.getMaxCapacity());
            card.put("lotado", ocupadas >= sessao.getMaxCapacity());
            card.put("possuiCheckIn", checkInService.possuiCheckInAtivo(user, sessao));
            card.put("naFila", waitlistService.estaNaFila(user, sessao));

            // Últimos 10 alunos que fizeram check-in nesta aula
            List<CheckIn> ultimosDaAula = checkInRepository
                    .findTop10ByClassSessionAndStatusOrderByCheckedInAtDesc(
                            sessao, CheckIn.StatusCheckIn.CONFIRMED);
            List<String> nomes = ultimosDaAula.stream()
                    .map(ci -> ci.getUser().getPrimeiroNome() + " " + ci.getUser().getUltimoNome())
                    .collect(Collectors.toList());
            card.put("ultimosAlunos", nomes);

            turmas.add(card);
        }

        turmas.sort(Comparator.comparing(c -> (String) c.get("horario")));

        model.addAttribute("data", data);
        model.addAttribute("nomeDia", data.getDayOfWeek()
                .getDisplayName(TextStyle.FULL, new Locale("pt", "BR")));
        model.addAttribute("turmas", turmas);
        model.addAttribute("idade", idade);

        // Busca os últimos 20 check-ins confirmados (geral)
        List<CheckIn> ultimosCheckins = checkInRepository.findUltimosConfirmados(PageRequest.of(0, 20));
        List<Map<String, String>> listaUltimos = new ArrayList<>();
        for (CheckIn ci : ultimosCheckins) {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("nomeUsuario",
                    ci.getUser().getPrimeiroNome() + " " + ci.getUser().getUltimoNome());
            item.put("turma", ci.getClassSession().getClassName());
            item.put("horario", ci.getClassSession().getStartTime().toString());
            item.put("data", ci.getClassSession().getSessionDate().toString());
            listaUltimos.add(item);
        }
        model.addAttribute("ultimosCheckins", listaUltimos);

        return "aluno/turmas";
    }

    // ---------- Métodos auxiliares de idade e regras ----------
    private int calcularIdade(User user) {
        return Period.between(user.getBirthDate(), LocalDate.now()).getYears();
    }

    private boolean isClassAllowed(String className, int idade) {
        switch (className.toUpperCase()) {
            case "INFANTIL 1":
            case "JUDÔ INFANTIL 1":
                return idade >= 0 && idade <= 6;
            case "INFANTIL 2":
            case "JUDÔ INFANTIL 2":
                return idade >= 7 && idade <= 12;
            case "JUVENIL":
                return idade >= 13 && idade <= 16;
            case "INICIANTE":
            case "INTERMEDIÁRIO":
            case "AVANÇADO":
            case "MUAY THAI":
            case "SEM KIMONO":
            case "DRILL":
            case "TODOS OS NÍVEIS":
            case "LABORATÓRIO":
                return idade >= 17;
            case "TREINO LIVRE":
                return idade >= 13;
            case "BABY":
                return idade <= 4;
            default:
                return true;
        }
    }

    private LocalDate encontrarProximoDiaComAulas(int idade, LocalDate inicio) {
        LocalDate data = inicio;
        for (int i = 0; i < 30; i++) {
            List<ClassSession> sessoes = classSessionRepository
                    .findBySessionDateAndStatus(data, ClassSession.StatusSession.SCHEDULED);
            boolean temAulaPermitida = sessoes.stream()
                    .anyMatch(s -> isClassAllowed(s.getClassName(), idade));
            if (temAulaPermitida) {
                return data;
            }
            data = data.plusDays(1);
        }
        return inicio;
    }

    // ---------- Check-in e cancelamento ----------
    @PostMapping("/check-in/{sessionId}")
    public String fazerCheckIn(@PathVariable Long sessionId,
                               @AuthenticationPrincipal User user,
                               RedirectAttributes redirect) {
        Optional<ClassSession> optSession = classSessionRepository.findById(sessionId);
        if (optSession.isEmpty()) {
            redirect.addFlashAttribute("erro", "Aula não encontrada.");
            return "redirect:/aluno/turmas";
        }
        String resultado = checkInService.fazerCheckIn(user, optSession.get());
        if ("SUCESSO".equals(resultado)) {
            redirect.addFlashAttribute("sucesso", "Check-in realizado com sucesso!");
            return "redirect:/aluno/turmas?checkin=" + optSession.get().getId();
        } else {
            redirect.addFlashAttribute("erro", resultado);
            return "redirect:/aluno/turmas";
        }
    }

    @PostMapping("/cancelar/{sessionId}")
    public String cancelarCheckIn(@PathVariable Long sessionId,
                                  @AuthenticationPrincipal User user,
                                  RedirectAttributes redirect) {
        Optional<ClassSession> optSession = classSessionRepository.findById(sessionId);
        if (optSession.isEmpty()) {
            redirect.addFlashAttribute("erro", "Aula não encontrada.");
            return "redirect:/aluno/turmas";
        }
        String resultado = checkInService.cancelarCheckIn(user, optSession.get());
        if ("SUCESSO".equals(resultado)) {
            redirect.addFlashAttribute("sucesso", "Check-in cancelado.");
        } else {
            redirect.addFlashAttribute("erro", resultado);
        }
        return "redirect:/aluno/turmas";
    }

    // ---------- Lista de espera ----------
    @PostMapping("/entrar-fila/{sessionId}")
    public String entrarNaFila(@PathVariable Long sessionId,
                               @AuthenticationPrincipal User user,
                               RedirectAttributes redirect) {
        Optional<ClassSession> optSession = classSessionRepository.findById(sessionId);
        if (optSession.isEmpty()) {
            redirect.addFlashAttribute("erro", "Aula não encontrada.");
            return "redirect:/aluno/turmas";
        }
        String resultado = waitlistService.entrarNaFila(user, optSession.get());
        if ("SUCESSO_FILA".equals(resultado)) {
            redirect.addFlashAttribute("sucesso",
                    "Você entrou na lista de espera. Se surgir vaga, será automaticamente inscrito.");
        } else {
            redirect.addFlashAttribute("erro", resultado);
        }
        return "redirect:/aluno/turmas";
    }

    // ---------- Histórico e Timer ----------
    @GetMapping("/check-ins")
    public String historico(@AuthenticationPrincipal User user, Model model) {
        List<CheckIn> checkins = checkInService.listarTodos(user);
        model.addAttribute("checkins", checkins);
        return "aluno/historico";
    }

    @GetMapping("/timer")
    public String timer() {
        return "aluno/timer";
    }

    // ---------- Cor da faixa na navbar ----------
    @ModelAttribute
    public void corFaixa(@AuthenticationPrincipal User user, Model model) {
        String cor = "#f8f9fa";
        if (user != null) {
            Faixa faixa = user.getFaixa();
            if (faixa != null) {
                switch (faixa) {
                    case BRANCA -> cor = "#f8f9fa";
                    case AZUL   -> cor = "#3498db";
                    case ROXA   -> cor = "#8e44ad";
                    case MARROM -> cor = "#795548";
                    case PRETA  -> cor = "#212121";
                }
            }
        }
        model.addAttribute("corFaixa", cor);
    }
}