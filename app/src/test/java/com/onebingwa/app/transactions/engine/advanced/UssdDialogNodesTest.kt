package com.onebingwa.app.transactions.engine.advanced

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UssdDialogNodesTest {

    private fun bounds(left: Int, top: Int, right: Int, bottom: Int) =
        intArrayOf(left, top, right, bottom)

    private fun textView(
        text: String,
        bounds: IntArray? = null,
    ) = UssdA11yNode(
        className = "android.widget.TextView",
        text = text,
        contentDescription = null,
        hintText = null,
        isEditable = false,
        isFocusable = false,
        isEnabled = true,
        isFocused = false,
        bounds = bounds,
    )

    private fun editText(
        text: String? = null,
        focused: Boolean = false,
        enabled: Boolean = true,
        bounds: IntArray? = null,
    ) = UssdA11yNode(
        className = "android.widget.EditText",
        text = text,
        contentDescription = null,
        hintText = null,
        isEditable = true,
        isFocusable = true,
        isEnabled = enabled,
        isFocused = focused,
        bounds = bounds,
    )

    private fun button(
        label: String,
        bounds: IntArray? = null,
    ) = UssdA11yNode(
        className = "android.widget.Button",
        text = label,
        contentDescription = null,
        hintText = null,
        isEditable = false,
        isFocusable = true,
        isEnabled = true,
        isFocused = false,
        bounds = bounds,
    )

    @Test
    fun selectReplyInput_prefersSingleEditText() {
        val nodes = listOf(
            textView("1. Bundles\n5. My Account\n98:MORE"),
            editText(),
            button("Cancel"),
            button("Send"),
        )
        assertEquals(1, UssdDialogNodes.selectReplyInputIndex(nodes))
    }

    @Test
    fun selectReplyInput_neverPicksTextViewEvenIfEditableFlagged() {
        val fakeContent = UssdA11yNode(
            className = "android.widget.TextView",
            text = "1. Bundles",
            contentDescription = null,
            hintText = null,
            isEditable = true,
            isFocusable = true,
            isEnabled = true,
            isFocused = true,
        )
        val nodes = listOf(fakeContent, editText(), button("Send"))
        assertEquals(1, UssdDialogNodes.selectReplyInputIndex(nodes))
    }

    @Test
    fun selectReplyInput_returnsNullWhenNoEditText() {
        val nodes = listOf(
            textView("Service unavailable"),
            button("OK"),
        )
        assertNull(UssdDialogNodes.selectReplyInputIndex(nodes))
    }

    @Test
    fun selectReplyInput_prefersCandidateNearBottomButtonsOverHigherContent() {
        // Typical USSD layout: tall content area, reply field just above Cancel/Send.
        val contentAreaEdit = editText(
            text = "noise",
            focused = true,
            bounds = bounds(40, 80, 600, 400),
        )
        val replyNearButtons = editText(
            text = null,
            bounds = bounds(40, 520, 600, 580),
        )
        val cancel = button("Cancel", bounds = bounds(40, 600, 300, 680))
        val send = button("Send", bounds = bounds(320, 600, 600, 680))

        val nodes = listOf(
            textView("0. Option\n98:MORE", bounds = bounds(40, 40, 600, 500)),
            contentAreaEdit,
            replyNearButtons,
            cancel,
            send,
        )
        assertEquals(2, UssdDialogNodes.selectReplyInputIndex(nodes))
    }

    @Test
    fun selectReplyInput_withoutBounds_fallsBackToTreeOrderNearSend() {
        val nodes = listOf(
            editText(text = "a"),
            textView("msg"),
            editText(text = "b"),
            button("Send"),
        )
        assertEquals(2, UssdDialogNodes.selectReplyInputIndex(nodes))
    }

    @Test
    fun selectReplyInput_withoutBounds_prefersFocusedThenEmpty() {
        val nodes = listOf(
            editText(text = "stale"),
            editText(text = null, focused = true),
            button("Cancel"),
            button("Send"),
        )
        assertEquals(1, UssdDialogNodes.selectReplyInputIndex(nodes))

        val emptyPreferred = listOf(
            editText(text = "stale"),
            editText(text = null),
            button("Send"),
        )
        assertEquals(1, UssdDialogNodes.selectReplyInputIndex(emptyPreferred))
    }

    @Test
    fun collectMessageTexts_excludesEditTextValueAndButtons() {
        val menu = "0. Option\n5. My Account\n98:MORE"
        val nodes = listOf(
            textView(menu),
            editText(text = "5"),
            button("Cancel"),
            button("Send"),
        )
        val messages = UssdDialogNodes.collectMessageTexts(nodes)
        assertEquals(listOf(menu), messages)
        assertFalse(messages.any { it.trim() == "5" })
        assertFalse(messages.any { it.equals("Cancel", ignoreCase = true) })
        assertFalse(messages.any { it.equals("Send", ignoreCase = true) })
    }

    @Test
    fun messageFingerprint_stableWhenOnlyEditTextChanges() {
        val menu = "1. Bundles\n98:MORE"
        val before = listOf(textView(menu), editText(text = null), button("Send"))
        val after = listOf(textView(menu), editText(text = "5"), button("Send"))
        assertEquals(
            UssdDialogNodes.messageFingerprint(before),
            UssdDialogNodes.messageFingerprint(after),
        )
    }

    @Test
    fun replyTextMatches_trimsAndCompares() {
        assertTrue(UssdDialogNodes.replyTextMatches(" 5 ", "5"))
        assertFalse(UssdDialogNodes.replyTextMatches("98", "5"))
        assertFalse(UssdDialogNodes.replyTextMatches(null, "5"))
    }

    @Test
    fun isReplyInputCandidate_rejectsButtonsAndStaticTextViews() {
        assertFalse(UssdDialogNodes.isReplyInputCandidate(textView("hello")))
        assertFalse(UssdDialogNodes.isReplyInputCandidate(button("Send")))
        assertTrue(UssdDialogNodes.isReplyInputCandidate(editText()))
    }
}
