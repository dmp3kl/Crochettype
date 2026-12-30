package com.crochetdroid.app

import com.crochetdroid.app.data.StarterTemplates
import com.crochetdroid.app.engine.PatternSummaryEngine
import com.crochetdroid.app.engine.StitchVectorLibrary
import com.crochetdroid.app.export.SvgExporter
import com.crochetdroid.app.model.StitchType
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternAndSvgExportTest {

    @Test
    fun everyStitchTypeHasVectorPrimitivesAndValidSvg() {
        for (type in StitchType.entries) {
            val primitives = StitchVectorLibrary.primitivesFor(type)
            assertTrue("Missing primitives for $type", primitives.isNotEmpty())
            val svg = StitchVectorLibrary.toSvgGroup(
                type = type,
                cx = 50f,
                cy = 50f,
                unitSizePx = 32f,
                rotationDeg = 0f,
                hexColor = "#C4623F"
            )
            assertTrue(svg.startsWith("<g "))
            assertTrue(svg.endsWith("</g>"))
        }
    }

    @Test
    fun starterTemplatesSummarizeAndExportValidSvg() {
        for (template in StarterTemplates.all()) {
            val summary = PatternSummaryEngine.summarize(template)
            assertTrue("Template ${template.name} should have stitches", summary.totalStitches > 0)
            assertTrue("Template ${template.name} should have row summaries", summary.rows.isNotEmpty())

            val svg = SvgExporter.exportToString(template)
            assertTrue(svg.contains("<svg "))
            assertTrue(svg.contains("</svg>"))
            assertTrue(svg.contains(template.name))
            assertTrue(svg.contains("Leyenda de puntos y colores"))
        }
    }
}
