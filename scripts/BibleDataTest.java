package com.quickbible.quickbible;

import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public final class BibleDataTest {
    public static void main(String[] args) throws Exception {
        BundledBible web, kjv;
        try (FileInputStream source = new FileInputStream(args[0] + "/web.xml")) { web = new BundledBible(source); }
        try (FileInputStream source = new FileInputStream(args[0] + "/kjv.xml")) { kjv = new BundledBible(source); }
        if (web.bookCount() != 66 || web.chapterCount() != 1189 || kjv.bookCount() != 66 || kjv.chapterCount() != 1189 || kjv.verseCount() != 31102) throw new AssertionError("Incomplete installed Bible");
        for (String line : Files.readAllLines(Paths.get(args[1]), StandardCharsets.UTF_8)) {
            String[] fields = line.split("\t", 2);
            int colon = fields[0].lastIndexOf(':'), space = fields[0].lastIndexOf(' ', colon);
            String book = fields[0].substring(0, space);
            int chapter = Integer.parseInt(fields[0].substring(space + 1, colon)), verse = Integer.parseInt(fields[0].substring(colon + 1));
            if (!kjv.verses(book, chapter).get(verse - 1).equals(verse + ". " + fields[1])) throw new AssertionError(fields[0]);
        }
        if (!web.verses("John", 3).get(15).contains("For God so loved the world")) throw new AssertionError("WEB lookup");
        String webXml = new String(Files.readAllBytes(Paths.get(args[0], "web.xml")), StandardCharsets.UTF_8);
        java.util.regex.Matcher names = java.util.regex.Pattern.compile("<h>(.*?)</h>").matcher(webXml);
        int checkedChapters = 0;
        while (names.find()) {
            String name = names.group(1);
            for (int chapter = 1; !web.verses(name, chapter).isEmpty(); chapter++) {
                if (kjv.verses(name, chapter).isEmpty()) throw new AssertionError("Reader lookup: " + name + " " + chapter);
                checkedChapters++;
            }
        }
        if (checkedChapters != 1189 || !kjv.verses("Psalms", 114).get(0).contains("strange language")) throw new AssertionError("Psalms reader lookup");
        if (!kjv.verses("Psalm", 114).equals(kjv.verses("Psalms", 114))) throw new AssertionError("Psalm alias");
        System.out.println("All 1,189 reader chapter lookups pass, including Psalms 114.");
        java.util.List<String> selection = java.util.Arrays.asList("15", "25", "x", "-1", "bad");
        if (!BundledBible.validSelection(selection, web.verses("Romans", 14).size()).equals(java.util.Arrays.asList("15", "25"))) throw new AssertionError("WEB selection");
        if (!BundledBible.validSelection(selection, kjv.verses("Romans", 14).size()).equals(java.util.Arrays.asList("15"))) throw new AssertionError("KJV selection");
        if (!BundledBible.validSelection(java.util.Arrays.asList("25"), kjv.verses("Romans", 14).size()).equals(java.util.Arrays.asList("x"))) throw new AssertionError("Empty selection");
        System.out.println("Verse selection regression passed.");
        System.out.println("WEB " + web.verseCount() + " verses. All " + kjv.verseCount() + " KJV verses match the pinned source; both have 66 books and 1,189 chapters.");
    }
}
