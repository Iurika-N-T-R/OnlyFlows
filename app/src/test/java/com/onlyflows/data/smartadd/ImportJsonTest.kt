package com.onlyflows.data.smartadd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ImportJsonTest {

    @Test fun acceptsOnlyFlowsShapes() {
        val b = FileImporter.importJson("""{"projects":[{"title":"Rome","tasks":[{"title":"Book flights"}]}],"tasks":["Call dentist"]}""")!!
        assertEquals(1, b.containers.size)
        assertEquals(1, b.tasks.size)
        assertNotNull(FileImporter.importJson("""[{"title":"Pay rent"}]"""))
        assertNotNull(FileImporter.importJson(unfence("```json\n{\"taches\":[{\"titre\":\"Appeler\"}]}\n```")))
    }

    @Test fun acceptsSingleTaskObject() {
        assertEquals(1, FileImporter.importJson("""{"title":"Tester","priority":"high"}""")?.tasks?.size)
    }

    @Test fun rejectsEverythingElse() {
        assertNull(FileImporter.importJson("Buy milk"))                               // not JSON
        assertNull(FileImporter.importJson("""{"tasks":[{"title":"x"}]"""))           // broken
        assertNull(FileImporter.importJson("""{"tasks":[]} trailing"""))             // trailing junk
        assertNull(FileImporter.importJson("""{"name":"app","version":"1.0"}"""))    // package.json-like
        assertNull(FileImporter.importJson("""["a","b"]"""))                         // bare strings
        assertNull(FileImporter.importJson("""{"tasks":[]}"""))                       // nothing to import
        assertNull(FileImporter.importJson("""[{"id":1,"price":3}]"""))               // objects without titles
    }
}
