package com.maverickTech.stayHub.config;

import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String>{

    //we'll add the role based logic here
    // to return the current user based on the role of the user.
    // For now, we are returning a static value.

    @Override
    public Optional<String> getCurrentAuditor(){
        return Optional.of("system");
    }
}
