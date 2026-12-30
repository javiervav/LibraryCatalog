package com.javiervav.librarycatalog.data

/** Text of a file of `src/test/resources`. */
internal fun fixture(name: String): String =
    checkNotNull(Fixtures::class.java.classLoader?.getResourceAsStream(name)) { "Missing $name" }
        .use { it.readBytes().toString(Charsets.UTF_8) }

private object Fixtures
