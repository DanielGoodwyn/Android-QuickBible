package com.quickbible.quickbible;

import java.io.InputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

/** Installed text, parsed once and indexed by book and chapter. */
public final class BundledBible extends DefaultHandler {
    private final Map<String, Map<Integer, List<String>>> books = new HashMap<>();
    private String book = "", field = "";
    private int chapter = 0;
    private final StringBuilder text = new StringBuilder();
    private boolean valid = true;

    public BundledBible(InputStream source) throws Exception {
        XMLReader reader = SAXParserFactory.newInstance().newSAXParser().getXMLReader();
        reader.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
        reader.setContentHandler(this);
        reader.parse(new InputSource(source));
        if (!valid || books.isEmpty()) throw new IllegalArgumentException("Invalid bundled Bible");
    }
    public int bookCount() { return books.size(); }
    public int chapterCount() {
        int count = 0; for (Map<Integer, List<String>> chapters : books.values()) count += chapters.size(); return count;
    }
    public int verseCount() {
        int count = 0; for (Map<Integer, List<String>> chapters : books.values()) for (List<String> verses : chapters.values()) count += verses.size(); return count;
    }
    private static String canonicalBook(String name) {
        return name.equals("Psalm") ? "Psalms" : name;
    }
    public List<String> verses(String name, int number) {
        Map<Integer, List<String>> chapters = books.get(canonicalBook(name));
        List<String> verses = chapters == null ? null : chapters.get(number);
        return verses == null ? Collections.emptyList() : Collections.unmodifiableList(verses);
    }
    public static List<String> validSelection(List<String> values, int verseCount) {
        List<String> valid = new ArrayList<>();
        if (values != null) for (String value : values) {
            try {
                int index = Integer.parseInt(value);
                String normalized = Integer.toString(index);
                if (index >= 0 && index < verseCount && !valid.contains(normalized)) valid.add(normalized);
            } catch (NumberFormatException ignored) { }
        }
        if (valid.isEmpty()) valid.add("x");
        return valid;
    }

    private void finishField() {
        String value = text.toString().trim();
        if (field.equals("h")) book = canonicalBook(value);
        else if (field.equals("c") && !value.isEmpty()) chapter = Integer.parseInt(value.split(":")[0]);
        else if (field.equals("v")) {
            if (value.isEmpty() || book.isEmpty() || chapter < 1) valid = false;
            else {
                Map<Integer, List<String>> chapters = books.get(book);
                if (chapters == null) { chapters = new HashMap<>(); books.put(book, chapters); }
                List<String> verses = chapters.get(chapter);
                if (verses == null) { verses = new ArrayList<>(); chapters.put(chapter, verses); }
                verses.add(value);
            }
        }
        field = ""; text.setLength(0);
    }
    @Override public void startElement(String uri, String localName, String name, Attributes attributes) {
        if (name.equals("book")) { finishField(); book = ""; chapter = 0; }
        if (name.equals("h") || name.equals("c") || name.equals("v")) {
            finishField(); if (name.equals("c")) chapter++; field = name;
        } else if (name.equals("ve")) finishField();
    }
    @Override public void characters(char[] characters, int start, int length) { if (!field.isEmpty()) text.append(characters, start, length); }
    @Override public void endElement(String uri, String localName, String name) {
        if (name.equals(field) && !text.toString().trim().isEmpty()) finishField();
        if (name.equals("book")) finishField();
    }
}
