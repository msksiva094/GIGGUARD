package com.example.data.model

object EmergencyCatalog {
    val helplines: List<EmergencyHelpline> = listOf(
        EmergencyHelpline(
            id = "erss_112",
            title = "National Emergency Helpline (ERSS)",
            number = "112",
            description = "Unified pan-India emergency number for Police, Fire, and Medical assistance.",
            scope = "Pan-India · Official Emergency Service"
        ),
        EmergencyHelpline(
            id = "ambulance_108",
            title = "Emergency Medical & Ambulance",
            number = "108",
            description = "Emergency ambulance response service available across most Indian states.",
            scope = "State-Operated · Medical Emergency"
        ),
        EmergencyHelpline(
            id = "police_100",
            title = "Police Emergency Control Room",
            number = "100",
            description = "Immediate law-enforcement assistance for road safety incidents or personal threats.",
            scope = "Pan-India · Police"
        ),
        EmergencyHelpline(
            id = "highway_1033",
            title = "National Highway Helpline (NHAI)",
            number = "1033",
            description = "24x7 emergency assistance for road accidents or breakdowns on National Highways.",
            scope = "National Highways · Road Assistance"
        ),
        EmergencyHelpline(
            id = "cyber_1930",
            title = "National Cyber Crime Helpline",
            number = "1930",
            description = "Report UPI, digital wallet, or payout-related online financial fraud immediately.",
            scope = "Ministry of Home Affairs · Financial Fraud"
        )
    )

    val guidanceItems: List<SafetyGuidanceItem> = listOf(
        SafetyGuidanceItem(
            id = "road_accident_steps",
            title = "Road Accident Immediate Guidance",
            summary = "Key safety steps if you or a fellow gig worker experience a traffic incident while on duty.",
            category = "Accident Support",
            steps = listOf(
                "Move to a safe area away from oncoming traffic if physically able to do so.",
                "Dial 112 or 108 immediately for medical help; inform a trusted personal emergency contact.",
                "Under India's Good Samaritan Guidelines (Motor Vehicles Act), bystanders helping accident victims are protected from legal harassment.",
                "Keep a photo of your Driving License, RC, Insurance copy, and e-Shram UAN accessible for hospital admission.",
                "Report the incident through your work platform's official in-app SOS or partner support line once safe."
            )
        ),
        SafetyGuidanceItem(
            id = "medical_assistance_info",
            title = "Medical & Hospital Assistance Information",
            summary = "Preparation checklist to reduce delays during urgent hospital care.",
            category = "Medical Assistance",
            steps = listOf(
                "Government district hospitals and Primary Health Centres provide emergency stabilization.",
                "If enrolled in Ayushman Bharat (PM-JAY) or state health insurance, ask for the Ayushman Mitra / Insurance Help Desk with your Aadhaar/card.",
                "Check whether your active gig platform offers optional on-duty accident insurance coverage in your partner app.",
                "Retain all hospital bills, discharge summaries, and FIR/accident memos if submitting an insurance claim later."
            )
        ),
        SafetyGuidanceItem(
            id = "worker_safety_checklist",
            title = "Daily Shift Safety & Financial Protection",
            summary = "Practical habits for delivery partners and ride-sharing drivers.",
            category = "Worker Safety",
            steps = listOf(
                "Wear a certified helmet and keep reflective gear visible during night or monsoon shifts.",
                "Never share OTPs, UPI PINs, or partner account passwords with callers claiming to be customer support.",
                "Log work hours and shift expenses daily in GigGuard to spot unsafe fatigue levels or declining net pay.",
                "Keep at least 2 trusted personal emergency contacts saved below for rapid dialing."
            )
        )
    )
}
