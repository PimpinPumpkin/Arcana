package com.arcana.service.ai.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ModelTextTest {
    @Test
    fun `every catalog model has text for the picker`() {
        for (spec in ModelCatalog.all) {
            assertNotNull(spec.titleRes())
            assertNotNull(spec.summaryRes())
            assertNotNull(spec.creditRes())
        }
    }

    @Test
    fun `an imported model keeps its own title`() {
        val spec = ModelCatalog.imported("my-model.gguf", 1)
        assertNull(spec.titleRes())
        assertNotNull(spec.summaryRes())
        assertNotNull(spec.creditRes())
    }

    @Test
    fun `titles are told apart by model id`() {
        val titles = ModelCatalog.all.mapNotNull { it.titleRes() }
        assertEquals(ModelCatalog.all.size, titles.toSet().size)
    }
}
