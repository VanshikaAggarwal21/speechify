package com.speechify.Ssml;

import javax.swing.text.html.parser.Parser;

/**
 * SSML (Speech Synthesis Markup Language) is a subset of XML specifically
 * designed for controlling synthesis. You can see examples of how the SSML
 * should be parsed in com.speechify.SSMLTest in `src/test/java/SSMLTest.java`.
 *
 * You may:
 *  - Read online guides to supplement information given in com.speechify.SSMLTest to understand SSML syntax.
 * You must not:
 *  - Use XML parsing libraries or the DocumentBuilderFactory. The task should be solved only using string manipulation.
 *  - Read guides about how to code an XML or SSML parser.
 */

import java.util.*;


public class Ssml {


    // Parse a string into a SSMLNode tree. Throws on malformed input.
    public static SSMLNode parseSSML(String ssml) {
        if (ssml == null) throw new IllegalArgumentException("ssml is null");
        Parser p = new Parser(ssml);
        List<SSMLNode> children = p.parseChildrenUntil(null);

        return new SSMLElement("_root", List.of(), children);
    }

    public static String ssmlNodeToText(SSMLNode node) {
        StringBuilder sb = new StringBuilder();
        collectText(node, sb);
        return sb.toString();
    }

    private static void collectText(SSMLNode node, StringBuilder out) {
        if (node instanceof SSMLText t) {
            out.append(unescapeXMLChars(t.value()));
        } else if (node instanceof SSMLElement el) {
            for (SSMLNode child : el.children()) collectText(child, out);
        }
    }


    private static final class Parser {
        private final String s;
        private int i;

        Parser(String s) { this.s = s; this.i = 0; }

        List<SSMLNode> parseChildrenUntil(String stopTag) {
            List<SSMLNode> nodes = new ArrayList<>();
            while (i < s.length()) {
                if (peek("</")) {
                    String name = readCloseTag();
                    if (stopTag == null || !stopTag.equals(name))
                        throw error("Unexpected close tag: " + name);
                    return nodes;
                } else if (peek("<")) {
                    nodes.add(readElement());
                    if (stopTag == null && i >= s.length()) break;
                } else {
                    nodes.add(readText());
                }
            }
            if (stopTag != null) throw error("Missing closing tag for: " + stopTag);
            return nodes;
        }

        private SSMLNode readElement() {
            expect('<');
            skipSpaces();
            String name = readName();
            skipSpaces();
            List<SSMLAttribute> attrs = readAttributes();
            skipSpaces();

            if (peek("/>")) { i += 2; // self closing
                return new SSMLElement(name, attrs, List.of());
            }
            expect('>');
            List<SSMLNode> children = parseChildrenUntil(name);

            return new SSMLElement(name, attrs, children);
        }

        private SSMLNode readText() {
            int start = i;
            while (i < s.length() && s.charAt(i) != '<') i++;
            String raw = s.substring(start, i);
            return new SSMLText(raw);
        }

        private String readCloseTag() {
            expect('<'); expect('/');
            skipSpaces();
            String name = readName();
            skipSpaces();
            expect('>');
            return name;
        }

        private List<SSMLAttribute> readAttributes() {
            List<SSMLAttribute> attrs = new ArrayList<>();
            while (i < s.length() && !peek(">") && !peek("/>")) {
                String key = readName();
                skipSpaces();
                expect('=');
                skipSpaces();
                String val = readQuoted();
                attrs.add(new SSMLAttribute(key, val));
                skipSpaces();
            }
            return attrs;
        }

        private String readName() {
            int start = i;
            while (i < s.length()) {
                char c = s.charAt(i);
                if (Character.isLetterOrDigit(c) || c == '-' || c == '_' || c == ':') i++;
                else break;
            }
            if (i == start) throw error("Expected name");
            return s.substring(start, i);
        }

        private String readQuoted() {
            if (i >= s.length()) throw error("Expected quoted value");
            char q = s.charAt(i);
            if (q != '"' && q != '\'') throw error("Expected quote");
            i++;
            int start = i;
            while (i < s.length() && s.charAt(i) != q) i++;
            if (i >= s.length()) throw error("Unterminated quoted value");
            String val = s.substring(start, i);
            i++; // consume quote
            return val;
        }

        private void skipSpaces() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        }

        private boolean peek(String x) {
            return s.regionMatches(i, x, 0, x.length());
        }

        private void expect(char c) {
            if (i >= s.length() || s.charAt(i) != c) throw error("Expected '" + c + "'");
            i++;
        }

        private RuntimeException error(String msg) {
            return new IllegalArgumentException(msg + " at index " + i);
        }
    }

    public static String unescapeXMLChars(String text) {
        return text.replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&apos;", "'");
    }

    public sealed interface SSMLNode permits SSMLElement, SSMLText {}

    public record SSMLElement(String name, List<SSMLAttribute> attributes,
                              List<SSMLNode> children) implements SSMLNode {}

    public record SSMLAttribute(String name, String value) {}

    public record SSMLText(String value) implements SSMLNode {}
}