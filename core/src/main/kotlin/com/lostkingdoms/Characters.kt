package com.lostkingdoms

import com.badlogic.gdx.graphics.Color

/** Main characters built from the design document's descriptions (procedural, to be replaced by art). */
object Characters {
    private fun c(hex: String) = Color.valueOf(hex)

    class KaelRig(val body: Prop, val legL: Prop, val legR: Prop, val armL: Prop, val armR: Prop)

    /** Kael: dark brown hair, blue eyes, brown adventurer outfit, blue scarf, leather boots, small backpack.
     *  Limbs are separate props whose origin is their joint, so they can swing when walking. */
    fun kaelRig(): KaelRig {
        val skin = c("F0C29B"); val hair = c("3B2A20"); val eye = c("2F6FD0"); val white = c("F4F4F0")
        val tunic = c("7A5232"); val vest = c("4F3A24"); val leather = c("5C3A22"); val dark = c("3A2716")
        val pants = c("4A3D2A"); val scarf = c("3F7FD0"); val pack = c("6B4A2C"); val cloth = c("C9B07A")
        val metal = c("A9B1BA"); val mouth = c("8A4A3A")

        fun leg(): Prop = buildProp {
            add(Parts.box(0.32f, 1.2f, 0.34f, pants), 0f, -0.9f, 0f)
            add(Parts.box(0.34f, 0.3f, 0.48f, leather), 0f, -1.35f, 0.06f)
            add(Parts.cylinder(0.19f, 0.12f, dark), 0f, -1.08f, 0f)
        }
        fun arm(): Prop = buildProp {
            add(Parts.box(0.28f, 0.9f, 0.28f, tunic), 0f, -0.45f, 0f)
            add(Parts.box(0.3f, 0.22f, 0.3f, leather), 0f, -0.9f, 0f)
            add(Parts.ball(0.13f, 0.13f, 0.13f, skin), 0f, -1.1f, 0f)
        }
        val body = buildProp {
            add(Parts.box(0.9f, 0.5f, 0.55f, tunic), 0f, 1.4f, 0f)
            add(Parts.box(1.0f, 1.1f, 0.6f, tunic), 0f, 2.1f, 0f)
            add(Parts.box(1.04f, 0.8f, 0.3f, vest), 0f, 2.4f, 0.32f)
            add(Parts.box(1.04f, 0.8f, 0.3f, vest), 0f, 2.4f, -0.32f)
            add(Parts.box(1.06f, 0.14f, 0.64f, dark), 0f, 1.85f, 0f)
            add(Parts.box(0.14f, 0.12f, 0.05f, metal), 0f, 1.85f, 0.33f)
            add(Parts.box(0.26f, 0.24f, 0.18f, leather), 0.4f, 1.7f, 0.36f)
            add(Parts.box(0.9f, 0.25f, 0.7f, scarf), 0f, 2.75f, 0f)
            add(Parts.box(0.3f, 0.9f, 0.06f, scarf), -0.1f, 2.1f, -0.38f)
            add(Parts.ball(0.45f, 0.47f, 0.44f, skin), 0f, 3.2f, 0f)
            add(Parts.ball(0.48f, 0.26f, 0.48f, hair), 0f, 3.55f, -0.04f)
            add(Parts.box(0.96f, 0.14f, 0.2f, hair), 0f, 3.55f, 0.42f)
            for (s in listOf(-0.45f, 0.45f)) add(Parts.ball(0.1f, 0.1f, 0.05f, skin), s, 3.2f, 0f)
            for (s in listOf(-0.16f, 0.16f)) {
                add(Parts.ball(0.09f, 0.09f, 0.05f, white), s, 3.25f, 0.4f)
                add(Parts.ball(0.055f, 0.055f, 0.04f, eye), s, 3.25f, 0.44f)
                add(Parts.box(0.2f, 0.035f, 0.05f, hair), s, 3.36f, 0.44f)
            }
            add(Parts.box(0.14f, 0.03f, 0.04f, mouth), 0f, 3.05f, 0.44f)
            add(Parts.box(0.72f, 0.8f, 0.36f, pack), 0f, 2.2f, -0.5f)
            add(Parts.box(0.76f, 0.2f, 0.4f, dark), 0f, 2.6f, -0.5f)
            add(Parts.box(0.72f, 0.26f, 0.26f, cloth), 0f, 2.92f, -0.5f)
        }
        return KaelRig(body, leg(), leg(), arm(), arm())
    }

