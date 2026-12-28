/*
 * SoftUi - Android UI component library
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/**
 * GitHub 风格 Markdown 块级解析：标题 / 段落 / 列表（嵌套、任务、续行）/
 * 围栏代码块 / 引用 / 分隔线 / 管道表格 / Setext 标题。
 */
public class SoftUiMarkdownTest {

    @Test public void atxHeadingsAndClosingHashes() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse(
                "# 一级\n## 二级 ##\n### 三级标题\n#### 带 # 号");
        assertEquals(4, blocks.size());
        assertEquals(SoftUiMarkdown.Block.HEADING, blocks.get(0).type);
        assertEquals(1, blocks.get(0).level);
        assertEquals("一级", blocks.get(0).text);
        assertEquals(2, blocks.get(1).level);
        assertEquals("二级", blocks.get(1).text);
        assertEquals(3, blocks.get(2).level);
        assertEquals("三级标题", blocks.get(2).text);
        assertEquals(4, blocks.get(3).level);
        assertEquals("带 # 号", blocks.get(3).text);
    }

    @Test public void setextHeadings() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse("主标题\n===\n副标题\n---");
        assertEquals(2, blocks.size());
        assertEquals(SoftUiMarkdown.Block.HEADING, blocks.get(0).type);
        assertEquals(1, blocks.get(0).level);
        assertEquals("主标题", blocks.get(0).text);
        assertEquals(2, blocks.get(1).level);
        assertEquals("副标题", blocks.get(1).text);
    }

    @Test public void paragraphJoinsLinesAndSplitsOnBlank() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse("第一行\n第二行\n\n新段落");
        assertEquals(2, blocks.size());
        assertEquals(SoftUiMarkdown.Block.PARAGRAPH, blocks.get(0).type);
        assertEquals("第一行\n第二行", blocks.get(0).text);
        assertEquals("新段落", blocks.get(1).text);
    }

    @Test public void fencedCodeBlockAndUnclosedFence() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse(
                "```kotlin\nval a = 1\nval b = 2\n```\n\n```\n未闭合\n代码");
        assertEquals(2, blocks.size());
        assertEquals(SoftUiMarkdown.Block.CODE, blocks.get(0).type);
        assertEquals("kotlin", blocks.get(0).lang);
        assertEquals("val a = 1\nval b = 2", blocks.get(0).text);
        assertEquals(SoftUiMarkdown.Block.CODE, blocks.get(1).type);
        assertEquals("未闭合\n代码", blocks.get(1).text);
    }

    @Test public void quoteCollectsConsecutiveLines() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse("> 引用一\n> 引用二\n\n正文");
        assertEquals(2, blocks.size());
        assertEquals(SoftUiMarkdown.Block.QUOTE, blocks.get(0).type);
        assertEquals("引用一\n引用二", blocks.get(0).text);
        assertEquals(SoftUiMarkdown.Block.PARAGRAPH, blocks.get(1).type);
    }

    @Test public void horizontalRule() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse("前\n\n---\n\n后");
        assertEquals(3, blocks.size());
        assertEquals(SoftUiMarkdown.Block.DIVIDER, blocks.get(1).type);
    }

    @Test public void listLevelsOrderedAndTaskList() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse(
                "- 一\n- 二\n  - 子项\n1. 第一\n3) 第三\n- [ ] 待办\n- [x] 已完成");
        assertEquals(7, blocks.size());
        assertEquals(SoftUiMarkdown.Block.LIST_ITEM, blocks.get(0).type);
        assertFalse(blocks.get(0).ordered);
        assertEquals(0, blocks.get(0).level);
        assertEquals("一", blocks.get(0).text);
        assertEquals("二", blocks.get(1).text);
        assertEquals(1, blocks.get(2).level);
        assertEquals("子项", blocks.get(2).text);
        assertTrue(blocks.get(3).ordered);
        assertEquals(1, blocks.get(3).number);
        assertEquals("第一", blocks.get(3).text);
        assertTrue(blocks.get(4).ordered);
        assertEquals(3, blocks.get(4).number);
        assertEquals("第三", blocks.get(4).text);
        assertEquals("☐ 待办", blocks.get(5).text);
        assertEquals("☑ 已完成", blocks.get(6).text);
    }

    @Test public void listContinuationLine() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse("- 第一行\n  续行\n- 下一项");
        assertEquals(2, blocks.size());
        assertEquals("第一行 续行", blocks.get(0).text);
        assertEquals("下一项", blocks.get(1).text);
    }

    @Test public void pipeTable() {
        List<SoftUiMarkdown.Block> blocks = SoftUiMarkdown.parse(
                "| 名称 | 说明 |\n| --- | :---: |\n| a | `x` |\n| b | 转义 \\| 竖线 |");
        assertEquals(1, blocks.size());
        SoftUiMarkdown.Block table = blocks.get(0);
        assertEquals(SoftUiMarkdown.Block.TABLE, table.type);
        assertEquals(3, table.rows.size());
        assertEquals("名称", table.rows.get(0)[0]);
        assertEquals("说明", table.rows.get(0)[1]);
        assertEquals("a", table.rows.get(1)[0]);
        assertEquals("`x`", table.rows.get(1)[1]);
        assertEquals("转义 | 竖线", table.rows.get(2)[1]);
    }

    @Test public void emptyAndNullInput() {
        assertTrue(SoftUiMarkdown.parse("").isEmpty());
        assertTrue(SoftUiMarkdown.parse(null).isEmpty());
    }
}
