package com.airtribe.meditrack.interfaces;

/** Something that can be matched against a search keyword. */
public interface Searchable {
    String searchText();

    default boolean matches(String keyword) {
        return searchText().toLowerCase().contains(keyword.trim().toLowerCase());
    }
}
