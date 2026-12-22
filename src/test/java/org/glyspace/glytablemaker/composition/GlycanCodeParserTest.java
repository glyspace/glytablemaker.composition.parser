package org.glyspace.glytablemaker.composition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class GlycanCodeParserTest
{
    private final GlycanCodeParser parser = new GlycanCodeParser();

    private static GlycanCodeFormat format(String prefix, String postfix, String separator, ResidueType... positions)
    {
        GlycanCodeFormat f = new GlycanCodeFormat();
        f.setPositions(Arrays.asList(positions));
        f.setPrefix(prefix);
        f.setPostfix(postfix);
        f.setSeparator(separator);
        return f;
    }

    private static Map<ResidueType, Integer> counts(Object... pairs)
    {
        Map<ResidueType, Integer> m = new LinkedHashMap<ResidueType, Integer>();
        for (int i = 0; i < pairs.length; i += 2)
        {
            m.put((ResidueType) pairs[i], (Integer) pairs[i + 1]);
        }
        return m;
    }

    @Test
    public void nistCode()
    {
        Map<ResidueType, Integer> r = parser.parse("G43100", DefaultGlycanCodeFormats.nist());
        assertEquals(counts(ResidueType.HEX, 4, ResidueType.HEXNAC, 3, ResidueType.FUC, 1), r);
        // the order of the result is the order of the positions
        assertEquals(Arrays.asList(ResidueType.HEX, ResidueType.HEXNAC, ResidueType.FUC), Arrays.asList(r.keySet().toArray()));
        assertEquals(counts(ResidueType.NEUAC, 2, ResidueType.NEUGC, 1), parser.parse("  G00021 ", DefaultGlycanCodeFormats.nist()));
    }

    @Test
    public void lebrillaCode()
    {
        assertEquals(counts(ResidueType.HEX, 4, ResidueType.HEXNAC, 3, ResidueType.FUC, 1),
                parser.parse("N43100", DefaultGlycanCodeFormats.lebrilla()));
    }

    @Test
    public void codeOfAnotherFormatDoesNotMatch()
    {
        assertNull(parser.parse("G43100", DefaultGlycanCodeFormats.lebrilla()));
        assertNull(parser.parse("43100", DefaultGlycanCodeFormats.nist()));      // the prefix is part of the format
        assertNull(parser.parse("N43100", DefaultGlycanCodeFormats.nist()));
    }

    @Test
    public void wrongNumberOfDigits()
    {
        assertNull(parser.parse("G4310", DefaultGlycanCodeFormats.nist()));
        assertNull(parser.parse("G4310000", DefaultGlycanCodeFormats.nist()));   // two digits longer
        assertNull(parser.parse("G", DefaultGlycanCodeFormats.nist()));
        assertNull(parser.parse("", DefaultGlycanCodeFormats.nist()));
        assertNull(parser.parse(null, DefaultGlycanCodeFormats.nist()));
    }

    @Test
    public void notDigits()
    {
        assertNull(parser.parse("G4310x", DefaultGlycanCodeFormats.nist()));
        assertNull(parser.parse("G4-100", DefaultGlycanCodeFormats.nist()));
        assertNull(parser.parse("G4 100", DefaultGlycanCodeFormats.nist()));
        assertNull(parser.parse("G\u0664\u0663\u0661\u0660\u0660", DefaultGlycanCodeFormats.nist())); // Arabic-Indic digits
    }

    @Test
    public void allZeroIsNotAComposition()
    {
        assertNull(parser.parse("G00000", DefaultGlycanCodeFormats.nist()));
    }

    @Test
    public void fourDigitCodeWithoutPrefix()
    {
        GlycanCodeFormat f = format(null, null, null, ResidueType.HEX, ResidueType.HEXNAC, ResidueType.DHEX, ResidueType.NEUAC);
        assertEquals(counts(ResidueType.HEX, 8, ResidueType.HEXNAC, 2), parser.parse("8200", f));
        assertNull(parser.parse("0000", f));
        assertNull(parser.parse("820", f));
    }

    @Test
    public void firstPositionMayHaveTwoDigitsWhenTheCodeIsOneDigitLonger()
    {
        GlycanCodeFormat f = format(null, null, null, ResidueType.HEX, ResidueType.HEXNAC, ResidueType.DHEX, ResidueType.NEUAC);
        assertEquals(counts(ResidueType.HEX, 10, ResidueType.HEXNAC, 2), parser.parse("10200", f));
        assertEquals(counts(ResidueType.HEX, 99, ResidueType.HEXNAC, 9, ResidueType.DHEX, 9, ResidueType.NEUAC, 9), parser.parse("99999", f));
        assertEquals(counts(ResidueType.HEX, 12, ResidueType.HEXNAC, 3, ResidueType.DHEX, 1, ResidueType.NEUAC, 4), parser.parse("12314", f));
        assertEquals(counts(ResidueType.HEX, 8, ResidueType.HEXNAC, 2), parser.parse("8200", f));        // same length as positions
        assertNull(parser.parse("05200", f));        // two digits do not start with 0
        assertNull(parser.parse("102000", f));       // two digits longer: not allowed
        assertNull(parser.parse("820", f));          // shorter
        // the second position never takes two digits: "10200" is Hex 10, not Hex 1 with a 2-digit HexNAc 
        // with the prefix of the NIST format
        assertEquals(counts(ResidueType.HEX, 11, ResidueType.HEXNAC, 3, ResidueType.FUC, 1), parser.parse("G113100", DefaultGlycanCodeFormats.nist()));
        assertNull(parser.parse("G1103100", DefaultGlycanCodeFormats.nist()));
        // a format with a separator that is not used in the code follows the same rule
        GlycanCodeFormat sep = format(null, null, "_", ResidueType.HEX, ResidueType.HEXNAC, ResidueType.DHEX, ResidueType.NEUAC);
        assertEquals(counts(ResidueType.HEX, 10, ResidueType.HEXNAC, 2), parser.parse("10200", sep));
        assertEquals(counts(ResidueType.HEX, 10, ResidueType.HEXNAC, 12), parser.parse("10_12_0_0", sep));   // with separators any number can have several digits
    }

    @Test
    public void separators()
    {
        GlycanCodeFormat f = format(null, null, "_", ResidueType.HEX, ResidueType.HEXNAC, ResidueType.FUC, ResidueType.NEUAC, ResidueType.NEUGC);
        assertEquals(counts(ResidueType.HEX, 4, ResidueType.HEXNAC, 3, ResidueType.FUC, 1), parser.parse("4_3_1_0_0", f));
        assertEquals(counts(ResidueType.HEX, 12, ResidueType.NEUGC, 1), parser.parse("12_0_0_0_1", f));   // more than one digit
        assertEquals(counts(ResidueType.HEX, 4, ResidueType.HEXNAC, 3, ResidueType.FUC, 1), parser.parse("43100", f));  // the separator can be left out
        assertNull(parser.parse("4_3_1_0", f));      // too few numbers
        assertNull(parser.parse("4_3_1_0_0_0", f));  // too many
        assertNull(parser.parse("4__1_0_0", f));     // empty number
        assertNull(parser.parse("4_3_1_0_x", f));
        assertNull(parser.parse("_4_3_1_0", f));

        GlycanCodeFormat dot = format("G", null, ".", ResidueType.HEX, ResidueType.HEXNAC);
        assertEquals(counts(ResidueType.HEX, 5, ResidueType.HEXNAC, 4), parser.parse("G5.4", dot));  // "." is not a pattern here
        assertNull(parser.parse("G5x4", dot));
    }

    @Test
    public void prefixAndPostfix()
    {
        GlycanCodeFormat f = format("(", ")", null, ResidueType.HEX, ResidueType.HEXNAC);
        assertEquals(counts(ResidueType.HEX, 4, ResidueType.HEXNAC, 3), parser.parse("(43)", f));
        assertNull(parser.parse("(43", f));
        assertNull(parser.parse("43)", f));
        assertNull(parser.parse("()", f));
        GlycanCodeFormat same = format("x", "x", null, ResidueType.HEX);
        assertNull(parser.parse("x", same));         // one x cannot be prefix and postfix at once
        assertEquals(counts(ResidueType.HEX, 5), parser.parse("x5x", same));
    }

    @Test
    public void formatProblems()
    {
        assertTrue(GlycanCodeParser.check(DefaultGlycanCodeFormats.nist()).isEmpty());
        assertTrue(GlycanCodeParser.check(DefaultGlycanCodeFormats.lebrilla()).isEmpty());
        assertEquals(1, GlycanCodeParser.check(format(null, null, null)).size());                                // no residues
        assertEquals(1, GlycanCodeParser.check(format(null, null, null, ResidueType.HEX, ResidueType.HEX)).size()); // twice
        assertEquals(1, GlycanCodeParser.check(format(null, null, "1", ResidueType.HEX)).size());                // digit separator
        assertEquals(1, GlycanCodeParser.check(format("G1", null, null, ResidueType.HEX)).size());               // prefix ends with digit
        assertEquals(1, GlycanCodeParser.check(format(null, "0x", null, ResidueType.HEX)).size());               // postfix starts with digit
        assertThrows(IllegalArgumentException.class, () -> parser.parse("1", format(null, null, null)));
        assertEquals(1, GlycanCodeParser.check(null).size());
    }
}
