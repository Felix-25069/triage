package com.triage.company.events;

import com.triage.company.entities.Patient;
import org.springframework.context.ApplicationEvent;

public class PatientCreatedEvent extends ApplicationEvent {

    private final Patient patient;

    public PatientCreatedEvent(Object source, Patient patient) {
        super(source);
        this.patient = patient;
    }

    public Patient getPatient() {
        return patient;
    }
}
