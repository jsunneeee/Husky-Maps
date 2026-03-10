import java.util.Collection;
import java.util.List;

public interface LocationSearch {
    /**
     * Adds the given collection of autocompletion terms.
     *
     * @param terms collection containing elements to be added.
     */
    void addAll(Collection<? extends CharSequence> terms);

    /**
     * Returns all autocompletion terms that match the given prefix and tags.
     *
     * @param prefix search query.
     */
    List<CharSequence> allMatches(CharSequence prefix);

    /**
     * Returns true if and only if the given term matches the given prefix.
     *
     * @param prefix prefix template.
     * @param term term to check against the prefix.
     * @return true if and only if the given term matches the given prefix.
     */
    static boolean isPrefixOf(CharSequence prefix, CharSequence term) {
        if (prefix.length() <= term.length()) {
            CharSequence part = term.subSequence(0, prefix.length());
            return CharSequence.compare(prefix, part) == 0;
        }
        return false;
    }

    /**
     * Returns true if and only if the given term has the given tag.
     *
     * @param CharSequence tag 
     * @param term term to check against the tag
     * @return true if and only if the given term contains the given tag.
     */
    boolean hasTag(CharSequence tag, CharSequence term);

}