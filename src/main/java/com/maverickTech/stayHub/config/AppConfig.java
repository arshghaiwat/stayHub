package com.maverickTech.stayHub.config;

import com.maverickTech.stayHub.dto.HotelDto;
import com.maverickTech.stayHub.entity.Hotel;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")
public class AppConfig {

    @Bean
    public ModelMapper modelMapper(){

        ModelMapper modelMapper = new ModelMapper();

        modelMapper.typeMap(HotelDto.class, Hotel.class)
                .addMappings(mapper ->
                        mapper.skip(Hotel::setHotelId)
                );

        return modelMapper;
    }

    @Bean
    public AuditorAwareImpl auditorAwareImpl(){
        return new AuditorAwareImpl();
    }
}
