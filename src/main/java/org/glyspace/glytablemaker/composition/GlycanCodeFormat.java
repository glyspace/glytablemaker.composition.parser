package org.glyspace.glytablemaker.composition;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Definition of a glycan code format, for example "G43100": each position of the number holds the count of one residue.
 * This is the object the "definition" column of a glycan code format record is read into (same idea as CompositionFormat),
 * serialized as
 * <pre>
 * {"positions": ["HEX","HEXNAC","FUC","NEUAC","NEUGC"], "prefix": "G", "postfix": null, "separator": null}
 * </pre>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GlycanCodeFormat
{

    /** The residue of each position of the code, left to right (this is the order shown as badges in the dialog). */
    private List<ResidueType> positions = new ArrayList<ResidueType>();

    /** Text that has to precede the number, e.g. "G" or "N". It is not part of the composition. Null or empty: none. */
    private String prefix = null;

    /** Text that has to follow the number. It is not part of the composition. Null or empty: none. */
    private String postfix = null;

    /**
     * Text that may separate the numbers of the positions, e.g. "_" or ".". Null or empty: none.
     * Without separators every position has one digit, except that the first position may have two when the code is one
     * digit longer than the number of positions. With separators every number can have several digits.
     */
    private String separator = null;

    public GlycanCodeFormat()
    {
        super();
    }

    public List<ResidueType> getPositions()
    {
        return this.positions;
    }

    public void setPositions(List<ResidueType> a_positions)
    {
        this.positions = a_positions;
    }

    public String getPrefix()
    {
        return this.prefix;
    }

    public void setPrefix(String a_prefix)
    {
        this.prefix = a_prefix;
    }

    public String getPostfix()
    {
        return this.postfix;
    }

    public void setPostfix(String a_postfix)
    {
        this.postfix = a_postfix;
    }

    public String getSeparator()
    {
        return this.separator;
    }

    public void setSeparator(String a_separator)
    {
        this.separator = a_separator;
    }
}
