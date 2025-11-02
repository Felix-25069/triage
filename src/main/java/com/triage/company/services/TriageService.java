package com.triage.company.services;

import com.triage.company.entities.TriageCategory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TriageService {

    /**
     * Auto-categorize a patient using simplified START triage logic.
     * 
     * @param vitals      map of vital signs: respRate, pulse, canWalk, breathing
     * @param observations extra info like injuries
     * @return triage category
     */
    public TriageCategory autoCategorize(Map<String, Object> vitals, String observations) {
        if (vitals == null) {
            return TriageCategory.YELLOW; // default if no vitals
        }

        Boolean breathing = (Boolean) vitals.get("breathing");
        Boolean canWalk = (Boolean) vitals.get("canWalk");
        Integer respRate = (Integer) vitals.get("respRate");
        Integer pulse = (Integer) vitals.get("pulse");

        // START algorithm rules
        if (breathing != null && !breathing) {
            return TriageCategory.BLACK; // deceased
        }

        if (canWalk != null && canWalk) {
            return TriageCategory.GREEN; // walking wounded
        }

        if (respRate != null && respRate > 30) {
            return TriageCategory.RED; // immediate
        }

        if (pulse != null && pulse < 60) {
            return TriageCategory.RED; // shock
        }

        // Default fallback
        return TriageCategory.YELLOW; // delayed
    }
}
