package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.Minecraft
import net.minecraft.gizmos.GizmoStyle
import net.minecraft.gizmos.Gizmos
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB

enum class WaypointStyle { OUTLINE, FILLED, FILLED_OUTLINE }

object WaypointUtils {
    private const val OUTLINE_WIDTH = 2.5f

    fun drawWaypoint(
        center: Triple<Double, Double, Double>,
        size: Triple<Double, Double, Double>,
        rgb: Int,
        style: WaypointStyle,
        opacity: Float = 0.3f,
        depthCheck: Boolean = true
    ) {
        val (x, y, z) = center
        val (sx, sy, sz) = size
        val box = AABB(x - sx / 2, y - sy / 2, z - sz / 2, x + sx / 2, y + sy / 2, z + sz / 2)

        val color = rgb and 0xFFFFFF
        val fill = ((opacity.coerceIn(0f, 1f) * 255).toInt() shl 24) or color
        val outline = (0xFF shl 24) or color
        val gizmoStyle = when (style) {
            WaypointStyle.OUTLINE -> GizmoStyle.stroke(outline, OUTLINE_WIDTH)
            WaypointStyle.FILLED -> GizmoStyle.fill(fill)
            WaypointStyle.FILLED_OUTLINE -> GizmoStyle.strokeAndFill(outline, OUTLINE_WIDTH, fill)
        }
        val properties = Gizmos.cuboid(box, gizmoStyle)
        if (!depthCheck) properties.setAlwaysOnTop()
    }

    fun entityCoordsOf(entity: Entity, partialTick: Float = currentPartialTick()): Triple<Double, Double, Double> {
        val pos = entity.getPosition(partialTick)
        return Triple(pos.x, pos.y + entity.bbHeight / 2.0, pos.z)
    }

    fun entityHitboxOf(entity: Entity): Triple<Double, Double, Double> {
        val box = entity.boundingBox
        return Triple(box.xsize, box.ysize, box.zsize)
    }

    private fun currentPartialTick(): Float =
        Minecraft.getInstance().deltaTracker.getGameTimeDeltaPartialTick(false)
}
