package com.maverickTech.stayHub.repository;

import com.maverickTech.stayHub.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, Long> {
}