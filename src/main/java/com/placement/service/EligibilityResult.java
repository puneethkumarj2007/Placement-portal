package com.placement.service;

import java.util.List;

/** Result of an eligibility check: eligible when there are no failure reasons. */
public class EligibilityResult {
    private final List<String> reasons;

    public EligibilityResult(List<String> reasons) { this.reasons = reasons; }
    public boolean isEligible() { return reasons.isEmpty(); }
    public List<String> getReasons() { return reasons; }
}
