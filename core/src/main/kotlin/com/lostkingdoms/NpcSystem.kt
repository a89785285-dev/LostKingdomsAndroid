package com.lostkingdoms

enum class NpcId { LYRA, DARIUS, ELDEN, MIRA, THORIN }

data class NpcDefinition(
    val id: NpcId,
    val name: String,
    val role: String,
    val x: Float,
    val z: Float,
    val dialogue: List<String>
)

object Npcs {
    val lyra = NpcDefinition(
        NpcId.LYRA, "ليرا", "المرشدة", 4f, -4f,
        listOf("مرحباً يا كايل.", "ابدأ بجمع الموارد، ثم عد إليّ عندما تحتاج إلى المساعدة.")
    )
    val darius = NpcDefinition(
        NpcId.DARIUS, "داريوس", "الحداد", 4f, 27f,
        listOf("أنا داريوس، أستطيع صناعة الأدوات وإصلاحها.", "أحضر الخشب والحجر وسنبدأ بورشة بسيطة.")
    )
    val elden = NpcDefinition(
        NpcId.ELDEN, "إلدن", "التاجر", 12f, 27f,
        listOf("الأسواق تربط الممالك ببعضها.", "احتفظ بمواردك، فقد تجد لها سعراً أفضل في الصحراء.")
    )
    val mira = NpcDefinition(
        NpcId.MIRA, "ميرا", "المزارعة", -18f, 17f,
        listOf("الأرض تحتاج إلى الصبر والماء.", "سأعلمك الزراعة عندما نجهز قطعة الأرض الأولى.")
    )
    val thorin = NpcDefinition(
        NpcId.THORIN, "ثورين", "حارس القرية", 0f, 35f,
        listOf("ابقَ على الطرق الآمنة يا كايل.", "الجسر مفتوح، لكن لا تثق بكل الأطلال القديمة.")
    )

    val village = listOf(darius, elden, mira, thorin)
}

data class Dialogue(val speaker: String, val text: String)

class DialogueState {
    private val positions = HashMap<NpcId, Int>()

    fun next(npc: NpcDefinition): Dialogue {
        val index = positions[npc.id] ?: 0
        positions[npc.id] = (index + 1) % npc.dialogue.size
        return Dialogue(npc.name, npc.dialogue[index])
    }
}
