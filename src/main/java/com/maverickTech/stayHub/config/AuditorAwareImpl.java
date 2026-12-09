package com.maverickTech.stayHub.config;

import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String> {

    //read logged-in name from security context and return it

    @Override
    public Optional<String> getCurrentAuditor(){
        return Optional.of("system");
    }

}
