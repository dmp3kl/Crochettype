package com.crochetdroid.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class StitchCategory(val labelEs: String) {
    BASIC("Básicos"),
    SHAPING("Forma"),
    TEXTURE("Textura"),
    COLORWORK("Color")
}

@Serializable
enum class StitchType(
    val labelEs: String,
    val abbrEs: String,
    val abbrEn: String,
    val category: StitchCategory,
    val heightUnits: Float = 1.0f,
    val widthUnits: Float = 1.0f,
    val descriptionEs: String = ""
) {
    CHAIN(
        labelEs = "Cadeneta",
        abbrEs = "cad",
        abbrEn = "ch",
        category = StitchCategory.BASIC,
        heightUnits = 0.55f,
        widthUnits = 0.95f,
        descriptionEs = "Punto base en óvalo para inicios y espacios calados"
    ),
    SLIP_STITCH(
        labelEs = "Punto deslizado",
        abbrEs = "pd",
        abbrEn = "sl st",
        category = StitchCategory.BASIC,
        heightUnits = 0.5f,
        widthUnits = 0.5f,
        descriptionEs = "Punto raso para cerrar vueltas o unir piezas"
    ),
    SINGLE_CROCHET(
        labelEs = "Punto bajo",
        abbrEs = "pb",
        abbrEn = "sc",
        category = StitchCategory.BASIC,
        heightUnits = 0.95f,
        widthUnits = 0.95f,
        descriptionEs = "Punto compacto ideal para amigurumis y tapestry"
    ),
    HALF_DOUBLE_CROCHET(
        labelEs = "Medio punto alto",
        abbrEs = "mpa",
        abbrEn = "hdc",
        category = StitchCategory.BASIC,
        heightUnits = 1.35f,
        widthUnits = 0.95f,
        descriptionEs = "Altura intermedia con textura mullida"
    ),
    DOUBLE_CROCHET(
        labelEs = "Punto alto",
        abbrEs = "pa",
        abbrEn = "dc",
        category = StitchCategory.BASIC,
        heightUnits = 1.75f,
        widthUnits = 0.95f,
        descriptionEs = "Punto clásico de vareta con una lazada"
    ),
    TREBLE_CROCHET(
        labelEs = "Punto alto doble",
        abbrEs = "pad",
        abbrEn = "tr",
        category = StitchCategory.BASIC,
        heightUnits = 2.15f,
        widthUnits = 0.95f,
        descriptionEs = "Vareta doble con dos lazadas"
    ),
    DOUBLE_TREBLE_CROCHET(
        labelEs = "Punto alto triple",
        abbrEs = "pat",
        abbrEn = "dtr",
        category = StitchCategory.BASIC,
        heightUnits = 2.5f,
        widthUnits = 0.95f,
        descriptionEs = "Vareta triple con tres lazadas"
    ),
    MAGIC_RING(
        labelEs = "Anillo mágico",
        abbrEs = "am",
        abbrEn = "mr",
        category = StitchCategory.SHAPING,
        heightUnits = 1.15f,
        widthUnits = 1.15f,
        descriptionEs = "Inicio ajustable para tejido en redondo"
    ),
    SC_INCREASE(
        labelEs = "Aumento pb",
        abbrEs = "aum",
        abbrEn = "inc",
        category = StitchCategory.SHAPING,
        heightUnits = 1.05f,
        widthUnits = 1.1f,
        descriptionEs = "Dos puntos bajos en el mismo punto base"
    ),
    SC_DECREASE(
        labelEs = "Disminución pb",
        abbrEs = "dism",
        abbrEn = "sc2tog",
        category = StitchCategory.SHAPING,
        heightUnits = 1.05f,
        widthUnits = 1.1f,
        descriptionEs = "Dos puntos bajos cerrados juntos"
    ),
    DC_INCREASE(
        labelEs = "Aumento pa",
        abbrEs = "2pa",
        abbrEn = "dc inc",
        category = StitchCategory.SHAPING,
        heightUnits = 1.75f,
        widthUnits = 1.15f,
        descriptionEs = "Dos puntos altos tejidos en un mismo punto"
    ),
    DC_DECREASE(
        labelEs = "Disminución pa",
        abbrEs = "pa2j",
        abbrEn = "dc2tog",
        category = StitchCategory.SHAPING,
        heightUnits = 1.75f,
        widthUnits = 1.15f,
        descriptionEs = "Dos puntos altos cerrados juntos en la parte superior"
    ),
    SHELL_3DC(
        labelEs = "Abanico 3 pa",
        abbrEs = "ab3",
        abbrEn = "3-dc sh",
        category = StitchCategory.SHAPING,
        heightUnits = 1.8f,
        widthUnits = 1.35f,
        descriptionEs = "Tres puntos altos saliendo del mismo punto base"
    ),
    CLUSTER_3DC(
        labelEs = "Cluster 3 pa",
        abbrEs = "cl3",
        abbrEn = "3-dc cl",
        category = StitchCategory.TEXTURE,
        heightUnits = 1.8f,
        widthUnits = 1.2f,
        descriptionEs = "Tres puntos altos incompletos cerrados juntos"
    ),
    PUFF_STITCH(
        labelEs = "Punto puff",
        abbrEs = "puff",
        abbrEn = "puff",
        category = StitchCategory.TEXTURE,
        heightUnits = 1.7f,
        widthUnits = 1.1f,
        descriptionEs = "Punto esponjoso de lazadas cerradas juntas"
    ),
    POPCORN_STITCH(
        labelEs = "Punto popcorn",
        abbrEs = "pop",
        abbrEn = "pc",
        category = StitchCategory.TEXTURE,
        heightUnits = 1.75f,
        widthUnits = 1.25f,
        descriptionEs = "Grupo de varetas cerradas con arco en relieve"
    ),
    FRONT_POST_DC(
        labelEs = "Relieve delantero",
        abbrEs = "paRD",
        abbrEn = "fpdc",
        category = StitchCategory.TEXTURE,
        heightUnits = 1.8f,
        widthUnits = 1.0f,
        descriptionEs = "Punto alto tomado por delante del cuerpo"
    ),
    BACK_POST_DC(
        labelEs = "Relieve trasero",
        abbrEs = "paRT",
        abbrEn = "bpdc",
        category = StitchCategory.TEXTURE,
        heightUnits = 1.8f,
        widthUnits = 1.0f,
        descriptionEs = "Punto alto tomado por detrás del cuerpo"
    ),
    PICOT(
        labelEs = "Picot",
        abbrEs = "pic",
        abbrEn = "picot",
        category = StitchCategory.TEXTURE,
        heightUnits = 1.0f,
        widthUnits = 0.95f,
        descriptionEs = "Borde decorativo de 3 cadenetas cerradas en la base"
    ),
    COLOR_BLOCK(
        labelEs = "Bloque color",
        abbrEs = "col",
        abbrEn = "blk",
        category = StitchCategory.COLORWORK,
        heightUnits = 1.0f,
        widthUnits = 1.0f,
        descriptionEs = "Celda sólida para tapestry, C2C, filet o fotos"
    )
}
