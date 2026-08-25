package br.com.listacompras.security;

import java.util.UUID;

public record AuthenticatedUser(UUID id, String email) {}
