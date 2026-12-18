// Generate the sidebar whale mark from the live official brand SVG.
import fs from 'node:fs';
const j = JSON.parse(fs.readFileSync('.tmp/dsh-web-ref/refs/brand-svgs.json', 'utf8'));
const whale = j.out[0].html;
const d = whale.match(/<path[^>]*\sd="([^"]+)"/)[1];
const out = 'dsh-web-android/app/src/main/java/dev/dsh/webnative/ui/icons/DshBrand.kt';
const kt = `package dev.dsh.webnative.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Official DSH whale mark (sidebar.brand.mark), extracted from the live brand SVG. */
object DshBrand {
    val whale: ImageVector by lazy {
        ImageVector.Builder(
            name = "dsh-whale-mark",
            defaultWidth = 24.dp,
            defaultHeight = 17.658.dp,
            viewportWidth = 23.16f,
            viewportHeight = 17.04f,
        ).apply {
            addPath(
                pathData = addPathNodes(${JSON.stringify(d)}),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }
}
`;
fs.writeFileSync(out, kt, 'utf8');
console.log('wrote', out, 'path chars', d.length);
