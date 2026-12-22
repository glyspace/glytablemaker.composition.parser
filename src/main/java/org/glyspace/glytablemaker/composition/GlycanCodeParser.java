package org.glyspace.glytablemaker.composition;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Reads a glycan code such as "G43100" into residue counts, following a {@link GlycanCodeFormat}.
 * Works like {@link CompositionParser}: the result is a Map of residue to count, or null when the text does not match
 * the format. Create a new instance per use is not required (there is no state), but it is cheap.
 *
 * <pre>
 * 1. trim the text, remove the prefix and the postfix (both have to be there when the format defines them)
 * 2. the rest is the number
 *      - it contains the separator (when the format has one): split at the separators; there must be exactly one
 *        number per position, and a number can have more than one digit
 *      - otherwise: one digit per position. Only when the code has exactly one digit more than there are positions,
 *        the first position has two digits (a count from 10 to 99, e.g. "10200" for four positions: 10, 2, 0, 0).
 *        Any other length does not match.
 * 3. positions with a count of 0 are left out. A code in which all counts are 0 does not match.
 * </pre>
 */
public class GlycanCodeParser
{
    private static final int MAX_SEPARATED_NUMBER_LENGTH = 6;

    /**
     * @param a_input the glycan code as entered
     * @param a_format the format to read it with
     * @return residue counts in the order of the positions of the format (counts of 0 are left out), or null when the
     *         code does not match the format
     * @throws IllegalArgumentException when the format itself is not usable (see {@link #check(GlycanCodeFormat)})
     */
    public Map<ResidueType, Integer> parse(String a_input, GlycanCodeFormat a_format)
    {
        List<String> t_problems = check(a_format);
        if (!t_problems.isEmpty())
        {
            throw new IllegalArgumentException(
                    "The glycan code format cannot be used: " + String.join("; ", t_problems));
        }
        if (a_input == null)
        {
            return null;
        }

        String t_code = a_input.trim();
        String t_prefix = empty(a_format.getPrefix());
        String t_postfix = empty(a_format.getPostfix());
        String t_separator = empty(a_format.getSeparator());

        // 1. prefix and postfix
        if (!t_prefix.isEmpty())
        {
            if (!t_code.startsWith(t_prefix))
            {
                return null;
            }
            t_code = t_code.substring(t_prefix.length());
        }
        if (!t_postfix.isEmpty())
        {
            if (!t_code.endsWith(t_postfix))
            {
                return null;
            }
            t_code = t_code.substring(0, t_code.length() - t_postfix.length());
        }
        if (t_code.isEmpty())
        {
            return null;
        }

        // 2. the counts, one per position
        int[] t_counts;
        if (!t_separator.isEmpty() && t_code.contains(t_separator))
        {
            t_counts = this.parseSeparated(t_code, t_separator, a_format.getPositions().size());
        }
        else
        {
            t_counts = this.parseContiguous(t_code, a_format.getPositions().size());
        }
        if (t_counts == null)
        {
            return null;
        }

        // 3. residues with a count
        Map<ResidueType, Integer> t_result = new LinkedHashMap<ResidueType, Integer>();
        for (int i = 0; i < t_counts.length; i++)
        {
            if (t_counts[i] > 0)
            {
                t_result.put(a_format.getPositions().get(i), t_counts[i]);
            }
        }
        return t_result.isEmpty() ? null : t_result;
    }

    // "4_3_1_0_0": one number per position
    private int[] parseSeparated(String a_code, String a_separator, int a_positionCount)
    {
        String[] t_parts = a_code.split(Pattern.quote(a_separator), -1);
        if (t_parts.length != a_positionCount)
        {
            return null;
        }
        int[] t_counts = new int[a_positionCount];
        for (int i = 0; i < t_parts.length; i++)
        {
            String t_part = t_parts[i];
            if (t_part.isEmpty() || t_part.length() > MAX_SEPARATED_NUMBER_LENGTH || !allDigits(t_part))
            {
                return null;
            }
            t_counts[i] = Integer.parseInt(t_part);
        }
        return t_counts;
    }

    // "43100": one digit per position; one extra digit means that the first position has two digits
    private int[] parseContiguous(String a_code, int a_positionCount)
    {
        if (!allDigits(a_code))
        {
            return null;
        }
        int t_extra = a_code.length() - a_positionCount;
        if (t_extra != 0 && t_extra != 1)
        {
            return null;
        }
        int[] t_counts = new int[a_positionCount];
        int t_pos = 0;
        for (int i = 0; i < a_positionCount; i++)
        {
            int t_width = (i == 0 && t_extra == 1) ? 2 : 1;
            if (t_width == 2 && a_code.charAt(0) == '0')
            {
                return null; // a number of two digits does not start with 0
            }
            t_counts[i] = Integer.parseInt(a_code.substring(t_pos, t_pos + t_width));
            t_pos += t_width;
        }
        return t_counts;
    }

    /**
     * Problems that make a format unusable. Use it when a format is saved as well, so that a bad definition is never stored.
     * @return the list of problems, empty when the format is fine
     */
    public static List<String> check(GlycanCodeFormat a_format)
    {
        List<String> t_problems = new ArrayList<String>();
        if (a_format == null)
        {
            t_problems.add("there is no format");
            return t_problems;
        }
        List<ResidueType> t_positions = a_format.getPositions();
        if (t_positions == null || t_positions.isEmpty())
        {
            t_problems.add("at least one residue is required");
        }
        else
        {
            for (int i = 0; i < t_positions.size(); i++)
            {
                if (t_positions.get(i) == null)
                {
                    t_problems.add("position " + (i + 1) + " has no residue");
                }
                else if (t_positions.indexOf(t_positions.get(i)) != i)
                {
                    t_problems.add("residue " + t_positions.get(i).getWurcsName() + " is used for more than one position");
                }
            }
        }
        String t_separator = empty(a_format.getSeparator());
        if (containsDigit(t_separator))
        {
            t_problems.add("the separator cannot contain digits");
        }
        String t_prefix = empty(a_format.getPrefix());
        if (!t_prefix.isEmpty() && isDigit(t_prefix.charAt(t_prefix.length() - 1)))
        {
            t_problems.add("the prefix cannot end with a digit");
        }
        String t_postfix = empty(a_format.getPostfix());
        if (!t_postfix.isEmpty() && isDigit(t_postfix.charAt(0)))
        {
            t_problems.add("the postfix cannot start with a digit");
        }
        return t_problems;
    }

    private static String empty(String a_text)
    {
        return a_text == null ? "" : a_text;
    }

    private static boolean isDigit(char a_char)
    {
        return a_char >= '0' && a_char <= '9'; // ASCII only: Character.isDigit also accepts digits of other scripts
    }

    private static boolean containsDigit(String a_text)
    {
        for (int i = 0; i < a_text.length(); i++)
        {
            if (isDigit(a_text.charAt(i)))
            {
                return true;
            }
        }
        return false;
    }

    private static boolean allDigits(String a_text)
    {
        if (a_text.isEmpty())
        {
            return false;
        }
        for (int i = 0; i < a_text.length(); i++)
        {
            if (!isDigit(a_text.charAt(i)))
            {
                return false;
            }
        }
        return true;
    }
}
