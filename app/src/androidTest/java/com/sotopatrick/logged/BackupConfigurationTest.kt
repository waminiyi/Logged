package com.sotopatrick.logged

import android.content.res.XmlResourceParser
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.xmlpull.v1.XmlPullParser

@RunWith(AndroidJUnit4::class)
class BackupConfigurationTest {
    @Test
    fun givenMergedManifest_whenBackupRulesAreLoaded_thenDatabaseDomainsAreExcludedFromCloudBackup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val manifest = context.assets.openXmlResourceParser("AndroidManifest.xml")
        val ruleIds = mutableMapOf<String, Int>()
        try {
            while (manifest.next() != XmlPullParser.END_DOCUMENT) {
                if (manifest.eventType == XmlPullParser.START_TAG && manifest.name == "application") {
                    for (attribute in listOf("fullBackupContent", "dataExtractionRules")) {
                        ruleIds[attribute] =
                            manifest.getAttributeResourceValue("http://schemas.android.com/apk/res/android", attribute, 0)
                    }
                    break
                }
            }
        } finally {
            manifest.close()
        }

        for ((attribute, section) in listOf("fullBackupContent" to "full-backup-content", "dataExtractionRules" to "cloud-backup")) {
            val id = ruleIds[attribute] ?: 0
            assertNotEquals("$attribute must reference backup rules", 0, id)
            for (domain in listOf("database", "device_database")) {
                val rules = context.resources.getXml(id)
                try {
                    assertTrue("$attribute must exclude $domain", rules.excludes(section, domain))
                } finally {
                    rules.close()
                }
            }
        }
    }

    private fun XmlResourceParser.excludes(section: String, domain: String): Boolean {
        var inSection = false
        while (next() != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && name == section) {
                inSection = true
            } else if (eventType == XmlPullParser.END_TAG && name == section) {
                inSection = false
            } else if (
                inSection && eventType == XmlPullParser.START_TAG && name == "exclude" &&
                getAttributeValue(null, "domain") == domain && getAttributeValue(null, "path") == "."
            ) {
                return true
            }
        }
        return false
    }
}
