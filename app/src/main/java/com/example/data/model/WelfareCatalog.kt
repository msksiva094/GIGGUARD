package com.example.data.model

object TamilNaduWelfareBoardInfo {
    const val BOARD_NAME = "Tamil Nadu Platform-Based Gig Workers Welfare Board"
    const val DEPARTMENT = "Labour Welfare and Skill Development Department, Government of Tamil Nadu"
    const val OFFICIAL_PORTAL = "https://tnuwwb.tn.gov.in"
    const val LABOUR_DEPT_PORTAL = "https://labour.tn.gov.in"
    const val OFFICIAL_GUIDELINES_URL = "https://tnuwwb.tn.gov.in"
    const val VERIFICATION_DATE = "2026-11"
    val highlights = listOf(
        "Dedicated state welfare board established by the Government of Tamil Nadu for platform-based gig workers.",
        "Separate from central government schemes — administered under the Tamil Nadu Unorganised Workers Welfare Board portal.",
        "Covers eligible gig workers residing and working in Tamil Nadu upon verified registration."
    )
    val offlineInstructions = "Workers who need help with online registration can visit the nearest District Labour Office (Assistant Commissioner of Labour – Social Security Scheme) or an e-Sevai centre in Tamil Nadu."
    val verifiedContactNote = "Official helpline/office contact details must be checked directly on tnuwwb.tn.gov.in for your district."
}

