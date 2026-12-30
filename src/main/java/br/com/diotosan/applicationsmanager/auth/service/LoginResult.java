package br.com.diotosan.applicationsmanager.auth.service;

import java.util.UUID;

public sealed interface LoginResult {
    record Accepted(UUID userId) implements LoginResult{
    }

    record ReactivationRequired(UUID userId) implements LoginResult{}
}
