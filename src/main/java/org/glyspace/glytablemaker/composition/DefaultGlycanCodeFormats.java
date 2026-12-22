package org.glyspace.glytablemaker.composition;

import java.util.Arrays;

/** The two glycan code formats that are supplied with the application (system defined). Use them to seed the table. */
public final class DefaultGlycanCodeFormats
{
    private DefaultGlycanCodeFormats()
    {
    }

    /** "NIST glycan code", e.g. G43100: Hex, HexNAc, Fuc, Neu5Ac, Neu5Gc, one digit each, prefix G. */
    public static GlycanCodeFormat nist()
    {
        return create("G");
    }

    /** "Lebrilla five digit code", e.g. N43100: the same five positions with prefix N. */
    public static GlycanCodeFormat lebrilla()
    {
        return create("N");
    }

    private static GlycanCodeFormat create(String a_prefix)
    {
        GlycanCodeFormat t_format = new GlycanCodeFormat();
        t_format.setPositions(Arrays.asList(ResidueType.HEX, ResidueType.HEXNAC, ResidueType.FUC,
                ResidueType.NEUAC, ResidueType.NEUGC));
        t_format.setPrefix(a_prefix);
        return t_format;
    }
}