object WelfareCatalog {
    // Preserves ALL 8 original scheme IDs verbatim with enriched scalable metadata and unique eligibility rules.
    val schemes: List<WelfareScheme> = listOf(
        WelfareScheme(
            id = "eshram_nduw",
            name = "e-Shram Portal (National Database of Unorganised Workers)",
            category = WelfareCategory.WORKER_REGISTRATION,
            description = "Official national registration portal by the Ministry of Labour & Employment for unorganised workers, including gig and platform workers, providing a Universal Account Number (UAN).",
            eligibility = "Unorganised workers aged 16–59 years who are not members of EPFO or ESIC. Gig and platform workers can register under relevant occupational categories.",
            benefits = "Issues a 12-digit e-Shram UAN card facilitating discovery and portability of eligible central and state social security schemes.",
            requiredDocuments = listOf(
                "Aadhaar number",
                "Aadhaar-linked active mobile number",
                "Savings bank account details with IFSC code"
            ),
            applicationProcess = "Self-register online at eshram.gov.in using Aadhaar OTP verification, or visit a nearby Common Service Centre (CSC).",
            officialSource = "Ministry of Labour & Employment, Government of India",
            officialUrl = "https://eshram.gov.in",
            verificationRequired = false,
            department = "Ministry of Labour & Employment, Government of India",
            guidelinesUrl = "https://eshram.gov.in",
            applicationMethod = ApplicationMethod.HYBRID,
            offlineInstructions = "Visit any authorized Common Service Centre (CSC) with Aadhaar card, linked phone, and bank passbook.",
            state = "Central (All India)",
            verificationStatus = VerificationStatus.VERIFIED_PORTAL,
            sourceUrl = "https://eshram.gov.in",
            lastVerifiedDate = "2026-11",
            documentSpecs = listOf(
                SchemeDocumentSpec("Aadhaar Card / Number", isMandatory = true, note = "Must match name and date of birth"),
                SchemeDocumentSpec("Aadhaar-linked Active Mobile Number", isMandatory = true, note = "Required for OTP verification"),
                SchemeDocumentSpec("Savings Bank Account & IFSC", isMandatory = true, note = "Bank passbook or cancelled cheque"),
                SchemeDocumentSpec("Nominee Details", isMandatory = false, note = "Recommended for portability benefits")
            ),
            eligibilityRule = SchemeEligibilityRule(
                minAge = 16,
                maxAge = 59,
                requiresBankAccount = true,
                requiresGigOrUnorganisedWork = true,
                additionalConditionNote = "Applicant must NOT be an active member of EPFO or ESIC, and must not be an income tax payer under applicable portal rules."
            ),
            officialContact = "e-Shram Helpdesk: check eshram.gov.in for current toll-free number"
        ),
        WelfareScheme(
            id = "pmsby_accident",
            name = "Pradhan Mantri Suraksha Bima Yojana (PMSBY)",
            category = WelfareCategory.ACCIDENT_ASSISTANCE,
            description = "Government-backed personal accident insurance scheme offering annual renewable coverage for accidental death and disability through participating banks.",
            eligibility = "Individuals aged 18 to 70 years holding an individual savings bank or post office account with auto-debit consent.",
            benefits = "Provides accidental death and disability cover as per current Jan Suraksha scheme guidelines. Confirm current annual premium and exact claim terms with your bank.",
            requiredDocuments = listOf(
                "Active savings bank account",
                "Aadhaar / KYC verification at bank",
                "Nominee details & auto-debit consent form"
            ),
            applicationProcess = "Enroll through your bank branch, internet banking, mobile banking app, or via official Jan Suraksha portal guidance.",
            officialSource = "Department of Financial Services (Jan Suraksha), Govt. of India",
            officialUrl = "https://jansuraksha.gov.in",
            verificationRequired = true,
            verificationNote = "Verify current premium rate, coverage terms, and renewal schedule directly with your bank or jansuraksha.gov.in.",
            department = "Department of Financial Services, Ministry of Finance, Govt. of India",
            guidelinesUrl = "https://jansuraksha.gov.in/Forms-PMSBY.aspx",
            applicationMethod = ApplicationMethod.BANK_OR_CSC,
            offlineInstructions = "Submit the PMSBY consent-cum-declaration form at your savings bank or post office branch.",
            state = "Central (All India)",
            verificationStatus = VerificationStatus.VERIFICATION_REQUIRED,
            sourceUrl = "https://jansuraksha.gov.in",
            lastVerifiedDate = "2026-11",
            documentSpecs = listOf(
                SchemeDocumentSpec("Active Savings Bank / Post Office Account", isMandatory = true),
                SchemeDocumentSpec("Aadhaar / Bank KYC", isMandatory = true),
                SchemeDocumentSpec("Nominee Details & Auto-Debit Consent", isMandatory = true)
            ),
            eligibilityRule = SchemeEligibilityRule(
                minAge = 18,
                maxAge = 70,
                requiresBankAccount = true,
                requiresGigOrUnorganisedWork = false,
                additionalConditionNote = "Annual auto-debit consent is required before the May 31 renewal cycle."
            ),
            officialContact = "Contact your participating bank branch or visit jansuraksha.gov.in"
        ),
        WelfareScheme(
            id = "ayushman_pmjay",
            name = "Ayushman Bharat – PM-JAY",
            category = WelfareCategory.HEALTH_SUPPORT,
            description = "National public health assurance scheme providing cashless secondary and tertiary hospitalisation cover at empanelled public and private hospitals for eligible families.",
            eligibility = "Eligibility is determined by official government socio-economic criteria (SECC / state-verified databases). Workers must check eligibility on the official beneficiary portal.",
            benefits = "Cashless hospitalisation coverage at empanelled hospitals for listed medical procedures for verified eligible beneficiaries.",
            requiredDocuments = listOf(
                "Aadhaar card or valid government photo ID",
                "Ration card / Family ID (as required by state)",
                "Mobile number for beneficiary verification"
            ),
            applicationProcess = "Check eligibility at beneficiary.nha.gov.in or pmjay.gov.in, or visit an empanelled hospital Ayushman Mitra desk.",
            officialSource = "National Health Authority (NHA), Govt. of India",
            officialUrl = "https://pmjay.gov.in",
            verificationRequired = true,
            verificationNote = "Verification Required: Individual eligibility must be confirmed via the official NHA Beneficiary Portal.",
            department = "National Health Authority (NHA), Ministry of Health & Family Welfare",
            guidelinesUrl = "https://beneficiary.nha.gov.in",
            applicationMethod = ApplicationMethod.HYBRID,
            offlineInstructions = "Visit an empanelled hospital Ayushman Mitra desk or CSC with your Aadhaar card and Ration Card / Family ID.",
            state = "Central (State-Integrated)",
            verificationStatus = VerificationStatus.VERIFICATION_REQUIRED,
            sourceUrl = "https://pmjay.gov.in",
            lastVerifiedDate = "2026-11",
            documentSpecs = listOf(
                SchemeDocumentSpec("Aadhaar Card / Government Photo ID", isMandatory = true),
                SchemeDocumentSpec("Ration Card / Family ID", isMandatory = true, note = "As required by your state database"),
                SchemeDocumentSpec("Active Mobile Number", isMandatory = true, note = "For e-KYC OTP verification")
            ),
            eligibilityRule = SchemeEligibilityRule(
                minAge = null,
                maxAge = null,
                requiresGigOrUnorganisedWork = false,
                requiresGovernmentDatabaseCheck = true,
                additionalConditionNote = "Eligibility cannot be self-certified; family must appear in official SECC / state-verified PM-JAY databases (or state equivalent such as CMCHIS in Tamil Nadu)."
            ),
            officialContact = "Verify helpline & state status at pmjay.gov.in"
        ),
        WelfareScheme(
            id = "pmjjby_life",
            name = "Pradhan Mantri Jeevan Jyoti Bima Yojana (PMJJBY)",
            category = WelfareCategory.SOCIAL_SECURITY,
            description = "Government-backed one-year renewable life insurance scheme offering life cover for bank account holders.",
            eligibility = "Savings bank or post office account holders aged 18 to 50 years who give consent for annual auto-debit.",
            benefits = "Provides term life cover payable to the nominee upon death due to any reason, subject to official lien period and policy rules.",
            requiredDocuments = listOf(
                "Savings bank account with KYC completed",
                "Aadhaar card linked to account",
                "Nominee details"
            ),
            applicationProcess = "Apply through your bank branch or banking app under Government Insurance Schemes.",
            officialSource = "Department of Financial Services (Jan Suraksha), Govt. of India",
            officialUrl = "https://jansuraksha.gov.in",
            verificationRequired = true,
            verificationNote = "Verification Required: Confirm latest annual premium and enrollment window with your bank.",
            department = "Department of Financial Services, Ministry of Finance, Govt. of India",
            guidelinesUrl = "https://jansuraksha.gov.in/Forms-PMJJBY.aspx",
            applicationMethod = ApplicationMethod.BANK_OR_CSC,
            offlineInstructions = "Submit the PMJJBY enrollment and auto-debit consent form at your bank branch.",
            state = "Central (All India)",
            verificationStatus = VerificationStatus.VERIFICATION_REQUIRED,
            sourceUrl = "https://jansuraksha.gov.in",
            lastVerifiedDate = "2026-11",
            documentSpecs = listOf(
                SchemeDocumentSpec("KYC-Verified Savings Bank Account", isMandatory = true),
                SchemeDocumentSpec("Aadhaar Card Linked to Bank", isMandatory = true),
                SchemeDocumentSpec("Nominee Details & Consent Form", isMandatory = true)
            ),
            eligibilityRule = SchemeEligibilityRule(
                minAge = 18,
                maxAge = 50,
                requiresBankAccount = true,
                requiresGigOrUnorganisedWork = false,
                additionalConditionNote = "Enrollment is allowed up to age 50 (cover may continue up to age 55 with continuous renewal per official rules)."
            ),
            officialContact = "Contact your participating bank branch or visit jansuraksha.gov.in"
        ),
        WelfareScheme(
            id = "atal_pension_yojana",
            name = "Atal Pension Yojana (APY)",
            category = WelfareCategory.SOCIAL_SECURITY,
            description = "Voluntary pension scheme focused on workers in the unorganised sector to build long-term retirement income security.",
            eligibility = "Indian citizens aged 18 to 40 years with a savings bank account who are not income tax payers (per updated official eligibility rules).",
            benefits = "Provides a defined monthly pension after age 60 depending on chosen contribution tier and entry age.",
            requiredDocuments = listOf(
                "Savings bank / Post Office account",
                "Aadhaar & mobile number",
                "Nominee details"
            ),
            applicationProcess = "Enroll through your bank branch, net banking, or official PFRDA / eNPS channels.",
            officialSource = "Pension Fund Regulatory and Development Authority (PFRDA)",
            officialUrl = "https://npscra.nsdl.co.in",
            verificationRequired = true,
            verificationNote = "Verification Required: Check exact monthly contribution chart and current eligibility conditions on PFRDA / bank portal.",
            department = "Pension Fund Regulatory and Development Authority (PFRDA)",
            guidelinesUrl = "https://www.pfrda.org.in",
            applicationMethod = ApplicationMethod.HYBRID,
            offlineInstructions = "Visit your savings bank or post office branch and fill the APY Subscriber Registration Form.",
            state = "Central (All India)",
            verificationStatus = VerificationStatus.VERIFICATION_REQUIRED,
            sourceUrl = "https://npscra.nsdl.co.in",
            lastVerifiedDate = "2026-11",
            documentSpecs = listOf(
                SchemeDocumentSpec("Savings Bank / Post Office Account", isMandatory = true),
                SchemeDocumentSpec("Aadhaar Card", isMandatory = true),
                SchemeDocumentSpec("Active Mobile Number", isMandatory = true),
                SchemeDocumentSpec("Spouse / Nominee Details", isMandatory = true)
            ),
            eligibilityRule = SchemeEligibilityRule(
                minAge = 18,
                maxAge = 40,
                requiresBankAccount = true,
                excludesIncomeTaxPayers = true,
                requiresGigOrUnorganisedWork = false,
                additionalConditionNote = "Income tax payers are not eligible to join APY (as per official government notification effective October 2022)."
            ),
            officialContact = "Verify details via PFRDA / bank portal (npscra.nsdl.co.in)"
        ),
        WelfareScheme(
            id = "tn_gig_welfare_board",
            name = "Tamil Nadu Platform-Based Gig Workers Welfare Board",
            category = WelfareCategory.GOVERNMENT_SCHEMES,
            description = "State welfare board established by the Government of Tamil Nadu to register platform-based gig workers and facilitate access to state welfare assistance.",
            eligibility = "Platform-based gig workers residing and working in Tamil Nadu, subject to state labour department registration criteria.",
            benefits = "State welfare board membership for eligible assistance programmes announced by the Tamil Nadu Labour Welfare Department.",
            requiredDocuments = listOf(
                "Aadhaar card & Tamil Nadu residence proof",
                "Active work platform partner ID / proof of gig engagement",
                "Bank account passbook copy & passport photo"
            ),
            applicationProcess = "Register online through the Tamil Nadu Unorganised Workers Welfare Board portal.",
            officialSource = "Labour Welfare and Skill Development Department, Govt. of Tamil Nadu",
            officialUrl = "https://tnuwwb.tn.gov.in",
            verificationRequired = true,
            verificationNote = "Verification Required: Specific state benefit amounts, renewal rules, and active schemes must be verified on tnuwwb.tn.gov.in.",
            department = "Labour Welfare and Skill Development Department, Govt. of Tamil Nadu",
            guidelinesUrl = "https://tnuwwb.tn.gov.in",
            applicationMethod = ApplicationMethod.HYBRID,
            offlineInstructions = TamilNaduWelfareBoardInfo.offlineInstructions,
            state = "Tamil Nadu",
            verificationStatus = VerificationStatus.VERIFICATION_REQUIRED,
            sourceUrl = "https://tnuwwb.tn.gov.in",
            lastVerifiedDate = "2026-11",
            documentSpecs = listOf(
                SchemeDocumentSpec("Aadhaar Card", isMandatory = true),
                SchemeDocumentSpec("Tamil Nadu Residence / Address Proof", isMandatory = true),
                SchemeDocumentSpec("Active Platform Partner ID / Work Proof", isMandatory = true, note = "Swiggy/Zomato/Uber/etc. active partner ID or payout screenshot"),
                SchemeDocumentSpec("Bank Passbook Copy", isMandatory = true),
                SchemeDocumentSpec("Passport-size Photograph", isMandatory = true),
                SchemeDocumentSpec("e-Shram UAN Card", isMandatory = false, note = "Helpful supplementary ID if already registered")
            ),
            eligibilityRule = SchemeEligibilityRule(
                minAge = 18,
                maxAge = 60,
                requiredState = "Tamil Nadu",
                requiresBankAccount = true,
                requiresGigOrUnorganisedWork = true,
                additionalConditionNote = "Must actively work for a platform-based aggregator or gig service operating in Tamil Nadu."
            ),
            officialContact = "Tamil Nadu Unorganised Workers Welfare Board — tnuwwb.tn.gov.in"
        ),
        WelfareScheme(
            id = "social_security_code_2020",
            name = "Code on Social Security, 2020 – Gig & Platform Workers",
            category = WelfareCategory.LABOUR_RESOURCES,
            description = "Official legislative framework in India that formally defines 'gig worker' and 'platform worker' and provides a statutory basis for social security schemes.",
            eligibility = "Applies to gig workers and platform workers as notified under central and state rules framed under the Code.",
            benefits = "Provides legal recognition of gig and platform work outside traditional employer-employee relationships for future social security framing.",
            requiredDocuments = listOf(
                "No direct application — informational labour law reference",
                "Track official notifications via Ministry of Labour & Employment"
            ),
            applicationProcess = "Read official Gazette notifications and updates published by the Ministry of Labour & Employment.",
            officialSource = "Ministry of Labour & Employment, Government of India",
            officialUrl = "https://labour.gov.in",
            verificationRequired = true,
            verificationNote = "Verification Required: Check current implementation date and notified central/state rules on labour.gov.in.",
            department = "Ministry of Labour & Employment, Government of India",
            guidelinesUrl = "https://labour.gov.in",
            applicationMethod = ApplicationMethod.INFORMATIONAL,
            offlineInstructions = "Reference legislation — no direct enrollment form. Track updates through official Gazette notifications.",
            state = "Central (All India)",
            verificationStatus = VerificationStatus.VERIFICATION_PENDING,
            sourceUrl = "https://labour.gov.in",
            lastVerifiedDate = "2026-11",
            documentSpecs = listOf(
                SchemeDocumentSpec("No document required (Informational reference)", isMandatory = false)
            ),
            eligibilityRule = SchemeEligibilityRule(
                isInformationalOnly = true,
                additionalConditionNote = "Statutory law reference defining gig & platform workers. Benefit schemes depend on notified rules."
            ),
            officialContact = "Ministry of Labour & Employment — labour.gov.in"
        ),
        WelfareScheme(
            id = "jansamarth_financial",
            name = "JanSamarth Portal – Credit-Linked Govt Schemes",
            category = WelfareCategory.FINANCIAL_ASSISTANCE,
            description = "National digital portal connecting citizens and self-employed workers directly with lenders for government credit-linked financial schemes.",
            eligibility = "Varies by specific scheme (livelihood, micro-enterprise, or street/self-employed categories). Portal includes an official eligibility checker.",
            benefits = "Centralized transparent application tracking for eligible government-backed livelihood or micro-credit schemes without intermediaries.",
            requiredDocuments = listOf(
                "Aadhaar & PAN card",
                "Bank account statements",
                "Work / income proof as required by selected scheme"
            ),
            applicationProcess = "Visit jansamarth.in, answer the eligibility questionnaire, and apply directly to participating banks.",
            officialSource = "Ministry of Finance, Government of India",
            officialUrl = "https://www.jansamarth.in",
            verificationRequired = true,
            verificationNote = "Verification Required: Loan terms, subsidy applicability, and eligibility depend on individual scheme assessment.",
            department = "Department of Financial Services, Ministry of Finance, Govt. of India",
            guidelinesUrl = "https://www.jansamarth.in",
            applicationMethod = ApplicationMethod.ONLINE,
            offlineInstructions = "After checking eligibility online, participating bank branches can assist with final documentation.",
            state = "Central (All India)",
            verificationStatus = VerificationStatus.VERIFICATION_REQUIRED,
            sourceUrl = "https://www.jansamarth.in",
            lastVerifiedDate = "2026-11",
            documentSpecs = listOf(
                SchemeDocumentSpec("Aadhaar Card", isMandatory = true),
                SchemeDocumentSpec("PAN Card", isMandatory = true),
                SchemeDocumentSpec("Bank Account Statements", isMandatory = true),
                SchemeDocumentSpec("Work / Income Proof", isMandatory = false, note = "Required depending on selected credit scheme")
            ),
            eligibilityRule = SchemeEligibilityRule(
                minAge = 18,
                requiresBankAccount = true,
                requiresGovernmentDatabaseCheck = true,
                requiresGigOrUnorganisedWork = false,
                additionalConditionNote = "Each credit-linked scheme on JanSamarth applies its own income and lender underwriting criteria."
            ),
            officialContact = "Check portal support at jansamarth.in"
        )
    )
}
