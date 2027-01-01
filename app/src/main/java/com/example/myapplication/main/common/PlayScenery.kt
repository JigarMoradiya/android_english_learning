package com.example.myapplication.main.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.myapplication.R

// The game worlds, rendered in Blender (eng/art/blender/themes.py). Each has one picture per screen
// shape; the games draw their moving things (clouds, bubbles, vehicles) on top. Same as iOS PlayScenery.swift.

/** [anchor] is the height (fraction from the top) that stays put when the picture is cropped to the screen. */
enum class SceneArt(val anchor: Float, val land: Int, val landTab: Int, val port: Int, val portTab: Int) {
    TRAIN(0.7f, R.drawable.scene_train_land, R.drawable.scene_train_land_tab, R.drawable.scene_train_port, R.drawable.scene_train_port_tab),
    SPACE(0.88f, R.drawable.scene_space_land, R.drawable.scene_space_land_tab, R.drawable.scene_space_port, R.drawable.scene_space_port_tab),
    SEA(1f, R.drawable.scene_sea_land, R.drawable.scene_sea_land_tab, R.drawable.scene_sea_port, R.drawable.scene_sea_port_tab),
    ROAD(0.75f, R.drawable.scene_road_land, R.drawable.scene_road_land_tab, R.drawable.scene_road_port, R.drawable.scene_road_port_tab),
    SKY(0.9f, R.drawable.scene_sky_land, R.drawable.scene_sky_land_tab, R.drawable.scene_sky_port, R.drawable.scene_sky_port_tab),
    HARBOR(0.5f, R.drawable.scene_harbor_land, R.drawable.scene_harbor_land_tab, R.drawable.scene_harbor_port, R.drawable.scene_harbor_port_tab),
    // the harbour with its shore and lighthouse higher up, for pages whose buttons cover the lower half
    HARBOR_HIGH(0.35f, R.drawable.scene_harbor_high_land, R.drawable.scene_harbor_high_land_tab, R.drawable.scene_harbor_high_port, R.drawable.scene_harbor_high_port_tab),
    GARDEN(0.75f, R.drawable.scene_garden_land, R.drawable.scene_garden_land_tab, R.drawable.scene_garden_port, R.drawable.scene_garden_port_tab),
    // the garden with its fence and trees further down, for pages with tall things in the middle
    GARDEN_LOW(0.92f, R.drawable.scene_garden_low_land, R.drawable.scene_garden_low_land_tab, R.drawable.scene_garden_low_port, R.drawable.scene_garden_low_port_tab),
    PARTY(0.86f, R.drawable.scene_party_land, R.drawable.scene_party_land_tab, R.drawable.scene_party_port, R.drawable.scene_party_port_tab),
    PIRATES(0.9f, R.drawable.scene_pirates_land, R.drawable.scene_pirates_land_tab, R.drawable.scene_pirates_port, R.drawable.scene_pirates_port_tab)
}

/** The 3D cloud that [cloud] draws; loaded by the first scene that shows. */
internal object SceneSprites {
    var cloud: ImageBitmap? = null
}

/** The 3D vehicles (eng/art/blender/vehicles.py); each fills the same box the drawing code lays out. */
internal class VehicleArt(
    val rocket: ImageBitmap, val sub: ImageBitmap, val bus: ImageBitmap, val wheel: ImageBitmap,
    val parachute: ImageBitmap, val boat: ImageBitmap,
    val wagon: ImageBitmap, val car: ImageBitmap, val loco: ImageBitmap, val spoke: ImageBitmap
)

@Composable
internal fun rememberVehicleArt(): VehicleArt {
    val r = ImageBitmap.imageResource(R.drawable.scene_veh_rocket)
    val sub = ImageBitmap.imageResource(R.drawable.scene_veh_sub)
    val bus = ImageBitmap.imageResource(R.drawable.scene_veh_bus)
    val wheel = ImageBitmap.imageResource(R.drawable.scene_veh_wheel)
    val parachute = ImageBitmap.imageResource(R.drawable.scene_veh_parachute)
    val boat = ImageBitmap.imageResource(R.drawable.scene_veh_boat)
    val wagon = ImageBitmap.imageResource(R.drawable.scene_veh_wagon)
    val car = ImageBitmap.imageResource(R.drawable.scene_veh_car)
    val loco = ImageBitmap.imageResource(R.drawable.scene_veh_loco)
    val spoke = ImageBitmap.imageResource(R.drawable.scene_veh_spoke)
    return remember(r) { VehicleArt(r, sub, bus, wheel, parachute, boat, wagon, car, loco, spoke) }
}

/** A picture stretched over a rectangle of the canvas (the whole canvas by default). */
internal fun DrawScope.sprite(picture: ImageBitmap, left: Float = 0f, top: Float = 0f, width: Float = size.width, height: Float = size.height) {
    drawImage(picture, dstOffset = IntOffset(left.toInt(), top.toInt()), dstSize = IntSize(width.toInt(), height.toInt()), filterQuality = FilterQuality.Medium)
}

/** A round picture (wheel) of radius [r] turned [degrees] about [centre]. */
internal fun DrawScope.spinning(picture: ImageBitmap, centre: Offset, r: Float, degrees: Float) {
    rotate(degrees, centre) { sprite(picture, centre.x - r, centre.y - r, r * 2, r * 2) }
}

/** Full-screen 3D world. [over] draws the things that move, above the picture. */
@Composable
fun SceneBackdrop(art: SceneArt, modifier: Modifier = Modifier, over: (DrawScope.() -> Unit)? = null) {
    SceneSprites.cloud = ImageBitmap.imageResource(R.drawable.scene_cloud)
    Box(modifier) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val aspect = maxWidth / maxHeight
            val picture = when {
                aspect > 1.75f -> art.land
                aspect >= 1f -> art.landTab
                aspect < 0.62f -> art.port
                else -> art.portTab
            }
            Image(
                painter = painterResource(picture),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, art.anchor * 2f - 1f),
                modifier = Modifier.fillMaxSize()
            )
        }
        if (over != null) Canvas(Modifier.fillMaxSize()) { over() }
    }
}

/** A fluffy 3D cloud centred near ([cx], [cy]); [s] is the size unit the drawn clouds used. */
internal fun DrawScope.cloud(cx: Float, cy: Float, s: Float) {
    val picture = SceneSprites.cloud ?: return
    val w = s * 4f
    val h = w * picture.height / picture.width
    drawImage(
        picture,
        dstOffset = IntOffset((cx + s * 0.1f - w / 2).toInt(), (cy - h / 2).toInt()),
        dstSize = IntSize(w.toInt(), h.toInt())
    )
}