    /** Lyra: long silver hair, green eyes, green dress with white blouse, old pendant, book and map bag. */
    fun lyra(): Prop = buildProp {
        val skin = c("F0C29B"); val silver = c("D9DDE6"); val green = c("3E9B6A"); val white = c("F4F4F0")
        val eye = c("3E9B6A"); val gold = c("D9A441"); val gem = c("7FE3C0"); val brown = c("7A4F2A")
        val cloth = c("E8D9B0")
        add(Parts.cylinder(0.62f, 1.0f, green), 0f, 0.5f, 0f)
        add(Parts.cylinder(0.5f, 0.9f, green), 0f, 1.45f, 0f)
        add(Parts.cylinder(0.4f, 0.7f, green), 0f, 2.1f, 0f)
        add(Parts.cylinder(0.42f, 0.75f, white), 0f, 2.5f, 0f)
        for (s in listOf(-0.5f, 0.5f)) {
            add(Parts.cylinder(0.12f, 0.9f, white), s, 2.1f, 0f)
            add(Parts.ball(0.12f, 0.12f, 0.12f, skin), s, 1.5f, 0f)
        }
        add(Parts.cylinder(0.17f, 0.3f, skin), 0f, 2.85f, 0f)
        add(Parts.ball(0.42f, 0.44f, 0.4f, skin), 0f, 3.12f, 0f)
        add(Parts.ball(0.47f, 0.42f, 0.45f, silver), 0f, 3.25f, -0.05f)
        for (s in listOf(-0.15f, 0.15f)) {
            add(Parts.ball(0.075f, 0.075f, 0.05f, white), s, 3.14f, 0.36f)
            add(Parts.ball(0.05f, 0.05f, 0.04f, eye), s, 3.14f, 0.4f)
        }
        for (s in listOf(-0.3f, 0f, 0.3f)) for (y in listOf(2.9f, 2.2f, 1.5f)) add(Parts.box(0.2f, 0.7f, 0.14f, silver), s, y, -0.45f)
        add(Parts.cylinder(0.14f, 0.02f, gold), 0f, 2.82f, 0.24f)
        add(Parts.ball(0.07f, 0.07f, 0.07f, gem), 0f, 2.66f, 0.3f)
        add(Parts.box(0.4f, 0.5f, 0.22f, brown), 0.55f, 1.4f, 0.25f)
        add(Parts.box(0.36f, 0.08f, 0.2f, white), 0.55f, 1.7f, 0.25f)
        add(Parts.cylinder(0.07f, 0.4f, cloth), 0.55f, 1.95f, 0.25f)
    }

    /** Shared stylized body for village NPCs; role colors keep each resident distinct. */
    fun villager(body: Color, accent: Color): Prop = buildProp {
        add(Parts.cylinder(0.62f, 1.0f, body), 0f, 0.5f, 0f)
        add(Parts.box(0.82f, 1.0f, 0.55f, body), 0f, 1.45f, 0f)
        add(Parts.box(0.9f, 0.18f, 0.62f, accent), 0f, 1.85f, 0f)
        add(Parts.cylinder(0.38f, 0.65f, Color.valueOf("F0C29B")), 0f, 2.35f, 0f)
        add(Parts.ball(0.43f, 0.22f, 0.42f, accent), 0f, 2.7f, 0f)
        add(Parts.box(0.25f, 0.8f, 0.22f, body), -0.55f, 1.35f, 0f)
        add(Parts.box(0.25f, 0.8f, 0.22f, body), 0.55f, 1.35f, 0f)
    }
}
