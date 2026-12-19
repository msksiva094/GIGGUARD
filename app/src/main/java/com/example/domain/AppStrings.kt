package com.example.domain

import com.example.data.model.AppLanguage

data class GigGuardCopy(
    val dashboard: String,
    val earnings: String,
    val expenses: String,
    val analytics: String,
    val savings: String,
    val welfare: String,
    val emergency: String,
    val roadSafety: String,
    val protection: String,
    val assistant: String,
    val grievance: String,
    val profile: String,
    val settings: String,
    val todaysEarnings: String,
    val totalExpenses: String,
    val netEarnings: String,
    val weeklyEarnings: String,
    val savingsProgress: String,
    val addIncome: String,
    val addExpense: String,
    val viewAnalytics: String,
    val supportTicket: String,
    val demoBanner: String,
    val resetDemo: String,
    val tagline: String,
    val recentTransactions: String,
    val financialInsights: String
)

object AppStrings {
    private val english = GigGuardCopy(
        dashboard = "Dashboard",
        earnings = "Earnings",
        expenses = "Expenses",
        analytics = "Analytics",
        savings = "Savings",
        welfare = "Welfare Navigator",
        emergency = "Smart Rescue & SOS",
        roadSafety = "Road Safety & Weather",
        protection = "Vehicle & Protection",
        assistant = "AI Voice Assistant",
        grievance = "Grievance Center",
        profile = "Profile",
        settings = "Settings",
        todaysEarnings = "Today's Earnings",
        totalExpenses = "Total Expenses",
        netEarnings = "Actual Profit",
        weeklyEarnings = "Weekly Earnings",
        savingsProgress = "Savings Progress",
        addIncome = "Add Income",
        addExpense = "Add Expense",
        viewAnalytics = "Analytics",
        supportTicket = "Support Ticket",
        demoBanner = "Demo Data – Sample Information",
        resetDemo = "RESET DEMO",
        tagline = "Beyond Earnings, Towards Security.",
        recentTransactions = "Recent Transactions",
        financialInsights = "AI Financial Insights"
    )

    private val tamil = GigGuardCopy(
        dashboard = "முகப்பு",
        earnings = "வருமானம்",
        expenses = "செலவுகள்",
        analytics = "பகுப்பாய்வு",
        savings = "சேமிப்பு",
        welfare = "நலத்திட்டங்கள்",
        emergency = "அவசர உதவி / SOS",
        roadSafety = "சாலை & வானிலை",
        protection = "வாகனம் & பாதுகாப்பு",
        assistant = "AI குரல் உதவியாளர்",
        grievance = "புகார் மையம்",
        profile = "சுயவிவரம்",
        settings = "அமைப்புகள்",
        todaysEarnings = "இன்றைய வருமானம்",
        totalExpenses = "மொத்த செலவுகள்",
        netEarnings = "நிகர லாபம்",
        weeklyEarnings = "வார வருமானம்",
        savingsProgress = "சேமிப்பு முன்னேற்றம்",
        addIncome = "வருமானம் சேர்",
        addExpense = "செலவு சேர்",
        viewAnalytics = "பகுப்பாய்வு",
        supportTicket = "புகார் பதிவு",
        demoBanner = "மாதிரி தரவு – டெமோ தகவல்",
        resetDemo = "டெமோ மீட்டமை",
        tagline = "வருமானத்திற்கு அப்பால், பாதுகாப்பை நோக்கி.",
        recentTransactions = "சமீபத்திய பரிவர்த்தனைகள்",
        financialInsights = "AI நிதி நுண்ணறிவுகள்"
    )

    private val hindi = GigGuardCopy(
        dashboard = "डैशबोर्ड",
        earnings = "कमाई",
        expenses = "खर्च",
        analytics = "विश्लेषण",
        savings = "बचत",
        welfare = "कल्याण योजनाएं",
        emergency = "आपातकाल / SOS",
        roadSafety = "सड़क सुरक्षा व मौसम",
        protection = "वाहन व सुरक्षा",
        assistant = "AI वॉइस असिस्टेंट",
        grievance = "शिकायत केंद्र",
        profile = "प्रोफ़ाइल",
        settings = "सेटिंग्स",
        todaysEarnings = "आज की कमाई",
        totalExpenses = "कुल खर्च",
        netEarnings = "वास्तविक लाभ",
        weeklyEarnings = "साप्ताहिक कमाई",
        savingsProgress = "बचत प्रगति",
        addIncome = "कमाई जोड़ें",
        addExpense = "खर्च जोड़ें",
        viewAnalytics = "विश्लेषण",
        supportTicket = "शिकायत दर्ज",
        demoBanner = "डेमो डेटा – नमूना जानकारी",
        resetDemo = "डेमो रीसेट",
        tagline = "कमाई से आगे, सुरक्षा की ओर।",
        recentTransactions = "हालिया लेनदेन",
        financialInsights = "AI वित्तीय सुझाव"
    )

    private val tanglish = GigGuardCopy(
        dashboard = "Dashboard",
        earnings = "Varumanam",
        expenses = "Selavu",
        analytics = "Analytics",
        savings = "Semippu",
        welfare = "Nala Schemes",
        emergency = "Emergency / SOS",
        roadSafety = "Road & Weather",
        protection = "Bike & Safety",
        assistant = "AI Voice Assistant",
        grievance = "Grievance Center",
        profile = "Profile",
        settings = "Settings",
        todaysEarnings = "Innaiku Earnings",
        totalExpenses = "Total Selavu",
        netEarnings = "Actual Profit",
        weeklyEarnings = "Weekly Earnings",
        savingsProgress = "Semippu Progress",
        addIncome = "Income Ser",
        addExpense = "Selavu Ser",
        viewAnalytics = "Analytics",
        supportTicket = "Ticket Podu",
        demoBanner = "Demo Data – Sample Information",
        resetDemo = "RESET DEMO",
        tagline = "Beyond Earnings, Towards Security.",
        recentTransactions = "Recent Transactions",
        financialInsights = "AI Insights"
    )

    fun forLanguage(language: AppLanguage): GigGuardCopy =
        when (language) {
            AppLanguage.ENGLISH -> english
            AppLanguage.TAMIL -> tamil
            AppLanguage.HINDI -> hindi
            AppLanguage.TANGLISH -> tanglish
        }
}
