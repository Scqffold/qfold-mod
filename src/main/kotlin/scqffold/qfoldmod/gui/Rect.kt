package scqffold.qfoldmod.gui

data class Rect(val x1: Int, val y1: Int, val x2: Int, val y2: Int) {
    fun contains(x: Int, y: Int) = x in x1..x2 && y in y1..y2
}
