package com.triage.company.repository;

import com.triage.company.entities.morgue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface morguerepository extends JpaRepository<morgue, Long> {
}
