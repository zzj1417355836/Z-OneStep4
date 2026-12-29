package com.sangluo.onestep.feature.search;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class AppSearchIndexTest {
    private final List<String> apps = Arrays.asList("企业微信", "微信读书", "微信", "微信", "QQ音乐", "A B C");
    private final Map<String, String> syllables = Map.of(
            "微", "Wei", "信", "Xin", "企", "qi", "业", "ye", "读", "du", "书", "shu",
            "音", "yin", "乐", "le");
    private final AppSearchIndex<String> index = new AppSearchIndex<>(apps, name -> name, syllables::get);

    @Test public void emptyQueryIncludesAllPagesDockAndProfilesInOriginalOrder() {
        assertEquals(apps, index.search("  "));
    }

    @Test public void ranksExactThenPrefixThenSubstringWithoutMergingProfiles() {
        List<String> expected = Arrays.asList("微信", "微信", "微信读书", "企业微信");
        assertEquals(expected, index.search("微信"));
        assertEquals(expected, index.search("wX"));
        assertEquals(expected, index.search(" WEI xin "));
    }

    @Test public void mixedLabelsPreserveLatinRunsAndNormalizeWidth() {
        assertEquals(Collections.singletonList("QQ音乐"), index.search("qq音乐"));
        assertEquals(Collections.singletonList("QQ音乐"), index.search("qqyy"));
        assertEquals(Collections.singletonList("A B C"), index.search("Ａbc"));
    }

    @Test public void commonPolyphonicWordsUseContext() {
        Map<String, String> isolated = Map.of("银", "yin", "行", "xing", "重", "zhong", "庆", "qing",
                "长", "zhang", "安", "an", "沙", "sha");
        AppSearchIndex<String> names = new AppSearchIndex<>(
                Arrays.asList("重庆银行", "长安", "长沙"), name -> name, isolated::get);
        assertEquals(Collections.singletonList("重庆银行"), names.search("cqyh"));
        assertEquals(Collections.singletonList("长安"), names.search("changan"));
        assertEquals(Collections.singletonList("长沙"), names.search("cs"));
        assertEquals(Collections.singletonList("QQ音乐"), index.search("qqyinyue"));
    }

    @Test public void missingNameReturnsNoResults() {
        assertTrue(index.search("不存在").isEmpty());
    }
}
