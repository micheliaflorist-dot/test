package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "programs")
data class Program(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String, // VITAL_CARE, MEDICAL_CARE, PREMIER_HEALTH
    val name: String,
    val tagline: String,
    val description: String,
    val minAmount: Double,
    val maxAmount: Double,
    val periodWeeks: Int = 17, // 17 weeks
    val profitPercent: Double = 7.0, // 7%
    val profitIntervalDays: Int = 7, // 7 days (Vital), 5 days (Medical), 3 days (Premier Health)
    val periodMonths: Int = 4, // approx 4 months (17 weeks)
    val estimatedReturnRate: Double = 7.0, // profit rate per payout
    val benefits: String, // Semicolon-separated benefits list
    val terms: String, // Semicolon-separated terms list
    val isAvailable: Boolean = true,
    val priority: Int = 1,
    val drawableName: String = "img_vital_care"
) {
    fun getBenefitsList(): List<String> = benefits.split(";").map { it.trim() }.filter { it.isNotEmpty() }
    fun getTermsList(): List<String> = terms.split(";").map { it.trim() }.filter { it.isNotEmpty() }

    // Helper calculations
    fun getTotalPayoutCycles(): Int {
        val totalDays = periodWeeks * 7 // 17 * 7 = 119 days
        return if (profitIntervalDays > 0) totalDays / profitIntervalDays else 1
    }

    fun getTotalEstimatedProfit(investmentAmount: Double): Double {
        val profitPerCycle = investmentAmount * (profitPercent / 100.0)
        return profitPerCycle * getTotalPayoutCycles()
    }

    fun getProfitPerCycle(investmentAmount: Double): Double {
        return investmentAmount * (profitPercent / 100.0)
    }

    fun getIntervalLabel(): String {
        return when (profitIntervalDays) {
            7 -> "Setiap 7 Hari"
            5 -> "Setiap 5 Hari"
            3 -> "Setiap 3 Hari"
            else -> "Setiap $profitIntervalDays Hari"
        }
    }
}

