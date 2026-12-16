package com.example.myapplication.main.base.nav

/** Review only (debuggable builds): `am start ... --es route "MatchThePicture/1/1"` opens that route straight away. */
object DebugNav {
    var route: String? = null
    /** review only: open the Nth tab / Nth sound of a Learn board (`--ei learn_g 2 --ei learn_t 1`) */
    var learnGroup: Int? = null
    var learnTopic: Int? = null
}
