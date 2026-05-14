package com.flexa.jiujitsu.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User salvar(User user) {
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        return userRepository.save(user);
    }

    // Busca por email
    public Optional<User> buscarPorEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Verifica se email já existe
    public boolean emailJaExiste(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public boolean verificarSenhaAtual(User user, String senhaAtual) {
        return passwordEncoder.matches(senhaAtual, user.getPasswordHash());
    }

    public void alterarSenha(User user, String novaSenha) {
        user.setPasswordHash(passwordEncoder.encode(novaSenha));
        userRepository.save(user);
    }
    
    public List<User> listarTodos() {
        return userRepository.findAll();
    }
    
    public Optional<User> buscarPorId(Long id) {
        return userRepository.findById(id);
    }
    
    public List<User> buscarPorTermo(String termo) {
        if (termo == null || termo.isBlank()) {
            return userRepository.findAll();
        }
        return userRepository.buscarPorTermo(termo.trim());
    }

    public void toggleAtivo(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setActive(!user.getActive());
        userRepository.save(user);
    }
    
    public long contarAtivos() {
        return userRepository.countByActiveTrue();
    }

    public String resetarSenha(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        String novaSenha = "mudar123"; // ou gerar aleatória com UUID.randomUUID().toString().substring(0, 8)
        user.setPasswordHash(passwordEncoder.encode(novaSenha));
        userRepository.save(user);
        return novaSenha;
    }
}