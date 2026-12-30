package com.br.smartdev.FatorR.api;

import java.util.UUID;

class ClientNotFoundException extends RuntimeException {

    ClientNotFoundException(UUID id) {
        super("Client not found: " + id);
    }
}
