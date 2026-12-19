package com.example.viewer.ui

import java.util.concurrent.atomic.AtomicLong

internal class ReaderRequests {
    private val generation = AtomicLong()

fun next(): Long = generation.incrementAndGet()

fun current(id: Long): Boolean = generation.get() == id

fun snapshot(): Long = generation.get()

}
