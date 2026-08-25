package br.com.listacompras.service;

import br.com.listacompras.domain.User;
import br.com.listacompras.repository.UserRepository;
import br.com.listacompras.security.AuthenticatedUser;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UserRepository users;

    public CurrentUserService(UserRepository users) {
        this.users = users;
    }

    public User currentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        AuthenticatedUser authenticated = (AuthenticatedUser) principal;
        return users.findById(authenticated.id()).orElseThrow();
    }
}
