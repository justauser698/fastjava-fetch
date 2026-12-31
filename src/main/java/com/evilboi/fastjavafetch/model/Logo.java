package com.evilboi.fastjavafetch.model;

import java.util.List;

/**
 * Represents an ASCII/Unicode OS logo along with its theme colors.
 */
public record Logo(
        String id,
        String displayName,
        String primaryColor,
        String secondaryColor,
        String accentColor,
        List<String> lines
) {
}
