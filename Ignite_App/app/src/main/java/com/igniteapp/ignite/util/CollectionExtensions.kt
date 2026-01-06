package com.igniteapp.ignite.util

/**
 * Toggles an item in a Set — adds it if missing, removes it if present.
 */
fun Set<String>.toggle(item: String): Set<String> =
    if (contains(item)) this - item else this + item