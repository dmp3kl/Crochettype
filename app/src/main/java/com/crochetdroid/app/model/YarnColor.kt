package com.crochetdroid.app.model

import kotlinx.serialization.Serializable

@Serializable
data class YarnColor(
    val id: String,
    val name: String,
    val argb: Long,
    val weight: String = "Algodón 4/6"
) {
    fun toHexRgb(): String {
        val rgb = argb and 0x00FFFFFFL
        return String.format("#%06X", rgb)
    }
}

data class CuratedPalette(
    val id: String,
    val name: String,
    val colors: List<YarnColor>
)

object YarnPalettes {
    val terracotta = CuratedPalette(
        id = "terracotta",
        name = "Tierra & Terracota",
        colors = listOf(
            YarnColor("c_ink", "Grafito", 0xFF2B2623),
            YarnColor("c_terra", "Terracota", 0xFFC4623F),
            YarnColor("c_ochre", "Ocre Miel", 0xFFD49A3A),
            YarnColor("c_sage", "Verde Salvia", 0xFF6B8A6E),
            YarnColor("c_cream", "Crudo Lino", 0xFFE8DCCB),
            YarnColor("c_clay", "Arcilla Rosa", 0xFFD89A89),
            YarnColor("c_indigo", "Índigo Suave", 0xFF425B76)
        )
    )

    val pastelCotton = CuratedPalette(
        id = "pastel",
        name = "Algodón Pastel",
        colors = listOf(
            YarnColor("p_charcoal", "Plomo", 0xFF3A3A40),
            YarnColor("p_blush", "Rosa Viejo", 0xFFE2A7B2),
            YarnColor("p_mint", "Menta", 0xFF8CC4B3),
            YarnColor("p_butter", "Manteca", 0xFFF2D680),
            YarnColor("p_lavender", "Lavanda", 0xFFA698CC),
            YarnColor("p_sky", "Celeste", 0xFF8CB9D9),
            YarnColor("p_ivory", "Marfil", 0xFFF4EDE1)
        )
    )

    val nordic = CuratedPalette(
        id = "nordic",
        name = "Nórdico",
        colors = listOf(
            YarnColor("n_navy", "Azul Noche", 0xFF20334A),
            YarnColor("n_pine", "Pino", 0xFF2F5249),
            YarnColor("n_berry", "Arándano", 0xFF9C3D4A),
            YarnColor("n_mustard", "Mostaza", 0xFFC89B3C),
            YarnColor("n_stone", "Piedra", 0xFF8E9499),
            YarnColor("n_oat", "Avena", 0xFFDFD5C5)
        )
    )

    val amigurumi = CuratedPalette(
        id = "amigurumi",
        name = "Amigurumi Vivo",
        colors = listOf(
            YarnColor("a_black", "Negro", 0xFF222222),
            YarnColor("a_coral", "Coral", 0xFFE65C4F),
            YarnColor("a_sun", "Sol", 0xFFF5B72F),
            YarnColor("a_leaf", "Hoja", 0xFF4CA66B),
            YarnColor("a_ocean", "Océano", 0xFF3682B8),
            YarnColor("a_plum", "Ciruela", 0xFF8C52A3),
            YarnColor("a_peach", "Durazno", 0xFFF5C5A3)
        )
    )

    val monochrome = CuratedPalette(
        id = "monochrome",
        name = "Clásico / Filet",
        colors = listOf(
            YarnColor("m_black", "Tinta Negra", 0xFF1E1E1E),
            YarnColor("m_slate", "Gris Oscuro", 0xFF5A5A5A),
            YarnColor("m_accent", "Rojo Guía", 0xFFC44536),
            YarnColor("m_blue", "Azul Guía", 0xFF2D6A9F)
        )
    )

    val all: List<CuratedPalette> = listOf(
        terracotta,
        pastelCotton,
        nordic,
        amigurumi,
        monochrome
    )

    fun defaultColors(): List<YarnColor> = terracotta.colors
}
