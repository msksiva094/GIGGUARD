package com.example.domain

import com.example.data.model.EligibilityStatus
import com.example.data.model.WelfareScheme

data class EligibilityInput(
    val age: Int,
    val stateName: String,
    val annualIncome: Double,
    val isGigOrUnorganisedWorker: Boolean,
    val hasBankAccount: Boolean,
    val isIncomeTaxPayer: Boolean,
    val hasEshramCard: Boolean
)

data class EligibilityResult(
    val schemeId: String,
    val status: EligibilityStatus,
    val reasons: List<String>,
    val missingRequirements: List<String>
)

/**
 * Scheme-specific deterministic eligibility engine.
 * Evaluates each scheme against its OWN individual SchemeEligibilityRule.
 * Never guarantees government approval.
 */
object SchemeEligibilityEngine {

    fun evaluate(scheme: WelfareScheme, input: EligibilityInput): EligibilityResult {
        val rule = scheme.eligibilityRule
        val reasons = mutableListOf<String>()
        val missing = mutableListOf<String>()

        if (rule.isInformationalOnly) {
            return EligibilityResult(
                schemeId = scheme.id,
                status = EligibilityStatus.ADDITIONAL_VERIFICATION_REQUIRED,
                reasons = listOf(
                    rule.additionalConditionNote ?: "This entry is an official legislative/informational reference rather than a direct enrollment scheme."
                ),
                missingRequirements = listOf("Check official Gazette notifications for applicable state/central rules.")
            )
        }

        var hardFail = false
        var needsVerification = rule.requiresGovernmentDatabaseCheck

        // Age range check
        if (rule.minAge != null) {
            if (input.age < rule.minAge) {
                hardFail = true
                missing += "Minimum age requirement is ${rule.minAge} years (you entered ${input.age})."
            } else {
                reasons += "Age (${input.age}) meets minimum requirement (${rule.minAge}+ yrs)."
            }
        }
        if (rule.maxAge != null) {
            if (input.age > rule.maxAge) {
                hardFail = true
                missing += "Maximum entry age is ${rule.maxAge} years (you entered ${input.age})."
            } else {
                reasons += "Age (${input.age}) is within entry limit (up to ${rule.maxAge} yrs)."
            }
        }

        // State residency check
        if (!rule.requiredState.isNullOrBlank()) {
            if (!input.stateName.equals(rule.requiredState, ignoreCase = true)) {
                hardFail = true
                missing += "Requires residence/work in ${rule.requiredState} (profile state: ${input.stateName.ifBlank { "Not set" }})."
            } else {
                reasons += "State matches ${rule.requiredState} residency requirement."
            }
        } else {
            reasons += "Open across India (subject to state implementation)."
        }

        // Income limit check
        if (rule.maxAnnualIncome != null) {
            if (input.annualIncome > rule.maxAnnualIncome) {
                hardFail = true
                missing += "Annual income exceeds ₹${rule.maxAnnualIncome.toInt()} guideline limit."
            } else {
                reasons += "Annual income is within scheme threshold."
            }
        }

        // Occupation check
        if (rule.requiresGigOrUnorganisedWork) {
            if (!input.isGigOrUnorganisedWorker) {
                hardFail = true
                missing += "Designated for unorganised, gig, or platform workers."
            } else {
                reasons += "Gig/platform worker status matches occupational scope."
            }
        }

        // Bank account check
        if (rule.requiresBankAccount) {
            if (!input.hasBankAccount) {
                hardFail = true
                missing += "Requires an active savings bank account."
            } else {
                reasons += "Active savings bank account available."
            }
        }

        // Income tax payer exclusion
        if (rule.excludesIncomeTaxPayers && input.isIncomeTaxPayer) {
            hardFail = true
            missing += "Income tax payers are excluded from joining this scheme under current rules."
        } else if (rule.excludesIncomeTaxPayers) {
            reasons += "Non-income-tax-payer criterion satisfied."
        }

        // Additional verification notes
        if (rule.requiresGovernmentDatabaseCheck) {
            missing += "Official government database / portal verification is required to confirm final eligibility."
        }
        if (!rule.additionalConditionNote.isNullOrBlank()) {
            reasons += rule.additionalConditionNote
        }

        if (scheme.id == "tn_gig_welfare_board" && input.hasEshramCard) {
            reasons += "Your e-Shram registration may serve as helpful supporting ID."
        }

        val status = when {
            hardFail -> EligibilityStatus.NOT_ELIGIBLE
            needsVerification -> EligibilityStatus.ADDITIONAL_VERIFICATION_REQUIRED
            else -> EligibilityStatus.LIKELY_ELIGIBLE
        }

        return EligibilityResult(
            schemeId = scheme.id,
            status = status,
            reasons = reasons,
            missingRequirements = missing
        )
    }
}
