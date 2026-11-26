package com.example.ai

import android.util.Log
import com.example.engine.BudgetEngine
import com.example.model.ChallengeChoice
import com.example.model.DecisionComparison
import com.example.model.DecisionOption
import com.example.model.HouseholdChallenge
import com.example.model.RiskLevel
import com.example.model.RoomCategory
import com.example.model.SimulationState
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

sealed interface AiOutcome<out T> {
    data class Success<T>(val data: T) : AiOutcome<T>
    data class Error<T>(val message: String, val fallback: T) : AiOutcome<T>
}

class GeminiBudgetService {

    companion object {
        private const val TAG = "GeminiBudgetService"
        private const val PRIMARY_MODEL = "gemini-3.8-flash"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    }

    private val challengeSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "عنوان التحدي المنزلي بالعربية"),
            "description" to Schema.string(description = "وصف مختصر وواقعي للحدث المنزلي وتأثيره"),
            "targetRoom" to Schema.enumeration(
                values = listOf("KITCHEN", "LIVING_ROOM", "GARAGE", "STUDY", "VAULT"),
                description = "الغرفة المتأثرة بالحدث"
            ),
            "choices" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "عنوان الخيار الاستراتيجي بالعربية"),
                        "description" to Schema.string(description = "شرح مختصر لتبعات الخيار"),
                        "impactAmount" to Schema.double(description = "المبلغ المالي بالريال السعودي كرقم موجب"),
                        "impactType" to Schema.enumeration(
                            values = listOf("EXPENSE", "SAVINGS", "INCOME"),
                            description = "نوع الأثر المالي"
                        ),
                        "targetRoom" to Schema.enumeration(
                            values = listOf("KITCHEN", "LIVING_ROOM", "GARAGE", "STUDY", "VAULT"),
                            description = "الغرفة التي يُسجل فيها الأثر"
                        ),
                        "healthDelta" to Schema.integer(description = "تغير نقاط الصحة المالية من -15 إلى +15")
                    )
                ),
                description = "ثلاثة خيارات استراتيجية بالضبط"
            )
        )
    )

    private val decisionSchema = Schema.obj(
        properties = mapOf(
            "optionA" to Schema.obj(
                properties = mapOf(
                    "title" to Schema.string(description = "عنوان الخيار الأول بالعربية"),
                    "monthlyImpact" to Schema.double(description = "التكلفة الشهرية الإضافية بالريال السعودي"),
                    "savingsDelayMonths" to Schema.integer(description = "عدد أشهر تأخير أهداف الادخار"),
                    "riskLevel" to Schema.enumeration(
                        values = listOf("LOW", "MEDIUM", "HIGH"),
                        description = "مستوى المخاطرة"
                    ),
                    "pros" to Schema.array(items = Schema.string(), description = "نقطتان إيجابيتان"),
                    "cons" to Schema.array(items = Schema.string(), description = "نقطتان سلبيتان")
                )
            ),
            "optionB" to Schema.obj(
                properties = mapOf(
                    "title" to Schema.string(description = "عنوان الخيار الثاني بالعربية"),
                    "monthlyImpact" to Schema.double(description = "التكلفة الشهرية الإضافية بالريال السعودي"),
                    "savingsDelayMonths" to Schema.integer(description = "عدد أشهر تأخير أهداف الادخار"),
                    "riskLevel" to Schema.enumeration(
                        values = listOf("LOW", "MEDIUM", "HIGH"),
                        description = "مستوى المخاطرة"
                    ),
                    "pros" to Schema.array(items = Schema.string(), description = "نقطتان إيجابيتان"),
                    "cons" to Schema.array(items = Schema.string(), description = "نقطتان سلبيتان")
                )
            ),
            "recommendedOption" to Schema.enumeration(
                values = listOf("A", "B"),
                description = "الحرف الموصى به بناءً على ميزانية الأسرة"
            ),
            "verdict" to Schema.string(description = "الحكم التحليلي النهائي بالعربية مع ذكر الأرقام الفعلية للأسرة")
        )
    )

    private val primaryChallengeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = challengeSchema
                temperature = 0.7f
            }
        )
    }

    private val liteChallengeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = challengeSchema
                temperature = 0.7f
            }
        )
    }

    private val primaryDecisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = decisionSchema
                temperature = 0.4f
            }
        )
    }

    private val liteDecisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = decisionSchema
                temperature = 0.4f
            }
        )
    }

    private fun isQuotaOrRateLimitError(e: Exception): Boolean {
        val msg = (e.message ?: "") + " " + (e.localizedMessage ?: "")
        return msg.contains("quota", ignoreCase = true) ||
            msg.contains("rate", ignoreCase = true) ||
            msg.contains("429", ignoreCase = true) ||
            msg.contains("resource_exhausted", ignoreCase = true) ||
            msg.contains("limit", ignoreCase = true)
    }

    private fun formatFriendlyError(e: Exception): String {
        return when {
            e is TimeoutCancellationException ->
                "انتهت مهلة الاتصال بالذكاء الاصطناعي. تم تجهيز تحليل بديل محسوب من ميزانيتك الحالية."
            isQuotaOrRateLimitError(e) ->
                "تم بلوغ الحد المسموح لطلبات Gemini في هذه المنطقة/الدقيقة لهذا المشروع. تم تفعيل المحلل المالي المحلي المبني على أرقامك الفعلية، ويمكنك إعادة المحاولة بعد دقيقة."
            else ->
                "تعذر الاتصال بخدمة الذكاء الاصطناعي حالياً (${e.localizedMessage ?: "خطأ شبكة"}). يمكنك استخدام التحليل المحلي."
        }
    }

    suspend fun generateHouseholdChallenge(state: SimulationState): AiOutcome<HouseholdChallenge> {
        val roomSummary = RoomCategory.entries.joinToString(" | ") { room ->
            val spent = BudgetEngine.calculateRoomSpent(state, room)
            val cap = BudgetEngine.getCapLimit(state, room)
            "${room.name} (${room.titleAr}): أنفق $spent من سقف $cap"
        }

        val prompt = """
            أنت محرك ألعاب مالي ذكي لتطبيق "بيتي الذكي" (محاكي ميزانية الأسرة العربية).
            بيانات الأسرة الحالية في الشهر ${state.currentMonth}:
            - الدخل الشهري: ${state.monthlySalary} ر.س
            - الرصيد المتاح: ${state.availableBalance} ر.س
            - نقاط الصحة المالية: ${BudgetEngine.calculateHealthScore(state)} / 100
            - حالة الغرف: $roomSummary

            قم بتوليد تحدي منزلي طارئ وواقعي يناسب أسرة عربية، يؤثر على إحدى الغرف الخمس، مع 3 خيارات استراتيجية مختلفة (خيار اقتصادي ذكي، خيار متوازن، خيار مريح لكنه مكلف).
            اكتب جميع النصوص باللغة العربية الفصحى السهلة والمختصرة.
        """.trimIndent()

        return try {
            val responseText = try {
                withTimeout(45_000L) {
                    primaryChallengeModel.generateContent(prompt).text
                }
            } catch (primaryErr: Exception) {
                if (primaryErr is CancellationException && primaryErr !is TimeoutCancellationException) {
                    throw primaryErr
                }
                if (isQuotaOrRateLimitError(primaryErr)) {
                    Log.w(TAG, "Primary model hit quota, trying $FALLBACK_MODEL", primaryErr)
                    withTimeout(45_000L) {
                        liteChallengeModel.generateContent(prompt).text
                    }
                } else {
                    throw primaryErr
                }
            }

            val rawJson = responseText ?: throw IllegalStateException("استجابة فارغة من النموذج")
            val json = JSONObject(rawJson)
            val targetRoom = RoomCategory.fromNameOrDefault(json.optString("targetRoom"))
            val choicesArr = json.getJSONArray("choices")
            val choices = (0 until choicesArr.length()).map { i ->
                val obj = choicesArr.getJSONObject(i)
                ChallengeChoice(
                    id = "ch_${i}_${UUID.randomUUID().toString().take(4)}",
                    title = obj.getString("title"),
                    description = obj.getString("description"),
                    impactAmount = obj.getDouble("impactAmount").coerceAtLeast(50.0),
                    impactType = obj.optString("impactType", "EXPENSE"),
                    targetRoom = RoomCategory.fromNameOrDefault(obj.optString("targetRoom", targetRoom.name)),
                    healthDelta = obj.optInt("healthDelta", 0)
                )
            }
            AiOutcome.Success(
                HouseholdChallenge(
                    id = "challenge_${UUID.randomUUID().toString().take(6)}",
                    title = json.getString("title"),
                    description = json.getString("description"),
                    targetRoom = targetRoom,
                    choices = choices.take(3),
                    isFromAi = true
                )
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.e(TAG, "Challenge generation timed out", e)
                AiOutcome.Error(formatFriendlyError(e), createFallbackChallenge(state.currentMonth))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Challenge generation failed", e)
            AiOutcome.Error(formatFriendlyError(e), createFallbackChallenge(state.currentMonth))
        }
    }

    suspend fun evaluateDecision(
        dilemma: String,
        state: SimulationState
    ): AiOutcome<DecisionComparison> {
        val totalExpenses = BudgetEngine.calculateMonthlyExpenses(state, includeVaultTransfers = false)
        val totalSaved = state.savingsGoals.sumOf { it.currentAmount }
        val totalGoalTarget = state.savingsGoals.sumOf { it.targetAmount }
        val health = BudgetEngine.calculateHealthScore(state)

        val prompt = """
            أنت مستشار مالي خبير للأسرة في تطبيق "بيتي الذكي".
            قيّم المعضلة المالية التالية بناءً على أرقام الميزانية الفعلية للأسرة:
            المعضلة: "$dilemma"

            الوضع المالي الحقيقي للأسرة الآن:
            - الراتب الشهري: ${state.monthlySalary} ر.س
            - المصروفات الشهرية الحالية: $totalExpenses ر.س
            - الرصيد المتاح: ${state.availableBalance} ر.س
            - إجمالي المدخرات الحالية: $totalSaved من هدف $totalGoalTarget ر.س
            - مؤشر الصحة المالية: $health / 100

            قارن بين خيارين واضحين (الخيار أ مقابل الخيار ب) وقدّم الأثر الشهري الدقيق بالريال، وتأخير أهداف الادخار بالأشهر، ومستوى المخاطرة، وميزتين وعيبين لكل خيار، ثم حكماً نهائياً بالعربية يذكر أرقام الأسرة.
        """.trimIndent()

        return try {
            val responseText = try {
                withTimeout(45_000L) {
                    primaryDecisionModel.generateContent(prompt).text
                }
            } catch (primaryErr: Exception) {
                if (primaryErr is CancellationException && primaryErr !is TimeoutCancellationException) {
                    throw primaryErr
                }
                if (isQuotaOrRateLimitError(primaryErr)) {
                    Log.w(TAG, "Primary decision model hit quota, trying $FALLBACK_MODEL", primaryErr)
                    withTimeout(45_000L) {
                        liteDecisionModel.generateContent(prompt).text
                    }
                } else {
                    throw primaryErr
                }
            }

            val rawJson = responseText ?: throw IllegalStateException("استجابة فارغة من النموذج")
            val json = JSONObject(rawJson)
            val optA = parseDecisionOption(json.getJSONObject("optionA"))
            val optB = parseDecisionOption(json.getJSONObject("optionB"))
            val rec = json.optString("recommendedOption", "B").uppercase()
            val verdict = json.getString("verdict")

            AiOutcome.Success(
                DecisionComparison(
                    id = "dec_${UUID.randomUUID().toString().take(6)}",
                    dilemma = dilemma,
                    optionA = optA,
                    optionB = optB,
                    recommendedOption = if (rec == "A") "A" else "B",
                    verdict = verdict,
                    isFromAi = true
                )
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.e(TAG, "Decision evaluation timed out", e)
                AiOutcome.Error(formatFriendlyError(e), createFallbackComparison(dilemma, state))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.e(TAG, "Decision evaluation failed", e)
            AiOutcome.Error(formatFriendlyError(e), createFallbackComparison(dilemma, state))
        }
    }

    private fun parseDecisionOption(obj: JSONObject): DecisionOption {
        val prosArr = obj.getJSONArray("pros")
        val consArr = obj.getJSONArray("cons")
        return DecisionOption(
            title = obj.getString("title"),
            monthlyImpact = obj.getDouble("monthlyImpact"),
            savingsDelayMonths = obj.optInt("savingsDelayMonths", 0).coerceAtLeast(0),
            riskLevel = RiskLevel.fromNameOrDefault(obj.optString("riskLevel")),
            pros = (0 until prosArr.length()).map { prosArr.getString(it) },
            cons = (0 until consArr.length()).map { consArr.getString(it) }
        )
    }

    private fun createFallbackChallenge(month: Int): HouseholdChallenge {
        val scenarios = listOf(
            HouseholdChallenge(
                id = "fallback_ac_$month",
                title = "ارتفاع مفاجئ في فاتورة التكييف والصيانة",
                description = "مع ارتفاع درجات الحرارة هذا الشهر، يحتاج مكيف الصالة لصيانة عاجلة مع زيادة استهلاك الكهرباء.",
                targetRoom = RoomCategory.LIVING_ROOM,
                choices = listOf(
                    ChallengeChoice(
                        id = "fb_1",
                        title = "صيانة وقائية وتنظيف فلاتر",
                        description = "تنظيف المكيف وضبط الحرارة على 24 درجة لتقليل الفاتورة.",
                        impactAmount = 320.0,
                        impactType = "EXPENSE",
                        targetRoom = RoomCategory.LIVING_ROOM,
                        healthDelta = 4
                    ),
                    ChallengeChoice(
                        id = "fb_2",
                        title = "تغيير قطعة التبريد بالكامل",
                        description = "إصلاح شامل يضمن كفاءة عالية لكنه يكلف أكثر هذا الشهر.",
                        impactAmount = 850.0,
                        impactType = "EXPENSE",
                        targetRoom = RoomCategory.LIVING_ROOM,
                        healthDelta = -2
                    ),
                    ChallengeChoice(
                        id = "fb_3",
                        title = "تغطية التكلفة من مكافأة عمل إضافي",
                        description = "استغلال ساعة عمل إضافية لتغطية الصيانة دون المساس بالميزانية.",
                        impactAmount = 400.0,
                        impactType = "INCOME",
                        targetRoom = RoomCategory.LIVING_ROOM,
                        healthDelta = 6
                    )
                ),
                isFromAi = false
            ),
            HouseholdChallenge(
                id = "fallback_car_$month",
                title = "عرض باقة صيانة شاملة أو إصلاح فوري",
                description = "ظهور تنبيه في لوحة قيادة السيارة يستدعي فحصاً دورياً في الكراج.",
                targetRoom = RoomCategory.GARAGE,
                choices = listOf(
                    ChallengeChoice(
                        id = "fb_c1",
                        title = "فحص أساسي في ورشة موثوقة",
                        description = "تغيير الزيت والفلاتر الضرورية فقط بتكلفة مدروسة.",
                        impactAmount = 280.0,
                        impactType = "EXPENSE",
                        targetRoom = RoomCategory.GARAGE,
                        healthDelta = 3
                    ),
                    ChallengeChoice(
                        id = "fb_c2",
                        title = "صيانة شاملة بالوكالة",
                        description = "تكلفة مرتفعة لكنها تمنح ضماناً لمدة عام كامل.",
                        impactAmount = 1100.0,
                        impactType = "EXPENSE",
                        targetRoom = RoomCategory.GARAGE,
                        healthDelta = -5
                    ),
                    ChallengeChoice(
                        id = "fb_c3",
                        title = "تقليل المشاوير والاعتماد على النقل المشترك",
                        description = "توفير فوري في الوقود وتأجيل الصيانة التجميلية.",
                        impactAmount = 220.0,
                        impactType = "SAVINGS",
                        targetRoom = RoomCategory.VAULT,
                        healthDelta = 7
                    )
                ),
                isFromAi = false
            )
        )
        return scenarios[month % scenarios.size]
    }

    private fun createFallbackComparison(dilemma: String, state: SimulationState): DecisionComparison {
        val monthlyIncome = BudgetEngine.calculateMonthlyIncome(state).coerceAtLeast(state.monthlySalary)
        val monthlyExpenses = BudgetEngine.calculateMonthlyExpenses(state, includeVaultTransfers = false)
        val monthlySurplus = (monthlyIncome - monthlyExpenses).coerceAtLeast(800.0)
        val heavyImpact = (monthlySurplus * 0.65).coerceAtLeast(950.0)
        val lightImpact = (monthlySurplus * 0.25).coerceAtLeast(350.0)
        val delayA = ((heavyImpact / monthlySurplus) * 6).toInt().coerceIn(3, 12)

        return DecisionComparison(
            id = "fb_dec_${UUID.randomUUID().toString().take(4)}",
            dilemma = dilemma,
            optionA = DecisionOption(
                title = "الالتزام الفوري / الخيار الأعلى كلفة",
                monthlyImpact = heavyImpact,
                savingsDelayMonths = delayA,
                riskLevel = if (heavyImpact > monthlySurplus * 0.5) RiskLevel.HIGH else RiskLevel.MEDIUM,
                pros = listOf(
                    "تنفيذ القرار فوراً دون تأجيل",
                    "الاستفادة المبكرة مع التزام شهري ثابت"
                ),
                cons = listOf(
                    "يستهلك ${((heavyImpact / monthlySurplus) * 100).toInt()}% من فائضك الشهري (${BudgetEngine.formatCurrency(monthlySurplus)})",
                    "يؤخر أهداف الادخار بمقدار $delayA أشهر تقريباً"
                )
            ),
            optionB = DecisionOption(
                title = "البديل المتدرج / الحفاظ على السيولة",
                monthlyImpact = lightImpact,
                savingsDelayMonths = 1,
                riskLevel = RiskLevel.LOW,
                pros = listOf(
                    "يحافظ على الرصيد المتاح (${BudgetEngine.formatCurrency(state.availableBalance)})",
                    "يبقي مؤشر الصحة المالية مستقراً (${BudgetEngine.calculateHealthScore(state)}%)"
                ),
                cons = listOf(
                    "يتطلب فترة انتظار أو تخطيطاً مرحلياً",
                    "عائد أو منفعة تدريجية بدل الفورية"
                )
            ),
            recommendedOption = "B",
            verdict = "بناءً على دخلك (${BudgetEngine.formatCurrency(monthlyIncome)}) وفائضك الشهري (${BudgetEngine.formatCurrency(monthlySurplus)})، الخيار ب أكثر أماناً لاستقرار ميزانية الأسرة.",
            isFromAi = false
        )
    }
}
