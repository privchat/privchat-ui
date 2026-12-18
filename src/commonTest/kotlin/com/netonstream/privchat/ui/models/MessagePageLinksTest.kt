package com.netonstream.privchat.ui.models

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MessagePageLinksTest {
    @Test fun onlyKnownVersionAndValidTaskTargetsProduceCards() {
        val params = mapOf("subtype" to "workspace.report.v1", "stage" to "review",
            "workspace_id" to "5", "work_item_id" to "12", "recipient_id" to "23",
            "space" to "研发", "observed_at" to "1797618000000", "summary" to "等待负责人验收")
        val link = MessagePageLink("修复按钮","workspace.task",params)
        assertEquals("评审通过 · 待验收", link.taskReport()?.label)
        assertEquals("已完成", link.copy(params = params + ("stage" to "done")).taskReport()?.label)
        for (change in listOf("subtype" to "workspace.report.v2", "stage" to "accept",
            "work_item_id" to "0", "observed_at" to "no", "workspace_id" to "https://invalid.example")) {
            assertEquals(null,link.copy(params=params+change).taskReport())
        }
    }

    private val task = """{"text":"修复按钮","route":"workspace.task","params":{"workspace_id":"5","work_item_id":"12"}}"""

    @Test fun linksComeFromExtraOrItsMetadataWithTheirRouteAndParams() {
        val expected = listOf(MessagePageLink("修复按钮", "workspace.task", mapOf("workspace_id" to "5", "work_item_id" to "12")))
        assertEquals(expected, messagePageLinks("""{"links":[$task]}"""))
        assertEquals(expected, messagePageLinks("""{"metadata":{"links":[$task]}}"""))
    }

    @Test fun malformedOrAbsentLinksShowNothing() {
        assertTrue(messagePageLinks(null).isEmpty())
        assertTrue(messagePageLinks("").isEmpty())
        assertTrue(messagePageLinks("not json \"links\"").isEmpty())
        assertTrue(messagePageLinks("""{"links":[{"text":"","route":"r"},{"text":"x"},{"route":"r"},1]}""").isEmpty())
    }

    @Test fun aLinkTakesItsFirstOccurrenceAndNeverOverlapsAnother() {
        val text = "「修复按钮」卡住了\n原因：修复按钮失败"
        val a = MessagePageLink("修复按钮", "workspace.task", emptyMap())
        val b = MessagePageLink("修复按钮", "other", emptyMap())
        val ranges = pageLinkRanges(text, listOf(a, b))
        assertEquals(listOf(1 until 5, text.lastIndexOf("修复按钮").let { it until it + 4 }), ranges.map { it.first })
        assertEquals(listOf(a, b), ranges.map { it.second })
        assertTrue(pageLinkRanges(text, listOf(MessagePageLink("不在文中", "r", emptyMap()))).isEmpty())
    }
}
