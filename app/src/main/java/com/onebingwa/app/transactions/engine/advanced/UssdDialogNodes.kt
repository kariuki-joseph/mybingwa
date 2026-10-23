package com.onebingwa.app.transactions.engine.advanced

import java.util.Locale

/**
 * Pure heuristics for USSD dialog accessibility trees.
 * Prefer a real EditText reply field near the bottom action row; never treat static content as input.
 */
data class UssdA11yNode(
    val className: String?,
    val text: String?,
    val contentDescription: String?,
    val hintText: String?,
    val isEditable: Boolean,
    val isFocusable: Boolean,
    val isEnabled: Boolean,
    val isFocused: Boolean,
    /** Screen bounds; left/top/right/bottom. Null when unavailable. */
    val bounds: IntArray? = null,
) {
    val centerX: Int?
        get() = bounds?.let { (it[0] + it[2]) / 2 }

    val centerY: Int?
        get() = bounds?.let { (it[1] + it[3]) / 2 }

    val bottom: Int?
        get() = bounds?.get(3)

    fun hasUsableBounds(): Boolean {
        val b = bounds ?: return false
        return b.size >= 4 && (b[2] > b[0] || b[3] > b[1])
    }
}

object UssdDialogNodes {
    val BUTTON_LABELS = listOf("send", "ok", "close", "cancel", "back", "got it", "done")
    val SYSTEM_DIALOG_TEXTS = setOf("Pop-up window", "Carrier info")

    fun isEditTextClass(className: String?): Boolean =
        className?.contains("EditText", ignoreCase = true) == true

    fun isButtonClass(className: String?): Boolean =
        className?.contains("button", ignoreCase = true) == true

    fun isTextViewClass(className: String?): Boolean =
        className?.contains("TextView", ignoreCase = true) == true &&
            !isEditTextClass(className)

    fun isReplyInputCandidate(node: UssdA11yNode): Boolean {
        if (!node.isEnabled || !node.isEditable) return false
        if (isTextViewClass(node.className) || isButtonClass(node.className)) return false
        return isEditTextClass(node.className) || node.isFocusable
    }

    fun isActionRowButton(node: UssdA11yNode): Boolean {
        if (!isButtonClass(node.className)) return false
        return isButtonLabel(node.text)
    }

    /**
     * Index of the USSD reply field, or null if none is clear enough to type into.
     * When several editable nodes exist, prefer the one closest to the bottom Cancel/Send row.
     */
    fun selectReplyInputIndex(nodes: List<UssdA11yNode>): Int? {
        val indices = nodes.indices.filter { isReplyInputCandidate(nodes[it]) }
        if (indices.isEmpty()) return null
        if (indices.size == 1) return indices.first()

        val actionAnchor = actionRowAnchor(nodes)
        if (actionAnchor != null) {
            val ranked = indices.sortedWith(
                compareBy<Int> { distanceToActionRow(nodes[it], actionAnchor) }
                    .thenByDescending { nodes[it].isFocused }
                    .thenBy { nodes[it].text.isNullOrBlank().not() }
                    .thenByDescending { isEditTextClass(nodes[it].className) },
            )
            return ranked.first()
        }

        indices.firstOrNull { nodes[it].isFocused }?.let { return it }
        indices.firstOrNull { nodes[it].text.isNullOrBlank() }?.let { return it }

        val sendIndex = nodes.indices.lastOrNull { isPrimaryActionButton(nodes[it]) }
        if (sendIndex != null) {
            for (i in sendIndex - 1 downTo 0) {
                if (isReplyInputCandidate(nodes[i])) return i
            }
        }

        return indices.lastOrNull { isEditTextClass(nodes[it].className) } ?: indices.last()
    }

    fun isPrimaryActionButton(node: UssdA11yNode): Boolean {
        if (!isButtonClass(node.className)) return false
        val label = node.text?.trim()?.lowercase(Locale.ROOT) ?: return false
        return label == "send" || label == "ok"
    }

    fun isButton(node: UssdA11yNode): Boolean = isButtonClass(node.className)

    fun isButtonLabel(text: String?): Boolean {
        val lower = text?.trim()?.lowercase(Locale.ROOT) ?: return false
        return BUTTON_LABELS.any { it == lower }
    }

    fun collectMessageTexts(nodes: List<UssdA11yNode>): List<String> {
        val replyIndex = selectReplyInputIndex(nodes)
        val out = LinkedHashSet<String>()
        nodes.forEachIndexed { index, node ->
            if (index == replyIndex) return@forEachIndexed
            if (isReplyInputCandidate(node)) return@forEachIndexed
            if (isButton(node) && isButtonLabel(node.text)) return@forEachIndexed

            addText(out, node.text)
            addText(out, node.contentDescription)
            if (!isReplyInputCandidate(node)) {
                addText(out, node.hintText)
            }
        }
        return out.filter { it !in SYSTEM_DIALOG_TEXTS }.toList()
    }

    fun messageFingerprint(nodes: List<UssdA11yNode>): String =
        collectMessageTexts(nodes).joinToString("\n").trim()

    fun replyTextMatches(actual: String?, expected: String): Boolean {
        val a = actual?.trim() ?: return false
        return a == expected.trim()
    }

    /**
     * Top-center of the Cancel/Send (or OK) action row — reply EditText sits just above this.
     */
    private fun actionRowAnchor(nodes: List<UssdA11yNode>): Pair<Int, Int>? {
        val actionButtons = nodes.filter { isActionRowButton(it) && it.hasUsableBounds() }
        if (actionButtons.isEmpty()) return null

        val top = actionButtons.minOf { it.bounds!![1] }
        val left = actionButtons.minOf { it.bounds!![0] }
        val right = actionButtons.maxOf { it.bounds!![2] }
        return (left + right) / 2 to top
    }

    /**
     * Lower = closer. Heavily weights vertical gap above the action row (typical USSD layout)
     * and lightly weights horizontal distance to the row center.
     * Candidates below the buttons or without bounds sort last.
     */
    private fun distanceToActionRow(node: UssdA11yNode, anchor: Pair<Int, Int>): Long {
        if (!node.hasUsableBounds()) return Long.MAX_VALUE / 2
        val (anchorX, anchorTop) = anchor
        val nodeBottom = node.bottom!!
        val nodeCx = node.centerX!!
        val verticalGap = (anchorTop - nodeBottom).toLong()
        val horizontalGap = kotlin.math.abs(nodeCx - anchorX).toLong()
        // Prefer nodes sitting just above the buttons; penalize nodes far above (content area)
        // and heavily penalize anything whose bottom is below the action-row top.
        val verticalScore = when {
            verticalGap < 0 -> 1_000_000L - verticalGap
            else -> verticalGap
        }
        return verticalScore * 1000L + horizontalGap
    }

    private fun addText(out: MutableSet<String>, value: String?) {
        val trimmed = value?.trim() ?: return
        if (trimmed.isNotEmpty()) out.add(trimmed)
    }
}
