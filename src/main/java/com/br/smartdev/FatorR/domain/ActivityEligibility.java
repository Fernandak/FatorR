package com.br.smartdev.FatorR.domain;

/**
 * Whether the assessed revenue is subject to Fator R, as declared by the
 * accountant. Eligibility is deliberately separate from the arithmetic:
 * the calculator never infers it from a chosen annex.
 */
public enum ActivityEligibility {
    ELIGIBLE,
    NOT_ELIGIBLE,
    MIXED_OR_UNKNOWN
}
